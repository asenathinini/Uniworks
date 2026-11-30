package za.ac.cput.uniworksbackend.payfast;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

/**
 * PayFast's MD5 signature.
 * <ul>
 *   <li>Checkout request: only NON-EMPTY fields, in PayFast's documented field order.</li>
 *   <li>ITN: EVERY posted field (empty ones too) in the order received, without "signature".</li>
 * </ul>
 * Values are URL-encoded like PHP's urlencode (spaces as +, upper-case hex), joined with &amp;,
 * then "&amp;passphrase=..." is appended when a passphrase is set.
 */
public final class PayFastSigner {

    private PayFastSigner() {
    }

    /** PHP-style urlencode. Java leaves '*' alone but PHP encodes it. */
    public static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8).replace("*", "%2A");
    }

    /** key=value&amp;key=value without a trailing '&amp;' and without the passphrase. */
    public static String paramString(Map<String, String> fields, boolean skipEmpty) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            String value = e.getValue() == null ? "" : e.getValue();
            if (skipEmpty && value.isBlank()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(e.getKey()).append('=').append(encode(value));
        }
        return sb.toString();
    }

    public static String signature(Map<String, String> fields, boolean skipEmpty, String passphrase) {
        String data = paramString(fields, skipEmpty);
        if (passphrase != null && !passphrase.isBlank()) {
            data = data + (data.isEmpty() ? "" : "&") + "passphrase=" + encode(passphrase.trim());
        }
        return md5(data);
    }

    private static String md5(String data) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(32);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 not available", e);
        }
    }
}
