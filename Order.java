package com.ecommerce.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Order entity — represents a purchase made by a user.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The user who placed this order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The product being ordered
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private double totalPrice;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private String status = "PENDING";

    // ── Constructors ──────────────────────────────────────

    public Order() {}

    public Order(User user, Product product, int quantity, double totalPrice) {
        this.user       = user;
        this.product    = product;
        this.quantity   = quantity;
        this.totalPrice = totalPrice;
    }

    // ── Getters & Setters ────────────────────────────────

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public User getUser()                      { return user; }
    public void setUser(User user)             { this.user = user; }
    public Product getProduct()                { return product; }
    public void setProduct(Product product)    { this.product = product; }
    public int getQuantity()                   { return quantity; }
    public void setQuantity(int quantity)      { this.quantity = quantity; }
    public double getTotalPrice()              { return totalPrice; }
    public void setTotalPrice(double t)        { this.totalPrice = t; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public String getStatus()                  { return status; }
    public void setStatus(String status)       { this.status = status; }
}
