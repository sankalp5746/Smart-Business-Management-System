package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * =============================================
 * Company Entity - Multi-Tenant Organization
 * =============================================
 * 
 * Represents a business organization in the system.
 * This is the ROOT of multi-tenancy — all data
 * (employees, products, orders) is scoped to a company.
 * 
 * KEY DESIGN:
 * - One backend serves multiple companies
 * - Each user's data is isolated by companyId
 * - createdBy links to the User who created it
 */
@Entity
@Table(name = "companies")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Company/Organization name */
    @Column(nullable = false)
    private String name;

    /** Industry type (e.g., Retail, Manufacturing) */
    private String industry;

    /** User ID of the company creator (owner) */
    @Column(nullable = false)
    private Long createdBy;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
