package za.ac.cput.uniworksbackend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.Payment;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByReference(String reference);

    /** Row lock so two simultaneous ITNs for the same payment cannot both mark it paid. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.reference = :reference")
    Optional<Payment> findByReferenceForUpdate(@Param("reference") String reference);

    boolean existsByAssignment_AssignmentIdAndPurposeAndStatus(Long assignmentId,
                                                               Payment.PaymentPurpose purpose,
                                                               Payment.PaymentStatus status);

    Optional<Payment> findFirstByAssignment_AssignmentIdAndPurposeAndStatusOrderByCreatedAtDesc(
            Long assignmentId, Payment.PaymentPurpose purpose, Payment.PaymentStatus status);

    List<Payment> findByPayer_IdOrderByCreatedAtDesc(Long payerId);

    @EntityGraph(attributePaths = {"assignment"})
    Page<Payment> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(Payment.PaymentStatus status);

    @Query(value = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE status = 'PAID'", nativeQuery = true)
    BigDecimal sumPaidAmounts();
}
