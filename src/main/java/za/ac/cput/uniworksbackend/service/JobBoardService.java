package za.ac.cput.uniworksbackend.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JobBoardService {

    private final JobRepository jobs;
    private final ClientRepository clients;
    private final CategoryRepository categories;
    private final SkillRepository skills;
    private final JobSkillRepository jobSkills;
    private final ApplicationRepository applications;
    private final DtoMapper mapper;

    public JobBoardService(JobRepository jobs, ClientRepository clients, CategoryRepository categories,
                           SkillRepository skills, JobSkillRepository jobSkills,
                           ApplicationRepository applications, DtoMapper mapper) {
        this.jobs = jobs;
        this.clients = clients;
        this.categories = categories;
        this.skills = skills;
        this.jobSkills = jobSkills;
        this.applications = applications;
        this.mapper = mapper;
    }

    /** With no status and no clientId only OPEN jobs are returned (the public job board). */
    @Transactional(readOnly = true)
    public PageResponse<JobDto> search(Job.JobStatus status, Long categoryId, Job.WorkMode workMode,
                                       String q, Long clientId, int page, int size) {
        Job.JobStatus effectiveStatus = (status == null && clientId == null) ? Job.JobStatus.OPEN : status;
        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isFalse(root.get("client").get("user").get("deleted")));
            if (effectiveStatus != null) {
                p.add(cb.equal(root.get("status"), effectiveStatus));
            }
            if (categoryId != null) {
                p.add(cb.equal(root.get("category").get("categoryId"), categoryId));
            }
            if (workMode != null) {
                p.add(cb.equal(root.get("workMode"), workMode));
            }
            if (clientId != null) {
                p.add(cb.equal(root.get("client").get("clientId"), clientId));
            }
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.<String>get("jobTitle")), like),
                        cb.like(cb.lower(root.<String>get("summary")), like),
                        cb.like(cb.lower(root.<String>get("description")), like)));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Job> result = jobs.findAll(spec, pageable);
        return PageResponse.from(new PageImpl<>(mapper.jobs(result.getContent()), pageable, result.getTotalElements()));
    }

    @Transactional(readOnly = true)
    public JobDto get(Long id) {
        return mapper.job(find(id));
    }

    @Transactional
    public JobDto create(JobRequest r, AuthUser auth) {
        if (!auth.isClient()) {
            throw ApiException.forbidden("Only clients can post jobs");
        }
        Client client = clients.findById(auth.id())
                .orElseThrow(() -> ApiException.notFound("Client profile not found"));
        Category category = findCategory(r.categoryId());
        LocalDateTime now = LocalDateTime.now();

        Job job = jobs.save(new Job.Builder()
                .setJobReference("JOB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .setClient(client)
                .setCategory(category)
                .setJobTitle(r.jobTitle().trim())
                .setSummary(r.summary())
                .setDescription(r.description())
                .setResponsibilities(r.responsibilities())
                .setBudget(r.budget())
                .setPaymentType(r.paymentType() != null ? r.paymentType() : Job.PaymentType.FIXED)
                .setDurationValue(r.durationValue())
                .setDurationUnit(r.durationUnit())
                .setWorkMode(r.workMode() != null ? r.workMode() : Job.WorkMode.REMOTE)
                .setLocation(r.location())
                .setDeadline(r.deadline())
                .setStatus(Job.JobStatus.OPEN)
                .setCreatedAt(now)
                .setUpdatedAt(now)
                .build());
        if (r.skillIds() != null) {
            syncSkills(job, r.skillIds());
        }
        return mapper.job(job);
    }

    @Transactional
    public JobDto update(Long id, JobRequest r, AuthUser auth) {
        Job job = find(id);
        requireOwner(job, auth);
        if (job.getStatus() != Job.JobStatus.OPEN) {
            throw ApiException.conflict("Only OPEN jobs can be edited");
        }
        Category category = findCategory(r.categoryId());
        Job updated = jobs.save(new Job.Builder().copy(Hibernate.unproxy(job, Job.class))
                .setCategory(category)
                .setJobTitle(r.jobTitle().trim())
                .setSummary(r.summary())
                .setDescription(r.description())
                .setResponsibilities(r.responsibilities())
                .setBudget(r.budget())
                .setPaymentType(r.paymentType() != null ? r.paymentType() : job.getPaymentType())
                .setDurationValue(r.durationValue())
                .setDurationUnit(r.durationUnit())
                .setWorkMode(r.workMode() != null ? r.workMode() : job.getWorkMode())
                .setLocation(r.location())
                .setDeadline(r.deadline())
                .setUpdatedAt(LocalDateTime.now())
                .build());
        if (r.skillIds() != null) {
            syncSkills(updated, r.skillIds());
        }
        return mapper.job(updated);
    }

    /**
     * Manual status changes by the owning client: OPEN->CLOSED, CLOSED->OPEN, OPEN/CLOSED->CANCELLED.
     * IN_PROGRESS and COMPLETED are driven by accepting an application / completing the assignment.
     */
    @Transactional
    public JobDto changeStatus(Long id, Job.JobStatus target, AuthUser auth) {
        Job job = find(id);
        requireOwner(job, auth);
        Job.JobStatus current = job.getStatus();
        boolean allowed = (current == Job.JobStatus.OPEN && (target == Job.JobStatus.CLOSED || target == Job.JobStatus.CANCELLED))
                || (current == Job.JobStatus.CLOSED && (target == Job.JobStatus.OPEN || target == Job.JobStatus.CANCELLED));
        if (!allowed) {
            throw ApiException.conflict("Cannot change job status from " + current + " to " + target
                    + " (use the application/assignment endpoints for IN_PROGRESS and COMPLETED)");
        }
        Job updated = jobs.save(new Job.Builder().copy(Hibernate.unproxy(job, Job.class))
                .setStatus(target).setUpdatedAt(LocalDateTime.now()).build());
        return mapper.job(updated);
    }

    @Transactional
    public void delete(Long id, AuthUser auth) {
        Job job = find(id);
        requireOwner(job, auth);
        if (applications.countByJob_JobId(id) > 0) {
            throw ApiException.conflict("This job already has applications - cancel it instead of deleting");
        }
        jobSkills.deleteAll(jobSkills.findByJob_JobId(id));
        jobs.delete(job);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> applicationsFor(Long jobId, AuthUser auth) {
        Job job = find(jobId);
        requireOwner(job, auth);
        return mapper.applications(applications.findByJob_JobId(jobId));
    }

    // ------------------------------------------------------------------ helpers

    private Job find(Long id) {
        return jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job not found"));
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.badRequest("Unknown categoryId " + id));
    }

    private void requireOwner(Job job, AuthUser auth) {
        if (!auth.isClient() || !job.getClient().getClientId().equals(auth.id())) {
            throw ApiException.forbidden("Only the client who posted this job can do that");
        }
    }

    private void syncSkills(Job job, List<Long> skillIds) {
        Set<Long> wanted = new LinkedHashSet<>(skillIds);
        List<Skill> found = skills.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw ApiException.badRequest("One or more skillIds do not exist");
        }
        List<JobSkill> existing = jobSkills.findByJob_JobId(job.getJobId());
        Set<Long> existingIds = existing.stream().map(x -> x.getSkill().getSkillId()).collect(Collectors.toSet());
        jobSkills.deleteAll(existing.stream()
                .filter(x -> !wanted.contains(x.getSkill().getSkillId())).toList());
        jobSkills.saveAll(found.stream()
                .filter(s -> !existingIds.contains(s.getSkillId()))
                .map(s -> new JobSkill.Builder()
                        .setId(new JobSkill.JobSkillId(job.getJobId(), s.getSkillId()))
                        .setJob(job).setSkill(s).build())
                .toList());
    }
}