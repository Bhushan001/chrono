package com.chrono.user.service.impl;

import com.chrono.user.dto.CreateUserRequest;
import com.chrono.user.dto.UpdateUserRequest;
import com.chrono.user.dto.UserDto;
import com.chrono.user.entity.User;
import com.chrono.user.repository.UserRepository;
import com.chrono.user.service.UserService;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.commons.exceptions.ResourceNotFoundException;
import com.chrono.commons.exceptions.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * User Service Implementation
 * 
 * Implements user management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserDto createUser(CreateUserRequest request) {
        log.info("Creating new user: {}", request.getUsername());

        // Check if username or email already exists for the tenant
        String tenantId = request.getTenantId() != null ? request.getTenantId() : "default";
        
        if (userRepository.existsByUsernameAndTenantId(request.getUsername(), tenantId)) {
            throw new ValidationException("Username already exists for this tenant");
        }

        if (userRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            throw new ValidationException("Email already exists for this tenant");
        }

        // Create new user
        User user = convertToEntity(request);
        user.setTenantId(tenantId);
        
        User savedUser = userRepository.save(user);
        log.info("User created successfully: {}", savedUser.getUsername());

        return convertToDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByEmail(String email) {
        return userRepository.findByEmail(email).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getUsersByTenant(String tenantId, Pageable pageable) {
        return userRepository.findByTenantId(tenantId, pageable).map(this::convertToDto);
    }

    @Override
    public UserDto updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        log.info("Updating user: {}", user.getUsername());

        // Update only provided fields
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            // Check if email already exists for this tenant
            if (userRepository.existsByEmailAndTenantId(request.getEmail(), user.getTenantId())) {
                throw new ValidationException("Email already exists for this tenant");
            }
            user.setEmail(request.getEmail());
            user.setEmailVerified(false); // Reset email verification
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
            if (!request.getPhoneNumber().equals(user.getPhoneNumber())) {
                user.setPhoneVerified(false); // Reset phone verification if changed
            }
        }

        if (request.getProfilePictureUrl() != null) {
            user.setProfilePictureUrl(request.getProfilePictureUrl());
        }

        if (request.getTimezone() != null) {
            user.setTimezone(request.getTimezone());
        }

        if (request.getLanguage() != null) {
            user.setLanguage(request.getLanguage());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", updatedUser.getUsername());

        return convertToDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        log.info("Deleting user: {}", user.getUsername());
        
        // Soft delete - disable the user instead of hard delete
        user.setEnabled(false);
        user.setDeleted(true);
        userRepository.save(user);
        
        log.info("User deleted successfully: {}", user.getUsername());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username, String tenantId) {
        return userRepository.existsByUsernameAndTenantId(username, tenantId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email, String tenantId) {
        return userRepository.existsByEmailAndTenantId(email, tenantId);
    }

    @Override
    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setLastLogin(LocalDateTime.now());
        user.resetFailedLoginAttempts(); // Reset failed attempts on successful login
        userRepository.save(user);
        
        log.debug("Updated last login for user: {}", user.getUsername());
    }

    @Override
    public void updateFailedLoginAttempts(Long userId, Integer attempts) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setFailedLoginAttempts(attempts);
        
        // Lock account after 5 failed attempts
        if (attempts >= 5) {
            user.lockAccount(java.time.Duration.ofMinutes(30));
            log.warn("Account locked for user: {} due to multiple failed login attempts", user.getUsername());
        }
        
        userRepository.save(user);
        log.debug("Updated failed login attempts for user: {} to {}", user.getUsername(), attempts);
    }

    @Override
    public void lockAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.lockAccount(java.time.Duration.ofHours(24)); // Lock for 24 hours
        userRepository.save(user);
        
        log.info("Account locked for user: {}", user.getUsername());
    }

    @Override
    public void unlockAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.unlockAccount();
        userRepository.save(user);
        
        log.info("Account unlocked for user: {}", user.getUsername());
    }

    @Override
    public void setUserEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setEnabled(enabled);
        userRepository.save(user);
        
        log.info("User {} set to enabled: {}", user.getUsername(), enabled);
    }

    @Override
    public void verifyEmail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setEmailVerified(true);
        userRepository.save(user);
        
        log.info("Email verified for user: {}", user.getUsername());
    }

    @Override
    public void verifyPhone(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setPhoneVerified(true);
        userRepository.save(user);
        
        log.info("Phone verified for user: {}", user.getUsername());
    }

    @Override
    public UserDto convertToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword()) // Include password for auth service
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .accountNonExpired(user.isAccountNonExpired())
                .accountNonLocked(user.isAccountNonLocked())
                .credentialsNonExpired(user.isCredentialsNonExpired())
                .lastLogin(user.getLastLogin())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .accountLockedUntil(user.getAccountLockedUntil())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .timezone(user.getTimezone())
                .language(user.getLanguage())
                .emailVerified(user.isEmailVerified())
                .phoneVerified(user.isPhoneVerified())
                .tenantId(user.getTenantId())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Override
    public User convertToEntity(CreateUserRequest request) {
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // Password should be encoded before saving
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(request.getRole())
                .phoneNumber(request.getPhoneNumber())
                .timezone(request.getTimezone())
                .language(request.getLanguage())
                .build();
    }
}

