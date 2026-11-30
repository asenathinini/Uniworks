package za.ac.cput.uniworksbackend.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.Payment;
import za.ac.cput.uniworksbackend.domain.Review;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.domain.JobAssignment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/uniworks/admin")
public class AdminController {
    private final UserRepository users;
    private final JobRepository jobs;
    private final ReviewRepository reviews;
    private final PaymentRepository payments;
    private final JobAssignmentRepository assignments;

    public AdminController(UserRepository users, JobRepository jobs,
                           ReviewRepository reviews, PaymentRepository payments,
                           JobAssignmentRepository assignments) {
        this.users = users;
        this.jobs = jobs;
        this.reviews = reviews;
        this.payments = payments;
        this.assignments = assignments;
    }

    private void adminOnly() { AuthContext.requireAdmin(); }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        adminOnly();
        BigDecimal revenue = payments.sumPaidAmounts();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", users.count());
        stats.put("activeUsers", users.countByDeletedFalse());
        stats.put("deletedUsers", users.countByDeletedTrue());
        stats.put("students", users.countByRole(User.UserRole.STUDENT));
        stats.put("clients", users.countByRole(User.UserRole.CLIENT));
        stats.put("suspendedUsers", users.countBySuspendedTrue());
        stats.put("totalJobs", jobs.count());
        stats.put("openJobs", jobs.countByStatus(Job.JobStatus.OPEN));
        stats.put("inProgressJobs", jobs.countByStatus(Job.JobStatus.IN_PROGRESS));
        stats.put("completedJobs", jobs.countByStatus(Job.JobStatus.COMPLETED));
        stats.put("cancelledJobs", jobs.countByStatus(Job.JobStatus.CANCELLED));
        stats.put("paidPayments", payments.countByStatus(Payment.PaymentStatus.PAID));
        stats.put("pendingPayments", payments.countByStatus(Payment.PaymentStatus.PENDING));
        stats.put("revenue", revenue == null ? BigDecimal.ZERO : revenue);
        return stats;
    }

    @GetMapping("/users")
    public PageResponse<Map<String, Object>> users(@RequestParam(defaultValue = "") String q,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        adminOnly();
        var pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("createdAt").descending());
        var result = q.isBlank() ? users.findAll(pageable)
                : users.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, pageable);
        return PageResponse.from(result.map(u -> Map.<String, Object>of(
                "id", u.getId(), "fullName", u.getFullName(), "email", u.getEmail(),
                "phone", u.getPhone() == null ? "" : u.getPhone(), "role", u.getRole(),
                "suspended", u.isSuspended(), "deleted", u.isDeleted(),
                "deletionNeedsResolution", u.isDeletionNeedsResolution(),
                "deletedAt", u.getDeletedAt() == null ? "" : u.getDeletedAt().toString(),
                "createdAt", u.getCreatedAt())));
    }

    @PutMapping("/users/{id}/suspend")
    public UserDto suspend(@PathVariable Long id) {
        adminOnly();
        User user = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (user.isDeleted()) throw ApiException.conflict("Deleted accounts cannot be suspended");
        if (user.getRole() == User.UserRole.ADMIN) throw ApiException.badRequest("Admin accounts cannot be suspended here");
        return userDto(users.save(new User.Builder().copy(user).setSuspended(true).build()));
    }

    @PutMapping("/users/{id}/reactivate")
    public UserDto reactivate(@PathVariable Long id) {
        adminOnly();
        User user = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (user.isDeleted()) throw ApiException.conflict("Deleted accounts cannot be reactivated");
        return userDto(users.save(new User.Builder().copy(user).setSuspended(false).build()));
    }

    @GetMapping("/assignments-needing-resolution")
    public List<Map<String, Object>> assignmentsNeedingResolution() {
        adminOnly();
        List<JobAssignment.AssignmentStatus> activeStatuses = List.of(
                JobAssignment.AssignmentStatus.PENDING_PAYMENT,
                JobAssignment.AssignmentStatus.IN_PROGRESS,
                JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT);
        return assignments.findAssignmentsNeedingDeletionResolution(activeStatuses).stream().map(a -> {
            User student = a.getApplication().getStudent().getUser();
            User client = a.getApplication().getJob().getClient().getUser();
            return Map.<String, Object>of(
                    "assignmentId", a.getAssignmentId(),
                    "jobTitle", a.getApplication().getJob().getJobTitle(),
                    "status", a.getStatus(),
                    "studentName", student.isDeleted() ? "Former UniWorks member" : student.getFullName(),
                    "studentDeleted", student.isDeleted(),
                    "clientName", client.isDeleted() ? "Former UniWorks member" : client.getFullName(),
                    "clientDeleted", client.isDeleted(),
                    "assignedAt", a.getAssignedAt().toString());
        }).toList();
    }

    @GetMapping("/jobs")
    public PageResponse<Map<String, Object>> jobs(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        adminOnly();
        return PageResponse.from(jobs.findAll(PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("createdAt").descending()))
                .map(j -> Map.<String, Object>of("jobId", j.getJobId(), "title", j.getJobTitle(),
                        "client", j.getClient().getUser().getFullName(), "budget", j.getBudget() == null ? BigDecimal.ZERO : j.getBudget(), "status", j.getStatus(), "createdAt", j.getCreatedAt())));
    }

    @PutMapping("/jobs/{id}/close")
    public Map<String, Object> closeJob(@PathVariable Long id) {
        adminOnly();
        Job job = jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job not found"));
        Job saved = jobs.save(new Job.Builder().copy(job).setStatus(Job.JobStatus.CLOSED).build());
        return Map.of("jobId", saved.getJobId(), "status", saved.getStatus());
    }

    @GetMapping("/reviews")
    public List<Map<String, Object>> reviews() {
        adminOnly();
        return reviews.findTop100ByOrderByCreatedAtDesc().stream().map(this::reviewMap).toList();
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeReview(@PathVariable Long id) {
        adminOnly();
        if (!reviews.existsById(id)) throw ApiException.notFound("Review not found");
        reviews.deleteById(id);
    }

    @GetMapping("/payments")
    public PageResponse<PaymentDto> payments(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        adminOnly();
        return PageResponse.from(payments.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size))))
                .map(p -> new PaymentDto(p.getPaymentId(), p.getReference(),
                        p.getAssignment() == null ? null : p.getAssignment().getAssignmentId(), p.getPurpose(),
                        p.getBaseAmount(), p.getFeeRate(), p.getAmount(), p.getStatus(), p.getCreatedAt(), p.getPaidAt())));
    }

    private UserDto userDto(User u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getCreatedAt());
    }

    private Map<String, Object> reviewMap(Review r) {
        return Map.of("reviewId", r.getReviewId(), "rating", r.getRating(), "comment", r.getComment() == null ? "" : r.getComment(),
                "reviewer", r.getReviewer().getFullName(), "createdAt", r.getCreatedAt());
    }
}
