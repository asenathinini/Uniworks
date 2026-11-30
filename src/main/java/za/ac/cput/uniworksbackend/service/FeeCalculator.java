package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Works out the platform fee for a job: a percentage of the agreed amount, never below a minimum. */
@Component
public class FeeCalculator {

    private final BigDecimal acceptanceRate;
    private final BigDecimal completionRate;
    private final BigDecimal minimumFee;

    public FeeCalculator(@Value("${uniworks.fees.acceptance-rate:0.05}") BigDecimal acceptanceRate,
                         @Value("${uniworks.fees.completion-rate:0.05}") BigDecimal completionRate,
                         @Value("${uniworks.fees.minimum-fee:5.00}") BigDecimal minimumFee) {
        this.acceptanceRate = acceptanceRate;
        this.completionRate = completionRate;
        this.minimumFee = minimumFee;
    }

    public BigDecimal rateFor(PaymentPurpose purpose) {
        return switch (purpose) {
            case ACCEPTANCE_FEE -> acceptanceRate;
            case COMPLETION_FEE -> completionRate;
            default -> throw new IllegalArgumentException("No job fee rate for " + purpose);
        };
    }

    /** Rate x base, rounded to cents, but at least the minimum fee (PayFast will not process tiny amounts). */
    public BigDecimal feeFor(BigDecimal base, PaymentPurpose purpose) {
        BigDecimal fee = base.multiply(rateFor(purpose)).setScale(2, RoundingMode.HALF_UP);
        return fee.max(minimumFee.setScale(2, RoundingMode.HALF_UP));
    }
}
