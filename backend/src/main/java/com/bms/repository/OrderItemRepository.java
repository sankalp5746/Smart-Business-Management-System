package com.bms.repository;

import com.bms.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * =============================================
 * OrderItem Repository - Data Access Layer
 * =============================================
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // Items are managed via Order cascade, 
    // but separate repo available for direct queries if needed
}
