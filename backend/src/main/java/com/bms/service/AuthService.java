package com.bms.service;

import com.bms.dto.*;
import com.bms.exception.BadRequestException;
import com.bms.model.*;
import com.bms.repository.*;
import com.bms.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * =============================================
 * Auth Service - Authentication & Registration
 * =============================================
 * 
 * Handles the complete auth flow:
 * 
 * REGISTER FLOW:
 * 1. Check if email already exists
 * 2. Hash password with BCrypt
 * 3. Create Company (multi-tenant root)
 * 4. Create User linked to Company
 * 5. Generate JWT token
 * 6. Return AuthResponse with token + user info
 * 
 * LOGIN FLOW:
 * 1. Authenticate credentials via AuthenticationManager
 * 2. Load user from DB
 * 3. Generate JWT token
 * 4. Return AuthResponse
 * 
 * INTERVIEW TIP: Transactional ensures atomicity —
 * if user creation fails, company creation is rolled back.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    /**
     * REGISTER — Creates user + company in single transaction.
     * This is where multi-tenancy begins: every new registration
     * creates a new isolated company.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }

        // Step 1: Create User with hashed password
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN) // First user is always ADMIN
                .build();
        user = userRepository.save(user);

        // Step 2: Create Company linked to this user
        Company company = Company.builder()
                .name(request.getCompanyName())
                .industry(request.getIndustry())
                .createdBy(user.getId())
                .build();
        company = companyRepository.save(company);

        // Step 3: Link user to company
        user.setCompanyId(company.getId());
        userRepository.save(user);

        // Step 4: Generate JWT token with embedded claims
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name(),
                company.getId()
        );

        // Return complete auth response
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyId(company.getId())
                .companyName(company.getName())
                .build();
    }

    /**
     * LOGIN — Authenticates user and returns JWT.
     */
    public AuthResponse login(LoginRequest request) {
        // Spring Security handles credential validation
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Load user for response data
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        // Load company name for response
        Company company = companyRepository.findById(user.getCompanyId())
                .orElseThrow(() -> new BadRequestException("Company not found"));

        // Generate JWT
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name(),
                user.getCompanyId()
        );

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyId(user.getCompanyId())
                .companyName(company.getName())
                .build();
    }
}
