package com.portfolio.userservice.dto;

import com.portfolio.userservice.model.User;

import java.time.Instant;

/**
 * What the API returns for a user. The password hash is never included.
 */
public record UserResponse(Long id, String name, String email, String role, Instant createdAt, Instant lastLoginAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getCreatedAt(), user.getLastLoginAt());
    }
}
