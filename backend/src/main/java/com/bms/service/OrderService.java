package com.bms.service;

import com.bms.dto.*;
import com.bms.exception.*;
import com.bms.model.*;
import com.bms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * =============================================
 * Order Service - Sales & Order Management
 * =============================================
 * 
 * The most complex service — demonstrates real backend logic:
 * 
 * CREATE ORDER FLOW:
 * 1. Validate all products exist and have sufficient stock
 * 2. Snapshot each product's current price
 * 3. Calculate total = Σ(price × quantity)
 * 4. REDUCE INVENTORY for each product
 * 5. Persist order + items in a single transaction
 * 
 * INTERVIEW TIP: @Transactional ensures atomicity —
 * if any step fails, all changes are rolled back.
 * This prevents inventory inconsistencies.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * CREATE ORDER — The core business logic
     * 
     * @param companyId  Multi-tenant scope
     * @param userId     Creator's ID
     * @param request    List of products + quantities
     * @return Created order with calculated totals
     */
    @Transactional
    public OrderResponse createOrder(Long companyId, Long userId, OrderRequest request) {
        Order order = Order.builder()
                .companyId(companyId)
                .createdBy(userId)
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            // Step 1: Find product and validate ownership
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + itemReq.getProductId()));

            if (!product.getCompanyId().equals(companyId)) {
                throw new BadRequestException("Product does not belong to your company");
            }

            // Step 2: Check stock availability
            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for " + product.getName() +
                        ". Available: " + product.getQuantity() +
                        ", Requested: " + itemReq.getQuantity()
                );
            }

            // Step 3: REDUCE INVENTORY (critical business logic)
            product.setQuantity(product.getQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // Step 4: Create order item with PRICE SNAPSHOT
            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(itemTotal);
        }

        // Step 5: Set calculated total and persist
        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        return toResponse(order);
    }

    /** Get all orders for a company */
    public List<OrderResponse> getOrders(Long companyId) {
        return orderRepository.findByCompanyIdOrderByOrderDateDesc(companyId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    /** Paginated order list */
    public Page<OrderResponse> getOrdersPaginated(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderDate"));
        return orderRepository.findByCompanyId(companyId, pageable)
                .map(this::toResponse);
    }

    /** Convert Order entity → OrderResponse DTO */
    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .items(items)
                .build();
    }
}
