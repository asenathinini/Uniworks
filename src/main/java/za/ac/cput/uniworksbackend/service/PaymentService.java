package za.ac.cput.uniworksbackend.service;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.JobAssignment;
import za.ac.cput.uniworksbackend.domain.Payment;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentStatus;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutRequest;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutResponse;
import za.ac.cput.uniworksbackend.dto.Dtos.PaymentDto;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.repository.PaymentRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final JobAssignmentRepository assignments;
    private final UserRepository users;
    private final PaymentGateway gateway;
    private final FeeCalculator fees;
    private final ApplicationEventPublisher events;
    private final DtoMapper mapper;
    private final boolean sandbox;

    public PaymentService(PaymentRepository payments, JobAssignmentRepository assignments, UserRepository users,
                          PaymentGateway gateway, FeeCalculator fees, ApplicationEventPublisher events,
                          DtoMapper mapper,
                          @Value("${uniworks.payfast.sandbox:true}") boolean sandbox) {
        this.payments = payments;
        this.assignments = assignments;
        this.users = users;
        this.gateway = gateway;
        this.fees = fees;
        this.events = events;
        this.mapper = mapper;
        this.sandbox = sandbox;
    }

    // ------------------------------------------------------------------ checkout

    /** The client starts paying a job fee. Returns the signed fields the browser posts to PayFast. */
    @Transactional
    public CheckoutResponse startCheckout(CheckoutRequest r, AuthUser auth) {
        if (!auth.isClient()) {
            throw ApiException.forbidden("Only clients pay job fees");
        }
        if (r.purpose() != PaymentPurpose.ACCEPTANCE_FEE && r.purpose() != PaymentPurpose.COMPLETION_FEE) {
            throw ApiException.badRequest("purpose must be ACCEPTANCE_FEE or COMPLETION_FEE");
        }
        JobAssignment assignment = assignments.findById(r.assignmentId())
                .orElseThrow(() -> ApiException.notFound("Assignment not found"));
        Application application = assignment.getApplication();
        Job job = application.getJob();
        if (!job.getClient().getClientId().equals(auth.id())) {
            throw ApiException.forbidden("Only the client who posted the job can pay its fees");
        }
        Long assignmentId = assignment.getAssignmentId();
        if (payments.existsByAssignment_AssignmentIdAndPurposeAndStatus(assignmentId, r.purpose(), PaymentStatus.PAID)) {
            throw ApiException.conflict("This fee has already been paid");
        }
        // The acceptance fee is due while the assignment waits for it; the completion fee once the client marked it done.
        JobAssignment.AssignmentStatus due = r.purpose() == PaymentPurpose.ACCEPTANCE_FEE
                ? JobAssignment.AssignmentStatus.PENDING_PAYMENT
                : JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT;
        if (assignment.getStatus() != due) {
            throw ApiException.conflict("The " + (r.purpose() == PaymentPurpose.ACCEPTANCE_FEE ? "acceptance" : "completion")
                    + " fee cannot be paid while the assignment is " + assignment.getStatus());
        }

        BigDecimal base = application.getProposedRate() != null ? application.getProposedRate() : job.getBudget();
        if (base == null || base.signum() <= 0) {
            throw ApiException.badRequest("This job has no agreed amount to calculate the fee from");
        }
        BigDecimal amount = fees.feeFor(base, r.purpose());

        User payer = users.findById(auth.id())
                .orElseThrow(() -> ApiException.unauthorized("Account no longer exists"));

        // Re-use an unpaid attempt for the same fee instead of piling up pending rows.
        Payment payment = payments
                .findFirstByAssignment_AssignmentIdAndPurposeAndStatusOrderByCreatedAtDesc(
                        assignmentId, r.purpose(), PaymentStatus.PENDING)
                .filter(p -> p.getAmount().compareTo(amount) == 0)
                .orElseGet(() -> payments.save(new Payment.Builder()
                        .setReference("UW-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase())
                        .setPayer(payer)
                        .setAssignment(assignment)
                        .setPurpose(r.purpose())
                        .setBaseAmount(base)
                        .setFeeRate(fees.rateFor(r.purpose()))
                        .setAmount(amount)
                        .setStatus(PaymentStatus.PENDING)
                        .build()));

        String label = r.purpose() == PaymentPurpose.ACCEPTANCE_FEE ? "Acceptance fee" : "Completion fee";
        String ref = job.getJobReference() != null ? job.getJobReference() : "job " + job.getJobId();
        return gateway.createCheckout(new PaymentGateway.CheckoutDetails(
                payment.getReference(), payment.getAmount(),
                "Uniworks " + label,
                label + " for " + ref + " - " + job.getJobTitle(),
                payer.getFullName(), payer.getEmail()));
    }

    // ------------------------------------------------------------------ reading

    @Transactional(readOnly = true)
    public PaymentDto get(String reference, AuthUser auth) {
        Payment p = payments.findByReference(reference)
                .orElseThrow(() -> ApiException.notFound("Payment not found"));
        if (!auth.isAdmin() && !p.getPayer().getId().equals(auth.id())) {
            throw ApiException.forbidden("This is not your payment");
        }
        return mapper.payment(p);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> mine(AuthUser auth) {
        return payments.findByPayer_IdOrderByCreatedAtDesc(auth.id()).stream().map(mapper::payment).toList();
    }

    // ------------------------------------------------------------------ results from PayFast

    /**
     * Marks a payment PAID. Safe to call more than once: only the first call changes anything
     * and publishes {@link PaymentPaidEvent}. Returns true if this call did the work.
     */
    @Transactional
    public boolean markPaid(String reference, String gatewayReference, BigDecimal gatewayFee) {
        Payment p = payments.findByReferenceForUpdate(reference)
                .orElseThrow(() -> ApiException.notFound("Payment not found"));
        if (p.getStatus() == PaymentStatus.PAID) {
            return false;
        }
        Payment paid = payments.save(new Payment.Builder().copy(Hibernate.unproxy(p, Payment.class))
                .setStatus(PaymentStatus.PAID)
                .setGatewayReference(gatewayReference)
                .setGatewayFee(gatewayFee)
                .setPaidAt(LocalDateTime.now())
                .build());
        events.publishEvent(new PaymentPaidEvent(
                paid.getPaymentId(), paid.getReference(), paid.getPurpose(),
                paid.getAssignment() != null ? paid.getAssignment().getAssignmentId() : null,
                paid.getPayer().getId()));
        return true;
    }

    /** A failed attempt. Never touches a payment that is already PAID. */
    @Transactional
    public void markFailed(String reference) {
        payments.findByReferenceForUpdate(reference).ifPresent(p -> {
            if (p.getStatus() == PaymentStatus.PENDING) {
                payments.save(new Payment.Builder().copy(Hibernate.unproxy(p, Payment.class))
                        .setStatus(PaymentStatus.FAILED).build());
            }
        });
    }

    /** Sandbox-only shortcut so the flow can be tested without a public ITN URL. Admin only. */
    @Transactional
    public PaymentDto simulatePaid(String reference, AuthUser auth) {
        if (!auth.isAdmin()) {
            throw ApiException.forbidden("Administrator access required");
        }
        if (!sandbox) {
            throw ApiException.forbidden("Payments can only be simulated in sandbox mode");
        }
        Payment p = payments.findByReference(reference)
                .orElseThrow(() -> ApiException.notFound("Payment not found"));
        markPaid(reference, "SIMULATED", BigDecimal.ZERO);
        return mapper.payment(payments.findByReference(p.getReference()).orElse(p));
    }
}
