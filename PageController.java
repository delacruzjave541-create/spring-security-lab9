package com.ecommerce.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the Thymeleaf HTML pages (non-API routes).
 */
@Controller
public class PageController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";   // → templates/login.html
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register"; // → templates/register.html
    }

    @GetMapping("/shop")
    public String shopPage() {
        return "shop";    // → templates/shop.html
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";   // → templates/admin.html
    }
}
