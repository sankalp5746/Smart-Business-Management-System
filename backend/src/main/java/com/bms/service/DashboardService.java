package com.bms.service;

import com.bms.dto.*;
import com.bms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * =============================================
 * Dashboard Service - Business Analytics
 * =============================================
 * 
 * Aggregates key business metrics into a single response:
 * - Total revenue (sum of all order totals)
 * - Total order count
 * - Active employee count
 * - Total product count
 * - Low stock product alerts
 * 
 * All metrics are scoped to a company (multi-tenant).
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    /** 
     * Get all dashboard metrics in a single API call.
     * This reduces frontend round-trips — one call instead of 5.
     */
    public DashboardDto getDashboard(Long companyId) {
        return DashboardDto.builder()
                .totalSales(orderRepository.getTotalSalesByCompanyId(companyId))
                .totalOrders(orderRepository.countByCompanyId(companyId))
                .totalEmployees(employeeRepository.countByCompanyIdAndActiveTrue(companyId))
                .totalProducts(productRepository.countByCompanyId(companyId))
                .lowStockProducts(productService.getLowStockProducts(companyId))
                .build();
    }
}
