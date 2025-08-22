package com.chrono.auth.service;

import com.chrono.auth.dto.AuthResponse;
import com.chrono.auth.dto.LoginRequest;
import com.chrono.auth.dto.RegisterRequest;
import com.chrono.auth.dto.UserDto;

/**
 * Authentication Service Interface
 * 
 * Defines operations for user authentication and authorization.
 */
public interface AuthService {

    /**
     * Register a new user
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticate user and return JWT tokens
     */
    AuthResponse login(LoginRequest request);

    /**
     * Refresh access token using refresh token
     */
    AuthResponse refreshToken(String refreshToken);

    /**
     * Logout user and invalidate tokens
     */
    void logout(String refreshToken);

    /**
     * Validate JWT token
     */
    boolean validateToken(String token);

    /**
     * Get user from JWT token
     */
    UserDto getUserFromToken(String token);

    /**
     * Change user password
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * Reset user password
     */
    void resetPassword(String email);

    /**
     * Lock user account
     */
    void lockAccount(Long userId);

    /**
     * Unlock user account
     */
    void unlockAccount(Long userId);
}
