package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.Review;

import java.util.Collection;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByAssignment_AssignmentId(Long assignmentId);

    @EntityGraph(attributePaths = {"reviewer"})
    List<Review> findTop100ByOrderByCreatedAtDesc();

    boolean existsByAssignment_AssignmentIdAndReviewer_Id(Long assignmentId, Long reviewerId);


    @Query("select r from Review r " +
            "where (r.assignment.application.student.studentId = :userId " +
            "   or r.assignment.application.job.client.clientId = :userId) " +
            "and r.reviewer.id <> :userId " +
            "order by r.createdAt desc")
    List<Review> findReceivedBy(@Param("userId") Long userId);

    /**
     * Rating summary for many students at once: rows of [studentId, average rating, review count].
     * Same rule as findReceivedBy (reviews written by someone else), but one query for the whole page.
     */
    @Query("select a.student.studentId, avg(r.rating), count(r) from Review r " +
            "join r.assignment ja join ja.application a " +
            "where a.student.studentId in :ids and r.reviewer.id <> a.student.studentId " +
            "group by a.student.studentId")
    List<Object[]> ratingSummaryForStudents(@Param("ids") Collection<Long> ids);

    /** Same as above for clients: rows of [clientId, average rating, review count]. */
    @Query("select j.client.clientId, avg(r.rating), count(r) from Review r " +
            "join r.assignment ja join ja.application a join a.job j " +
            "where j.client.clientId in :ids and r.reviewer.id <> j.client.clientId " +
            "group by j.client.clientId")
    List<Object[]> ratingSummaryForClients(@Param("ids") Collection<Long> ids);
}

