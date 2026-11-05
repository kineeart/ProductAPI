package com.practice.product_api;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
public List<InventoryTransaction> findByProduct_IdOrderByCreatedAtDesc(Long productId);
    
} 