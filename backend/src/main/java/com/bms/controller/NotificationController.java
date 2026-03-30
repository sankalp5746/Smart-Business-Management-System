package com.bms.controller;

import com.bms.dto.ProductDto;
import com.bms.security.JwtUtil;
import com.bms.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =============================================
 * Notification Controller - Alert System API
 * =============================================
 * 
 * Provides notification data:
 * - Low stock warnings
 * - Can be extended for order confirmations, etc.
 * 
 * INTERVIEW TIP: This is a simple polling-based approach.
 * For real-time, you'd use WebSockets or SSE.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Alert and notification system")
public class NotificationController {

    private final ProductService productService;
    private final JwtUtil jwtUtil;

    /** GET all notifications — currently focuses on low stock alerts */
    @GetMapping
    @Operation(summary = "Get all notifications")
    public ResponseEntity<Map<String, Object>> getNotifications(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);

        List<ProductDto> lowStock = productService.getLowStockProducts(companyId);

        Map<String, Object> notifications = new HashMap<>();
        notifications.put("lowStockCount", lowStock.size());
        notifications.put("lowStockProducts", lowStock);
        notifications.put("hasAlerts", !lowStock.isEmpty());

        return ResponseEntity.ok(notifications);
    }
}
