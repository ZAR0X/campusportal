package com.placement.portal.security;

import com.placement.portal.entity.Session;
import com.placement.portal.entity.User;
import com.placement.portal.exception.ApiException;
import com.placement.portal.repository.SessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

/**
 * Runs before EVERY /api call (except login and register):
 * 1. reads the "Authorization: Bearer <token>" header,
 * 2. looks the session up in the database and checks it has not expired,
 * 3. loads the user from the database (so the role can't be faked by the browser),
 * 4. checks @RequiresRole on the controller method.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER = "currentUser";
    private static final Set<String> PUBLIC_PATHS = Set.of("/api/auth/login", "/api/auth/register");

    private final SessionRepository sessions;

    public AuthInterceptor(SessionRepository sessions) {
        this.sessions = sessions;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod()) || PUBLIC_PATHS.contains(request.getRequestURI())) {
            return true;   // CORS pre-flight and public endpoints
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        Session session = sessions.findById(header.substring(7).trim())
                .filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Session expired, please log in again"));

        User user = session.getUser();   // fresh from the database on every call
        request.setAttribute(CURRENT_USER, user);

        if (handler instanceof HandlerMethod method) {
            RequiresRole required = method.getMethodAnnotation(RequiresRole.class);
            if (required != null && !Arrays.asList(required.value()).contains(user.getRole())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "You are not allowed to do this");
            }
        }
        return true;
    }
}
