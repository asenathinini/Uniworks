package za.ac.cput.uniworksbackend.payfast;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import za.ac.cput.uniworksbackend.TestData;
import za.ac.cput.uniworksbackend.domain.Payment;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.payfast.PayFastItnService.Result;
import za.ac.cput.uniworksbackend.repository.PaymentRepository;
import za.ac.cput.uniworksbackend.service.PaymentService;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PayFastItnServiceTest {

    private static final String PASSPHRASE = "secret phrase";

    @Mock private PayFastGateway gateway;
    @Mock private PaymentRepository payments;
    @Mock private PaymentService paymentService;

    private PayFastItnService service;

    @BeforeEach
    void setUp() {
        PayFastProperties props = new PayFastProperties(true, "10000100", "46f0cd694581a", PASSPHRASE,
                "http://localhost:5173/return", "http://localhost:5173/cancel", "https://x.example/notify", true);
        service = new PayFastItnService(props, gateway, payments, paymentService);

        Payment pending = new Payment.Builder().setPaymentId(1L).setReference("UW-ABC")
                .setPayer(TestData.user(2L, User.UserRole.CLIENT))
                .setPurpose(Payment.PaymentPurpose.ACCEPTANCE_FEE).setAmount(new BigDecimal("22.50")).build();
        when(payments.findByReference("UW-ABC")).thenReturn(Optional.of(pending));
        when(gateway.isFromPayFast(anyString())).thenReturn(true);
        when(gateway.confirmWithPayFast(anyString())).thenReturn(true);
    }

    /** Builds a form body the way PayFast would, signed with the test passphrase. */
    private String body(String status, String amountGross, boolean validSignature) {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("m_payment_id", "UW-ABC");
        f.put("pf_payment_id", "1089250");
        f.put("payment_status", status);
        f.put("item_name", "Uniworks Acceptance fee");
        f.put("item_description", "");
        f.put("amount_gross", amountGross);
        f.put("amount_fee", "-2.58");
        f.put("amount_net", "19.92");
        f.put("custom_str1", "");
        f.put("merchant_id", "10000100");
        String signature = validSignature ? PayFastSigner.signature(f, false, PASSPHRASE) : "0".repeat(32);
        return PayFastSigner.paramString(f, false) + "&signature=" + signature;
    }

    @Test
    void completeNotificationMarksPaidAndStoresPositiveFee() {
        when(paymentService.markPaid(anyString(), anyString(), any())).thenReturn(true);

        assertEquals(Result.ACCEPTED, service.handle(body("COMPLETE", "22.50", true), "197.97.145.144"));

        verify(paymentService).markPaid("UW-ABC", "1089250", new BigDecimal("2.58"));
    }

    @Test
    void amountWithDifferentFormattingStillMatches() {
        when(paymentService.markPaid(anyString(), anyString(), any())).thenReturn(true);
        assertEquals(Result.ACCEPTED, service.handle(body("COMPLETE", "22.5", true), "1.2.3.4"));
    }

    @Test
    void wrongSignatureIsRejected() {
        assertEquals(Result.REJECTED, service.handle(body("COMPLETE", "22.50", false), "1.2.3.4"));
        verify(paymentService, never()).markPaid(any(), any(), any());
    }

    @Test
    void tamperedAmountIsRejectedBeforeAnythingElse() {
        // signed correctly, but for an amount we never asked for
        assertEquals(Result.REJECTED, service.handle(body("COMPLETE", "1.00", true), "1.2.3.4"));
        verify(gateway, never()).confirmWithPayFast(anyString());
        verify(paymentService, never()).markPaid(any(), any(), any());
    }

    @Test
    void foreignIpIsRejected() {
        when(gateway.isFromPayFast("6.6.6.6")).thenReturn(false);
        assertEquals(Result.REJECTED, service.handle(body("COMPLETE", "22.50", true), "6.6.6.6"));
        verify(paymentService, never()).markPaid(any(), any(), any());
    }

    @Test
    void notificationPayFastDoesNotConfirmIsRejected() {
        when(gateway.confirmWithPayFast(anyString())).thenReturn(false);
        assertEquals(Result.REJECTED, service.handle(body("COMPLETE", "22.50", true), "1.2.3.4"));
        verify(paymentService, never()).markPaid(any(), any(), any());
    }

    @Test
    void unknownReferenceIsRejected() {
        when(payments.findByReference("UW-ABC")).thenReturn(Optional.empty());
        assertEquals(Result.REJECTED, service.handle(body("COMPLETE", "22.50", true), "1.2.3.4"));
    }

    @Test
    void failedNotificationMarksFailed() {
        assertEquals(Result.ACCEPTED, service.handle(body("FAILED", "22.50", true), "1.2.3.4"));
        verify(paymentService).markFailed("UW-ABC");
        verify(paymentService, never()).markPaid(any(), any(), any());
    }

    @Test
    void pendingNotificationIsIgnored() {
        assertEquals(Result.IGNORED, service.handle(body("PENDING", "22.50", true), "1.2.3.4"));
        verify(paymentService, never()).markPaid(any(), any(), any());
        verify(paymentService, never()).markFailed(any());
    }

    @Test
    void emptyBodyIsRejected() {
        assertEquals(Result.REJECTED, service.handle("", "1.2.3.4"));
    }
}
