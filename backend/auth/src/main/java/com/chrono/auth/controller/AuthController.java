package com.chrono.auth.controller;

import com.chrono.auth.dto.AuthResponse;
import com.chrono.auth.dto.LoginRequest;
import com.chrono.auth.dto.RegisterRequest;
import com.chrono.auth.service.AuthService;
import com.chrono.commons.base.BaseController;
import com.chrono.commons.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * 
 * Handles authentication and authorization endpoints.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController extends BaseController {

    private final AuthService authService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request received for user: {}", request.getUsername());
        
        AuthResponse response = authService.register(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("User registered successfully")
                        .data(response)
                        .build());
    }

    /**
     * Authenticate user and return JWT tokens
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request received for user: {}", request.getUsernameOrEmail());
        
        AuthResponse response = authService.login(request);
        
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Login successful")
                .data(response)
                .build());
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestParam String refreshToken) {
        log.info("Token refresh request received");
        
        AuthResponse response = authService.refreshToken(refreshToken);
        
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Token refreshed successfully")
                .data(response)
                .build());
    }

    /**
     * Logout user
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestParam String refreshToken) {
        log.info("Logout request received");
        
        authService.logout(refreshToken);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Logout successful")
                .build());
    }

    /**
     * Validate JWT token
     */
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestParam String token) {
        log.info("Token validation request received");
        
        boolean isValid = authService.validateToken(token);
        
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
                .success(true)
                .message(isValid ? "Token is valid" : "Token is invalid")
                .data(isValid)
                .build());
    }

    /**
     * Change user password
     */
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('TENANT_USER') or hasRole('TENANT_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestParam Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        log.info("Password change request received for user: {}", userId);
        
        authService.changePassword(userId, oldPassword, newPassword);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password changed successfully")
                .build());
    }

    /**
     * Reset user password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestParam String email) {
        log.info("Password reset request received for email: {}", email);
        
        authService.resetPassword(email);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password reset email sent")
                .build());
    }

    /**
     * Lock user account (Admin only)
     */
    @PostMapping("/lock-account")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> lockAccount(@RequestParam Long userId) {
        log.info("Account lock request received for user: {}", userId);
        
        authService.lockAccount(userId);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Account locked successfully")
                .build());
    }

    /**
     * Unlock user account (Admin only)
     */
    @PostMapping("/unlock-account")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unlockAccount(@RequestParam Long userId) {
        log.info("Account unlock request received for user: {}", userId);
        
        authService.unlockAccount(userId);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Account unlocked successfully")
                .build());
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Auth service is healthy")
                .data("OK")
                .build());
    }
}
