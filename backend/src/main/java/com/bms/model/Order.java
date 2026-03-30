package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * =============================================
 * Order Entity - Sales & Order Management
 * =============================================
 * 
 * Represents a customer order placed within a company.
 * 
 * KEY FEATURES:
 * - Contains multiple OrderItems (one-to-many)
 * - Total amount auto-calculated from items
 * - Placing an order reduces product inventory
 * - Multi-tenant scoped via companyId
 * 
 * BUSINESS LOGIC (in OrderService):
 * 1. Create order with list of products & quantities
 * 2. Calculate totalAmount = sum(item.price * item.quantity)
 * 3. Reduce each product's stock by ordered quantity
 * 4. Persist order + items in a single transaction
 */
@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** When the order was placed */
    @Column(nullable = false)
    private LocalDateTime orderDate;

    /** 
     * Auto-calculated total: sum of (item price × quantity).
     * BigDecimal for financial precision.
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    /** Multi-tenant key */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    /** User who created this order */
    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    /** 
     * Order line items — CASCADE ensures items are 
     * persisted/deleted with the order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        orderDate = LocalDateTime.now();
    }
}
