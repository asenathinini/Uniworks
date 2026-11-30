package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "job_skills")
public class JobSkill {

    @EmbeddedId
    private JobSkillId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("jobId")
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    protected JobSkill() {}

    private JobSkill(Builder builder) {
        this.id = builder.id;
        this.job = builder.job;
        this.skill = builder.skill;
    }

    public JobSkillId getId() {
        return id;
    }

    public Job getJob() {
        return job;
    }

    public Skill getSkill() {
        return skill;
    }

    @Override
    public String toString() {
        return "JobSkill{" +
                "id=" + id +
                ", job=" + job +
                ", skill=" + skill +
                '}';
    }

    public static class Builder {

        private JobSkillId id;
        private Job job;
        private Skill skill;

        public Builder setId(JobSkillId id) {
            this.id = id;
            return this;
        }

        public Builder setJob(Job job) {
            this.job = job;
            return this;
        }

        public Builder setSkill(Skill skill) {
            this.skill = skill;
            return this;
        }

        public Builder copy(JobSkill jobSkill) {
            this.id = jobSkill.id;
            this.job = jobSkill.job;
            this.skill = jobSkill.skill;
            return this;
        }

        public JobSkill build() {
            return new JobSkill(this);
        }
    }

    @Embeddable
    public static class JobSkillId implements Serializable {

        @Column(name = "job_id")
        private Long jobId;

        @Column(name = "skill_id")
        private Long skillId;

        protected JobSkillId() {}

        public JobSkillId(Long jobId, Long skillId) {
            this.jobId = jobId;
            this.skillId = skillId;
        }

        public Long getJobId() {
            return jobId;
        }

        public Long getSkillId() {
            return skillId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof JobSkillId)) return false;
            JobSkillId that = (JobSkillId) o;
            return Objects.equals(jobId, that.jobId) &&
                    Objects.equals(skillId, that.skillId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(jobId, skillId);
        }

        @Override
        public String toString() {
            return "JobSkillId{" +
                    "jobId=" + jobId +
                    ", skillId=" + skillId +
                    '}';
        }
    }
}