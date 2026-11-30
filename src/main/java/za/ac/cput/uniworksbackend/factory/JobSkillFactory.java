package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.JobSkill;
import za.ac.cput.uniworksbackend.domain.Skill;

public class JobSkillFactory {

    public static JobSkill createJobSkill(
            Job job,
            Skill skill) {

        if (job == null) {
            return null;
        }

        if (skill == null) {
            return null;
        }

        JobSkill.JobSkillId id =
                new JobSkill.JobSkillId(
                        job.getJobId(),
                        skill.getSkillId()
                );

        return new JobSkill.Builder()
                .setId(id)
                .setJob(job)
                .setSkill(skill)
                .build();
    }
}