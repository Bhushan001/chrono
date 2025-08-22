package com.chrono.user.dto;

import com.chrono.commons.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String password; // Only included when needed for authentication
    private String firstName;
    private String lastName;
    private String fullName;
    private UserRole role;
    private boolean enabled;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;
    private LocalDateTime lastLogin;
    private Integer failedLoginAttempts;
    private LocalDateTime accountLockedUntil;
    private String phoneNumber;
    private String profilePictureUrl;
    private String timezone;
    private String language;
    private boolean emailVerified;
    private boolean phoneVerified;
    private String tenantId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

