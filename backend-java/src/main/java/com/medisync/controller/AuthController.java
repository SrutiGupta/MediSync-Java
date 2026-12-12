package com.medisync.controller;

import com.medisync.dto.AuthResponse;
import com.medisync.dto.LoginRequest;
import com.medisync.dto.MessageResponse;
import com.medisync.dto.SignupRequest;
import com.medisync.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes authentication endpoints under {@code /api/auth}.
 * Mirrors {@code backend/routes/auth.routes.js} and {@code backend/controllers/auth.controller.js}.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String TOKEN_COOKIE_NAME = "token";

    private final AuthService authService;
    private final long cookieMaxAgeSeconds;

    public AuthController(
            AuthService authService,
            @Value("${medisync.cookie.max-age-seconds}") long cookieMaxAgeSeconds
    ) {
        this.authService = authService;
        this.cookieMaxAgeSeconds = cookieMaxAgeSeconds;
    }

    /**
     * Registers a new staff user, sets the JWT {@code token} cookie, and returns 201 Created.
     */
    @PostMapping("/signup")
    public ResponseEntity<MessageResponse> signup(
            @Valid @RequestBody SignupRequest request,
            HttpServletResponse response
    ) {
        String token = authService.signup(request);
        addTokenCookie(response, token, cookieMaxAgeSeconds);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponse("User created successfully"));
    }

    /**
     * Rejects GET requests to {@code /api/auth/login} with 405 Method Not Allowed,
     * matching the explicit route guard in {@code auth.routes.js}.
     */
    @GetMapping("/login")
    public ResponseEntity<MessageResponse> loginMethodNotAllowed() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new MessageResponse("Use POST /api/auth/login to log in."));
    }

    /**
     * Authenticates a user by email and password, sets the JWT {@code token} cookie,
     * and returns the token and public user profile.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        AuthResponse authResponse = authService.login(request);
        addTokenCookie(response, authResponse.getToken(), cookieMaxAgeSeconds);
        return ResponseEntity.ok(authResponse);
    }

    /**
     * Clears the JWT {@code token} cookie and confirms logout.
     */
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(HttpServletResponse response) {
        addTokenCookie(response, "", 0);
        return ResponseEntity.ok(new MessageResponse("User logged out successfully"));
    }

    private void addTokenCookie(HttpServletResponse response, String value, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(TOKEN_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
