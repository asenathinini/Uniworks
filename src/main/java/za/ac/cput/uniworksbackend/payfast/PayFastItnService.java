package za.ac.cput.uniworksbackend.payfast;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Payment;
import za.ac.cput.uniworksbackend.repository.PaymentRepository;
import za.ac.cput.uniworksbackend.service.PaymentService;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Handles PayFast's Instant Transaction Notification (ITN). Every check PayFast recommends is done
 * before a payment is touched: signature, source, merchant, amount, then a server-to-server confirmation.
 * Deliberately NOT transactional: the confirmation is a network call and must not hold a DB connection.
 */
@Service
public class PayFastItnService {

    public enum Result { ACCEPTED, IGNORED, REJECTED }

    private static final Logger log = LoggerFactory.getLogger(PayFastItnService.class);

    private final PayFastProperties props;
    private final PayFastGateway gateway;
    private final PaymentRepository payments;
    private final PaymentService paymentService;

    public PayFastItnService(PayFastProperties props, PayFastGateway gateway,
                             PaymentRepository payments, PaymentService paymentService) {
        this.props = props;
        this.gateway = gateway;
        this.payments = payments;
        this.paymentService = paymentService;
    }

    public Result handle(String rawBody, String remoteIp) {
        Map<String, String> fields = parse(rawBody);
        String posted = fields.remove("signature");
        String reference = fields.get("m_payment_id");

        // 1. signature (computed over every posted field in the order received)
        String expected = PayFastSigner.signature(fields, false, props.getPassphrase());
        if (posted == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), posted.trim().toLowerCase().getBytes(StandardCharsets.UTF_8))) {
            return reject(reference, "signature does not match");
        }
        // 2. it must come from PayFast
        if (props.isCheckSourceIp() && !gateway.isFromPayFast(remoteIp)) {
            return reject(reference, "request did not come from a PayFast server (" + remoteIp + ")");
        }
        // 3. it must be for our merchant account
        if (!props.getMerchantId().equals(fields.get("merchant_id"))) {
            return reject(reference, "merchant_id mismatch");
        }
        // 4. it must be a payment we created, for the amount we asked for
        Optional<Payment> found = reference == null ? Optional.empty() : payments.findByReference(reference);
        if (found.isEmpty()) {
            return reject(reference, "unknown payment reference");
        }
        Payment payment = found.get();
        BigDecimal gross = decimal(fields.get("amount_gross"));
        if (gross == null || gross.compareTo(payment.getAmount()) != 0) {
            return reject(reference, "amount_gross " + fields.get("amount_gross") + " does not match " + payment.getAmount());
        }
        // 5. only COMPLETE and FAILED change anything; PENDING etc. just wait for the next ITN
        String status = fields.getOrDefault("payment_status", "");
        if (!status.equals("COMPLETE") && !status.equals("FAILED")) {
            log.info("ITN for {} has status {} - nothing to do", reference, status);
            return Result.IGNORED;
        }
        // 6. ask PayFast to confirm it sent this notification
        if (!gateway.confirmWithPayFast(PayFastSigner.paramString(fields, false))) {
            return reject(reference, "PayFast did not confirm the notification");
        }

        if (status.equals("COMPLETE")) {
            BigDecimal fee = decimal(fields.get("amount_fee"));   // PayFast sends it as a negative number
            boolean changed = paymentService.markPaid(reference, fields.get("pf_payment_id"),
                    fee == null ? null : fee.abs());
            log.info("Payment {} marked PAID{}", reference, changed ? "" : " (already was)");
        } else {
            paymentService.markFailed(reference);
            log.info("Payment {} marked FAILED", reference);
        }
        return Result.ACCEPTED;
    }

    /** Splits the raw form body into decoded fields, keeping the order PayFast sent them in. */
    static Map<String, String> parse(String body) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (body == null || body.isBlank()) {
            return fields;
        }
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int eq = pair.indexOf('=');
            String key = URLDecoder.decode(eq < 0 ? pair : pair.substring(0, eq), StandardCharsets.UTF_8);
            String value = eq < 0 ? "" : URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            fields.put(key, value);
        }
        return fields;
    }

    private static BigDecimal decimal(String s) {
        try {
            return s == null || s.isBlank() ? null : new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Result reject(String reference, String why) {
        log.warn("PayFast ITN rejected (payment {}): {}", reference, why);
        return Result.REJECTED;
    }
}
