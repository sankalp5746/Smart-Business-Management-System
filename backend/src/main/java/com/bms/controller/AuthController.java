package com.bms.controller;

import com.bms.dto.*;
import com.bms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * =============================================
 * Auth Controller - Login & Registration API
 * =============================================
 * 
 * PUBLIC endpoints (no JWT required):
 * - POST /api/auth/register → Create account + company
 * - POST /api/auth/login    → Authenticate & get JWT
 * 
 * INTERVIEW TIP: These endpoints are whitelisted
 * in SecurityConfig.java via .requestMatchers("/api/auth/**").permitAll()
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register and login endpoints")
public class AuthController {

    private final AuthService authService;

    /**
     * REGISTER — Creates user account + company.
     * Returns JWT token for immediate login.
     */
    @PostMapping("/register")
    @Operation(summary = "Register new user with company")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * LOGIN — Authenticate with email + password.
     * Returns JWT token for subsequent API calls.
     */
    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
