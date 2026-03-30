package com.bms.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * =============================================
 * Order DTOs — Request/Response for Orders
 * =============================================
 */

// --- Create Order Request ---
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequest {

    /** List of order line items */
    @NotNull(message = "Order must contain items")
    @Size(min = 1, message = "Order must contain at least one item")
    private List<OrderItemRequest> items;
}
