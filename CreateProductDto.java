package com.ecommerce.dto;

import jakarta.validation.constraints.*;

/**
 * DTO for creating a new product.
 * Admin-only. Validated before reaching the service layer.
 */
public record CreateProductDto(

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    String name,

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    String description,

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be a positive number")
    Double price,

    @NotNull(message = "Stock quantity is required")
    @PositiveOrZero(message = "Stock cannot be negative")
    Integer stock

) {}
