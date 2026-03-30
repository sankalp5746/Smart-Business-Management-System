package com.bms.service;

import com.bms.dto.EmployeeDto;
import com.bms.exception.*;
import com.bms.model.*;
import com.bms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * =============================================
 * Employee Service - Workforce Management
 * =============================================
 * 
 * CRUD operations for employees, scoped to a company.
 * 
 * KEY FEATURES:
 * - All queries filter by companyId (multi-tenant)
 * - Soft delete via active/inactive toggle
 * - Role assignment (ADMIN/EMPLOYEE)
 * - Pagination support for large workforces
 * - Search by name
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    /** Get all employees for a company with pagination */
    public Page<EmployeeDto> getEmployees(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        return employeeRepository.findByCompanyId(companyId, pageable)
                .map(this::toDto);
    }

    /** Get all employees (no pagination) */
    public List<EmployeeDto> getAllEmployees(Long companyId) {
        return employeeRepository.findByCompanyId(companyId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Add new employee to a company */
    public EmployeeDto addEmployee(Long companyId, EmployeeDto dto) {
        Employee employee = Employee.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .role(Role.valueOf(dto.getRole().toUpperCase()))
                .active(true)
                .companyId(companyId)
                .build();
        employee = employeeRepository.save(employee);
        return toDto(employee);
    }

    /** Update employee details */
    public EmployeeDto updateEmployee(Long id, Long companyId, EmployeeDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));

        // Multi-tenant check: ensure employee belongs to caller's company
        if (!employee.getCompanyId().equals(companyId)) {
            throw new BadRequestException("Employee does not belong to your company");
        }

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setRole(Role.valueOf(dto.getRole().toUpperCase()));
        employee = employeeRepository.save(employee);
        return toDto(employee);
    }

    /** 
     * SOFT DELETE: Deactivate employee instead of hard delete.
     * Preserves audit trail and order history.
     */
    public EmployeeDto toggleActive(Long id, Long companyId) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));

        if (!employee.getCompanyId().equals(companyId)) {
            throw new BadRequestException("Employee does not belong to your company");
        }

        employee.setActive(!employee.isActive());
        employee = employeeRepository.save(employee);
        return toDto(employee);
    }

    /** Search employees by name */
    public List<EmployeeDto> searchEmployees(Long companyId, String query) {
        return employeeRepository.findByCompanyIdAndNameContainingIgnoreCase(companyId, query)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Convert Entity → DTO */
    private EmployeeDto toDto(Employee e) {
        return EmployeeDto.builder()
                .id(e.getId())
                .name(e.getName())
                .email(e.getEmail())
                .role(e.getRole().name())
                .active(e.isActive())
                .build();
    }
}
