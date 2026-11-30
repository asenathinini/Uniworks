package za.ac.cput.uniworksbackend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import za.ac.cput.uniworksbackend.domain.User;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;


@Component
public class TokenService {

    private static final String HMAC = "HmacSHA256";
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long ttlSeconds;

    public TokenService(@Value("${uniworks.auth.secret}") String secret,
                        @Value("${uniworks.auth.token-ttl-hours:24}") long ttlHours) {
        if (secret == null || secret.length() < 16) {
            throw new IllegalStateException("uniworks.auth.secret must be at least 16 characters");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlHours * 3600;
    }

    public String issue(Long userId, User.UserRole role) {
        long expiry = Instant.now().getEpochSecond() + ttlSeconds;
        String payload = userId + ":" + role.name() + ":" + expiry;
        String encoded = ENC.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encoded + "." + ENC.encodeToString(sign(encoded));
    }

    public Optional<AuthUser> verify(String token) {
        if (token == null) {
            return Optional.empty();
        }
        int dot = token.indexOf('.');
        if (dot <= 0 || dot == token.length() - 1) {
            return Optional.empty();
        }
        String encoded = token.substring(0, dot);
        try {
            byte[] actual = DEC.decode(token.substring(dot + 1));
            if (!MessageDigest.isEqual(sign(encoded), actual)) {
                return Optional.empty();
            }
            String[] parts = new String(DEC.decode(encoded), StandardCharsets.UTF_8).split(":");
            if (parts.length != 3) {
                return Optional.empty();
            }
            long expiry = Long.parseLong(parts[2]);
            if (expiry < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            return Optional.of(new AuthUser(Long.parseLong(parts[0]), User.UserRole.valueOf(parts[1])));
        } catch (IllegalArgumentException e) { // bad base64, number or enum
            return Optional.empty();
        }
    }

    private byte[] sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(secret, HMAC));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot sign token", e);
        }
    }
}
