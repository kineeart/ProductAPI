package com.practice.product_api;

import java.time.LocalDateTime;

import jakarta.persistence.Index;
import jakarta.persistence.Table;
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
@Entity 
@Table (name ="inventory_transactions",
     indexes = {
        @Index(
            name = "idx_transaction_product_created",
            columnList = "product_id, created_at"
        )
    }
)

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
   public Long getId() {
        return id;
    }

    public Product getProduct() { 
        return product;
    }

    public TransactionType getType() {
        return type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Integer getQuantityBefore() {
        return quantityBefore;
    }

    public Integer getQuantityAfter() {
        return quantityAfter;
    }

    public Long getPerformedBy() {
        return performedBy;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
