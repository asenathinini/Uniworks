package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "job_reference", unique = true, length = 50)
    private String jobReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "job_title", nullable = false, length = 150)
    private String jobTitle;

    @Column(length = 500)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 20)
    private PaymentType paymentType;

    @Column(name = "duration_value")
    private Integer durationValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "duration_unit", length = 20)
    private DurationUnit durationUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false, length = 20)
    private WorkMode workMode;

    @Column(length = 150)
    private String location;

    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PaymentType {
        FIXED, HOURLY
    }

    public enum DurationUnit {
        DAYS, WEEKS, MONTHS, HOURS
    }

    public enum WorkMode {
        REMOTE, PHYSICAL
    }

    public enum JobStatus {
        OPEN, IN_PROGRESS, COMPLETED, CANCELLED, CLOSED
    }

    protected Job() {}

    private Job(Builder builder) {
        this.jobId = builder.jobId;
        this.jobReference = builder.jobReference;
        this.client = builder.client;
        this.category = builder.category;
        this.jobTitle = builder.jobTitle;
        this.summary = builder.summary;
        this.description = builder.description;
        this.responsibilities = builder.responsibilities;
        this.budget = builder.budget;
        this.paymentType = builder.paymentType;
        this.durationValue = builder.durationValue;
        this.durationUnit = builder.durationUnit;
        this.workMode = builder.workMode;
        this.location = builder.location;
        this.deadline = builder.deadline;
        this.status = builder.status;
        this.createdAt = builder.createdAt != null
                ? builder.createdAt
                : LocalDateTime.now();
        this.updatedAt = builder.updatedAt;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getJobReference() {
        return jobReference;
    }

    public Client getClient() {
        return client;
    }

    public Category getCategory() {
        return category;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getSummary() {
        return summary;
    }

    public String getDescription() {
        return description;
    }

    public String getResponsibilities() {
        return responsibilities;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public Integer getDurationValue() {
        return durationValue;
    }

    public DurationUnit getDurationUnit() {
        return durationUnit;
    }

    public WorkMode getWorkMode() {
        return workMode;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public JobStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Job{" +
                "jobId=" + jobId +
                ", jobReference='" + jobReference + '\'' +
                ", client=" + client +
                ", category=" + category +
                ", jobTitle='" + jobTitle + '\'' +
                ", summary='" + summary + '\'' +
                ", description='" + description + '\'' +
                ", responsibilities='" + responsibilities + '\'' +
                ", budget=" + budget +
                ", paymentType=" + paymentType +
                ", durationValue=" + durationValue +
                ", durationUnit=" + durationUnit +
                ", workMode=" + workMode +
                ", location='" + location + '\'' +
                ", deadline=" + deadline +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public static class Builder {

        private Long jobId;
        private String jobReference;
        private Client client;
        private Category category;
        private String jobTitle;
        private String summary;
        private String description;
        private String responsibilities;
        private BigDecimal budget;
        private PaymentType paymentType = PaymentType.FIXED;
        private Integer durationValue;
        private DurationUnit durationUnit;
        private WorkMode workMode = WorkMode.REMOTE;
        private String location;
        private LocalDate deadline;
        private JobStatus status = JobStatus.OPEN;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder setJobId(Long jobId) {
            this.jobId = jobId;
            return this;
        }

        public Builder setJobReference(String jobReference) {
            this.jobReference = jobReference;
            return this;
        }

        public Builder setClient(Client client) {
            this.client = client;
            return this;
        }

        public Builder setCategory(Category category) {
            this.category = category;
            return this;
        }

        public Builder setJobTitle(String jobTitle) {
            this.jobTitle = jobTitle;
            return this;
        }

        public Builder setSummary(String summary) {
            this.summary = summary;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder setResponsibilities(String responsibilities) {
            this.responsibilities = responsibilities;
            return this;
        }

        public Builder setBudget(BigDecimal budget) {
            this.budget = budget;
            return this;
        }

        public Builder setPaymentType(PaymentType paymentType) {
            this.paymentType = paymentType;
            return this;
        }

        public Builder setDurationValue(Integer durationValue) {
            this.durationValue = durationValue;
            return this;
        }

        public Builder setDurationUnit(DurationUnit durationUnit) {
            this.durationUnit = durationUnit;
            return this;
        }

        public Builder setWorkMode(WorkMode workMode) {
            this.workMode = workMode;
            return this;
        }

        public Builder setLocation(String location) {
            this.location = location;
            return this;
        }

        public Builder setDeadline(LocalDate deadline) {
            this.deadline = deadline;
            return this;
        }

        public Builder setStatus(JobStatus status) {
            this.status = status;
            return this;
        }

        public Builder setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder copy(Job job) {
            this.jobId = job.jobId;
            this.jobReference = job.jobReference;
            this.client = job.client;
            this.category = job.category;
            this.jobTitle = job.jobTitle;
            this.summary = job.summary;
            this.description = job.description;
            this.responsibilities = job.responsibilities;
            this.budget = job.budget;
            this.paymentType = job.paymentType;
            this.durationValue = job.durationValue;
            this.durationUnit = job.durationUnit;
            this.workMode = job.workMode;
            this.location = job.location;
            this.deadline = job.deadline;
            this.status = job.status;
            this.createdAt = job.createdAt;
            this.updatedAt = job.updatedAt;
            return this;
        }

        public Job build() {
            return new Job(this);
        }
    }
}