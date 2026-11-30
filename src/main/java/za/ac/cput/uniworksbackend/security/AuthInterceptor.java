package za.ac.cput.uniworksbackend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.UserRepository;

import java.util.Optional;
import java.util.regex.Pattern;


@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Pattern PUBLIC_GET = Pattern.compile("^/uniworks/(job(/\\d+)?|category|skill)/?$");
    private static final Pattern PUBLIC_POST = Pattern.compile("^/uniworks/(auth/(register|login)|payment/payfast/notify)/?$");

    private final TokenService tokens;
    private final UserRepository users;

    public AuthInterceptor(TokenService tokens, UserRepository users) {
        this.tokens = tokens;
        this.users = users;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        Optional<AuthUser> user = Optional.empty();
        String header = request.getHeader("Authorization");
        if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            user = tokens.verify(header.substring(7).trim());
        }
        if (user.isPresent()) {
            var account = users.findById(user.get().id()).orElse(null);
            if (account == null || account.isSuspended() || account.isDeleted()) {
                throw ApiException.forbidden("This account is suspended, deleted or unavailable");
            }
            request.setAttribute(AuthContext.ATTR, user.get());
        }

        String path = request.getRequestURI();
        boolean isPublic = ("GET".equalsIgnoreCase(method) && PUBLIC_GET.matcher(path).matches())
                || ("POST".equalsIgnoreCase(method) && PUBLIC_POST.matcher(path).matches());
        if (!isPublic && user.isEmpty()) {
            throw ApiException.unauthorized("Missing, invalid or expired token");
        }
        return true;
    }
}
