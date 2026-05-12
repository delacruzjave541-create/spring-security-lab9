package com.ecommerce.dto;

import jakarta.validation.constraints.*;

/**
 * DTO for user registration requests.
 * Keeps raw HTTP input separate from the User entity.
 */
public record RegisterUserDto(

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 20, message = "Username must be between 4 and 20 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "Username may only contain letters, digits, and underscores"
    )
    String username,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9]).+$",
        message = "Password must contain at least one uppercase letter and one digit"
    )
    String password,

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    String email,

    // Allowed values: ROLE_USER, ROLE_ADMIN, ROLE_SELLER
    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "^ROLE_(USER|ADMIN|SELLER)$",
        message = "Role must be ROLE_USER, ROLE_ADMIN, or ROLE_SELLER"
    )
    String role

) {}
