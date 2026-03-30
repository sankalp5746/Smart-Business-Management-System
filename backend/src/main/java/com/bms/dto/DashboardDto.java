package com.bms.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * =============================================
 * Dashboard DTO - Aggregated Business Analytics
 * =============================================
 * 
 * Contains all dashboard statistics in one response:
 * - Total revenue
 * - Total order count
 * - Active employee count
 * - Product count
 * - Low stock product alerts
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardDto {
    private BigDecimal totalSales;
    private long totalOrders;
    private long totalEmployees;
    private long totalProducts;
    private List<ProductDto> lowStockProducts;
}
