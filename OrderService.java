package com.ecommerce.service;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Order business logic.
 */
@Service
public class OrderService {

    private final OrderRepository   orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository    userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository   = orderRepository;
        this.productRepository = productRepository;
        this.userRepository    = userRepository;
    }

    /**
     * Place an order for the authenticated user.
     * Checks stock availability, deducts stock, and persists the order.
     *
     * @param dto      validated order data
     * @param username from the current security context
     */
    @Transactional
    public OrderResponseDto placeOrder(CreateOrderDto dto, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        Product product = productRepository.findById(dto.productId())
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + dto.productId()));

        if (product.getStock() < dto.quantity()) {
            throw new IllegalStateException(
                "Insufficient stock. Available: " + product.getStock()
            );
        }

        // Deduct stock
        product.setStock(product.getStock() - dto.quantity());
        productRepository.save(product);

        // Persist order
        double total = product.getPrice() * dto.quantity();
        Order order  = new Order(user, product, dto.quantity(), total);
        orderRepository.save(order);

        return toDto(order);
    }

    /** Retrieve all orders for the authenticated user. */
    public List<OrderResponseDto> getMyOrders(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return orderRepository.findByUser(user).stream()
            .map(this::toDto)
            .toList();
    }

    /** Admin: retrieve all orders in the system. */
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(this::toDto)
            .toList();
    }

    // Map Order → response DTO (avoids exposing entity relationships)
    private OrderResponseDto toDto(Order o) {
        return new OrderResponseDto(
            o.getId(),
            o.getUser().getUsername(),
            o.getProduct().getName(),
            o.getQuantity(),
            o.getTotalPrice(),
            o.getStatus(),
            o.getCreatedAt()
        );
    }
}
