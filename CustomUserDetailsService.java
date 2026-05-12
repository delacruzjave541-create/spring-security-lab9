package com.ecommerce.service;

import com.ecommerce.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Bridges Spring Security's authentication with our database.
 * Spring Security calls loadUserByUsername() during form login.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Load a user by username for authentication.
     * The returned UserDetails object is used to verify the password and roles.
     *
     * @param username the username from the login form
     * @return the UserDetails (our User entity implements this)
     * @throws UsernameNotFoundException if no user found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
            .orElseThrow(() ->
                new UsernameNotFoundException("No user found with username: " + username)
            );
    }
}
