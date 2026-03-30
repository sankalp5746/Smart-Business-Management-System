package com.bms.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * =============================================
 * JWT Utility - Token Management
 * =============================================
 * 
 * Handles JWT token lifecycle:
 * 1. GENERATION: Create token with user email, role, companyId
 * 2. PARSING: Extract claims from token
 * 3. VALIDATION: Check expiry and signature
 * 
 * INTERVIEW TIP: JWT is stateless — no session storage needed.
 * The token itself carries all auth info (email, role, company).
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /** Get signing key from secret string */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * GENERATE TOKEN
     * Embeds email (subject), role, companyId as claims.
     * These claims are extracted by JwtAuthFilter on each request.
     */
    public String generateToken(String email, String role, Long companyId) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .claim("companyId", companyId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /** Extract email (subject) from token */
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    /** Extract role claim from token */
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    /** Extract companyId claim from token */
    public Long extractCompanyId(String token) {
        return extractAllClaims(token).get("companyId", Long.class);
    }

    /** 
     * VALIDATE TOKEN
     * Checks signature + expiry automatically.
     * Throws JwtException if invalid.
     */
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Parse all claims from token */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
