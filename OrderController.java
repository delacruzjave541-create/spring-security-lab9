package com.ecommerce.controller;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Order REST controller.
 *
 * Endpoint security summary:
 *  POST /api/v1/orders           → authenticated user (any role)
 *  GET  /api/v1/orders/my        → authenticated user (own orders)
 *  GET  /api/v1/orders/all       → ADMIN only
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * POST /api/v1/orders
     *
     * Place an order for the currently authenticated user.
     * @AuthenticationPrincipal injects the logged-in user from the session.
     * Requires an active JSESSIONID cookie — returns 401 without one.
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponseDto> placeOrder(
            @Valid @RequestBody CreateOrderDto dto,
            @AuthenticationPrincipal UserDetails currentUser) {

        OrderResponseDto order = orderService.placeOrder(dto, currentUser.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * GET /api/v1/orders/my
     * Returns all orders belonging to the authenticated user.
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponseDto>> getMyOrders(
            @AuthenticationPrincipal UserDetails currentUser) {

        return ResponseEntity.ok(orderService.getMyOrders(currentUser.getUsername()));
    }

    /**
     * GET /api/v1/orders/all
     * Admin-only view of all orders in the system.
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
}
