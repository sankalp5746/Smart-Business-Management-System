package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * =============================================
 * Product Entity - Inventory Management
 * =============================================
 * 
 * Represents a product in a company's inventory.
 * 
 * KEY FEATURES:
 * - Stock quantity tracking with low-stock alerts
 * - Price stored as BigDecimal for precision
 * - Multi-tenant scoped via companyId
 * - lowStockThreshold triggers dashboard alerts
 */
@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Product name */
    @Column(nullable = false)
    private String name;

    /** Unit price (BigDecimal for financial precision) */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Current stock quantity */
    @Column(nullable = false)
    private Integer quantity;

    /** 
     * When stock falls below this threshold,
     * a low-stock alert is triggered on the dashboard.
     * Default: 10 units 
     */
    @Column(nullable = false)
    private Integer lowStockThreshold = 10;

    /** Multi-tenant key */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
