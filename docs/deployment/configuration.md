# Configuration Management - Chrono Application

## Overview

This document outlines the configuration management strategy for the Chrono application across different environments, including configuration files, environment variables, and secrets management.

## Configuration Hierarchy

### Configuration Sources (Priority Order)

1. **Command Line Arguments** (Highest Priority)
2. **Environment Variables**
3. **Configuration Files** (application-{profile}.yml)
4. **Default Values** (Lowest Priority)

### Configuration Structure

```
config/
├── application.yml                    # Base configuration
├── application-dev.yml               # Development environment
├── application-staging.yml           # Staging environment
├── application-prod.yml              # Production environment
├── application-test.yml              # Testing environment
└── secrets/                          # Secrets directory
    ├── dev/
    ├── staging/
    └── prod/
```

## Base Configuration

### application.yml

```yaml
# Base application configuration
spring:
  application:
    name: chrono
  profiles:
    active: dev
  cloud:
    config:
      enabled: false

# Server configuration
server:
  port: 8080
  servlet:
    context-path: /api/v1

# Logging configuration
logging:
  level:
    root: INFO
    com.chrono: DEBUG
    org.springframework.web: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/chrono.log
    max-size: 10MB
    max-history: 30

# Management endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when-authorized
  metrics:
    export:
      prometheus:
        enabled: true

# Common application properties
app:
  name: chrono
  version: 1.0.0
  description: Chrono Application
```

## Environment-Specific Configurations

### Development Environment (application-dev.yml)

```yaml
# Development environment configuration
spring:
  profiles:
    active: dev
  
  # Database configuration
  datasource:
    url: jdbc:postgresql://localhost:5432/chrono_dev
    username: chrono_user
    password: chrono_password
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  # JPA configuration
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: true
  
  # Eureka client configuration
  cloud:
    netflix:
      eureka:
        client:
          service-url:
            defaultZone: http://localhost:8761/eureka/
          register-with-eureka: true
          fetch-registry: true
        instance:
          prefer-ip-address: true
          instance-id: ${spring.application.name}:${server.port}

# JWT configuration
jwt:
  secret: your-dev-jwt-secret-key-change-in-production
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days

# Logging for development
logging:
  level:
    com.chrono: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE

# Server configuration
server:
  port: 8080
  error:
    include-message: always
    include-binding-errors: always

# Application specific
app:
  cors:
    allowed-origins: http://localhost:4200,http://localhost:3000
    allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
    allowed-headers: "*"
    allow-credentials: true
  security:
    bcrypt-strength: 10
  file:
    upload-dir: ./uploads
    max-size: 10MB
```

### Staging Environment (application-staging.yml)

```yaml
# Staging environment configuration
spring:
  profiles:
    active: staging
  
  # Database configuration
  datasource:
    url: jdbc:postgresql://staging-db.chrono.com:5432/chrono_staging
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  # JPA configuration
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: false
  
  # Eureka client configuration
  cloud:
    netflix:
      eureka:
        client:
          service-url:
            defaultZone: http://staging-service-registry.chrono.com:8761/eureka/
          register-with-eureka: true
          fetch-registry: true
        instance:
          prefer-ip-address: true
          instance-id: ${spring.application.name}:${server.port}

# JWT configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days

# Logging for staging
logging:
  level:
    com.chrono: INFO
    org.springframework.web: WARN
  file:
    name: logs/chrono-staging.log

# Server configuration
server:
  port: 8080
  error:
    include-message: when-authorized
    include-binding-errors: when-authorized

# Application specific
app:
  cors:
    allowed-origins: https://staging-app.chrono.com
    allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
    allowed-headers: "*"
    allow-credentials: true
  security:
    bcrypt-strength: 12
  file:
    upload-dir: /var/chrono/uploads
    max-size: 50MB
```

### Production Environment (application-prod.yml)

```yaml
# Production environment configuration
spring:
  profiles:
    active: prod
  
  # Database configuration
  datasource:
    url: jdbc:postgresql://prod-db.chrono.com:5432/chrono_prod
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 50
      minimum-idle: 20
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 60000
  
  # JPA configuration
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: false
        jdbc:
          batch_size: 50
          fetch_size: 50
  
  # Eureka client configuration
  cloud:
    netflix:
      eureka:
        client:
          service-url:
            defaultZone: http://prod-service-registry.chrono.com:8761/eureka/
          register-with-eureka: true
          fetch-registry: true
        instance:
          prefer-ip-address: true
          instance-id: ${spring.application.name}:${server.port}
          health-check-url-path: /actuator/health

# JWT configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days

# Logging for production
logging:
  level:
    com.chrono: WARN
    org.springframework.web: ERROR
  file:
    name: logs/chrono-prod.log
    max-size: 100MB
    max-history: 90

# Server configuration
server:
  port: 8080
  error:
    include-message: never
    include-binding-errors: never
  compression:
    enabled: true
    mime-types: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
    min-response-size: 1024

# Application specific
app:
  cors:
    allowed-origins: https://app.chrono.com
    allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
    allowed-headers: "*"
    allow-credentials: true
  security:
    bcrypt-strength: 12
  file:
    upload-dir: /var/chrono/uploads
    max-size: 100MB
  cache:
    ttl: 3600  # 1 hour
    max-size: 1000
```

