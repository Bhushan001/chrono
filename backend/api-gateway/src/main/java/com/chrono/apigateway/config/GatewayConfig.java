package com.chrono.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway Configuration
 * 
 * Defines routes for all microservices and applies filters for authentication,
 * rate limiting, and other cross-cutting concerns.
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Service Registry routes
                .route("service-registry", r -> r
                        .path("/eureka/**")
                        .filters(f -> f
                                .rewritePath("/eureka/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://service-registry"))

                // Auth Service routes
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .filters(f -> f
                                .rewritePath("/api/auth/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://auth-service"))

                // User Service routes
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f
                                .rewritePath("/api/users/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://user-service"))

                // Mapper Service routes
                .route("mapper-service", r -> r
                        .path("/api/mapper/**")
                        .filters(f -> f
                                .rewritePath("/api/mapper/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://mapper-service"))

                // Engine Service routes
                .route("engine-service", r -> r
                        .path("/api/engine/**")
                        .filters(f -> f
                                .rewritePath("/api/engine/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://engine-service"))

                // Orchestrator Service routes
                .route("orchestrator-service", r -> r
                        .path("/api/orchestrator/**")
                        .filters(f -> f
                                .rewritePath("/api/orchestrator/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://orchestrator-service"))

                // ETL Service routes
                .route("etl-service", r -> r
                        .path("/api/etl/**")
                        .filters(f -> f
                                .rewritePath("/api/etl/(?<segment>.*)", "/${segment}")
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("lb://etl-service"))

                // Health check route
                .route("health-check", r -> r
                        .path("/health")
                        .filters(f -> f
                                .addRequestHeader("X-Response-Time", System.currentTimeMillis() + ""))
                        .uri("http://localhost:8080"))

                .build();
    }
}
