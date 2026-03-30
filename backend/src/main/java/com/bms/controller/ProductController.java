package com.bms.controller;

import com.bms.dto.ProductDto;
import com.bms.security.JwtUtil;
import com.bms.service.ProductService;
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
 * Product Controller - Inventory Management API
 * =============================================
 * 
 * PROTECTED endpoints (JWT required):
 * - GET    /api/products          → Paginated product list
 * - GET    /api/products/all      → All products (for order form)
 * - POST   /api/products          → Add product
 * - PUT    /api/products/{id}     → Update product
 * - DELETE /api/products/{id}     → Delete product
 * - GET    /api/products/low-stock → Low stock alert list
 * - GET    /api/products/search   → Search by name
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Inventory management operations")
public class ProductController {

    private final ProductService productService;
    private final JwtUtil jwtUtil;

    /** PAGINATED product list */
    @GetMapping
    @Operation(summary = "Get paginated product list")
    public ResponseEntity<Page<ProductDto>> getProducts(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.getProducts(companyId, page, size));
    }

    /** ALL products — used by order creation form */
    @GetMapping("/all")
    @Operation(summary = "Get all products")
    public ResponseEntity<List<ProductDto>> getAllProducts(HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.getAllProducts(companyId));
    }

    /** ADD new product to inventory */
    @PostMapping
    @Operation(summary = "Add new product")
    public ResponseEntity<ProductDto> addProduct(
            HttpServletRequest request,
            @Valid @RequestBody ProductDto dto) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.addProduct(companyId, dto));
    }

    /** UPDATE product details */
    @PutMapping("/{id}")
    @Operation(summary = "Update product")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            HttpServletRequest request,
            @Valid @RequestBody ProductDto dto) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.updateProduct(id, companyId, dto));
    }

    /** DELETE product */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        productService.deleteProduct(id, companyId);
        return ResponseEntity.noContent().build();
    }

    /** LOW STOCK ALERT — products below threshold */
    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products")
    public ResponseEntity<List<ProductDto>> getLowStockProducts(HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.getLowStockProducts(companyId));
    }

    /** SEARCH products by name */
    @GetMapping("/search")
    @Operation(summary = "Search products by name")
    public ResponseEntity<List<ProductDto>> searchProducts(
            HttpServletRequest request,
            @RequestParam String query) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(productService.searchProducts(companyId, query));
    }

    private Long extractCompanyId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractCompanyId(token);
    }
}
