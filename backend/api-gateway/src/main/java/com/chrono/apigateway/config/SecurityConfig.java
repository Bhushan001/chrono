package com.chrono.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Security Configuration for API Gateway
 * 
 * Configures security settings for the gateway, including authentication,
 * authorization, and CORS policies.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .authorizeExchange(authz -> authz
                        // Public endpoints
                        .pathMatchers("/health", "/actuator/**", "/eureka/**").permitAll()
                        .pathMatchers("/api/auth/login", "/api/auth/register", "/api/auth/refresh").permitAll()
                        .pathMatchers("/api/auth/**").authenticated()
                        .pathMatchers("/api/**").authenticated()
                        .anyExchange().authenticated()
                )
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable());
        
        return http.build();
    }
}
