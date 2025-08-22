package com.chrono.tenant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Tenant Service Application
 * 
 * Main entry point for the Tenant Management microservice.
 * Handles tenant creation, management, and multi-tenant operations.
 */
@SpringBootApplication(scanBasePackages = {"com.chrono.tenant", "com.chrono.commons"})
@EnableDiscoveryClient
@EnableJpaAuditing
public class TenantServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TenantServiceApplication.class, args);
    }
}
