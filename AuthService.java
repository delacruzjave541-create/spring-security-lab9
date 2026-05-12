package com.ecommerce.service;

import com.ecommerce.dto.RegisterUserDto;
import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Handles user registration business logic.
 */
@Service
public class AuthService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Register a new user.
     * Checks for duplicate usernames/emails, hashes the password, then persists.
     *
     * @param dto validated registration data
     * @return the newly created User
     * @throws IllegalArgumentException if username or email is already taken
     */
    public User register(RegisterUserDto dto) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException("Username '" + dto.username() + "' is already taken");
        }
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email '" + dto.email() + "' is already registered");
        }

        User user = new User(
            dto.username(),
            passwordEncoder.encode(dto.password()), // Always hash before saving
            dto.email(),
            dto.role()
        );

        return userRepository.save(user);
    }
}
