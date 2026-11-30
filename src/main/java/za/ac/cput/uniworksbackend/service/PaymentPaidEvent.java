package za.ac.cput.uniworksbackend.service;

import za.ac.cput.uniworksbackend.domain.Payment.PaymentPurpose;

/**
 * Published (inside the same transaction) the first time a payment becomes PAID.
 * The job flow listens for this to move an assignment forward. assignmentId is null for non-job payments.
 */
public record PaymentPaidEvent(Long paymentId, String reference, PaymentPurpose purpose,
                               Long assignmentId, Long payerId) {
}
