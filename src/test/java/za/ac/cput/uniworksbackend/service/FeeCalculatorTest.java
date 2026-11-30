package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.Test;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    private final FeeCalculator calc = new FeeCalculator(new BigDecimal("0.05"), new BigDecimal("0.05"), new BigDecimal("5.00"));

    @Test
    void fivePercentOfTheAgreedAmount() {
        assertEquals(new BigDecimal("22.50"), calc.feeFor(new BigDecimal("450"), PaymentPurpose.ACCEPTANCE_FEE));
        assertEquals(new BigDecimal("22.50"), calc.feeFor(new BigDecimal("450.00"), PaymentPurpose.COMPLETION_FEE));
    }

    @Test
    void roundsHalfUpToCents() {
        assertEquals(new BigDecimal("5.01"), calc.feeFor(new BigDecimal("100.10"), PaymentPurpose.ACCEPTANCE_FEE));
        assertEquals(new BigDecimal("50.00"), calc.feeFor(new BigDecimal("1000"), PaymentPurpose.ACCEPTANCE_FEE));
    }

    @Test
    void neverBelowTheMinimumFee() {
        assertEquals(new BigDecimal("5.00"), calc.feeFor(new BigDecimal("40"), PaymentPurpose.ACCEPTANCE_FEE));
    }

    @Test
    void premiumHasNoJobFeeRate() {
        assertThrows(IllegalArgumentException.class, () -> calc.rateFor(PaymentPurpose.PREMIUM));
    }
}
