package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "job_assignments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_job_assignment_application",
                        columnNames = {"application_id"}
                )
        }
)
public class JobAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assignment_id")
    private Long assignmentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private Application application;

    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AssignmentStatus status;

    public enum AssignmentStatus {
        /**
         * PENDING_PAYMENT: client picked the student, acceptance fee (5%) not yet paid.
         * IN_PROGRESS: acceptance fee paid, work under way.
         * AWAITING_COMPLETION_PAYMENT: client says it is done, completion fee (5%) not yet paid.
         * COMPLETED: completion fee paid. CANCELLED: called off.
         */
        PENDING_PAYMENT, IN_PROGRESS, AWAITING_COMPLETION_PAYMENT, COMPLETED, CANCELLED
    }

    protected JobAssignment() {}

    private JobAssignment(Builder builder) {
        this.assignmentId = builder.assignmentId;
        this.application = builder.application;
        this.assignedAt = builder.assignedAt != null
                ? builder.assignedAt
                : LocalDateTime.now();
        this.completedAt = builder.completedAt;
        this.status = builder.status;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public Application getApplication() {
        return application;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "JobAssignment{" +
                "assignmentId=" + assignmentId +
                ", application=" + application +
                ", assignedAt=" + assignedAt +
                ", completedAt=" + completedAt +
                ", status=" + status +
                '}';
    }

    public static class Builder {

        private Long assignmentId;
        private Application application;
        private LocalDateTime assignedAt;
        private LocalDateTime completedAt;
        private AssignmentStatus status = AssignmentStatus.IN_PROGRESS;

        public Builder setAssignmentId(Long assignmentId) {
            this.assignmentId = assignmentId;
            return this;
        }

        public Builder setApplication(Application application) {
            this.application = application;
            return this;
        }

        public Builder setAssignedAt(LocalDateTime assignedAt) {
            this.assignedAt = assignedAt;
            return this;
        }

        public Builder setCompletedAt(LocalDateTime completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public Builder setStatus(AssignmentStatus status) {
            this.status = status;
            return this;
        }

        public Builder copy(JobAssignment jobAssignment) {
            this.assignmentId = jobAssignment.assignmentId;
            this.application = jobAssignment.application;
            this.assignedAt = jobAssignment.assignedAt;
            this.completedAt = jobAssignment.completedAt;
            this.status = jobAssignment.status;
            return this;
        }

        public JobAssignment build() {
            return new JobAssignment(this);
        }
    }
}