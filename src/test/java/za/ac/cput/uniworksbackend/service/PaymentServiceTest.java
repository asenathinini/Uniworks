package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import za.ac.cput.uniworksbackend.TestData;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;
import za.ac.cput.uniworksbackend.domain.Payment.PaymentStatus;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutRequest;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutResponse;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.repository.PaymentRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PaymentServiceTest {

    @Mock private PaymentRepository payments;
    @Mock private JobAssignmentRepository assignments;
    @Mock private UserRepository users;
    @Mock private PaymentGateway gateway;
    @Mock private ApplicationEventPublisher events;
    @Mock private DtoMapper mapper;

    private final FeeCalculator fees = new FeeCalculator(new BigDecimal("0.05"), new BigDecimal("0.05"), new BigDecimal("5.00"));
    private final AuthUser client = new AuthUser(2L, User.UserRole.CLIENT);

    private PaymentService service;
    private JobAssignment assignment;

    @BeforeEach
    void setUp() {
        service = new PaymentService(payments, assignments, users, gateway, fees, events, mapper, true);

        Client owner = TestData.client(2L);
        Job job = TestData.job(10L, owner, Job.JobStatus.IN_PROGRESS);
        Application app = TestData.application(20L, job, TestData.student(3L), Application.ApplicationStatus.ACCEPTED);
        assignment = TestData.assignment(100L, app, JobAssignment.AssignmentStatus.PENDING_PAYMENT);

        when(assignments.findById(100L)).thenReturn(Optional.of(assignment));
        when(users.findById(2L)).thenReturn(Optional.of(TestData.user(2L, User.UserRole.CLIENT)));
        when(payments.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(payments.findFirstByAssignment_AssignmentIdAndPurposeAndStatusOrderByCreatedAtDesc(
                anyLong(), any(), any())).thenReturn(Optional.empty());
        when(gateway.createCheckout(any())).thenReturn(new CheckoutResponse("ref", "https://pay", new LinkedHashMap<>()));
    }

    private CheckoutRequest acceptance() {
        return new CheckoutRequest(100L, PaymentPurpose.ACCEPTANCE_FEE);
    }

    @Test
    void checkoutChargesFivePercentOfTheAgreedRate() {
        CheckoutResponse response = service.startCheckout(acceptance(), client);

        assertEquals("https://pay", response.actionUrl());
        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(saved.capture());
        assertEquals(new BigDecimal("22.50"), saved.getValue().getAmount());   // 5% of the 450 proposed rate
        assertEquals(new BigDecimal("450"), saved.getValue().getBaseAmount());
        assertEquals(PaymentStatus.PENDING, saved.getValue().getStatus());
        assertTrue(saved.getValue().getReference().startsWith("UW-"));

        ArgumentCaptor<PaymentGateway.CheckoutDetails> details = ArgumentCaptor.forClass(PaymentGateway.CheckoutDetails.class);
        verify(gateway).createCheckout(details.capture());
        assertEquals(new BigDecimal("22.50"), details.getValue().amount());
    }

    @Test
    void studentsCannotPayJobFees() {
        ApiException e = assertThrows(ApiException.class,
                () -> service.startCheckout(acceptance(), new AuthUser(3L, User.UserRole.STUDENT)));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void aDifferentClientCannotPay() {
        ApiException e = assertThrows(ApiException.class,
                () -> service.startCheckout(acceptance(), new AuthUser(99L, User.UserRole.CLIENT)));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
        verify(gateway, never()).createCheckout(any());
    }

    @Test
    void premiumIsNotAJobFee() {
        ApiException e = assertThrows(ApiException.class,
                () -> service.startCheckout(new CheckoutRequest(100L, PaymentPurpose.PREMIUM), client));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void cannotPayTheSameFeeTwice() {
        when(payments.existsByAssignment_AssignmentIdAndPurposeAndStatus(100L, PaymentPurpose.ACCEPTANCE_FEE, PaymentStatus.PAID))
                .thenReturn(true);
        ApiException e = assertThrows(ApiException.class, () -> service.startCheckout(acceptance(), client));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void completionFeeIsOnlyDueOnceTheWorkIsMarkedDone() {
        // assignment is still PENDING_PAYMENT, so the completion fee cannot be paid yet
        ApiException e = assertThrows(ApiException.class,
                () -> service.startCheckout(new CheckoutRequest(100L, PaymentPurpose.COMPLETION_FEE), client));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());

        Application app = assignment.getApplication();
        when(assignments.findById(100L)).thenReturn(Optional.of(
                TestData.assignment(100L, app, JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT)));
        service.startCheckout(new CheckoutRequest(100L, PaymentPurpose.COMPLETION_FEE), client);
        verify(gateway).createCheckout(any());
    }

    @Test
    void acceptanceFeeIsRefusedOnceTheAssignmentMovedOn() {
        Application app = assignment.getApplication();
        for (JobAssignment.AssignmentStatus status : new JobAssignment.AssignmentStatus[]{
                JobAssignment.AssignmentStatus.IN_PROGRESS, JobAssignment.AssignmentStatus.CANCELLED,
                JobAssignment.AssignmentStatus.COMPLETED}) {
            when(assignments.findById(100L)).thenReturn(Optional.of(TestData.assignment(100L, app, status)));
            ApiException e = assertThrows(ApiException.class, () -> service.startCheckout(acceptance(), client), status.name());
            assertEquals(HttpStatus.CONFLICT, e.getStatus(), status.name());
        }
        verify(gateway, never()).createCheckout(any());
    }

    @Test
    void anUnpaidAttemptForTheSameAmountIsReused() {
        Payment pending = new Payment.Builder().setPaymentId(7L).setReference("UW-OLD")
                .setPayer(TestData.user(2L, User.UserRole.CLIENT)).setAssignment(assignment)
                .setPurpose(PaymentPurpose.ACCEPTANCE_FEE).setAmount(new BigDecimal("22.50")).build();
        when(payments.findFirstByAssignment_AssignmentIdAndPurposeAndStatusOrderByCreatedAtDesc(
                100L, PaymentPurpose.ACCEPTANCE_FEE, PaymentStatus.PENDING)).thenReturn(Optional.of(pending));

        service.startCheckout(acceptance(), client);

        verify(payments, never()).save(any(Payment.class));
        ArgumentCaptor<PaymentGateway.CheckoutDetails> details = ArgumentCaptor.forClass(PaymentGateway.CheckoutDetails.class);
        verify(gateway).createCheckout(details.capture());
        assertEquals("UW-OLD", details.getValue().reference());
    }

    // ------------------------------------------------------------------ results from PayFast

    private Payment pendingPayment() {
        return new Payment.Builder().setPaymentId(7L).setReference("UW-1")
                .setPayer(TestData.user(2L, User.UserRole.CLIENT)).setAssignment(assignment)
                .setPurpose(PaymentPurpose.ACCEPTANCE_FEE).setAmount(new BigDecimal("22.50")).build();
    }

    @Test
    void markPaidWorksOnceAndPublishesOneEvent() {
        Payment pending = pendingPayment();
        when(payments.findByReferenceForUpdate("UW-1")).thenReturn(Optional.of(pending));

        assertTrue(service.markPaid("UW-1", "999", new BigDecimal("2.58")));

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(saved.capture());
        assertEquals(PaymentStatus.PAID, saved.getValue().getStatus());
        assertEquals("999", saved.getValue().getGatewayReference());
        assertNotNull(saved.getValue().getPaidAt());

        ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
        verify(events).publishEvent(event.capture());
        PaymentPaidEvent paid = (PaymentPaidEvent) event.getValue();
        assertEquals(100L, paid.assignmentId());
        assertEquals(PaymentPurpose.ACCEPTANCE_FEE, paid.purpose());

        // a repeat notification does nothing
        when(payments.findByReferenceForUpdate("UW-1")).thenReturn(Optional.of(saved.getValue()));
        assertFalse(service.markPaid("UW-1", "999", new BigDecimal("2.58")));
        verify(events, times(1)).publishEvent(any(Object.class));
    }

    @Test
    void markFailedNeverDowngradesAPaidPayment() {
        Payment paid = new Payment.Builder().copy(pendingPayment()).setStatus(PaymentStatus.PAID).build();
        when(payments.findByReferenceForUpdate("UW-1")).thenReturn(Optional.of(paid));

        service.markFailed("UW-1");

        verify(payments, never()).save(any(Payment.class));
    }

    @Test
    void markFailedUpdatesAPendingPayment() {
        when(payments.findByReferenceForUpdate("UW-1")).thenReturn(Optional.of(pendingPayment()));

        service.markFailed("UW-1");

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(saved.capture());
        assertEquals(PaymentStatus.FAILED, saved.getValue().getStatus());
    }

    // ------------------------------------------------------------------ sandbox shortcut

    @Test
    void simulatePaidIsAdminOnly() {
        ApiException e = assertThrows(ApiException.class, () -> service.simulatePaid("UW-1", client));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void simulatePaidIsRefusedOutsideSandbox() {
        PaymentService live = new PaymentService(payments, assignments, users, gateway, fees, events, mapper, false);
        ApiException e = assertThrows(ApiException.class,
                () -> live.simulatePaid("UW-1", new AuthUser(1L, User.UserRole.ADMIN)));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }
}
