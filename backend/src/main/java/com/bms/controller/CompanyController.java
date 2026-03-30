package com.bms.controller;

import com.bms.dto.CompanyDto;
import com.bms.security.JwtUtil;
import com.bms.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * =============================================
 * Company Controller - Organization Management API
 * =============================================
 * 
 * PROTECTED endpoints (JWT required):
 * - GET  /api/company    → Get current user's company
 * - PUT  /api/company    → Update company details
 * 
 * Company ID is extracted from JWT token (multi-tenant).
 */
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
@Tag(name = "Company", description = "Organization management")
public class CompanyController {

    private final CompanyService companyService;
    private final JwtUtil jwtUtil;

    /** GET company details — scoped to JWT's companyId */
    @GetMapping
    @Operation(summary = "Get current company details")
    public ResponseEntity<CompanyDto> getCompany(HttpServletRequest request) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(companyService.getCompany(companyId));
    }

    /** UPDATE company — only for authorized users of this company */
    @PutMapping
    @Operation(summary = "Update company details")
    public ResponseEntity<CompanyDto> updateCompany(
            HttpServletRequest request,
            @Valid @RequestBody CompanyDto dto) {
        Long companyId = extractCompanyId(request);
        return ResponseEntity.ok(companyService.updateCompany(companyId, dto));
    }

    /** 
     * Helper: Extract companyId from JWT token.
     * This is how multi-tenancy works — every request
     * is scoped to the company embedded in the JWT.
     */
    private Long extractCompanyId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractCompanyId(token);
    }
}
