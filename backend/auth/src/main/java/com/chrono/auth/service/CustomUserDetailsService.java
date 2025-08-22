package com.chrono.auth.service;

import com.chrono.auth.client.UserServiceClient;
import com.chrono.auth.dto.UserDto;
import com.chrono.auth.security.UserPrincipal;
import com.chrono.commons.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom UserDetailsService implementation
 * 
 * Handles user authentication by loading user details from User Service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserServiceClient userServiceClient;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by username: {}", username);
        
        try {
            ResponseEntity<ApiResponse<UserDto>> response = userServiceClient.findByUsernameOrEmail(username);
            
            if (response.getBody() != null && response.getBody().isSuccess() && response.getBody().getData() != null) {
                UserDto userDto = response.getBody().getData();
                log.debug("User found: {}", userDto.getUsername());
                return new UserPrincipal(userDto);
            } else {
                throw new UsernameNotFoundException("User not found: " + username);
            }
        } catch (Exception e) {
            log.error("Error loading user: {}", e.getMessage());
            throw new UsernameNotFoundException("User not found: " + username);
        }
    }
}
