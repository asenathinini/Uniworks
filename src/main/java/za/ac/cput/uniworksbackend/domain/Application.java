package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "applications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_application_job_student",
                        columnNames = {"job_id", "student_id"}
                )
        }
)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cover_letter", columnDefinition = "TEXT")
    private String coverLetter;

    @Column(name = "proposed_rate", precision = 12, scale = 2)
    private BigDecimal proposedRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "applied_at", updatable = false)
    private LocalDateTime appliedAt;

    public enum ApplicationStatus {
        PENDING, ACCEPTED, REJECTED, WITHDRAWN
    }

    protected Application() {}

    private Application(Builder builder) {
        this.applicationId = builder.applicationId;
        this.job = builder.job;
        this.student = builder.student;
        this.coverLetter = builder.coverLetter;
        this.proposedRate = builder.proposedRate;
        this.status = builder.status;
        this.appliedAt = builder.appliedAt != null
                ? builder.appliedAt
                : LocalDateTime.now();
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public Job getJob() {
        return job;
    }

    public Student getStudent() {
        return student;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public BigDecimal getProposedRate() {
        return proposedRate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    @Override
    public String toString() {
        return "Application{" +
                "applicationId=" + applicationId +
                ", job=" + job +
                ", student=" + student +
                ", coverLetter='" + coverLetter + '\'' +
                ", proposedRate=" + proposedRate +
                ", status=" + status +
                ", appliedAt=" + appliedAt +
                '}';
    }

    public static class Builder {

        private Long applicationId;
        private Job job;
        private Student student;
        private String coverLetter;
        private BigDecimal proposedRate;
        private ApplicationStatus status = ApplicationStatus.PENDING;
        private LocalDateTime appliedAt;

        public Builder setApplicationId(Long applicationId) {
            this.applicationId = applicationId;
            return this;
        }

        public Builder setJob(Job job) {
            this.job = job;
            return this;
        }

        public Builder setStudent(Student student) {
            this.student = student;
            return this;
        }

        public Builder setCoverLetter(String coverLetter) {
            this.coverLetter = coverLetter;
            return this;
        }

        public Builder setProposedRate(BigDecimal proposedRate) {
            this.proposedRate = proposedRate;
            return this;
        }

        public Builder setStatus(ApplicationStatus status) {
            this.status = status;
            return this;
        }

        public Builder setAppliedAt(LocalDateTime appliedAt) {
            this.appliedAt = appliedAt;
            return this;
        }

        public Builder copy(Application application) {
            this.applicationId = application.applicationId;
            this.job = application.job;
            this.student = application.student;
            this.coverLetter = application.coverLetter;
            this.proposedRate = application.proposedRate;
            this.status = application.status;
            this.appliedAt = application.appliedAt;
            return this;
        }

        public Application build() {
            return new Application(this);
        }
    }
}
