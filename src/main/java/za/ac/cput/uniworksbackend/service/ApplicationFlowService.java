package za.ac.cput.uniworksbackend.service;

import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class ApplicationFlowService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationFlowService.class);

    private final ApplicationRepository applications;
    private final JobAssignmentRepository assignments;
    private final JobRepository jobs;
    private final StudentRepository students;
    private final DtoMapper mapper;

    public ApplicationFlowService(ApplicationRepository applications, JobAssignmentRepository assignments,
                                  JobRepository jobs, StudentRepository students, DtoMapper mapper) {
        this.applications = applications;
        this.assignments = assignments;
        this.jobs = jobs;
        this.students = students;
        this.mapper = mapper;
    }

    // ------------------------------------------------------------------ applications

    @Transactional
    public ApplicationDto apply(ApplyRequest r, AuthUser auth) {
        if (!auth.isStudent()) {
            throw ApiException.forbidden("Only students can apply for jobs");
        }
        Job job = jobs.findById(r.jobId()).orElseThrow(() -> ApiException.notFound("Job not found"));
        if (job.getStatus() != Job.JobStatus.OPEN) {
            throw ApiException.conflict("This job is not open for applications");
        }
        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now())) {
            throw ApiException.conflict("The deadline for this job has passed");
        }
        if (applications.existsByJob_JobIdAndStudent_StudentId(job.getJobId(), auth.id())) {
            throw ApiException.conflict("You have already applied for this job");
        }
        Student student = students.findById(auth.id())
                .orElseThrow(() -> ApiException.notFound("Student profile not found"));
        Application saved = applications.save(new Application.Builder()
                .setJob(job)
                .setStudent(student)
                .setCoverLetter(r.coverLetter().trim())
                .setProposedRate(r.proposedRate())
                .setStatus(Application.ApplicationStatus.PENDING)
                .build());
        return mapper.application(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> myApplications(AuthUser auth) {
        if (!auth.isStudent()) {
            throw ApiException.forbidden("Only students have applications; clients use GET /job/{id}/applications");
        }
        return mapper.applications(applications.findByStudent_StudentId(auth.id()));
    }

    @Transactional(readOnly = true)
    public ApplicationDto getApplication(Long id, AuthUser auth) {
        Application app = findApplication(id);
        boolean student = auth.isStudent() && app.getStudent().getStudentId().equals(auth.id());
        boolean owner = auth.isClient() && app.getJob().getClient().getClientId().equals(auth.id());
        if (!student && !owner) {
            throw ApiException.forbidden("You are not part of this application");
        }
        return mapper.application(app);
    }

    @Transactional
    public ApplicationDto withdraw(Long id, AuthUser auth) {
        Application app = findApplication(id);
        if (!auth.isStudent() || !app.getStudent().getStudentId().equals(auth.id())) {
            throw ApiException.forbidden("Only the applicant can withdraw an application");
        }
        requirePending(app);
        return mapper.application(applications.save(withStatus(app, Application.ApplicationStatus.WITHDRAWN)));
    }

    @Transactional
    public ApplicationDto reject(Long id, AuthUser auth) {
        Application app = findApplication(id);
        requireJobOwner(app.getJob(), auth);
        requirePending(app);
        return mapper.application(applications.save(withStatus(app, Application.ApplicationStatus.REJECTED)));
    }

    /**
     * The client picks one applicant. Nothing else changes yet: the application becomes ACCEPTED and an
     * assignment is created in PENDING_PAYMENT. The job stays OPEN and the other applicants stay PENDING
     * until the acceptance fee is paid (see {@link #onPaymentPaid}).
     */
    @Transactional
    public AssignmentDto accept(Long id, AuthUser auth) {
        Application app = findApplication(id);
        Job job = app.getJob();
        requireJobOwner(job, auth);
        requirePending(app);
        if (job.getStatus() != Job.JobStatus.OPEN) {
            throw ApiException.conflict("Job is " + job.getStatus() + " - applications can only be accepted on OPEN jobs");
        }
        if (assignments.existsByApplication_Job_JobIdAndStatus(job.getJobId(), JobAssignment.AssignmentStatus.PENDING_PAYMENT)) {
            throw ApiException.conflict("Another applicant is already waiting for your acceptance fee on this job - "
                    + "pay it, or cancel that acceptance first");
        }
        Application accepted = applications.save(withStatus(app, Application.ApplicationStatus.ACCEPTED));
        JobAssignment assignment = assignments.save(new JobAssignment.Builder()
                .setApplication(accepted)
                .setStatus(JobAssignment.AssignmentStatus.PENDING_PAYMENT)
                .build());
        return mapper.assignment(assignment);
    }

    // ------------------------------------------------------------------ assignments

    @Transactional(readOnly = true)
    public List<AssignmentDto> myAssignments(AuthUser auth) {
        if (!auth.isStudent() && !auth.isClient()) {
            throw ApiException.forbidden("Only students and clients have assignments");
        }
        List<JobAssignment> list = auth.isStudent()
                ? assignments.findByApplication_Student_StudentId(auth.id())
                : assignments.findByApplication_Job_Client_ClientId(auth.id());
        return list.stream().map(mapper::assignment).toList();
    }

    @Transactional(readOnly = true)
    public AssignmentDto getAssignment(Long id, AuthUser auth) {
        JobAssignment a = findAssignment(id);
        requireParty(a, auth);
        return mapper.assignment(a);
    }

    /**
     * Client says the work is done. The assignment moves to AWAITING_COMPLETION_PAYMENT; it only becomes
     * COMPLETED (and unlocks reviews) when the completion fee has been paid.
     */
    @Transactional
    public AssignmentDto complete(Long id, AuthUser auth) {
        JobAssignment a = findAssignment(id);
        requireJobOwner(a.getApplication().getJob(), auth);
        switch (a.getStatus()) {
            case IN_PROGRESS -> { }
            case PENDING_PAYMENT -> throw ApiException.conflict("Pay the acceptance fee before the work can start");
            case AWAITING_COMPLETION_PAYMENT -> throw ApiException.conflict("Already marked as done - pay the completion fee to finish");
            default -> throw ApiException.conflict("Assignment is already " + a.getStatus());
        }
        JobAssignment saved = assignments.save(new JobAssignment.Builder().copy(Hibernate.unproxy(a, JobAssignment.class))
                .setStatus(JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT)
                .build());
        return mapper.assignment(saved);
    }

    /**
     * Either party can cancel before the work is marked done.
     * <ul>
     *   <li>PENDING_PAYMENT: nothing was paid. The assignment is cancelled, the job stays OPEN, and the
     *       application becomes REJECTED (client cancelled) or WITHDRAWN (student cancelled).</li>
     *   <li>IN_PROGRESS: assignment and job are CANCELLED. The acceptance fee is not refunded.</li>
     * </ul>
     * Once the client marks the work done it cannot be cancelled, otherwise the completion fee could be dodged.
     */
    @Transactional
    public AssignmentDto cancel(Long id, AuthUser auth) {
        JobAssignment a = findAssignment(id);
        requireParty(a, auth);
        Application app = a.getApplication();
        Job job = app.getJob();
        switch (a.getStatus()) {
            case PENDING_PAYMENT -> applications.save(withStatus(app, auth.isClient()
                    ? Application.ApplicationStatus.REJECTED : Application.ApplicationStatus.WITHDRAWN));
            case IN_PROGRESS -> setJobStatus(job, Job.JobStatus.CANCELLED);
            case AWAITING_COMPLETION_PAYMENT -> throw ApiException.conflict("The work is marked as done - pay the completion fee to finish");
            default -> throw ApiException.conflict("Assignment is already " + a.getStatus());
        }
        JobAssignment saved = assignments.save(new JobAssignment.Builder().copy(Hibernate.unproxy(a, JobAssignment.class))
                .setStatus(JobAssignment.AssignmentStatus.CANCELLED)
                .build());
        return mapper.assignment(saved);
    }

    // ------------------------------------------------------------------ reacting to payments

    /**
     * Runs inside the transaction that marked the payment PAID, so the payment and the state change
     * succeed or fail together.
     * <ul>
     *   <li>Acceptance fee: assignment IN_PROGRESS, job IN_PROGRESS, the other applicants are rejected.</li>
     *   <li>Completion fee: assignment COMPLETED, job COMPLETED.</li>
     * </ul>
     */
    @EventListener
    @Transactional
    public void onPaymentPaid(PaymentPaidEvent event) {
        if (event.assignmentId() == null) {
            return;
        }
        if (event.purpose() == Payment.PaymentPurpose.ACCEPTANCE_FEE) {
            startWork(event);
        } else if (event.purpose() == Payment.PaymentPurpose.COMPLETION_FEE) {
            finishWork(event);
        }
    }

    private void startWork(PaymentPaidEvent event) {
        JobAssignment a = assignments.findById(event.assignmentId()).orElse(null);
        if (a == null) {
            log.warn("Payment {} was for assignment {} which no longer exists - needs a manual refund",
                    event.reference(), event.assignmentId());
            return;
        }
        if (a.getStatus() != JobAssignment.AssignmentStatus.PENDING_PAYMENT) {
            log.warn("Payment {}: acceptance fee paid but assignment {} is {} - no change made, check if it needs a refund",
                    event.reference(), a.getAssignmentId(), a.getStatus());
            return;
        }
        Application app = a.getApplication();
        Job job = app.getJob();
        if (job.getStatus() != Job.JobStatus.OPEN) {
            log.warn("Payment {}: acceptance fee paid but job {} is {} - no change made, check if it needs a refund",
                    event.reference(), job.getJobId(), job.getStatus());
            return;
        }
        for (Application other : applications.findByJob_JobId(job.getJobId())) {
            if (!other.getApplicationId().equals(app.getApplicationId())
                    && other.getStatus() == Application.ApplicationStatus.PENDING) {
                applications.save(withStatus(other, Application.ApplicationStatus.REJECTED));
            }
        }
        assignments.save(new JobAssignment.Builder().copy(Hibernate.unproxy(a, JobAssignment.class))
                .setStatus(JobAssignment.AssignmentStatus.IN_PROGRESS)
                .build());
        setJobStatus(job, Job.JobStatus.IN_PROGRESS);
    }

    private void finishWork(PaymentPaidEvent event) {
        JobAssignment a = assignments.findById(event.assignmentId()).orElse(null);
        if (a == null || a.getStatus() != JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT) {
            log.warn("Payment {}: completion fee paid but assignment {} is {} - no change made, check if it needs a refund",
                    event.reference(), event.assignmentId(), a == null ? "missing" : a.getStatus());
            return;
        }
        assignments.save(new JobAssignment.Builder().copy(Hibernate.unproxy(a, JobAssignment.class))
                .setStatus(JobAssignment.AssignmentStatus.COMPLETED)
                .setCompletedAt(LocalDateTime.now())
                .build());
        setJobStatus(a.getApplication().getJob(), Job.JobStatus.COMPLETED);
    }

    // ------------------------------------------------------------------ helpers

    private Application findApplication(Long id) {
        return applications.findById(id).orElseThrow(() -> ApiException.notFound("Application not found"));
    }

    private JobAssignment findAssignment(Long id) {
        return assignments.findById(id).orElseThrow(() -> ApiException.notFound("Assignment not found"));
    }

    private void requireJobOwner(Job job, AuthUser auth) {
        if (!auth.isClient() || !job.getClient().getClientId().equals(auth.id())) {
            throw ApiException.forbidden("Only the client who posted the job can do that");
        }
    }

    private void requireParty(JobAssignment a, AuthUser auth) {
        Application app = a.getApplication();
        boolean student = auth.isStudent() && app.getStudent().getStudentId().equals(auth.id());
        boolean client = auth.isClient() && app.getJob().getClient().getClientId().equals(auth.id());
        if (!student && !client) {
            throw ApiException.forbidden("You are not part of this assignment");
        }
    }

    private void requirePending(Application app) {
        if (app.getStatus() != Application.ApplicationStatus.PENDING) {
            throw ApiException.conflict("Application is already " + app.getStatus());
        }
    }

    private Application withStatus(Application app, Application.ApplicationStatus status) {
        // app may be a lazy Hibernate proxy; Builder.copy reads fields directly, so unwrap it first
        return new Application.Builder().copy(Hibernate.unproxy(app, Application.class)).setStatus(status).build();
    }

    private void setJobStatus(Job job, Job.JobStatus status) {
        jobs.save(new Job.Builder().copy(Hibernate.unproxy(job, Job.class))
                .setStatus(status).setUpdatedAt(LocalDateTime.now()).build());
    }
}


