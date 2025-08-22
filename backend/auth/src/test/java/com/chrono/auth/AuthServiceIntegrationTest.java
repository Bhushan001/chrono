package com.chrono.auth;

import com.chrono.auth.config.TestConfig;
import com.chrono.auth.dto.AuthResponse;
import com.chrono.auth.dto.LoginRequest;
import com.chrono.auth.dto.RegisterRequest;
import com.chrono.auth.entity.User;
import com.chrono.auth.repository.UserRepository;
import com.chrono.auth.service.AuthService;
import com.chrono.commons.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Auth Service
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Transactional
@Import(TestConfig.class)
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestRestTemplate restTemplate;

    @LocalServerPort
    private int port;

    @Test
    void testUserRegistration() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setFirstName("Test");
        request.setLastName("User");

        // When
        AuthResponse response = authService.register(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getUser());
        assertEquals("testuser", response.getUser().getUsername());
        assertEquals("test@example.com", response.getUser().getEmail());
        assertEquals("Test User", response.getUser().getFullName());
        assertEquals(UserRole.TENANT_USER, response.getUser().getRole());

        // Verify user is saved in database
        User savedUser = userRepository.findByUsername("testuser").orElse(null);
        assertNotNull(savedUser);
        assertEquals("testuser", savedUser.getUsername());
        assertEquals("default", savedUser.getTenantId());
    }

    @Test
    void testUserLogin() {
        // Given - Register a user first
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("logintest");
        registerRequest.setEmail("login@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFirstName("Login");
        registerRequest.setLastName("Test");

        authService.register(registerRequest);

        // When - Login with the same credentials
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("logintest");
        loginRequest.setPassword("password123");

        AuthResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("logintest", response.getUser().getUsername());
    }

    @Test
    void testUserLoginWithEmail() {
        // Given - Register a user first
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("emailtest");
        registerRequest.setEmail("email@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFirstName("Email");
        registerRequest.setLastName("Test");

        authService.register(registerRequest);

        // When - Login with email
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("email@example.com");
        loginRequest.setPassword("password123");

        AuthResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertEquals("emailtest", response.getUser().getUsername());
    }

    @Test
    void testUserLoginWithWrongPassword() {
        // Given - Register a user first
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("wrongpass");
        registerRequest.setEmail("wrong@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFirstName("Wrong");
        registerRequest.setLastName("Pass");

        authService.register(registerRequest);

        // When - Login with wrong password
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("wrongpass");
        loginRequest.setPassword("wrongpassword");

        // Then - Should throw exception
        assertThrows(Exception.class, () -> authService.login(loginRequest));
    }

    @Test
    void testDuplicateUsernameRegistration() {
        // Given - Register a user first
        RegisterRequest request1 = new RegisterRequest();
        request1.setUsername("duplicate");
        request1.setEmail("duplicate1@example.com");
        request1.setPassword("password123");
        request1.setFirstName("Duplicate");
        request1.setLastName("User1");

        authService.register(request1);

        // When - Try to register with same username
        RegisterRequest request2 = new RegisterRequest();
        request2.setUsername("duplicate");
        request2.setEmail("duplicate2@example.com");
        request2.setPassword("password123");
        request2.setFirstName("Duplicate");
        request2.setLastName("User2");

        // Then - Should throw exception
        assertThrows(Exception.class, () -> authService.register(request2));
    }

    @Test
    void testDuplicateEmailRegistration() {
        // Given - Register a user first
        RegisterRequest request1 = new RegisterRequest();
        request1.setUsername("duplicate1");
        request1.setEmail("duplicate@example.com");
        request1.setPassword("password123");
        request1.setFirstName("Duplicate");
        request1.setLastName("User1");

        authService.register(request1);

        // When - Try to register with same email
        RegisterRequest request2 = new RegisterRequest();
        request2.setUsername("duplicate2");
        request2.setEmail("duplicate@example.com");
        request2.setPassword("password123");
        request2.setFirstName("Duplicate");
        request2.setLastName("User2");

        // Then - Should throw exception
        assertThrows(Exception.class, () -> authService.register(request2));
    }

    @Test
    void testHealthEndpoint() {
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/auth/health", String.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Auth service is healthy"));
    }

    @Test
    @org.junit.jupiter.api.Disabled("This test requires Liquibase to be enabled, but we test with Liquibase disabled")
    void testDefaultUsersExist() {
        // This test only runs when Liquibase is enabled
        // Default users are created by Liquibase migrations, not by Hibernate
        
        // Verify that default users from Liquibase migration exist
        assertTrue(userRepository.findByUsername("admin").isPresent());
        assertTrue(userRepository.findByUsername("tenant_admin").isPresent());
        assertTrue(userRepository.findByUsername("user").isPresent());

        // Verify roles
        User admin = userRepository.findByUsername("admin").orElse(null);
        assertNotNull(admin);
        assertEquals(UserRole.PLATFORM_ADMIN, admin.getRole());

        User tenantAdmin = userRepository.findByUsername("tenant_admin").orElse(null);
        assertNotNull(tenantAdmin);
        assertEquals(UserRole.TENANT_ADMIN, tenantAdmin.getRole());

        User user = userRepository.findByUsername("user").orElse(null);
        assertNotNull(user);
        assertEquals(UserRole.TENANT_USER, user.getRole());
    }
}
