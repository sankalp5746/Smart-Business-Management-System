package com.bms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * =============================================
 * User Entity - Authentication & Authorization
 * =============================================
 * 
 * Represents a registered user in the system.
 * Each user belongs to a company (multi-tenant).
 * Roles: ADMIN (full access) or EMPLOYEE (limited).
 * 
 * KEY RELATIONSHIPS:
 * - User → Company (Many-to-One)
 * - Used by JWT auth for login/register
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the user */
    @Column(nullable = false)
    private String name;

    /** Email used for login - must be unique */
    @Column(nullable = false, unique = true)
    private String email;

    /** BCrypt-hashed password */
    @Column(nullable = false)
    private String password;

    /** Role for RBAC: ADMIN or EMPLOYEE */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** 
     * Company this user belongs to (multi-tenant key).
     * All data access is scoped to this companyId.
     */
    @Column(name = "company_id")
    private Long companyId;

    /** Timestamp of account creation */
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
