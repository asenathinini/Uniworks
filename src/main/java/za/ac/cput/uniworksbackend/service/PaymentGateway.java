package za.ac.cput.uniworksbackend.service;

import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutResponse;

import java.math.BigDecimal;

/** Everything the rest of the app needs from a payment provider. PayFast is the only implementation today. */
public interface PaymentGateway {

    CheckoutResponse createCheckout(CheckoutDetails details);

    record CheckoutDetails(String reference, BigDecimal amount, String itemName, String itemDescription,
                           String payerName, String payerEmail) {
    }
}
