package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A payment the platform asks a user to make through the payment gateway (PayFast).
 * Today these are the two 5% job fees; PREMIUM is reserved for student premium features later.
 */
@Entity
@Table(
        name = "payments",
        indexes = {
                @Index(name = "idx_payment_assignment", columnList = "assignment_id"),
                @Index(name = "idx_payment_payer", columnList = "payer_id")
        }
)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    /** Our own reference, sent to PayFast as m_payment_id and returned in the ITN. */
    @Column(nullable = false, unique = true, length = 50)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payer_id", nullable = false)
    private User payer;

    /** Null for payments that are not tied to a job (e.g. premium later). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id")
    private JobAssignment assignment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentPurpose purpose;

    /** The agreed job amount the fee was calculated from. */
    @Column(name = "base_amount", precision = 12, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "fee_rate", precision = 6, scale = 4)
    private BigDecimal feeRate;

    /** What the payer is charged (ZAR). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    /** PayFast's own payment id (pf_payment_id). */
    @Column(name = "gateway_reference", length = 50)
    private String gatewayReference;

    /** What PayFast kept from this payment (amount_fee). */
    @Column(name = "gateway_fee", precision = 12, scale = 2)
    private BigDecimal gatewayFee;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    public enum PaymentPurpose {
        ACCEPTANCE_FEE, COMPLETION_FEE, PREMIUM
    }

    public enum PaymentStatus {
        PENDING, PAID, FAILED
    }

    protected Payment() {}

    private Payment(Builder builder) {
        this.paymentId = builder.paymentId;
        this.reference = builder.reference;
        this.payer = builder.payer;
        this.assignment = builder.assignment;
        this.purpose = builder.purpose;
        this.baseAmount = builder.baseAmount;
        this.feeRate = builder.feeRate;
        this.amount = builder.amount;
        this.status = builder.status;
        this.gatewayReference = builder.gatewayReference;
        this.gatewayFee = builder.gatewayFee;
        this.createdAt = builder.createdAt != null
                ? builder.createdAt
                : LocalDateTime.now();
        this.paidAt = builder.paidAt;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getReference() {
        return reference;
    }

    public User getPayer() {
        return payer;
    }

    public JobAssignment getAssignment() {
        return assignment;
    }

    public PaymentPurpose getPurpose() {
        return purpose;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public BigDecimal getFeeRate() {
        return feeRate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public BigDecimal getGatewayFee() {
        return gatewayFee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", reference='" + reference + '\'' +
                ", purpose=" + purpose +
                ", amount=" + amount +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", paidAt=" + paidAt +
                '}';
    }

    public static class Builder {
        private Long paymentId;
        private String reference;
        private User payer;
        private JobAssignment assignment;
        private PaymentPurpose purpose;
        private BigDecimal baseAmount;
        private BigDecimal feeRate;
        private BigDecimal amount;
        private PaymentStatus status = PaymentStatus.PENDING;
        private String gatewayReference;
        private BigDecimal gatewayFee;
        private LocalDateTime createdAt;
        private LocalDateTime paidAt;

        public Builder setPaymentId(Long paymentId) {
            this.paymentId = paymentId;
            return this;
        }

        public Builder setReference(String reference) {
            this.reference = reference;
            return this;
        }

        public Builder setPayer(User payer) {
            this.payer = payer;
            return this;
        }

        public Builder setAssignment(JobAssignment assignment) {
            this.assignment = assignment;
            return this;
        }

        public Builder setPurpose(PaymentPurpose purpose) {
            this.purpose = purpose;
            return this;
        }

        public Builder setBaseAmount(BigDecimal baseAmount) {
            this.baseAmount = baseAmount;
            return this;
        }

        public Builder setFeeRate(BigDecimal feeRate) {
            this.feeRate = feeRate;
            return this;
        }

        public Builder setAmount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder setStatus(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Builder setGatewayReference(String gatewayReference) {
            this.gatewayReference = gatewayReference;
            return this;
        }

        public Builder setGatewayFee(BigDecimal gatewayFee) {
            this.gatewayFee = gatewayFee;
            return this;
        }

        public Builder setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder setPaidAt(LocalDateTime paidAt) {
            this.paidAt = paidAt;
            return this;
        }

        public Builder copy(Payment payment) {
            this.paymentId = payment.paymentId;
            this.reference = payment.reference;
            this.payer = payment.payer;
            this.assignment = payment.assignment;
            this.purpose = payment.purpose;
            this.baseAmount = payment.baseAmount;
            this.feeRate = payment.feeRate;
            this.amount = payment.amount;
            this.status = payment.status;
            this.gatewayReference = payment.gatewayReference;
            this.gatewayFee = payment.gatewayFee;
            this.createdAt = payment.createdAt;
            this.paidAt = payment.paidAt;
            return this;
        }

        public Payment build() {
            return new Payment(this);
        }
    }
}
