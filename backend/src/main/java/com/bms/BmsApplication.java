package com.bms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =============================================
 * Business Management System - Main Entry Point
 * =============================================
 * 
 * Multi-tenant SaaS application for managing:
 * - Companies & Organizations
 * - Employees & Roles
 * - Product Inventory
 * - Orders & Sales
 * - Dashboard Analytics
 */
@SpringBootApplication
public class BmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(BmsApplication.class, args);
    }
}
