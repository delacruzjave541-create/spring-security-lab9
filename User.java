package com.ecommerce.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * User entity that also implements Spring Security's UserDetails.
 * This allows Spring Security to load users directly from the database.
 */
@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Username: 4–20 chars, validated in DTO
    @Column(unique = true, nullable = false)
    private String username;

    // Stored as BCrypt hash — never plaintext
    @Column(nullable = false)
    private String password;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    // e.g. "ROLE_USER", "ROLE_ADMIN", "ROLE_SELLER"
    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private boolean enabled = true;

    // ── Constructors ──────────────────────────────────────

    public User() {}

    public User(String username, String password, String email, String role) {
        this.username = username;
        this.password = password;
        this.email    = email;
        this.role     = role;
    }

    // ── UserDetails interface ─────────────────────────────

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Convert the stored role string into a Spring Security authority
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    // All account status flags — set to true for simplicity
    @Override public boolean isAccountNonExpired()  { return true; }
    @Override public boolean isAccountNonLocked()   { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }

    // ── Getters & Setters ────────────────────────────────

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public void setUsername(String username)   { this.username = username; }
    public void setPassword(String password)   { this.password = password; }
    public String getEmail()                   { return email; }
    public void setEmail(String email)         { this.email = email; }
    public String getRole()                    { return role; }
    public void setRole(String role)           { this.role = role; }
    public void setEnabled(boolean enabled)    { this.enabled = enabled; }
}
