package com.practice.product_api;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
Page<InventoryTransaction> findByProduct_IdAndType(
    Long productId,
    TransactionType type,
    Pageable pageable
);
Page<InventoryTransaction> findByProduct_Id(
    Long productId,
    Pageable pageable
);    
} 