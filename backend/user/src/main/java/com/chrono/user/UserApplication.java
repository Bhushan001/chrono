package com.chrono.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * User Service Application
 * 
 * This service handles user management operations for the Chrono microservices.
 * It provides user CRUD operations, user profile management, and user data persistence.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}