## Service-Specific Configurations

### Service Registry Configuration

```yaml
# application-service-registry.yml
spring:
  application:
    name: service-registry

server:
  port: 8761

eureka:
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 1000
    response-cache-update-interval-ms: 3000
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### API Gateway Configuration

```yaml
# application-api-gateway.yml
spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/v1/auth/**
          filters:
            - StripPrefix=1
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/v1/users/**
          filters:
            - StripPrefix=1
        - id: mapper-service
          uri: lb://mapper-service
          predicates:
            - Path=/api/v1/mapper/**
          filters:
            - StripPrefix=1
        - id: engine-service
          uri: lb://engine-service
          predicates:
            - Path=/api/v1/engine/**
          filters:
            - StripPrefix=1
        - id: orchestrator-service
          uri: lb://orchestrator-service
          predicates:
            - Path=/api/v1/orchestrator/**
          filters:
            - StripPrefix=1
        - id: etl-service
          uri: lb://etl-service
          predicates:
            - Path=/api/v1/etl/**
          filters:
            - StripPrefix=1

eureka:
  client:
    service-url:
      defaultZone: http://service-registry:8761/eureka/

# Rate limiting
spring:
  cloud:
    gateway:
      default-filters:
        - name: RequestRateLimiter
          args:
            redis-rate-limiter.replenishRate: 10
            redis-rate-limiter.burstCapacity: 20
```

### Auth Service Configuration

```yaml
# application-auth.yml
spring:
  application:
    name: auth-service
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081
          jwk-set-uri: http://localhost:8081/.well-known/jwks.json

# JWT configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days
  issuer: chrono-auth-service

# Security configuration
security:
  bcrypt:
    strength: 12
  password:
    min-length: 8
    require-uppercase: true
    require-lowercase: true
    require-numbers: true
    require-special-chars: true
```

## Environment Variables

### Required Environment Variables

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chrono_dev
DB_USERNAME=chrono_user
DB_PASSWORD=chrono_password

# JWT
JWT_SECRET=your-super-secret-jwt-key
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Services
SERVICE_REGISTRY_URL=http://localhost:8761/eureka/
API_GATEWAY_URL=http://localhost:8080

# Application
APP_ENV=development
APP_NAME=chrono
APP_VERSION=1.0.0

# Logging
LOG_LEVEL=INFO
LOG_FILE=logs/chrono.log

# Security
BCRYPT_STRENGTH=12
CORS_ALLOWED_ORIGINS=http://localhost:4200

# File Upload
FILE_UPLOAD_DIR=./uploads
FILE_MAX_SIZE=10MB
```

### Environment-Specific Variables

#### Development
```bash
export APP_ENV=development
export DB_HOST=localhost
export DB_NAME=chrono_dev
export JWT_SECRET=dev-secret-key
export LOG_LEVEL=DEBUG
```

#### Staging
```bash
export APP_ENV=staging
export DB_HOST=staging-db.chrono.com
export DB_NAME=chrono_staging
export JWT_SECRET=staging-secret-key
export LOG_LEVEL=INFO
```

#### Production
```bash
export APP_ENV=production
export DB_HOST=prod-db.chrono.com
export DB_NAME=chrono_prod
export JWT_SECRET=production-secret-key
export LOG_LEVEL=WARN
```

## Secrets Management

### Docker Secrets

```yaml
# docker-compose.yml with secrets
version: '3.8'
services:
  auth-service:
    image: chrono/auth-service:latest
    secrets:
      - db_password
      - jwt_secret
    environment:
      - DB_PASSWORD_FILE=/run/secrets/db_password
      - JWT_SECRET_FILE=/run/secrets/jwt_secret

secrets:
  db_password:
    file: ./secrets/db_password.txt
  jwt_secret:
    file: ./secrets/jwt_secret.txt
```

### Kubernetes Secrets

```yaml
# secrets.yaml
apiVersion: v1
kind: Secret
metadata:
  name: chrono-secrets
  namespace: chrono
type: Opaque
data:
  db-password: <base64-encoded-password>
  jwt-secret: <base64-encoded-jwt-secret>
  api-key: <base64-encoded-api-key>
---
apiVersion: v1
kind: Secret
metadata:
  name: chrono-tls-secret
  namespace: chrono
type: kubernetes.io/tls
data:
  tls.crt: <base64-encoded-certificate>
  tls.key: <base64-encoded-private-key>
```

### HashiCorp Vault Integration

```yaml
# vault-config.yml
spring:
  cloud:
    vault:
      host: vault.chrono.com
      port: 8200
      scheme: https
      authentication: TOKEN
      token: ${VAULT_TOKEN}
      kv:
        enabled: true
        backend: secret
        profile-separator: '/'
        application-name: chrono
```

## Configuration Validation

### Configuration Properties Validation

```java
@ConfigurationProperties(prefix = "app")
@Validated
public class AppProperties {
    
    @NotBlank
    private String name;
    
    @NotBlank
    private String version;
    
    @Valid
    private Security security = new Security();
    
    @Valid
    private Cors cors = new Cors();
    
    @Valid
    private FileUpload fileUpload = new FileUpload();
    
    // Getters and setters
    
    public static class Security {
        @Min(10)
        @Max(14)
        private int bcryptStrength = 12;
        
        @Valid
        private Password password = new Password();
        
        // Getters and setters
    }
    
    public static class Password {
        @Min(8)
        private int minLength = 8;
        
        private boolean requireUppercase = true;
        private boolean requireLowercase = true;
        private boolean requireNumbers = true;
        private boolean requireSpecialChars = true;
        
        // Getters and setters
    }
    
    public static class Cors {
        @NotEmpty
        private List<String> allowedOrigins = new ArrayList<>();
        
        @NotEmpty
        private List<String> allowedMethods = Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS");
        
        private List<String> allowedHeaders = Arrays.asList("*");
        private boolean allowCredentials = true;
        
        // Getters and setters
    }
    
    public static class FileUpload {
        @NotBlank
        private String uploadDir = "./uploads";
        
        @Pattern(regexp = "\\d+[KMG]B")
        private String maxSize = "10MB";
        
        // Getters and setters
    }
}
```

### Configuration Validation Test

```java
@SpringBootTest
class ConfigurationValidationTest {
    
    @Autowired
    private AppProperties appProperties;
    
    @Test
    void shouldHaveValidConfiguration() {
        assertThat(appProperties.getName()).isNotBlank();
        assertThat(appProperties.getVersion()).isNotBlank();
        assertThat(appProperties.getSecurity().getBcryptStrength()).isBetween(10, 14);
        assertThat(appProperties.getSecurity().getPassword().getMinLength()).isGreaterThanOrEqualTo(8);
        assertThat(appProperties.getCors().getAllowedOrigins()).isNotEmpty();
        assertThat(appProperties.getFileUpload().getUploadDir()).isNotBlank();
    }
}
```

## Configuration Monitoring

### Configuration Health Check

```java
@Component
public class ConfigurationHealthIndicator implements HealthIndicator {
    
    private final AppProperties appProperties;
    
    public ConfigurationHealthIndicator(AppProperties appProperties) {
        this.appProperties = appProperties;
    }
    
    @Override
    public Health health() {
        try {
            validateConfiguration();
            return Health.up()
                    .withDetail("app.name", appProperties.getName())
                    .withDetail("app.version", appProperties.getVersion())
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
    
    private void validateConfiguration() {
        if (appProperties.getName() == null || appProperties.getName().trim().isEmpty()) {
            throw new IllegalStateException("Application name is not configured");
        }
        
        if (appProperties.getVersion() == null || appProperties.getVersion().trim().isEmpty()) {
            throw new IllegalStateException("Application version is not configured");
        }
    }
}
```

### Configuration Metrics

```java
@Component
public class ConfigurationMetrics {
    
    private final MeterRegistry meterRegistry;
    private final AppProperties appProperties;
    
    public ConfigurationMetrics(MeterRegistry meterRegistry, AppProperties appProperties) {
        this.meterRegistry = meterRegistry;
        this.appProperties = appProperties;
        
        // Register configuration metrics
        Gauge.builder("app.configuration.bcrypt.strength", 
                () -> appProperties.getSecurity().getBcryptStrength())
                .description("BCrypt strength configuration")
                .register(meterRegistry);
        
        Gauge.builder("app.configuration.password.min.length", 
                () -> appProperties.getSecurity().getPassword().getMinLength())
                .description("Minimum password length configuration")
                .register(meterRegistry);
    }
}
```

## Configuration Documentation

### Configuration Properties Documentation

```yaml
# application.yml with documentation
app:
  # Application name
  name: chrono
  
  # Application version
  version: 1.0.0
  
  # Security configuration
  security:
    # BCrypt strength for password hashing (10-14)
    bcrypt-strength: 12
    
    # Password policy configuration
    password:
      # Minimum password length
      min-length: 8
      # Require uppercase letters
      require-uppercase: true
      # Require lowercase letters
      require-lowercase: true
      # Require numbers
      require-numbers: true
      # Require special characters
      require-special-chars: true
  
  # CORS configuration
  cors:
    # Allowed origins for CORS
    allowed-origins: http://localhost:4200
    # Allowed HTTP methods
    allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
    # Allowed headers
    allowed-headers: "*"
    # Allow credentials
    allow-credentials: true
  
  # File upload configuration
  file:
    # Upload directory
    upload-dir: ./uploads
    # Maximum file size
    max-size: 10MB
```

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: DevOps Team
