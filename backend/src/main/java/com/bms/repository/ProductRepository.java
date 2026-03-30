package com.bms.repository;

import com.bms.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * =============================================
 * Product Repository - Data Access Layer
 * =============================================
 * 
 * Supports inventory management with stock tracking
 * and low-stock alert queries.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Get all products for a company */
    List<Product> findByCompanyId(Long companyId);

    /** Paginated product list */
    Page<Product> findByCompanyId(Long companyId, Pageable pageable);

    /** 
     * LOW STOCK ALERT QUERY
     * Finds products where current quantity is below the threshold.
     * Used by Dashboard and Notification modules.
     */
    List<Product> findByCompanyIdAndQuantityLessThanEqual(Long companyId, Integer threshold);

    /** Search products by name */
    List<Product> findByCompanyIdAndNameContainingIgnoreCase(Long companyId, String name);

    /** Count products in a company */
    long countByCompanyId(Long companyId);
}
