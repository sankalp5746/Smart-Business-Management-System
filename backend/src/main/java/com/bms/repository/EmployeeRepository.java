package com.bms.repository;

import com.bms.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * =============================================
 * Employee Repository - Data Access Layer
 * =============================================
 * 
 * Multi-tenant scoped queries: all queries filter by companyId
 * to ensure data isolation between companies.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** Get all employees for a company (multi-tenant) */
    List<Employee> findByCompanyId(Long companyId);

    /** Paginated employee list for a company */
    Page<Employee> findByCompanyId(Long companyId, Pageable pageable);

    /** Count active employees in a company */
    long countByCompanyIdAndActiveTrue(Long companyId);

    /** Search employees by name within a company */
    List<Employee> findByCompanyIdAndNameContainingIgnoreCase(Long companyId, String name);
}
