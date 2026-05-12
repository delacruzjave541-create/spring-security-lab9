package com.ecommerce.service;

import com.ecommerce.dto.CreateProductDto;
import com.ecommerce.dto.ProductListingDto;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Product business logic — CRUD operations.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Returns a concise listing (no reviews, no extra fields). */
    public List<ProductListingDto> getAllProducts() {
        return productRepository.findAll().stream()
            .map(p -> new ProductListingDto(p.getId(), p.getName(), p.getPrice(), p.getStock()))
            .toList();
    }

    /** Returns the full product for a detail page. */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    /** Admin-only: create a product. Input already validated by @Valid in the controller. */
    public Product createProduct(CreateProductDto dto) {
        Product product = new Product(dto.name(), dto.description(), dto.price(), dto.stock());
        return productRepository.save(product);
    }

    /** Admin-only: delete a product by ID. */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }
}
