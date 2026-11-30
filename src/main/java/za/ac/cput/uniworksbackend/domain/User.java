package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

    @Entity
    @Table(name = "users")
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "full_name", nullable = false, length = 100)
        private String fullName;

        @Column(nullable = false, unique = true, length = 150)
        private String email;

        @Column(name = "password_hash", nullable = false)
        private String passwordHash;

        @Column(length = 20)
        private String phone;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private UserRole role;

        @Column(name = "created_at", updatable = false)
        private LocalDateTime createdAt;

        @Column(name = "suspended", nullable = false)
        private boolean suspended = false;

        @Column(name = "deleted", nullable = false)
        private boolean deleted = false;

        @Column(name = "deleted_at")
        private LocalDateTime deletedAt;

        @Column(name = "deletion_needs_resolution", nullable = false)
        private boolean deletionNeedsResolution = false;

        public enum UserRole {
            STUDENT, CLIENT, ADMIN
        }

        protected User() {}

        private User(Builder builder) {
            this.id = builder.id;
            this.fullName = builder.fullName;
            this.email = builder.email;
            this.passwordHash = builder.passwordHash;
            this.phone = builder.phone;
            this.role = builder.role;
            this.createdAt = builder.createdAt != null
                    ? builder.createdAt
                    : LocalDateTime.now();
            this.suspended = builder.suspended;
            this.deleted = builder.deleted;
            this.deletedAt = builder.deletedAt;
            this.deletionNeedsResolution = builder.deletionNeedsResolution;
        }

        public Long getId() {
            return id;
        }

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public String getPhone() {
            return phone;
        }

        public UserRole getRole() {
            return role;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public boolean isSuspended() { return suspended; }
        public boolean isDeleted() { return deleted; }
        public LocalDateTime getDeletedAt() { return deletedAt; }
        public boolean isDeletionNeedsResolution() { return deletionNeedsResolution; }

        @Override
        public String toString() {
            return "User{" +
                    "id=" + id +
                    ", fullName='" + fullName + '\'' +
                    ", email='" + email + '\'' +
                    ", phone='" + phone + '\'' +
                    ", role=" + role +
                    ", createdAt=" + createdAt +
                    '}';
        }

        public static class Builder {

            private Long id;
            private String fullName;
            private String email;
            private String passwordHash;
            private String phone;
            private UserRole role = UserRole.STUDENT;
            private LocalDateTime createdAt;

        @Column(name = "suspended", nullable = false)
            private boolean suspended;
            private boolean deleted;
            private LocalDateTime deletedAt;
            private boolean deletionNeedsResolution;

            public Builder setId(Long id) {
                this.id = id;
                return this;
            }

            public Builder setFullName(String fullName) {
                this.fullName = fullName;
                return this;
            }

            public Builder setEmail(String email) {
                this.email = email;
                return this;
            }

            public Builder setPasswordHash(String passwordHash) {
                this.passwordHash = passwordHash;
                return this;
            }

            public Builder setPhone(String phone) {
                this.phone = phone;
                return this;
            }

            public Builder setRole(UserRole role) {
                this.role = role;
                return this;
            }

            public Builder setCreatedAt(LocalDateTime createdAt) {
                this.createdAt = createdAt;
                return this;
            }

            public Builder setSuspended(boolean suspended) { this.suspended = suspended; return this; }
            public Builder setDeleted(boolean deleted) { this.deleted = deleted; return this; }
            public Builder setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; return this; }
            public Builder setDeletionNeedsResolution(boolean value) { this.deletionNeedsResolution = value; return this; }

            public Builder copy(User user) {
                this.id = user.id;
                this.fullName = user.fullName;
                this.email = user.email;
                this.passwordHash = user.passwordHash;
                this.phone = user.phone;
                this.role = user.role;
                this.createdAt = user.createdAt;
                this.suspended = user.suspended;
                this.deleted = user.deleted;
                this.deletedAt = user.deletedAt;
                this.deletionNeedsResolution = user.deletionNeedsResolution;
                return this;
            }

            public User build() {
                return new User(this);
            }
        }
    }

