package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.JobSkill;

import java.util.Collection;
import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkill, JobSkill.JobSkillId> {
    List<JobSkill> findByJob_JobId(Long jobId);

    /** Skills for many jobs in ONE query (skill loaded too). */
    @Query("select js from JobSkill js join fetch js.skill where js.id.jobId in :ids")
    List<JobSkill> findWithSkillByJobIds(@Param("ids") Collection<Long> ids);
}
