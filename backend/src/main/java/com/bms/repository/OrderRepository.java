package com.bms.repository;

import com.bms.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

/**
 * =============================================
 * Order Repository - Data Access Layer
 * =============================================
 * 
 * Supports order management and dashboard aggregations.
 * Custom JPQL queries for sales analytics.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Get all orders for a company */
    List<Order> findByCompanyIdOrderByOrderDateDesc(Long companyId);

    /** Paginated order list */
    Page<Order> findByCompanyId(Long companyId, Pageable pageable);

    /** Count total orders for a company (dashboard) */
    long countByCompanyId(Long companyId);

    /** 
     * DASHBOARD: Calculate total revenue for a company.
     * Uses JPQL aggregate function for performance.
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.companyId = :companyId")
    BigDecimal getTotalSalesByCompanyId(@Param("companyId") Long companyId);
}
