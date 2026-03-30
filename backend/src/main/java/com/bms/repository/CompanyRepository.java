package com.bms.repository;

import com.bms.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * =============================================
 * Company Repository - Data Access Layer
 * =============================================
 */
public interface CompanyRepository extends JpaRepository<Company, Long> {

    /** Find company by creator — used during registration flow */
    Optional<Company> findByCreatedBy(Long userId);
}
