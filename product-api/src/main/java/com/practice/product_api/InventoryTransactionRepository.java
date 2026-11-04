package com.practice.product_api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    
} 