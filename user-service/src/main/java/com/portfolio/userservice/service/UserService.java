package com.portfolio.userservice.service;

import com.portfolio.userservice.dto.LoginRequest;
import com.portfolio.userservice.dto.RegisterRequest;
import com.portfolio.userservice.exception.ApiException;
import com.portfolio.userservice.exception.ResourceNotFoundException;
import com.portfolio.userservice.model.LoginAttempt;
import com.portfolio.userservice.model.User;
import com.portfolio.userservice.repository.LoginAttemptRepository;
import com.portfolio.userservice.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Registration and login.
 *
 *  - Passwords are hashed with BCrypt before they are saved.
 *  - Emails are unique (409 Conflict on a duplicate).
 *  - After 5 wrong passwords in a row the account is locked for 5 minutes (423 Locked).
 *  - Every login try is written to login_attempts.
 */
@Service
public class UserService {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       LoginAttemptRepository loginAttemptRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Transactional
    public User registerUser(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with " + email + " already exists. Sign in instead.");
        }
        User user = new User(request.name().trim(), email, passwordEncoder.encode(request.password()));
        return userRepository.save(user);
    }

    /**
     * Not @Transactional on purpose: a failed login throws an exception, and the
     * failed-attempt counter must still be saved (a transaction would roll it back).
     */
    public User loginUser(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Instant now = Instant.now();

        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            recordAttempt(email, false, "Unknown email");
            throw invalidCredentials();
        }

        if (user.isLocked(now)) {
            recordAttempt(email, false, "Account locked");
            long minutes = Math.max(1, Duration.between(now, user.getLockedUntil()).toMinutes() + 1);
            throw new ApiException(HttpStatus.LOCKED,
                    "Too many wrong passwords. Try again in " + minutes + " minute" + (minutes == 1 ? "" : "s") + ".");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            int failed = user.getFailedAttempts() + 1;
            if (failed >= MAX_FAILED_ATTEMPTS) {
                user.setFailedAttempts(0);
                user.setLockedUntil(now.plus(LOCK_DURATION));
                userRepository.save(user);
                recordAttempt(email, false, "Wrong password - account locked");
                throw new ApiException(HttpStatus.LOCKED,
                        "Too many wrong passwords. Your account is locked for "
                                + LOCK_DURATION.toMinutes() + " minutes.");
            }
            user.setFailedAttempts(failed);
            userRepository.save(user);
            recordAttempt(email, false, "Wrong password");
            throw invalidCredentials();
        }

        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(now);
        userRepository.save(user);
        recordAttempt(email, true, "Signed in");
        return user;
    }

    public List<LoginAttempt> recentAttempts(String email) {
        if (email == null || email.isBlank()) {
            return loginAttemptRepository.findTop10ByOrderByAttemptedAtDesc();
        }
        return loginAttemptRepository.findTop10ByEmailIgnoreCaseOrderByAttemptedAtDesc(email.trim());
    }

    private void recordAttempt(String email, boolean successful, String outcome) {
        loginAttemptRepository.save(new LoginAttempt(email, successful, outcome));
    }

    private ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }
}
