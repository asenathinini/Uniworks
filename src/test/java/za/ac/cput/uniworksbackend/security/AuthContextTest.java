package za.ac.cput.uniworksbackend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.exception.ApiException;

import static org.junit.jupiter.api.Assertions.*;

class AuthContextTest {

    @AfterEach
    void clear() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void loggedInAs(User.UserRole role) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(AuthContext.ATTR, new AuthUser(9L, role));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void requireAdminAcceptsAdmin() {
        loggedInAs(User.UserRole.ADMIN);
        assertEquals(9L, AuthContext.requireAdmin().id());
    }

    @Test
    void requireAdminRejectsStudentsAndClientsWith403() {
        for (User.UserRole role : new User.UserRole[]{User.UserRole.STUDENT, User.UserRole.CLIENT}) {
            loggedInAs(role);
            ApiException e = assertThrows(ApiException.class, AuthContext::requireAdmin, role.name());
            assertEquals(HttpStatus.FORBIDDEN, e.getStatus(), role.name());
        }
    }

    @Test
    void requireAdminWithoutLoginIs401() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        ApiException e = assertThrows(ApiException.class, AuthContext::requireAdmin);
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    }
}
