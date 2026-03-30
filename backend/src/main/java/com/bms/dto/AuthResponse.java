package com.bms.dto;

import lombok.*;

/**
 * Auth Response DTO — returned after login/register.
 * Contains JWT token and user profile info.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String token;
    private Long userId;
    private String name;
    private String email;
    private String role;
    private Long companyId;
    private String companyName;
}
