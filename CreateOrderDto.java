package com.ecommerce.dto;

import jakarta.validation.constraints.*;

/**
 * DTO for placing an order.
 * Authenticated users only.
 */
public record CreateOrderDto(

    @NotNull(message = "Product ID is required")
    Long productId,

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be at least 1")
    Integer quantity

) {}
