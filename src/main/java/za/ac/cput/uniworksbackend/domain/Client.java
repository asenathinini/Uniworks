package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "client_id", nullable = false)
    private User user;

    @Column(name = "company_name", length = 150)
    private String companyName;

    @Column(length = 1000)
    private String bio;

    @Column(length = 150)
    private String location;

    @Column(name = "profile_image", length = 500)
    private String profileImage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected Client() {}

    private Client(Builder builder) {
        this.clientId = builder.clientId;
        this.user = builder.user;
        this.companyName = builder.companyName;
        this.bio = builder.bio;
        this.location = builder.location;
        this.profileImage = builder.profileImage;
        this.createdAt = builder.createdAt != null
                ? builder.createdAt
                : LocalDateTime.now();
    }

    public Long getClientId() {
        return clientId;
    }

    public User getUser() {
        return user;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getBio() {
        return bio;
    }

    public String getLocation() {
        return location;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Client{" +
                "clientId=" + clientId +
                ", user=" + user +
                ", companyName='" + companyName + '\'' +
                ", bio='" + bio + '\'' +
                ", location='" + location + '\'' +
                ", profileImage='" + profileImage + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    public static class Builder {

        private Long clientId;
        private User user;
        private String companyName;
        private String bio;
        private String location;
        private String profileImage;
        private LocalDateTime createdAt;

        public Builder setClientId(Long clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder setUser(User user) {
            this.user = user;
            return this;
        }

        public Builder setCompanyName(String companyName) {
            this.companyName = companyName;
            return this;
        }

        public Builder setBio(String bio) {
            this.bio = bio;
            return this;
        }

        public Builder setLocation(String location) {
            this.location = location;
            return this;
        }

        public Builder setProfileImage(String profileImage) {
            this.profileImage = profileImage;
            return this;
        }

        public Builder setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder copy(Client client) {
            this.clientId = client.clientId;
            this.user = client.user;
            this.companyName = client.companyName;
            this.bio = client.bio;
            this.location = client.location;
            this.profileImage = client.profileImage;
            this.createdAt = client.createdAt;
            return this;
        }

        public Client build() {
            return new Client(this);
        }
    }
}