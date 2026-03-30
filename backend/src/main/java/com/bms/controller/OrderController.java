package com.bms.controller;

import com.bms.dto.*;
import com.bms.model.User;
import com.bms.repository.UserRepository;
import com.bms.security.JwtUtil;
import com.bms.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * =============================================
 * Order Controller - Sales & Order Management API
 * =============================================
 * 
 * PROTECTED endpoints (JWT required):
 * - POST /api/orders       → Create order (reduces inventory)
 * - GET  /api/orders       → List all orders
 * - GET  /api/orders/paged → Paginated order list
 * 
 * BUSINESS LOGIC (handled by OrderService):
 * - Auto-calculates total from product prices × quantities
 * - Validates stock availability before placing order
 * - Reduces inventory for each ordered product
 * - All within a single transaction for consistency
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management operations")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    /** 
     * CREATE ORDER — the most complex endpoint.
     * See OrderService.createOrder() for full business logic.
     */
    @PostMapping
    @Operation(summary = "Create new order")
    public ResponseEntity<OrderResponse> createOrder(
            HttpServletRequest request,
            @Valid @RequestBody OrderRequest orderRequest) {
        Long companyId = extractCompanyId(request);
        String email = jwtUtil.extractEmail(extractToken(request));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(orderService.createOrder(companyId, user.getId(), orderRequest));
    }

    /** GET all orders for this company */
    @GetMapping
    @Operation(summary = "Get all orders")
    public ResponseEntity<List<OrderResponse>> getOrders(HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(orderService.getOrders(companyId));
    }

    /** PAGINATED order list */
    @GetMapping("/paged")
    @Operation(summary = "Get paginated orders")
    public ResponseEntity<Page<OrderResponse>> getOrdersPaged(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(orderService.getOrdersPaginated(companyId, page, size));
    }

    private Long extractCompanyId(HttpServletRequest request) {
        return jwtUtil.extractCompanyId(extractToken(request));
    }

    private String extractToken(HttpServletRequest request) {
        return request.getHeader("Authorization").substring(7);
    }
}
