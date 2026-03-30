package com.bms.repository;

import com.bms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * =============================================
 * User Repository - Data Access Layer
 * =============================================
 * 
 * Provides CRUD + custom queries for User entity.
 * Used primarily by AuthService for login/register.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find user by email for login authentication */
    Optional<User> findByEmail(String email);

    /** Check if email is already registered */
    boolean existsByEmail(String email);
}
