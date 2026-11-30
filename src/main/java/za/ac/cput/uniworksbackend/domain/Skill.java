package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id")
    private Long skillId;

    @Column(name = "skill_name", nullable = false, unique = true, length = 100)
    private String skillName;

    @Column(length = 500)
    private String description;

    protected Skill() {}

    private Skill(Builder builder) {
        this.skillId = builder.skillId;
        this.skillName = builder.skillName;
        this.description = builder.description;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "skillId=" + skillId +
                ", skillName='" + skillName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    public static class Builder {

        private Long skillId;
        private String skillName;
        private String description;

        public Builder setSkillId(Long skillId) {
            this.skillId = skillId;
            return this;
        }

        public Builder setSkillName(String skillName) {
            this.skillName = skillName;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder copy(Skill skill) {
            this.skillId = skill.skillId;
            this.skillName = skill.skillName;
            this.description = skill.description;
            return this;
        }

        public Skill build() {
            return new Skill(this);
        }
    }
}