package com.medisync.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medisync.dto.MessageResponse;
import com.medisync.model.User;
import com.medisync.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

/**
 * Authenticates requests via Bearer token or {@code token} cookie, then enforces
 * {@link RequireRoles} if present on the target controller method.
 * Mirrors {@code isAuth.js} and {@code roleMiddleware.js}.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_USER = "user";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtService jwtService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = extractToken(request);
        if (token == null || token.isBlank()) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Unauthorized. No token provided");
            return false;
        }

        String userId;
        try {
            userId = jwtService.extractUserId(token);
        } catch (Exception ex) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            return false;
        }

        request.setAttribute(ATTR_USER_ID, userId);

        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRoles requireRoles = handlerMethod.getMethodAnnotation(RequireRoles.class);
            if (requireRoles != null) {
                User user = userRepository.findById(userId).orElse(null);
                if (user == null) {
                    writeError(response, HttpStatus.NOT_FOUND, "User not found");
                    return false;
                }

                String userRole = user.getRole() != null ? user.getRole().toLowerCase(Locale.ROOT) : "";
                boolean allowed = Arrays.stream(requireRoles.value())
                        .map(role -> role.toLowerCase(Locale.ROOT))
                        .anyMatch(userRole::equals);

                if (!allowed) {
                    writeError(response, HttpStatus.FORBIDDEN, "Access denied. You do not have permission");
                    return false;
                }

                request.setAttribute(ATTR_USER, user);
            }
        }

        return true;
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String[] parts = authHeader.split(" ");
            if (parts.length > 1) {
                return parts[1];
            }
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), new MessageResponse(message));
    }
}
