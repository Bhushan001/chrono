package com.chrono.auth.client;

import com.chrono.auth.dto.CreateUserRequest;
import com.chrono.auth.dto.UserDto;
import com.chrono.commons.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Feign client for User Service
 */
@FeignClient(name = "user-service", url = "${services.user-service.url:http://localhost:8082}")
public interface UserServiceClient {

    /**
     * Find user by username or email
     */
    @GetMapping("/api/users/find")
    ResponseEntity<ApiResponse<UserDto>> findByUsernameOrEmail(@RequestParam String usernameOrEmail);

    /**
     * Check if username exists
     */
    @GetMapping("/api/users/exists/username")
    ResponseEntity<ApiResponse<Boolean>> existsByUsername(@RequestParam String username, @RequestParam String tenantId);

    /**
     * Check if email exists
     */
    @GetMapping("/api/users/exists/email")
    ResponseEntity<ApiResponse<Boolean>> existsByEmail(@RequestParam String email, @RequestParam String tenantId);

    /**
     * Create a new user
     */
    @PostMapping("/api/users")
    ResponseEntity<ApiResponse<UserDto>> createUser(@RequestBody CreateUserRequest request);

    /**
     * Update user last login
     */
    @PutMapping("/api/users/{userId}/last-login")
    ResponseEntity<ApiResponse<Void>> updateLastLogin(@PathVariable Long userId);

    /**
     * Update failed login attempts
     */
    @PutMapping("/api/users/{userId}/failed-attempts")
    ResponseEntity<ApiResponse<Void>> updateFailedLoginAttempts(@PathVariable Long userId, @RequestParam Integer attempts);

    /**
     * Lock user account
     */
    @PutMapping("/api/users/{userId}/lock")
    ResponseEntity<ApiResponse<Void>> lockAccount(@PathVariable Long userId);

    /**
     * Unlock user account
     */
    @PutMapping("/api/users/{userId}/unlock")
    ResponseEntity<ApiResponse<Void>> unlockAccount(@PathVariable Long userId);
}
