package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;
import za.ac.cput.uniworksbackend.dto.Dtos.ApplyRequest;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static za.ac.cput.uniworksbackend.TestData.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApplicationFlowServiceTest {

    @Mock private ApplicationRepository applications;
    @Mock private JobAssignmentRepository assignments;
    @Mock private JobRepository jobs;
    @Mock private StudentRepository students;
    @Mock private DtoMapper mapper;

    private ApplicationFlowService service;

    private final AuthUser studentAuth = new AuthUser(1L, User.UserRole.STUDENT);
    private final AuthUser clientAuth = new AuthUser(2L, User.UserRole.CLIENT);
    private final Client client = client(2L);
    private final Student student = student(1L);

    @BeforeEach
    void setUp() {
        service = new ApplicationFlowService(applications, assignments, jobs, students, mapper);
        when(applications.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
        when(assignments.save(any(JobAssignment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jobs.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private ApplyRequest applyRequest() {
        return new ApplyRequest(10L, "Hire me", new BigDecimal("400"));
    }

    private static ApiException thrown(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ApiException.class, e);
    }



    @Test
    void applyCreatesPendingApplication() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client, Job.JobStatus.OPEN)));
        when(students.findById(1L)).thenReturn(Optional.of(student));

        service.apply(applyRequest(), studentAuth);

        ArgumentCaptor<Application> saved = ArgumentCaptor.forClass(Application.class);
        verify(applications).save(saved.capture());
        assertEquals(Application.ApplicationStatus.PENDING, saved.getValue().getStatus());
        assertEquals(new BigDecimal("400"), saved.getValue().getProposedRate());
    }

    @Test
    void clientCannotApply() {
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.apply(applyRequest(), clientAuth)).getStatus());
    }

    @Test
    void cannotApplyToClosedJob() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client, Job.JobStatus.CLOSED)));
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.apply(applyRequest(), studentAuth)).getStatus());
        verify(applications, never()).save(any(Application.class));
    }

    @Test
    void cannotApplyTwice() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client, Job.JobStatus.OPEN)));
        when(applications.existsByJob_JobIdAndStudent_StudentId(10L, 1L)).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.apply(applyRequest(), studentAuth)).getStatus());
    }

    @Test
    void applyToUnknownJobIsNotFound() {
        when(jobs.findById(10L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, thrown(() -> service.apply(applyRequest(), studentAuth)).getStatus());
    }



    @Test
    void acceptOnlyCreatesAPendingPaymentAssignment() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        Application winner = application(100L, job, student, Application.ApplicationStatus.PENDING);
        Application other = application(101L, job, student(3L), Application.ApplicationStatus.PENDING);
        when(applications.findById(100L)).thenReturn(Optional.of(winner));
        when(applications.findByJob_JobId(10L)).thenReturn(List.of(winner, other));

        service.accept(100L, clientAuth);

        // only the chosen application changes; the other applicant is untouched until the fee is paid
        ArgumentCaptor<Application> apps = ArgumentCaptor.forClass(Application.class);
        verify(applications, times(1)).save(apps.capture());
        assertEquals(100L, apps.getValue().getApplicationId());
        assertEquals(Application.ApplicationStatus.ACCEPTED, apps.getValue().getStatus());

        verify(jobs, never()).save(any(Job.class));   // job stays OPEN

        ArgumentCaptor<JobAssignment> savedAssignment = ArgumentCaptor.forClass(JobAssignment.class);
        verify(assignments).save(savedAssignment.capture());
        assertEquals(JobAssignment.AssignmentStatus.PENDING_PAYMENT, savedAssignment.getValue().getStatus());
    }

    @Test
    void cannotAcceptSecondApplicantWhileFirstAwaitsPayment() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        when(applications.findById(101L)).thenReturn(Optional.of(
                application(101L, job, student(3L), Application.ApplicationStatus.PENDING)));
        when(assignments.existsByApplication_Job_JobIdAndStatus(10L, JobAssignment.AssignmentStatus.PENDING_PAYMENT))
                .thenReturn(true);

        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.accept(101L, clientAuth)).getStatus());
        verify(assignments, never()).save(any(JobAssignment.class));
    }

    @Test
    void onlyOwningClientCanAccept() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        when(applications.findById(100L)).thenReturn(Optional.of(
                application(100L, job, student, Application.ApplicationStatus.PENDING)));

        assertEquals(HttpStatus.FORBIDDEN,
                thrown(() -> service.accept(100L, new AuthUser(99L, User.UserRole.CLIENT))).getStatus());
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.accept(100L, studentAuth)).getStatus());
        verify(assignments, never()).save(any(JobAssignment.class));
    }

    @Test
    void cannotAcceptTwiceOrOnNonOpenJob() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        when(applications.findById(100L)).thenReturn(Optional.of(
                application(100L, job, student, Application.ApplicationStatus.ACCEPTED)));
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.accept(100L, clientAuth)).getStatus());

        Job inProgress = job(11L, client, Job.JobStatus.IN_PROGRESS);
        when(applications.findById(101L)).thenReturn(Optional.of(
                application(101L, inProgress, student, Application.ApplicationStatus.PENDING)));
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.accept(101L, clientAuth)).getStatus());
    }



    @Test
    void studentCanWithdrawOwnPendingApplicationOnly() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        when(applications.findById(100L)).thenReturn(Optional.of(
                application(100L, job, student, Application.ApplicationStatus.PENDING)));

        service.withdraw(100L, studentAuth);
        ArgumentCaptor<Application> saved = ArgumentCaptor.forClass(Application.class);
        verify(applications).save(saved.capture());
        assertEquals(Application.ApplicationStatus.WITHDRAWN, saved.getValue().getStatus());

        assertEquals(HttpStatus.FORBIDDEN,
                thrown(() -> service.withdraw(100L, new AuthUser(77L, User.UserRole.STUDENT))).getStatus());
    }



    @Test
    void completeOnlyMovesToAwaitingCompletionPayment() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.IN_PROGRESS)));

        service.complete(50L, clientAuth);

        ArgumentCaptor<JobAssignment> savedAssignment = ArgumentCaptor.forClass(JobAssignment.class);
        verify(assignments).save(savedAssignment.capture());
        assertEquals(JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT, savedAssignment.getValue().getStatus());
        assertNull(savedAssignment.getValue().getCompletedAt());
        verify(jobs, never()).save(any(Job.class));   // job is not COMPLETED until the fee is paid
    }

    @Test
    void cannotCompleteBeforeAcceptanceFeeOrTwice() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(52L)).thenReturn(Optional.of(
                assignment(52L, app, JobAssignment.AssignmentStatus.PENDING_PAYMENT)));
        when(assignments.findById(53L)).thenReturn(Optional.of(
                assignment(53L, app, JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT)));

        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.complete(52L, clientAuth)).getStatus());
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.complete(53L, clientAuth)).getStatus());
        verify(assignments, never()).save(any(JobAssignment.class));
    }

    @Test
    void studentCannotCompleteAndCompletedCannotBeCompletedAgain() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.IN_PROGRESS)));
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.complete(50L, studentAuth)).getStatus());

        when(assignments.findById(51L)).thenReturn(Optional.of(
                assignment(51L, app, JobAssignment.AssignmentStatus.COMPLETED)));
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.complete(51L, clientAuth)).getStatus());
    }

    @Test
    void eitherPartyCanCancelButStrangersCannot() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.IN_PROGRESS)));

        assertEquals(HttpStatus.FORBIDDEN,
                thrown(() -> service.cancel(50L, new AuthUser(77L, User.UserRole.STUDENT))).getStatus());

        service.cancel(50L, studentAuth);
        ArgumentCaptor<JobAssignment> saved = ArgumentCaptor.forClass(JobAssignment.class);
        verify(assignments).save(saved.capture());
        assertEquals(JobAssignment.AssignmentStatus.CANCELLED, saved.getValue().getStatus());
    }

    @Test
    void cancellingBeforePaymentFreesTheJobAndRejectsOrWithdrawsTheApplication() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.PENDING_PAYMENT)));

        service.cancel(50L, clientAuth);
        service.cancel(50L, studentAuth);

        ArgumentCaptor<Application> apps = ArgumentCaptor.forClass(Application.class);
        verify(applications, times(2)).save(apps.capture());
        assertEquals(Application.ApplicationStatus.REJECTED, apps.getAllValues().get(0).getStatus());
        assertEquals(Application.ApplicationStatus.WITHDRAWN, apps.getAllValues().get(1).getStatus());
        verify(jobs, never()).save(any(Job.class));   // the job stays OPEN for other applicants
    }

    @Test
    void cancellingInProgressWorkCancelsTheJob() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.IN_PROGRESS)));

        service.cancel(50L, clientAuth);

        ArgumentCaptor<Job> savedJob = ArgumentCaptor.forClass(Job.class);
        verify(jobs).save(savedJob.capture());
        assertEquals(Job.JobStatus.CANCELLED, savedJob.getValue().getStatus());
    }

    @Test
    void cannotCancelOnceMarkedDoneSoTheCompletionFeeCannotBeDodged() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT)));

        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.cancel(50L, clientAuth)).getStatus());
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.cancel(50L, studentAuth)).getStatus());
        verify(assignments, never()).save(any(JobAssignment.class));
    }

    // ------------------------------------------------------------------ reacting to paid fees

    private PaymentPaidEvent paid(PaymentPurpose purpose) {
        return new PaymentPaidEvent(9L, "UW-1", purpose, 50L, 2L);
    }

    @Test
    void acceptanceFeeStartsTheJobAndRejectsTheOtherApplicants() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        Application winner = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        Application other = application(101L, job, student(3L), Application.ApplicationStatus.PENDING);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, winner, JobAssignment.AssignmentStatus.PENDING_PAYMENT)));
        when(applications.findByJob_JobId(10L)).thenReturn(List.of(winner, other));

        service.onPaymentPaid(paid(PaymentPurpose.ACCEPTANCE_FEE));

        ArgumentCaptor<Application> apps = ArgumentCaptor.forClass(Application.class);
        verify(applications, times(1)).save(apps.capture());
        assertEquals(101L, apps.getValue().getApplicationId());
        assertEquals(Application.ApplicationStatus.REJECTED, apps.getValue().getStatus());

        ArgumentCaptor<JobAssignment> savedAssignment = ArgumentCaptor.forClass(JobAssignment.class);
        verify(assignments).save(savedAssignment.capture());
        assertEquals(JobAssignment.AssignmentStatus.IN_PROGRESS, savedAssignment.getValue().getStatus());

        ArgumentCaptor<Job> savedJob = ArgumentCaptor.forClass(Job.class);
        verify(jobs).save(savedJob.capture());
        assertEquals(Job.JobStatus.IN_PROGRESS, savedJob.getValue().getStatus());
    }

    @Test
    void acceptanceFeeForAnAssignmentThatIsNotWaitingChangesNothing() {
        Job job = job(10L, client, Job.JobStatus.OPEN);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        for (JobAssignment.AssignmentStatus status : new JobAssignment.AssignmentStatus[]{
                JobAssignment.AssignmentStatus.IN_PROGRESS, JobAssignment.AssignmentStatus.CANCELLED,
                JobAssignment.AssignmentStatus.COMPLETED}) {
            when(assignments.findById(50L)).thenReturn(Optional.of(assignment(50L, app, status)));
            service.onPaymentPaid(paid(PaymentPurpose.ACCEPTANCE_FEE));
        }
        verify(assignments, never()).save(any(JobAssignment.class));
        verify(jobs, never()).save(any(Job.class));
        verify(applications, never()).save(any(Application.class));
    }

    @Test
    void acceptanceFeeForAJobThatIsNoLongerOpenChangesNothing() {
        Job job = job(10L, client, Job.JobStatus.CLOSED);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.PENDING_PAYMENT)));

        service.onPaymentPaid(paid(PaymentPurpose.ACCEPTANCE_FEE));

        verify(assignments, never()).save(any(JobAssignment.class));
        verify(jobs, never()).save(any(Job.class));
    }

    @Test
    void completionFeeCompletesTheAssignmentAndTheJob() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT)));

        service.onPaymentPaid(paid(PaymentPurpose.COMPLETION_FEE));

        ArgumentCaptor<JobAssignment> savedAssignment = ArgumentCaptor.forClass(JobAssignment.class);
        verify(assignments).save(savedAssignment.capture());
        assertEquals(JobAssignment.AssignmentStatus.COMPLETED, savedAssignment.getValue().getStatus());
        assertNotNull(savedAssignment.getValue().getCompletedAt());

        ArgumentCaptor<Job> savedJob = ArgumentCaptor.forClass(Job.class);
        verify(jobs).save(savedJob.capture());
        assertEquals(Job.JobStatus.COMPLETED, savedJob.getValue().getStatus());
    }

    @Test
    void completionFeeBeforeTheWorkIsMarkedDoneChangesNothing() {
        Job job = job(10L, client, Job.JobStatus.IN_PROGRESS);
        Application app = application(100L, job, student, Application.ApplicationStatus.ACCEPTED);
        when(assignments.findById(50L)).thenReturn(Optional.of(
                assignment(50L, app, JobAssignment.AssignmentStatus.IN_PROGRESS)));

        service.onPaymentPaid(paid(PaymentPurpose.COMPLETION_FEE));

        verify(assignments, never()).save(any(JobAssignment.class));
        verify(jobs, never()).save(any(Job.class));
    }

    @Test
    void paymentsNotTiedToAJobAreIgnored() {
        service.onPaymentPaid(new PaymentPaidEvent(9L, "UW-2", PaymentPurpose.PREMIUM, null, 1L));
        verifyNoInteractions(assignments, jobs, applications);
    }
}
