package com.ecommerce.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for order data.
 * Hides internal entity relationships from the API consumer.
 */
public record OrderResponseDto(
    Long          id,
    String        username,
    String        productName,
    int           quantity,
    double        totalPrice,
    String        status,
    LocalDateTime createdAt
) {}
