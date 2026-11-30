package za.ac.cput.uniworksbackend.payfast;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutResponse;
import za.ac.cput.uniworksbackend.service.PaymentGateway;

import java.io.IOException;
import java.math.RoundingMode;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class PayFastGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(PayFastGateway.class);

    /** PayFast sends ITNs from these hosts. */
    private static final List<String> ITN_HOSTS =
            List.of("www.payfast.co.za", "sandbox.payfast.co.za", "w1w.payfast.co.za", "w2w.payfast.co.za");

    private final PayFastProperties props;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public PayFastGateway(PayFastProperties props) {
        this.props = props;
    }

    /**
     * Builds the signed fields the browser must POST to PayFast. Field order matters for the signature,
     * so it follows PayFast's documented order; empty fields are left out.
     */
    @Override
    public CheckoutResponse createCheckout(CheckoutDetails d) {
        if (props.getNotifyUrl() == null || props.getNotifyUrl().isBlank()) {
            log.warn("uniworks.payfast.notify-url is not set - PayFast cannot send payment confirmations (ITN)");
        }
        String[] name = splitName(d.payerName());
        Map<String, String> f = new LinkedHashMap<>();
        put(f, "merchant_id", props.getMerchantId());
        put(f, "merchant_key", props.getMerchantKey());
        put(f, "return_url", withRef(props.getReturnUrl(), d.reference()));
        put(f, "cancel_url", withRef(props.getCancelUrl(), d.reference()));
        put(f, "notify_url", props.getNotifyUrl());
        put(f, "name_first", limit(name[0], 100));
        put(f, "name_last", limit(name[1], 100));
        put(f, "email_address", d.payerEmail());
        put(f, "m_payment_id", d.reference());
        put(f, "amount", d.amount().setScale(2, RoundingMode.HALF_UP).toPlainString());
        put(f, "item_name", limit(d.itemName(), 100));
        put(f, "item_description", limit(d.itemDescription(), 255));
        f.put("signature", PayFastSigner.signature(f, true, props.getPassphrase()));
        return new CheckoutResponse(d.reference(), props.processUrl(), f);
    }

    /** True when the IP belongs to one of PayFast's ITN hosts (looked up in DNS). */
    public boolean isFromPayFast(String ip) {
        if (ip == null || ip.isBlank()) {
            return false;
        }
        String wanted = ip.trim();
        for (String host : ITN_HOSTS) {
            try {
                for (InetAddress address : InetAddress.getAllByName(host)) {
                    if (address.getHostAddress().equals(wanted)) {
                        return true;
                    }
                }
            } catch (UnknownHostException e) {
                log.warn("Could not resolve {} while checking the ITN source", host);
            }
        }
        return false;
    }

    /** Posts the ITN fields (without the signature) back to PayFast; it answers VALID or INVALID. */
    public boolean confirmWithPayFast(String paramString) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(props.validateUrl()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(paramString))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 && "VALID".equalsIgnoreCase(response.body().trim());
        } catch (IOException e) {
            log.warn("PayFast server confirmation failed: {}", e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void put(Map<String, String> fields, String key, String value) {
        if (value != null && !value.isBlank()) {
            fields.put(key, value.trim());
        }
    }

    private static String withRef(String url, String reference) {
        if (url == null || url.isBlank()) {
            return "";
        }
        return url + (url.contains("?") ? "&" : "?") + "ref=" + reference;
    }

    private static String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static String[] splitName(String fullName) {
        String trimmed = fullName == null ? "" : fullName.trim();
        int space = trimmed.indexOf(' ');
        return space < 0 ? new String[]{trimmed, ""}
                : new String[]{trimmed.substring(0, space), trimmed.substring(space + 1).trim()};
    }
}
