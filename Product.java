package com.ecommerce.entity;

import jakarta.persistence.*;

/**
 * Product entity — represents items in the e-commerce catalogue.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false)
    private int stock;

    // ── Constructors ──────────────────────────────────────

    public Product() {}

    public Product(String name, String description, double price, int stock) {
        this.name        = name;
        this.description = description;
        this.price       = price;
        this.stock       = stock;
    }

    // ── Getters & Setters ────────────────────────────────

    public Long getId()                      { return id; }
    public void setId(Long id)               { this.id = id; }
    public String getName()                  { return name; }
    public void setName(String name)         { this.name = name; }
    public String getDescription()           { return description; }
    public void setDescription(String d)     { this.description = d; }
    public double getPrice()                 { return price; }
    public void setPrice(double price)       { this.price = price; }
    public int getStock()                    { return stock; }
    public void setStock(int stock)          { this.stock = stock; }
}
