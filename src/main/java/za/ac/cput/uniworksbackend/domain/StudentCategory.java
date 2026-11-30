package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "student_categories")
public class StudentCategory {

    @EmbeddedId
    private StudentCategoryId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("studentId")
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected StudentCategory() {}

    private StudentCategory(Builder builder) {
        this.id = builder.id;
        this.student = builder.student;
        this.category = builder.category;
    }

    public StudentCategoryId getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Category getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return "StudentCategory{" +
                "id=" + id +
                ", student=" + student +
                ", category=" + category +
                '}';
    }

    public static class Builder {

        private StudentCategoryId id;
        private Student student;
        private Category category;

        public Builder setId(StudentCategoryId id) {
            this.id = id;
            return this;
        }

        public Builder setStudent(Student student) {
            this.student = student;
            return this;
        }

        public Builder setCategory(Category category) {
            this.category = category;
            return this;
        }

        public Builder copy(StudentCategory studentCategory) {
            this.id = studentCategory.id;
            this.student = studentCategory.student;
            this.category = studentCategory.category;
            return this;
        }

        public StudentCategory build() {
            return new StudentCategory(this);
        }
    }

    @Embeddable
    public static class StudentCategoryId implements Serializable {

        @Column(name = "student_id")
        private Long studentId;

        @Column(name = "category_id")
        private Long categoryId;

        protected StudentCategoryId() {}

        public StudentCategoryId(Long studentId, Long categoryId) {
            this.studentId = studentId;
            this.categoryId = categoryId;
        }

        public Long getStudentId() {
            return studentId;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StudentCategoryId)) return false;
            StudentCategoryId that = (StudentCategoryId) o;
            return Objects.equals(studentId, that.studentId) &&
                    Objects.equals(categoryId, that.categoryId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(studentId, categoryId);
        }

        @Override
        public String toString() {
            return "StudentCategoryId{" +
                    "studentId=" + studentId +
                    ", categoryId=" + categoryId +
                    '}';
        }
    }
}
