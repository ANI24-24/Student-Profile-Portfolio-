package com.portfolio.userservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One row per login try, successful or not.
 * Used to spot brute-force attempts (see "Tracking failed login attempts" in the Data Layer notes).
 */
@Entity
@Table(name = "login_attempts")
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private boolean successful;

    private String outcome;

    private Instant attemptedAt;

    protected LoginAttempt() {
    }

    public LoginAttempt(String email, boolean successful, String outcome) {
        this.email = email;
        this.successful = successful;
        this.outcome = outcome;
        this.attemptedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public boolean isSuccessful() { return successful; }
    public String getOutcome() { return outcome; }
    public Instant getAttemptedAt() { return attemptedAt; }
}
