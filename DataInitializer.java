package com.ecommerce.config;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds the database with sample users and products on startup.
 * Remove or disable this in production.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(UserRepository userRepo,
                                     ProductRepository productRepo,
                                     PasswordEncoder encoder) {
        return args -> {
            // ── Sample Users ─────────────────────────────
            if (userRepo.count() == 0) {
                userRepo.save(new User("admin",  encoder.encode("Admin123!"), "admin@shop.com",  "ROLE_ADMIN"));
                userRepo.save(new User("seller", encoder.encode("Seller123!"), "seller@shop.com", "ROLE_SELLER"));
                userRepo.save(new User("shopper", encoder.encode("Shopper123!"), "user@shop.com",  "ROLE_USER"));
                System.out.println("✔ Seeded 3 sample users");
            }

            // ── Sample Products ──────────────────────────
            if (productRepo.count() == 0) {
                productRepo.save(new Product("Wireless Headphones", "Premium over-ear headphones with 40h battery", 49.99, 50));
                productRepo.save(new Product("Mechanical Keyboard", "TKL layout, RGB backlight, Blue switches", 89.99, 30));
                productRepo.save(new Product("USB-C Hub 7-in-1",   "HDMI 4K, 3× USB-A, SD card reader",          34.99, 100));
                productRepo.save(new Product("Laptop Stand",        "Aluminium, adjustable height 15-25 cm",      24.99, 75));
                System.out.println("✔ Seeded 4 sample products");
            }
        };
    }
}
