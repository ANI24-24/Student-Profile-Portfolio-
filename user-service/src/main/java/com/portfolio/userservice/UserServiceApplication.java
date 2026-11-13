package com.portfolio.userservice;

import com.portfolio.userservice.dto.RegisterRequest;
import com.portfolio.userservice.model.User;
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

    static final String ADMIN_EMAIL = "admin@portline.dev";

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    /**
     * Creates the demo accounts the first time the service starts.
     * MySQL keeps data between restarts, so existing accounts are skipped.
     * The admin account is the only one that can see the System page and
     * delete students in the React app. New sign-ups are always USER.
     */
    @Bean
    CommandLineRunner loadUsers(UserService userService, UserRepository userRepository) {
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase(ADMIN_EMAIL)) {
                userService.registerUser(new RegisterRequest("Portline Admin", ADMIN_EMAIL, "Admin@2026"));
            }
            userRepository.findByEmailIgnoreCase(ADMIN_EMAIL).ifPresent(admin -> {
                if (!admin.isAdmin()) {
                    admin.setRole(User.ROLE_ADMIN);
                    userRepository.save(admin);
                }
            });
            if (!userRepository.existsByEmailIgnoreCase("anirudh@example.com")) {
                userService.registerUser(new RegisterRequest("G. Anirudh", "anirudh@example.com", "Portfolio@2026"));
            }
            if (!userRepository.existsByEmailIgnoreCase("priya@example.com")) {
                userService.registerUser(new RegisterRequest("Priya Sharma", "priya@example.com", "DemoPass456"));
            }
        };
    }
}
