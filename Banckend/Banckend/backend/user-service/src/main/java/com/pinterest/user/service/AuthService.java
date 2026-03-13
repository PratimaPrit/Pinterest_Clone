package com.pinterest.user.service;

import com.pinterest.common.dto.UserDTO;
import com.pinterest.common.exception.AuthenticationException;
import com.pinterest.common.exception.DuplicateResourceException;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.common.security.JwtUtil;
import com.pinterest.user.dto.*;
import com.pinterest.user.entity.InvalidatedToken;
import com.pinterest.user.entity.User;
import com.pinterest.user.repository.InvalidatedTokenRepository;
import com.pinterest.user.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    // Track failed login attempts: key = username/email, value = (count,
    // firstFailTime)
    private final ConcurrentHashMap<String, LoginAttempt> loginAttempts = new ConcurrentHashMap<>();

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCKOUT_DURATION_SECONDS = 60;
    private static final int ATTEMPT_WINDOW_SECONDS = 30;

    @Transactional
    public UserDTO register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw DuplicateResourceException.username(request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw DuplicateResourceException.email(request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(request.getRole() != null && !request.getRole().isEmpty()
                        ? com.pinterest.user.entity.Role.valueOf(request.getRole().toUpperCase())
                        : com.pinterest.user.entity.Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getId());

        return modelMapper.map(savedUser, UserDTO.class);
    }

    @CircuitBreaker(name = "loginCircuitBreaker", fallbackMethod = "loginFallback")
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String identifier = request.getUsernameOrEmail().toLowerCase();

        // Check if account is locked due to too many failed attempts
        checkAccountLock(identifier);

        User user = userRepository.findByUsernameOrEmail(
                request.getUsernameOrEmail(),
                request.getUsernameOrEmail())
                .orElseThrow(() -> {
                    recordFailedAttempt(identifier);
                    return AuthenticationException.invalidCredentials();
                });

        // Check if user account itself is locked
        if (user.isLocked()) {
            throw AuthenticationException.accountLocked(user.getRemainingLockSeconds());
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            recordFailedAttempt(identifier);
            throw AuthenticationException.invalidCredentials();
        }

        // Clear failed attempts on successful login
        loginAttempts.remove(identifier);

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        String accessToken = jwtUtil.generateToken(
                user.getUsername(),
                user.getId(),
                user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), user.getId());

        log.info("User logged in successfully: {}", user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpirationTime())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    private void checkAccountLock(String identifier) {
        LoginAttempt attempt = loginAttempts.get(identifier);
        if (attempt != null && attempt.isLocked()) {
            long remainingSeconds = attempt.getRemainingLockSeconds();
            throw AuthenticationException.accountLocked(remainingSeconds);
        }
    }

    private void recordFailedAttempt(String identifier) {
        loginAttempts.compute(identifier, (key, existing) -> {
            LocalDateTime now = LocalDateTime.now();

            if (existing == null) {
                return new LoginAttempt(1, now, null);
            }

            // Reset if outside the attempt window
            if (existing.firstAttemptTime.plusSeconds(ATTEMPT_WINDOW_SECONDS).isBefore(now)) {
                return new LoginAttempt(1, now, null);
            }

            int newCount = existing.count + 1;
            LocalDateTime lockedUntil = null;

            if (newCount >= MAX_FAILED_ATTEMPTS) {
                lockedUntil = now.plusSeconds(LOCKOUT_DURATION_SECONDS);
                log.warn("Account locked for identifier: {}", identifier);
            }

            return new LoginAttempt(newCount, existing.firstAttemptTime, lockedUntil);
        });
    }

    public AuthResponse loginFallback(LoginRequest request, Throwable t) {
        log.error("Login circuit breaker triggered: {}", t.getMessage());
        throw new AuthenticationException("Login service is temporarily unavailable. Please try again later.");
    }

    @Transactional
    public void logout(String token, Long userId) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .token(token)
                .userId(userId)
                .expiresAt(jwtUtil.extractExpiration(token).toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime())
                .build();

        invalidatedTokenRepository.save(invalidatedToken);
        log.info("User logged out successfully: {}", userId);
    }

    public boolean isTokenInvalidated(String token) {
        return invalidatedTokenRepository.existsByToken(token);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmailOrMobile())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getEmailOrMobile()));

        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        // In production, send email/SMS with reset token
        log.info("Password reset token generated for user: {}, token: {}", user.getId(), resetToken);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new AuthenticationException("Invalid or expired reset token"));

        if (user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new AuthenticationException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        log.info("Password reset successfully for user: {}", user.getId());
    }

    private static class LoginAttempt {
        int count;
        LocalDateTime firstAttemptTime;
        LocalDateTime lockedUntil;

        LoginAttempt(int count, LocalDateTime firstAttemptTime, LocalDateTime lockedUntil) {
            this.count = count;
            this.firstAttemptTime = firstAttemptTime;
            this.lockedUntil = lockedUntil;
        }

        boolean isLocked() {
            return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
        }

        long getRemainingLockSeconds() {
            if (lockedUntil == null)
                return 0;
            long seconds = java.time.Duration.between(LocalDateTime.now(), lockedUntil).getSeconds();
            return Math.max(0, seconds);
        }
    }
}
