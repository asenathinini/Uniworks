package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "student_skills")
public class StudentSkill {

    @EmbeddedId
    private StudentSkillId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("studentId")
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    protected StudentSkill() {}

    private StudentSkill(Builder builder) {
        this.id = builder.id;
        this.student = builder.student;
        this.skill = builder.skill;
    }

    public StudentSkillId getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Skill getSkill() {
        return skill;
    }

    @Override
    public String toString() {
        return "StudentSkill{" +
                "id=" + id +
                ", student=" + student +
                ", skill=" + skill +
                '}';
    }

    public static class Builder {

        private StudentSkillId id;
        private Student student;
        private Skill skill;

        public Builder setId(StudentSkillId id) {
            this.id = id;
            return this;
        }

        public Builder setStudent(Student student) {
            this.student = student;
            return this;
        }

        public Builder setSkill(Skill skill) {
            this.skill = skill;
            return this;
        }

        public Builder copy(StudentSkill studentSkill) {
            this.id = studentSkill.id;
            this.student = studentSkill.student;
            this.skill = studentSkill.skill;
            return this;
        }

        public StudentSkill build() {
            return new StudentSkill(this);
        }
    }

    @Embeddable
    public static class StudentSkillId implements Serializable {

        @Column(name = "student_id")
        private Long studentId;

        @Column(name = "skill_id")
        private Long skillId;

        protected StudentSkillId() {}

        public StudentSkillId(Long studentId, Long skillId) {
            this.studentId = studentId;
            this.skillId = skillId;
        }

        public Long getStudentId() {
            return studentId;
        }

        public Long getSkillId() {
            return skillId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StudentSkillId)) return false;
            StudentSkillId that = (StudentSkillId) o;
            return Objects.equals(studentId, that.studentId) &&
                    Objects.equals(skillId, that.skillId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(studentId, skillId);
        }

        @Override
        public String toString() {
            return "StudentSkillId{" +
                    "studentId=" + studentId +
                    ", skillId=" + skillId +
                    '}';
        }
    }
}