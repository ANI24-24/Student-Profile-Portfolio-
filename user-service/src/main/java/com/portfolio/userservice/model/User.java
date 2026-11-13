package com.portfolio.userservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A login account, stored in MySQL (database portfolio_users).
 *
 * The table is named app_users because USER is a reserved word in SQL.
 * password always holds a BCrypt hash, never the plain text.
 * This entity is never returned by the API - UserResponse is.
 */
@Entity
@Table(name = "app_users")
public class User {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    /**
     * USER or ADMIN. Rows created before roles existed have null here,
     * which getRole() treats as USER.
     */
    @Column(length = 20)
    private String role = ROLE_USER;

    private Instant createdAt;

    private Instant lastLoginAt;

    /** Wrong passwords in a row since the last successful login. */
    private int failedAttempts;

    /** While this is in the future, login is refused. */
    private Instant lockedUntil;

    protected User() {
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public String getRole() { return role == null ? ROLE_USER : role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return ROLE_ADMIN.equals(getRole()); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Instant getCreatedAt() { return createdAt; }

    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public Instant getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(Instant lockedUntil) { this.lockedUntil = lockedUntil; }
}
