package com.bms.controller;

import com.bms.dto.EmployeeDto;
import com.bms.security.JwtUtil;
import com.bms.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * =============================================
 * Employee Controller - Workforce Management API
 * =============================================
 * 
 * PROTECTED endpoints (JWT required):
 * - GET    /api/employees         → List employees (paginated)
 * - GET    /api/employees/all     → List all employees
 * - POST   /api/employees         → Add employee
 * - PUT    /api/employees/{id}    → Update employee
 * - PATCH  /api/employees/{id}/toggle → Activate/Deactivate
 * - GET    /api/employees/search  → Search by name
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management operations")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final JwtUtil jwtUtil;

    /** List employees with PAGINATION support */
    @GetMapping
    @Operation(summary = "Get paginated employee list")
    public ResponseEntity<Page<EmployeeDto>> getEmployees(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.getEmployees(companyId, page, size));
    }

    /** Get ALL employees (no pagination — for dropdowns) */
    @GetMapping("/all")
    @Operation(summary = "Get all employees")
    public ResponseEntity<List<EmployeeDto>> getAllEmployees(HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.getAllEmployees(companyId));
    }

    /** ADD new employee */
    @PostMapping
    @Operation(summary = "Add new employee")
    public ResponseEntity<EmployeeDto> addEmployee(
            HttpServletRequest request,
            @Valid @RequestBody EmployeeDto dto) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.addEmployee(companyId, dto));
    }

    /** UPDATE employee details */
    @PutMapping("/{id}")
    @Operation(summary = "Update employee")
    public ResponseEntity<EmployeeDto> updateEmployee(
            @PathVariable Long id,
            HttpServletRequest request,
            @Valid @RequestBody EmployeeDto dto) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.updateEmployee(id, companyId, dto));
    }

    /** TOGGLE active/inactive status (soft delete) */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle employee active status")
    public ResponseEntity<EmployeeDto> toggleActive(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.toggleActive(id, companyId));
    }

    /** SEARCH employees by name */
    @GetMapping("/search")
    @Operation(summary = "Search employees by name")
    public ResponseEntity<List<EmployeeDto>> searchEmployees(
            HttpServletRequest request,
            @RequestParam String query) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(employeeService.searchEmployees(companyId, query));
    }

    private Long extractCompanyId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractCompanyId(token);
    }
}
