package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.Application;

import java.util.Collection;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {


    @Override
    @EntityGraph(attributePaths = {
            "job", "job.client", "job.client.user", "job.category",
            "student", "student.user"
    })
    List<Application> findAll();

    @EntityGraph(attributePaths = {
            "job", "job.client", "job.client.user", "job.category",
            "student", "student.user"
    })
    List<Application> findByStudent_StudentId(Long studentId);

    @EntityGraph(attributePaths = {
            "job", "job.client", "job.client.user", "job.category",
            "student", "student.user"
    })
    List<Application> findByJob_JobId(Long jobId);

    boolean existsByJob_JobIdAndStudent_StudentId(Long jobId, Long studentId);

    long countByJob_JobId(Long jobId);

    /** Application counts for many jobs in ONE query: rows of [jobId, count]. */
    @Query("select a.job.jobId, count(a) from Application a where a.job.jobId in :ids group by a.job.jobId")
    List<Object[]> countByJobIds(@Param("ids") Collection<Long> ids);
}

