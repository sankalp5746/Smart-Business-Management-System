package com.bms.service;

import com.bms.dto.ProductDto;
import com.bms.exception.*;
import com.bms.model.Product;
import com.bms.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * =============================================
 * Product Service - Inventory Management
 * =============================================
 * 
 * Manages product catalog and stock levels.
 * 
 * KEY FEATURES:
 * - CRUD with multi-tenant scoping
 * - Stock tracking with low-stock alerts
 * - Pagination and search
 * - Stock reduction on order (called by OrderService)
 * 
 * LOW STOCK ALERT LOGIC:
 * Products where quantity <= lowStockThreshold
 * are flagged on the dashboard and notifications.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    /** Get all products for a company with pagination */
    public Page<ProductDto> getProducts(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        return productRepository.findByCompanyId(companyId, pageable)
                .map(this::toDto);
    }

    /** Get all products (no pagination) — used by order form dropdown */
    public List<ProductDto> getAllProducts(Long companyId) {
        return productRepository.findByCompanyId(companyId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Add new product to inventory */
    public ProductDto addProduct(Long companyId, ProductDto dto) {
        Product product = Product.builder()
                .name(dto.getName())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .lowStockThreshold(dto.getLowStockThreshold() != null ? dto.getLowStockThreshold() : 10)
                .companyId(companyId)
                .build();
        product = productRepository.save(product);
        return toDto(product);
    }

    /** Update product details */
    public ProductDto updateProduct(Long id, Long companyId, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));

        if (!product.getCompanyId().equals(companyId)) {
            throw new BadRequestException("Product does not belong to your company");
        }

        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setLowStockThreshold(dto.getLowStockThreshold());
        product = productRepository.save(product);
        return toDto(product);
    }

    /** Delete product */
    public void deleteProduct(Long id, Long companyId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));

        if (!product.getCompanyId().equals(companyId)) {
            throw new BadRequestException("Product does not belong to your company");
        }

        productRepository.delete(product);
    }

    /** 
     * Get products with LOW STOCK — used by dashboard and notifications.
     * Finds products where quantity <= their individual threshold.
     */
    public List<ProductDto> getLowStockProducts(Long companyId) {
        // Gets all products and filters by their individual thresholds
        return productRepository.findByCompanyId(companyId).stream()
                .filter(p -> p.getQuantity() <= p.getLowStockThreshold())
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Search products by name */
    public List<ProductDto> searchProducts(Long companyId, String query) {
        return productRepository.findByCompanyIdAndNameContainingIgnoreCase(companyId, query)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Convert Entity → DTO */
    private ProductDto toDto(Product p) {
        return ProductDto.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .quantity(p.getQuantity())
                .lowStockThreshold(p.getLowStockThreshold())
                .build();
    }
}
