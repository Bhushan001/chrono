package com.chrono.user.service;

import com.chrono.user.dto.CreateUserRequest;
import com.chrono.user.dto.UpdateUserRequest;
import com.chrono.user.dto.UserDto;
import com.chrono.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * User Service Interface
 * 
 * Defines operations for user management.
 */
public interface UserService {

    /**
     * Create a new user
     */
    UserDto createUser(CreateUserRequest request);

    /**
     * Get user by ID
     */
    Optional<UserDto> getUserById(Long id);

    /**
     * Get user by username
     */
    Optional<UserDto> getUserByUsername(String username);

    /**
     * Get user by email
     */
    Optional<UserDto> getUserByEmail(String email);

    /**
     * Find user by username or email
     */
    Optional<UserDto> findByUsernameOrEmail(String usernameOrEmail);

    /**
     * Get all users with pagination
     */
    Page<UserDto> getAllUsers(Pageable pageable);

    /**
     * Get users by tenant with pagination
     */
    Page<UserDto> getUsersByTenant(String tenantId, Pageable pageable);

    /**
     * Update user
     */
    UserDto updateUser(Long id, UpdateUserRequest request);

    /**
     * Delete user (soft delete)
     */
    void deleteUser(Long id);

    /**
     * Check if username exists for tenant
     */
    boolean existsByUsername(String username, String tenantId);

    /**
     * Check if email exists for tenant
     */
    boolean existsByEmail(String email, String tenantId);

    /**
     * Update user last login
     */
    void updateLastLogin(Long userId);

    /**
     * Update failed login attempts
     */
    void updateFailedLoginAttempts(Long userId, Integer attempts);

    /**
     * Lock user account
     */
    void lockAccount(Long userId);

    /**
     * Unlock user account
     */
    void unlockAccount(Long userId);

    /**
     * Enable/Disable user
     */
    void setUserEnabled(Long userId, boolean enabled);

    /**
     * Verify user email
     */
    void verifyEmail(Long userId);

    /**
     * Verify user phone
     */
    void verifyPhone(Long userId);

    /**
     * Convert User entity to UserDto
     */
    UserDto convertToDto(User user);

    /**
     * Convert CreateUserRequest to User entity
     */
    User convertToEntity(CreateUserRequest request);
}

