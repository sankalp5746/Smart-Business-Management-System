package com.bms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Employee DTO — used for CRUD operations.
 * Role must be "ADMIN" or "EMPLOYEE".
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeDto {
    private Long id;

    @NotBlank(message = "Employee name is required")
    private String name;

    @NotBlank(message = "Employee email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Role is required")
    private String role;

    private boolean active = true;
}
