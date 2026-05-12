package com.ecommerce.config;

import com.ecommerce.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * Central Spring Security configuration.
 *
 * Key design decisions:
 *  - Session-based auth (JSESSIONID cookie) — no JWT
 *  - CSRF protection enabled via CookieCsrfTokenRepository so the JS frontend
 *    can read the token from the XSRF-TOKEN cookie
 *  - BCrypt password hashing (strength 12)
 *  - Role-based access on specific endpoints via requestMatchers
 *  - @EnableMethodSecurity allows @PreAuthorize on controller methods
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // enables @PreAuthorize / @PostAuthorize on methods
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // ── Password Encoder ─────────────────────────────────
    /**
     * BCrypt with default strength (10 rounds).
     * Increase to 12 for higher security (slower hash = harder to brute-force).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ── Authentication Provider ──────────────────────────
    /**
     * Wires our UserDetailsService + PasswordEncoder into Spring Security's
     * authentication flow. Spring Security calls this when verifying login credentials.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Authentication Manager ───────────────────────────
    /**
     * Exposes the AuthenticationManager as a bean so we can inject it
     * into controllers if needed (e.g. for programmatic login).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Security Filter Chain ────────────────────────────
    /**
     * The main security configuration. Defines which endpoints are public,
     * which require authentication, and how login/logout work.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // ── CSRF ────────────────────────────────────
            // CookieCsrfTokenRepository sends the token as a cookie (XSRF-TOKEN)
            // which the frontend JS can read and send back as a header or form field.
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            )

            // ── Authorization Rules ──────────────────────
            .authorizeHttpRequests(auth -> auth
                // Public: anyone can view products and register
                .requestMatchers(HttpMethod.GET,  "/api/v1/products",    "/api/v1/products/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll()

                // Public pages
                .requestMatchers("/login", "/register", "/css/**", "/js/**", "/h2-console/**").permitAll()

                // Admin only
                .requestMatchers(HttpMethod.POST,   "/api/v1/products").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/v1/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,    "/api/v1/orders/all").hasRole("ADMIN")

                // Authenticated users (any role)
                .requestMatchers("/api/v1/orders/**").authenticated()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // ── Session Management ───────────────────────
            // IF_REQUIRED: create a session on first authenticated request
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)         // one active session per user
                .maxSessionsPreventsLogin(false) // new login kicks old session
            )

            // ── Form Login ───────────────────────────────
            // Spring Security provides a default /login page.
            // On success the browser receives a JSESSIONID cookie.
            .formLogin(form -> form
                .loginPage("/login")                    // our custom Thymeleaf page
                .loginProcessingUrl("/login")           // POST endpoint Spring handles
                .defaultSuccessUrl("/shop", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // ── Logout ───────────────────────────────────
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)    // destroy session
                .deleteCookies("JSESSIONID")    // clear the session cookie
                .permitAll()
            )

            // ── Exception Handling ───────────────────────
            // Return JSON 401/403 for API calls instead of redirecting to login
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String accept = request.getHeader("Accept");
                    if (accept != null && accept.contains("application/json")) {
                        response.setStatus(401);
                        response.setContentType("application/json");
                        response.getWriter().write(
                            "{\"error\":\"Unauthorized\",\"message\":\"Please log in to access this resource\"}"
                        );
                    } else {
                        response.sendRedirect("/login");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"error\":\"Forbidden\",\"message\":\"You do not have permission to perform this action\"}"
                    );
                })
            )

            // Needed for H2 console (dev only — remove in production)
            .headers(headers -> headers.frameOptions(f -> f.sameOrigin()));

        return http.build();
    }
}
