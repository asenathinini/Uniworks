package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "student_id", nullable = false)
    private User user;

    @Column(length = 1000)
    private String bio;

    @Column(length = 150)
    private String course;

    @Column(length = 150)
    private String institution;

    @Column(length = 150)
    private String location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course selectedCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residential_area_id")
    private ResidentialArea residentialArea;

    @Column(name = "street_address", length = 250)
    private String streetAddress;

    @Column(name = "profile_image", length = 500)
    private String profileImage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected Student() {}

    private Student(Builder builder) {
        this.studentId = builder.studentId;
        this.user = builder.user;
        this.bio = builder.bio;
        this.course = builder.course;
        this.institution = builder.institution;
        this.location = builder.location;
        this.profileImage = builder.profileImage;
        this.selectedCourse = builder.selectedCourse;
        this.residentialArea = builder.residentialArea;
        this.streetAddress = builder.streetAddress;
        this.createdAt = builder.createdAt != null
                ? builder.createdAt
                : LocalDateTime.now();
    }

    public Long getStudentId() {
        return studentId;
    }

    public User getUser() {
        return user;
    }

    public String getBio() {
        return bio;
    }

    public String getCourse() {
        return course;
    }

    public String getInstitution() {
        return institution;
    }

    public String getLocation() {
        return location;
    }

    public Course getSelectedCourse() { return selectedCourse; }
    public ResidentialArea getResidentialArea() { return residentialArea; }
    public String getStreetAddress() { return streetAddress; }

    public String getProfileImage() {
        return profileImage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", user=" + user +
                ", bio='" + bio + '\'' +
                ", course='" + course + '\'' +
                ", institution='" + institution + '\'' +
                ", location='" + location + '\'' +
                ", profileImage='" + profileImage + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    public static class Builder {

        private Long studentId;
        private User user;
        private String bio;
        private String course;
        private String institution;
        private String location;
        private String profileImage;
        private Course selectedCourse;
        private ResidentialArea residentialArea;
        private String streetAddress;
        private LocalDateTime createdAt;

        public Builder setStudentId(Long studentId) {
            this.studentId = studentId;
            return this;
        }

        public Builder setUser(User user) {
            this.user = user;
            return this;
        }

        public Builder setBio(String bio) {
            this.bio = bio;
            return this;
        }

        public Builder setCourse(String course) {
            this.course = course;
            return this;
        }

        public Builder setInstitution(String institution) {
            this.institution = institution;
            return this;
        }

        public Builder setLocation(String location) {
            this.location = location;
            return this;
        }

        public Builder setSelectedCourse(Course selectedCourse) {
            this.selectedCourse = selectedCourse;
            return this;
        }

        public Builder setResidentialArea(ResidentialArea residentialArea) {
            this.residentialArea = residentialArea;
            return this;
        }

        public Builder setStreetAddress(String streetAddress) {
            this.streetAddress = streetAddress;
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

        public Builder copy(Student student) {
            this.studentId = student.studentId;
            this.user = student.user;
            this.bio = student.bio;
            this.course = student.course;
            this.institution = student.institution;
            this.location = student.location;
            this.profileImage = student.profileImage;
            this.selectedCourse = student.selectedCourse;
            this.residentialArea = student.residentialArea;
            this.streetAddress = student.streetAddress;
            this.createdAt = student.createdAt;
            return this;
        }

        public Student build() {
            return new Student(this);
        }
    }
}