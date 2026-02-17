package com.inventra.repository;

import com.inventra.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository interface for User entity
 * Provides database operations for user management
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     * Used during login authentication
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     * Used during forgot password flow
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by reset token
     * Used during password reset validation
     */
    Optional<User> findByResetToken(String resetToken);
    
    /**
     * Check if username already exists
     * Used during user registration
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email already exists
     * Used during user registration
     */
    boolean existsByEmail(String email);
    
    /**
     * Find user by reset token and check if it's not expired
     * Combined query for reset password validation
     */
    Optional<User> findByResetTokenAndResetTokenExpiryAfter(
            String resetToken, 
            LocalDateTime currentTime
    );
}