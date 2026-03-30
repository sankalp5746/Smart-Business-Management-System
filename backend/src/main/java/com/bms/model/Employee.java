package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * =============================================
 * Employee Entity - Workforce Management
 * =============================================
 * 
 * Represents an employee within a company.
 * 
 * KEY FEATURES:
 * - Linked to a Company (multi-tenant scoped)
 * - Optionally linked to a User account
 * - Supports active/inactive status for soft delete
 * - Role assignment for access control
 */
@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Employee full name */
    @Column(nullable = false)
    private String name;

    /** Employee email */
    @Column(nullable = false)
    private String email;

    /** Role within the company: ADMIN or EMPLOYEE */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** 
     * Soft-delete flag. 
     * Instead of deleting, we deactivate employees 
     * to preserve order/audit history.
     */
    @Column(nullable = false)
    private boolean active = true;

    /** Multi-tenant key — scopes employee to a company */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    /** 
     * Optional link to a User account.
     * Not all employees need login access.
     */
    @Column(name = "user_id")
    private Long userId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
