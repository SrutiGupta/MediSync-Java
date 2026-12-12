package com.medisync.service;

import com.medisync.dto.AuthResponse;
import com.medisync.dto.LoginRequest;
import com.medisync.dto.SignupRequest;
import com.medisync.exception.ApiException;
import com.medisync.model.User;
import com.medisync.repository.UserRepository;
import com.medisync.security.JwtService;
import com.medisync.security.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordService passwordService;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
        jwtService = new JwtService("medisync_test_secret_key_for_unit_tests", 1036800000L);
        authService = new AuthService(userRepository, passwordService, jwtService);
    }

    @Test
    void signupCreatesUserAndReturnsValidJwt() {
        SignupRequest request = new SignupRequest();
        request.setName("Dr. Jane Smith");
        request.setEmail("jane@hospital.com");
        request.setPassword("secret123");
        request.setRole("doctor");

        when(userRepository.findByEmail("jane@hospital.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId("user-1");
            return user;
        });

        String token = authService.signup(request);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUserId(token)).isEqualTo("user-1");
    }

    @Test
    void signupRejectsDuplicateEmail() {
        SignupRequest request = new SignupRequest();
        request.setName("Dr. Jane Smith");
        request.setEmail("jane@hospital.com");
        request.setPassword("secret123");
        request.setRole("doctor");

        when(userRepository.findByEmail("jane@hospital.com")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("User already exist")
                .extracting(ex -> ((ApiException) ex).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginReturnsTokenAndUserWhenCredentialsMatch() {
        User existing = new User(
                "Admin User",
                "admin@hospital.com",
                "admin",
                passwordService.hash("password123"),
                null
        );
        existing.setId("admin-1");

        LoginRequest request = new LoginRequest();
        request.setEmail("admin@hospital.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("admin@hospital.com")).thenReturn(Optional.of(existing));

        AuthResponse response = authService.login(request);

        assertThat(response.getMessage()).isEqualTo("Login successful");
        assertThat(jwtService.extractUserId(response.getToken())).isEqualTo("admin-1");
        assertThat(response.getUser().getEmail()).isEqualTo("admin@hospital.com");
        assertThat(response.getUser().getRole()).isEqualTo("admin");
    }

    @Test
    void loginRejectsWrongPassword() {
        User existing = new User(
                "Admin User",
                "admin@hospital.com",
                "admin",
                passwordService.hash("password123"),
                null
        );

        LoginRequest request = new LoginRequest();
        request.setEmail("admin@hospital.com");
        request.setPassword("wrong-password");

        when(userRepository.findByEmail("admin@hospital.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Invalid credentials");
    }
}
