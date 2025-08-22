package com.chrono.auth.config;

import com.chrono.auth.client.UserServiceClient;
import com.chrono.auth.dto.CreateUserRequest;
import com.chrono.auth.dto.UserDto;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.enums.UserRole;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

/**
 * Test Configuration
 * 
 * Provides test-specific configuration overrides and mocks.
 */
@TestConfiguration
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true",
    "spring.liquibase.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@EnableAutoConfiguration(exclude = {
    org.springframework.cloud.openfeign.FeignAutoConfiguration.class
})
public class TestConfig {

    /**
     * Mock UserServiceClient for testing
     */
    @Bean
    @Primary
    public UserServiceClient mockUserServiceClient() {
        return new UserServiceClient() {
            @Override
            public ResponseEntity<ApiResponse<UserDto>> findByUsernameOrEmail(String usernameOrEmail) {
                // Return a mock user for testing
                UserDto mockUser = UserDto.builder()
                        .id(1L)
                        .username(usernameOrEmail)
                        .email(usernameOrEmail + "@example.com")
                        .firstName("Test")
                        .lastName("User")
                        .role(UserRole.TENANT_USER)
                        .enabled(true)
                        .tenantId("default")
                        .build();
                
                ApiResponse<UserDto> response = ApiResponse.<UserDto>builder()
                        .success(true)
                        .data(mockUser)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Boolean>> existsByUsername(String username, String tenantId) {
                // Always return false for username existence check in tests
                ApiResponse<Boolean> response = ApiResponse.<Boolean>builder()
                        .success(true)
                        .data(false)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Boolean>> existsByEmail(String email, String tenantId) {
                // Always return false for email existence check in tests
                ApiResponse<Boolean> response = ApiResponse.<Boolean>builder()
                        .success(true)
                        .data(false)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<UserDto>> createUser(CreateUserRequest request) {
                // Create a mock user response
                UserDto createdUser = UserDto.builder()
                        .id(1L)
                        .username(request.getUsername())
                        .email(request.getEmail())
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .role(request.getRole())
                        .enabled(true)
                        .tenantId(request.getTenantId())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
                
                ApiResponse<UserDto> response = ApiResponse.<UserDto>builder()
                        .success(true)
                        .data(createdUser)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Void>> updateLastLogin(Long userId) {
                ApiResponse<Void> response = ApiResponse.<Void>builder()
                        .success(true)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Void>> updateFailedLoginAttempts(Long userId, Integer attempts) {
                ApiResponse<Void> response = ApiResponse.<Void>builder()
                        .success(true)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Void>> lockAccount(Long userId) {
                ApiResponse<Void> response = ApiResponse.<Void>builder()
                        .success(true)
                        .build();
                
                return ResponseEntity.ok(response);
            }

            @Override
            public ResponseEntity<ApiResponse<Void>> unlockAccount(Long userId) {
                ApiResponse<Void> response = ApiResponse.<Void>builder()
                        .success(true)
                        .build();
                
                return ResponseEntity.ok(response);
            }
        };
    }
}
