package za.ac.cput.uniworksbackend.security;

import org.junit.jupiter.api.Test;
import za.ac.cput.uniworksbackend.domain.User;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private final TokenService service = new TokenService("0123456789abcdef0123456789abcdef", 24);

    @Test
    void issuedTokenVerifies() {
        String token = service.issue(7L, User.UserRole.CLIENT);
        AuthUser user = service.verify(token).orElseThrow();
        assertEquals(7L, user.id());
        assertEquals(User.UserRole.CLIENT, user.role());
    }

    @Test
    void adminTokenKeepsAdminRole() {
        AuthUser user = service.verify(service.issue(1L, User.UserRole.ADMIN)).orElseThrow();
        assertTrue(user.isAdmin());
        assertFalse(user.isStudent());
        assertFalse(user.isClient());
    }

    @Test
    void tamperedPayloadIsRejected() {
        String token = service.issue(7L, User.UserRole.STUDENT);
        String signature = token.substring(token.indexOf('.'));
        String forgedPayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("1:CLIENT:9999999999".getBytes());
        assertTrue(service.verify(forgedPayload + signature).isEmpty());
    }

    @Test
    void tokenSignedWithOtherSecretIsRejected() {
        TokenService other = new TokenService("another-secret-another-secret-123", 24);
        assertTrue(service.verify(other.issue(7L, User.UserRole.STUDENT)).isEmpty());
    }

    @Test
    void expiredTokenIsRejected() {
        TokenService expired = new TokenService("0123456789abcdef0123456789abcdef", -1);
        assertTrue(expired.verify(expired.issue(7L, User.UserRole.STUDENT)).isEmpty());
    }

    @Test
    void garbageIsRejected() {
        assertTrue(service.verify(null).isEmpty());
        assertTrue(service.verify("").isEmpty());
        assertTrue(service.verify("abc").isEmpty());
        assertTrue(service.verify("a.b").isEmpty());
        assertTrue(service.verify("!!!.???").isEmpty());
    }

    @Test
    void shortSecretIsRefused() {
        assertThrows(IllegalStateException.class, () -> new TokenService("short", 1));
    }
}
