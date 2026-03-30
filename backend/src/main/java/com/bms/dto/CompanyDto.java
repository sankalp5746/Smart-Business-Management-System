package com.bms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Company DTO — used for create/update operations
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompanyDto {
    private Long id;

    @NotBlank(message = "Company name is required")
    private String name;

    private String industry;
}
