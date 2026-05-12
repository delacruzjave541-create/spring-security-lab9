package com.ecommerce.controller;

import com.ecommerce.dto.CreateProductDto;
import com.ecommerce.dto.ProductListingDto;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Product REST controller.
 *
 * Endpoint security summary:
 *  GET  /api/v1/products          → public (configured in SecurityConfig)
 *  GET  /api/v1/products/{id}     → public
 *  POST /api/v1/products          → ADMIN only (@PreAuthorize)
 *  DELETE /api/v1/products/{id}   → ADMIN only (@PreAuthorize)
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/v1/products
     * Returns a concise listing (id, name, price, stock) — public.
     */
    @GetMapping
    public ResponseEntity<List<ProductListingDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * GET /api/v1/products/{id}
     * Full product detail — public.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    /**
     * POST /api/v1/products
     * Create a product. Admin only.
     * @Valid ensures CreateProductDto constraints are checked first.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody CreateProductDto dto) {
        Product created = productService.createProduct(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * DELETE /api/v1/products/{id}
     * Delete a product. Admin only.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }
}
