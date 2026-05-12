package com.ecommerce.dto;

/**
 * Concise product listing DTO.
 * Returns only what the listing page needs — avoids over-fetching.
 *
 * Example response:
 * {
 *   "id": 1,
 *   "name": "Wireless Headphones",
 *   "price": 49.99,
 *   "stock": 25
 * }
 */
public record ProductListingDto(
    Long   id,
    String name,
    double price,
    int    stock
) {}
