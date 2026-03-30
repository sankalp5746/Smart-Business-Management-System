package com.bms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * =============================================
 * Auth DTOs - Request/Response for Authentication
 * =============================================
 */

// --- Registration Request ---
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    /** Company name — created during registration */
    @NotBlank(message = "Company name is required")
    private String companyName;

    /** Industry of the company (optional) */
    private String industry;
}
