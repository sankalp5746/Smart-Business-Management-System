package com.bms.service;

import com.bms.dto.CompanyDto;
import com.bms.exception.ResourceNotFoundException;
import com.bms.model.Company;
import com.bms.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * =============================================
 * Company Service - Organization Management
 * =============================================
 * 
 * Manages company/organization CRUD.
 * Company is the multi-tenant root — all data
 * belongs to a company.
 */
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    /** Get company by ID */
    public CompanyDto getCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + companyId));

        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .industry(company.getIndustry())
                .build();
    }

    /** Update company details */
    public CompanyDto updateCompany(Long companyId, CompanyDto dto) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + companyId));

        company.setName(dto.getName());
        company.setIndustry(dto.getIndustry());
        company = companyRepository.save(company);

        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .industry(company.getIndustry())
                .build();
    }
}
