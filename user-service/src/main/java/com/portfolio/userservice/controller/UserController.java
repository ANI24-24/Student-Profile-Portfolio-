package com.portfolio.userservice.controller;

import com.portfolio.userservice.dto.LoginRequest;
import com.portfolio.userservice.dto.RegisterRequest;
import com.portfolio.userservice.dto.UserResponse;
import com.portfolio.userservice.model.LoginAttempt;
import com.portfolio.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API of the User Service - http://localhost:8082/api/users
 *
 * | Method | Endpoint                  | Purpose                      |
 * |--------|---------------------------|------------------------------|
 * | GET    | /api/users                | List users (no passwords)    |
 * | GET    | /api/users/{id}           | One user                     |
 * | POST   | /api/users                | Register                     |
 * | POST   | /api/users/login          | Check email + password       |
 * | GET    | /api/users/login-attempts | Last 10 login tries          |
 */
// Lets the React app on port 5173 call this controller (WebConfig adds the same rule
// for the 401 answers that ApiKeyInterceptor sends before a controller is reached).
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return UserResponse.from(userService.getUser(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserResponse.from(userService.registerUser(request)));
    }

    @PostMapping("/login")
    public UserResponse loginUser(@Valid @RequestBody LoginRequest request) {
        return UserResponse.from(userService.loginUser(request));
    }

    @GetMapping("/login-attempts")
    public List<LoginAttempt> recentAttempts(@RequestParam(required = false) String email) {
        return userService.recentAttempts(email);
    }
}
