package com.practice.product_api;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
@Entity 
@Table (name ="inventory_transactions")
public class InventoryTransaction {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
     private Long id;

    private Integer quantity;

    private Integer quantityBefore;

    private Integer quantityAfter;

    private Long performedBy;

    private String reason;

    private LocalDateTime createdAt;
    
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name="product_id", nullable = false)
    private Product product;


protected InventoryTransaction() {
}
public InventoryTransaction(
        Product product,
        TransactionType type,
        Integer quantity,
        Integer quantityBefore,
        Integer quantityAfter,
        Long performedBy,
        String reason) {

    this.product = product;
    this.type = type;
    this.quantity = quantity;
    this.quantityBefore = quantityBefore;
    this.quantityAfter = quantityAfter;
    this.performedBy = performedBy;
    this.reason = reason;
}
    @PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
}
}
