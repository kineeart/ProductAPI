package com.practice.product_api;

import java.time.LocalDateTime;

public class InventoryTransactionResponse {
    
    private Long id;
    private Long productId; 
    private TransactionType type;
    private Integer quantity;
    private Integer quantityBefore;
    private Integer quantityAfter;
    private Long performedBy;
    private String reason;
    private LocalDateTime createdAt;

    public InventoryTransactionResponse() {
    }

public InventoryTransactionResponse(InventoryTransaction transaction) {
    this.id = transaction.getId();
    this.productId = transaction.getProduct() != null 
        ? transaction.getProduct().getId() 
        : null;
    this.type = transaction.getType();
    this.quantity = transaction.getQuantity();
    this.quantityBefore = transaction.getQuantityBefore();
    this.quantityAfter = transaction.getQuantityAfter();
    this.performedBy = transaction.getPerformedBy();
    this.reason = transaction.getReason();
    this.createdAt = transaction.getCreatedAt();
}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Integer getQuantityBefore() { return quantityBefore; }
    public void setQuantityBefore(Integer quantityBefore) { this.quantityBefore = quantityBefore; }

    public Integer getQuantityAfter() { return quantityAfter; }
    public void setQuantityAfter(Integer quantityAfter) { this.quantityAfter = quantityAfter; }

    public Long getPerformedBy() { return performedBy; }
    public void setPerformedBy(Long performedBy) { this.performedBy = performedBy; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}