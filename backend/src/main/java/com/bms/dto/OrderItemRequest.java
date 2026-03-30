package com.bms.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Order Item Request — specifies product and quantity for an order
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItemRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
