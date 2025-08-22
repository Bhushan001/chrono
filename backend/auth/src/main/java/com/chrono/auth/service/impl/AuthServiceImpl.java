package com.chrono.auth.service.impl;

import com.chrono.auth.client.UserServiceClient;
import com.chrono.auth.dto.AuthResponse;
import com.chrono.auth.dto.CreateUserRequest;
import com.chrono.auth.dto.LoginRequest;
import com.chrono.auth.dto.RegisterRequest;
import com.chrono.auth.dto.UserDto;
import com.chrono.auth.security.UserPrincipal;
import com.chrono.auth.service.AuthService;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.commons.exceptions.ValidationException;
import com.chrono.commons.dto.ApiResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Authentication Service Implementation
 * 
 * Implements authentication and authorization operations using User Service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserServiceClient userServiceClient;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.secret:your-super-secret-jwt-key-change-in-production}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        try {
            // Check if username or email already exists in the default tenant
            ResponseEntity<ApiResponse<Boolean>> usernameExistsResponse = userServiceClient.existsByUsername(request.getUsername(), "default");
            if (usernameExistsResponse.getBody() != null && usernameExistsResponse.getBody().getData() != null && usernameExistsResponse.getBody().getData()) {
                throw new ValidationException("Username already exists");
            }

            ResponseEntity<ApiResponse<Boolean>> emailExistsResponse = userServiceClient.existsByEmail(request.getEmail(), "default");
            if (emailExistsResponse.getBody() != null && emailExistsResponse.getBody().getData() != null && emailExistsResponse.getBody().getData()) {
                throw new ValidationException("Email already exists");
            }

            // Create new user request
            CreateUserRequest createUserRequest = CreateUserRequest.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .role(com.chrono.commons.enums.UserRole.TENANT_USER)
                    .tenantId("default") // Default tenant for now
                    .build();

            // Create user via User Service
            ResponseEntity<ApiResponse<UserDto>> createUserResponse = userServiceClient.createUser(createUserRequest);
            if (createUserResponse.getBody() == null || !createUserResponse.getBody().isSuccess() || createUserResponse.getBody().getData() == null) {
                throw new ChronoException("Failed to create user");
            }

            UserDto createdUser = createUserResponse.getBody().getData();
            log.info("User registered successfully: {}", createdUser.getUsername());

            return generateAuthResponse(createdUser);

        } catch (Exception e) {
            log.error("Error during user registration: {}", e.getMessage());
            throw new ChronoException("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsernameOrEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsernameOrEmail(),
                            request.getPassword()
                    )
            );

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            UserDto user = userPrincipal.getUser();

            // Update last login via User Service
            userServiceClient.updateLastLogin(user.getId());

            log.info("User logged in successfully: {}", user.getUsername());
            return generateAuthResponse(user);

        } catch (BadCredentialsException e) {
            log.warn("Invalid login attempt for user: {}", request.getUsernameOrEmail());
            
            // Try to get user and update failed attempts
            try {
                ResponseEntity<ApiResponse<UserDto>> userResponse = userServiceClient.findByUsernameOrEmail(request.getUsernameOrEmail());
                if (userResponse.getBody() != null && userResponse.getBody().isSuccess() && userResponse.getBody().getData() != null) {
                    UserDto user = userResponse.getBody().getData();
                    int newFailedAttempts = (user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() : 0) + 1;
                    
                    userServiceClient.updateFailedLoginAttempts(user.getId(), newFailedAttempts);
                    
                    // Lock account after 5 failed attempts
                    if (newFailedAttempts >= 5) {
                        userServiceClient.lockAccount(user.getId());
                        log.warn("Account locked for user: {} due to multiple failed login attempts", user.getUsername());
                    }
                }
            } catch (Exception ex) {
                log.error("Error updating failed login attempts: {}", ex.getMessage());
            }
            
            throw new ChronoException("Invalid username or password");
        }
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        try {
            Claims claims = validateAndParseToken(refreshToken);
            String username = claims.getSubject();
            
            ResponseEntity<ApiResponse<UserDto>> userResponse = userServiceClient.findByUsernameOrEmail(username);
            if (userResponse.getBody() == null || !userResponse.getBody().isSuccess() || userResponse.getBody().getData() == null) {
                throw new ChronoException("User not found");
            }
            
            UserDto user = userResponse.getBody().getData();
            return generateAuthResponse(user);
        } catch (Exception e) {
            throw new ChronoException("Invalid refresh token");
        }
    }

    @Override
    public void logout(String refreshToken) {
        // In a real implementation, you would blacklist the refresh token
        // For now, we'll just log the logout
        log.info("User logged out");
    }

    @Override
    public boolean validateToken(String token) {
        try {
            validateAndParseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public UserDto getUserFromToken(String token) {
        Claims claims = validateAndParseToken(token);
        String username = claims.getSubject();
        
        ResponseEntity<ApiResponse<UserDto>> userResponse = userServiceClient.findByUsernameOrEmail(username);
        if (userResponse.getBody() == null || !userResponse.getBody().isSuccess() || userResponse.getBody().getData() == null) {
            throw new ChronoException("User not found");
        }
        
        return userResponse.getBody().getData();
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // This would need to be implemented with a new User Service endpoint
        // For now, throw an exception indicating it's not implemented
        throw new ChronoException("Change password functionality needs to be implemented in User Service");
    }

    @Override
    public void resetPassword(String email) {
        // This would need to be implemented with a new User Service endpoint
        // For now, just log the request
        log.info("Password reset requested for email: {}", email);
    }

    @Override
    public void lockAccount(Long userId) {
        try {
            userServiceClient.lockAccount(userId);
            log.info("Account locked for user ID: {}", userId);
        } catch (Exception e) {
            throw new ChronoException("Failed to lock account: " + e.getMessage());
        }
    }

    @Override
    public void unlockAccount(Long userId) {
        try {
            userServiceClient.unlockAccount(userId);
            log.info("Account unlocked for user ID: {}", userId);
        } catch (Exception e) {
            throw new ChronoException("Failed to unlock account: " + e.getMessage());
        }
    }

    private AuthResponse generateAuthResponse(UserDto user) {
        String accessToken = generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .fullName(user.getFirstName() + " " + user.getLastName())
                        .role(user.getRole())
                        .lastLogin(user.getLastLogin())
                        .build())
                .build();
    }

    private String generateAccessToken(UserDto user) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("email", user.getEmail())
                .claim("roles", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private String generateRefreshToken(UserDto user) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + (jwtExpiration * 7))) // 7 days
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims validateAndParseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}