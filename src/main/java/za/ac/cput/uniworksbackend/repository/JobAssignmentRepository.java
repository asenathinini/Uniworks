package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.JobAssignment;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobAssignmentRepository extends JpaRepository<JobAssignment, Long> {
    Optional<JobAssignment> findByApplication_ApplicationId(Long applicationId);

    List<JobAssignment> findByApplication_ApplicationIdIn(Collection<Long> applicationIds);

    @EntityGraph(attributePaths = {
            "application", "application.job", "application.job.client", "application.job.client.user",
            "application.student", "application.student.user"
    })
    List<JobAssignment> findByApplication_Student_StudentId(Long studentId);

    @EntityGraph(attributePaths = {
            "application", "application.job", "application.job.client", "application.job.client.user",
            "application.student", "application.student.user"
    })
    List<JobAssignment> findByApplication_Job_Client_ClientId(Long clientId);

    boolean existsByApplication_Job_JobIdAndStatus(Long jobId, JobAssignment.AssignmentStatus status);

    @Query("select count(a) from JobAssignment a "
            + "where (a.application.student.user.id = :userId or a.application.job.client.user.id = :userId) "
            + "and a.status in :statuses")
    long countActiveAssignmentsForUser(@Param("userId") Long userId,
                                       @Param("statuses") Collection<JobAssignment.AssignmentStatus> statuses);

    @EntityGraph(attributePaths = {
            "application", "application.job", "application.job.client", "application.job.client.user",
            "application.student", "application.student.user"
    })
    @Query("select a from JobAssignment a "
            + "where a.status in :statuses and "
            + "(a.application.student.user.deleted = true or a.application.job.client.user.deleted = true) "
            + "order by a.assignedAt asc")
    List<JobAssignment> findAssignmentsNeedingDeletionResolution(
            @Param("statuses") Collection<JobAssignment.AssignmentStatus> statuses);

    /** True when this client and student share an assignment whose acceptance fee has been paid. */
    @Query("select (count(a) > 0) from JobAssignment a "
            + "where a.application.job.client.clientId = :clientId "
            + "and a.application.student.studentId = :studentId and a.status in :statuses")
    boolean existsContactAccess(@Param("clientId") Long clientId, @Param("studentId") Long studentId,
                                @Param("statuses") Collection<JobAssignment.AssignmentStatus> statuses);

    /** Students this client may see contact details for (acceptance fee paid). */
    @Query("select distinct a.application.student.studentId from JobAssignment a "
            + "where a.application.job.client.clientId = :clientId and a.status in :statuses")
    List<Long> findContactableStudentIds(@Param("clientId") Long clientId,
                                         @Param("statuses") Collection<JobAssignment.AssignmentStatus> statuses);
}
