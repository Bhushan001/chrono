package com.chrono.user.controller;

import com.chrono.user.dto.CreateUserRequest;
import com.chrono.user.dto.UpdateUserRequest;
import com.chrono.user.dto.UserDto;
import com.chrono.user.service.UserService;
import com.chrono.commons.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

/**
 * User Controller
 * 
 * REST endpoints for user management operations.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * Create a new user
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating user: {}", request.getUsername());
        
        UserDto createdUser = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdUser, "User created successfully"));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        Optional<UserDto> user = userService.getUserById(id);
        
        if (user.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(user.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound("User not found"));
        }
    }

    /**
     * Find user by username or email (for Auth Service)
     */
    @GetMapping("/find")
    public ResponseEntity<ApiResponse<UserDto>> findByUsernameOrEmail(@RequestParam String usernameOrEmail) {
        Optional<UserDto> user = userService.findByUsernameOrEmail(usernameOrEmail);
        
        if (user.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(user.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound("User not found"));
        }
    }

    /**
     * Get all users with pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserDto>>> getAllUsers(Pageable pageable) {
        Page<UserDto> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Get users by tenant with pagination
     */
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getUsersByTenant(
            @PathVariable String tenantId, 
            Pageable pageable) {
        Page<UserDto> users = userService.getUsersByTenant(tenantId, pageable);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Update user
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateUserRequest request) {
        UserDto updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "User updated successfully"));
    }

    /**
     * Delete user (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }

    /**
     * Check if username exists for tenant (for Auth Service)
     */
    @GetMapping("/exists/username")
    public ResponseEntity<ApiResponse<Boolean>> existsByUsername(
            @RequestParam String username, 
            @RequestParam String tenantId) {
        boolean exists = userService.existsByUsername(username, tenantId);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }

    /**
     * Check if email exists for tenant (for Auth Service)
     */
    @GetMapping("/exists/email")
    public ResponseEntity<ApiResponse<Boolean>> existsByEmail(
            @RequestParam String email, 
            @RequestParam String tenantId) {
        boolean exists = userService.existsByEmail(email, tenantId);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }

    /**
     * Update user last login (for Auth Service)
     */
    @PutMapping("/{userId}/last-login")
    public ResponseEntity<ApiResponse<Void>> updateLastLogin(@PathVariable Long userId) {
        userService.updateLastLogin(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Last login updated"));
    }

    /**
     * Update failed login attempts (for Auth Service)
     */
    @PutMapping("/{userId}/failed-attempts")
    public ResponseEntity<ApiResponse<Void>> updateFailedLoginAttempts(
            @PathVariable Long userId, 
            @RequestParam Integer attempts) {
        userService.updateFailedLoginAttempts(userId, attempts);
        return ResponseEntity.ok(ApiResponse.success(null, "Failed login attempts updated"));
    }

    /**
     * Lock user account (for Auth Service)
     */
    @PutMapping("/{userId}/lock")
    public ResponseEntity<ApiResponse<Void>> lockAccount(@PathVariable Long userId) {
        userService.lockAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Account locked"));
    }

    /**
     * Unlock user account (for Auth Service)
     */
    @PutMapping("/{userId}/unlock")
    public ResponseEntity<ApiResponse<Void>> unlockAccount(@PathVariable Long userId) {
        userService.unlockAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Account unlocked"));
    }

    /**
     * Enable/Disable user
     */
    @PutMapping("/{userId}/enabled")
    public ResponseEntity<ApiResponse<Void>> setUserEnabled(
            @PathVariable Long userId, 
            @RequestParam boolean enabled) {
        userService.setUserEnabled(userId, enabled);
        return ResponseEntity.ok(ApiResponse.success(null, 
                "User " + (enabled ? "enabled" : "disabled")));
    }

    /**
     * Verify user email
     */
    @PutMapping("/{userId}/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@PathVariable Long userId) {
        userService.verifyEmail(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Email verified"));
    }

    /**
     * Verify user phone
     */
    @PutMapping("/{userId}/verify-phone")
    public ResponseEntity<ApiResponse<Void>> verifyPhone(@PathVariable Long userId) {
        userService.verifyPhone(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Phone verified"));
    }
}

