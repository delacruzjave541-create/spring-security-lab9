package com.ecommerce.controller;

import com.ecommerce.dto.RegisterUserDto;
import com.ecommerce.entity.User;
import com.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication controller — handles user registration.
 * Login is handled by Spring Security's form login mechanism (/login POST).
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/v1/auth/register
     *
     * Public endpoint — anyone can register.
     * @Valid triggers Bean Validation on RegisterUserDto before this method runs.
     * If validation fails, GlobalExceptionHandler returns a 400 with field errors.
     *
     * Example request body:
     * {
     *   "username": "alice",
     *   "password": "Secure123",
     *   "email": "alice@example.com",
     *   "role": "ROLE_USER"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterUserDto dto) {
        User created = authService.register(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "message",  "User registered successfully",
            "id",       created.getId(),
            "username", created.getUsername(),
            "role",     created.getRole()
        ));
    }

    /**
     * GET /api/v1/auth/me
     *
     * Returns basic info about the currently authenticated user.
     * Used by the frontend to check if a session is active.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(
            org.springframework.security.core.annotation.AuthenticationPrincipal
            com.ecommerce.entity.User currentUser) {

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not authenticated"));
        }

        return ResponseEntity.ok(Map.of(
            "id",       currentUser.getId(),
            "username", currentUser.getUsername(),
            "email",    currentUser.getEmail(),
            "role",     currentUser.getRole()
        ));
    }
}
