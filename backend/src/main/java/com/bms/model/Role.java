package com.bms.model;

/**
 * =============================================
 * Role Enum - Defines user roles for RBAC
 * =============================================
 * 
 * Used for role-based access control:
 * - ADMIN: Full access to company resources
 * - EMPLOYEE: Limited access based on assignment
 */
public enum Role {
    ADMIN,
    EMPLOYEE
}
