package com.bms.controller;

import com.bms.dto.DashboardDto;
import com.bms.security.JwtUtil;
import com.bms.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * =============================================
 * Dashboard Controller - Business Analytics API
 * =============================================
 * 
 * PROTECTED endpoint (JWT required):
 * - GET /api/dashboard → All business metrics in one call
 * 
 * Returns: total sales, orders, employees, products, low stock alerts.
 * Single endpoint reduces frontend round-trips.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Business analytics and metrics")
public class DashboardController {

    private final DashboardService dashboardService;
    private final JwtUtil jwtUtil;

    /** GET aggregated dashboard metrics */
    @GetMapping
    @Operation(summary = "Get dashboard analytics")
    public ResponseEntity<DashboardDto> getDashboard(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        return ResponseEntity.ok(dashboardService.getDashboard(companyId));
    }
}
