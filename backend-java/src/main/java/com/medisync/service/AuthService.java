package com.medisync.service;

import com.medisync.dto.AuthResponse;
import com.medisync.dto.LoginRequest;
import com.medisync.dto.SignupRequest;
import com.medisync.dto.UserResponse;
import com.medisync.exception.ApiException;
import com.medisync.model.User;
import com.medisync.repository.UserRepository;
import com.medisync.security.JwtService;
import com.medisync.security.PasswordService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Handles user registration and authentication.
 * Mirrors {@code backend/controllers/auth.controller.js}.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordService passwordService, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
    }

    public String signup(SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "User already exist");
        }

        if (!User.VALID_ROLES.contains(request.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid role: " + request.getRole());
        }

        String hashedPassword = passwordService.hash(request.getPassword());
        User user = new User(
                request.getName(),
                request.getEmail(),
                request.getRole(),
                hashedPassword,
                null
        );

        User savedUser = userRepository.save(user);
        return jwtService.generateToken(savedUser.getId());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid credentials"));

        if (!passwordService.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid credentials");
        }

        String token = jwtService.generateToken(user.getId());
        return new AuthResponse("Login successful", token, UserResponse.from(user));
    }
}
