package com.inventra.service;

import com.inventra.config.JWTUtility;
import com.inventra.dto.*;
import com.inventra.entity.User;
import com.inventra.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Authentication Service
 */
@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JWTUtility jwtUtility;

    /**
     * Register new user - PUBLIC endpoint
     */
    public AuthResponse signup(SignupRequest signupRequest) {

        // Check username
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Username '" + signupRequest.getUsername() + "' is already taken"
            );
        }

        // Check email
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email '" + signupRequest.getEmail() + "' is already registered"
            );
        }

        // Create user
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));

        try {
            user.setRole(User.Role.valueOf(signupRequest.getRole().toUpperCase()));
        } catch (Exception e) {
            user.setRole(User.Role.EMPLOYEE);
        }

        user.setIsActive(true);
        userRepository.save(user);

        // Send welcome email (optional, don't fail if it errors)
        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
        } catch (Exception e) {
            System.err.println("Welcome email failed (non-critical): " + e.getMessage());
        }

        return AuthResponse.builder()
                .message("Account created successfully! Please login.")
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    /**
     * Authenticate user and return JWT token
     */
    public AuthResponse login(LoginRequest loginRequest) {

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password"
                ));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid username or password"
            );
        }

        if (!user.getIsActive()) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Your account has been deactivated"
            );
        }

        // Generate real JWT token
        String token = jwtUtility.generateToken(user.getUsername(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .message("Login successful")
                .build();
    }

    /**
     * Send password reset email
     */
    public AuthResponse forgotPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        // Always return same message for security (don't reveal if email exists)
        if (user == null) {
            return AuthResponse.builder()
                    .message("If your email is registered, you will receive a reset link.")
                    .build();
        }

        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        try {
            emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
        } catch (Exception e) {
            System.err.println("Reset email failed: " + e.getMessage());
            return AuthResponse.builder()
                    .message("Error sending reset email. Please check your email config.")
                    .build();
        }

        return AuthResponse.builder()
                .message("Password reset link has been sent to your email.")
                .build();
    }

    /**
     * Reset password using token
     */
    public AuthResponse resetPassword(ResetPasswordRequest request) {

        User user = userRepository.findByResetToken(request.getToken()).orElse(null);

        if (user == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid or expired reset token"
            );
        }

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Reset token has expired. Please request a new one."
            );
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        return AuthResponse.builder()
                .message("Password reset successful! You can now login.")
                .build();
    }
}