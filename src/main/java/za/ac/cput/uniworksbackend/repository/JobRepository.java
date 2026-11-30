package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import za.ac.cput.uniworksbackend.domain.Job;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    /** Loads client, client user and category in the same query as the page of jobs. */
    @Override
    @EntityGraph(attributePaths = {"client", "client.user", "category"})
    Page<Job> findAll(Specification<Job> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"client", "client.user"})
    Page<Job> findAll(Pageable pageable);

    long countByStatus(Job.JobStatus status);

    List<Job> findTop20ByOrderByCreatedAtDesc();
}