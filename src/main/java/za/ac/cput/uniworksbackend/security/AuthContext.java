package za.ac.cput.uniworksbackend.security;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import za.ac.cput.uniworksbackend.exception.ApiException;


public final class AuthContext {

    public static final String ATTR = "uniworks.authUser";

    private AuthContext() {
    }

    public static AuthUser require() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        Object user = attrs == null ? null : attrs.getAttribute(ATTR, RequestAttributes.SCOPE_REQUEST);
        if (user instanceof AuthUser authUser) {
            return authUser;
        }
        throw ApiException.unauthorized("Authentication required");
    }

    /** Like {@link #require()} but only lets administrators through (403 for everyone else). */
    public static AuthUser requireAdmin() {
        AuthUser user = require();
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Administrator access required");
        }
        return user;
    }
}