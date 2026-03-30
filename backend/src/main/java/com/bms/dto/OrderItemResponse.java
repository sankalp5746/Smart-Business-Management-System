package com.bms.dto;

import lombok.*;
import java.math.BigDecimal;

/**
 * Order Item Response — line item details in an order
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItemResponse {
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}
