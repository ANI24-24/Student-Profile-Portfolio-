package com.portfolio.userservice;

import com.portfolio.userservice.dto.RegisterRequest;
import com.portfolio.userservice.repository.UserRepository;
import com.portfolio.userservice.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * User Service - registration and login with BCrypt-hashed passwords.
 * Runs as its own Spring Boot application on port 8082.
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    /**
     * Creates two demo accounts the first time the service starts.
     * MySQL keeps data between restarts, so existing accounts are skipped.
     */
    @Bean
    CommandLineRunner loadUsers(UserService userService, UserRepository userRepository) {
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase("anirudh@example.com")) {
                userService.registerUser(new RegisterRequest("G. Anirudh", "anirudh@example.com", "Portfolio@2026"));
            }
            if (!userRepository.existsByEmailIgnoreCase("priya@example.com")) {
                userService.registerUser(new RegisterRequest("Priya Sharma", "priya@example.com", "DemoPass456"));
            }
        };
    }
}
