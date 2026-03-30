package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * =============================================
 * OrderItem Entity - Order Line Items
 * =============================================
 * 
 * Represents a single product line within an order.
 * 
 * KEY DESIGN:
 * - Stores the price AT TIME OF ORDER (snapshot)
 *   so that future price changes don't affect history
 * - Quantity ordered for this specific product
 * - Linked to parent Order via ManyToOne
 */
@Entity
@Table(name = "order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Parent order reference */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** Product being ordered */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /** Product name snapshot (for display without join) */
    @Column(nullable = false)
    private String productName;

    /** Quantity ordered */
    @Column(nullable = false)
    private Integer quantity;

    /** 
     * Price snapshot at time of order.
     * This preserves history even if product price changes later.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}
