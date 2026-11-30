package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "reviews",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_review_assignment_reviewer",
                        columnNames = {"assignment_id", "reviewer_id"}
                )
        }
)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long reviewId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private JobAssignment assignment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected Review() {}

    private Review(Builder builder) {
        this.reviewId = builder.reviewId;
        this.assignment = builder.assignment;
        this.reviewer = builder.reviewer;
        this.rating = builder.rating;
        this.comment = builder.comment;
        this.createdAt = builder.createdAt != null
                ? builder.createdAt
                : LocalDateTime.now();
    }

    public Long getReviewId() {
        return reviewId;
    }

    public JobAssignment getAssignment() {
        return assignment;
    }

    public User getReviewer() {
        return reviewer;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Review{" +
                "reviewId=" + reviewId +
                ", assignment=" + assignment +
                ", reviewer=" + reviewer +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    public static class Builder {

        private Long reviewId;
        private JobAssignment assignment;
        private User reviewer;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;

        public Builder setReviewId(Long reviewId) {
            this.reviewId = reviewId;
            return this;
        }

        public Builder setAssignment(JobAssignment assignment) {
            this.assignment = assignment;
            return this;
        }

        public Builder setReviewer(User reviewer) {
            this.reviewer = reviewer;
            return this;
        }

        public Builder setRating(Integer rating) {
            this.rating = rating;
            return this;
        }

        public Builder setComment(String comment) {
            this.comment = comment;
            return this;
        }

        public Builder setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder copy(Review review) {
            this.reviewId = review.reviewId;
            this.assignment = review.assignment;
            this.reviewer = review.reviewer;
            this.rating = review.rating;
            this.comment = review.comment;
            this.createdAt = review.createdAt;
            return this;
        }

        public Review build() {
            return new Review(this);
        }
    }
}