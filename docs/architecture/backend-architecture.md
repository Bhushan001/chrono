# Backend Architecture - Chrono Application

## 🏗️ Overview

The Chrono backend is built using a microservices architecture with Spring Boot 3.2.5 and Java 21. The architecture emphasizes code reusability, consistency, and maintainability through a comprehensive commons library and standardized patterns across all services.

## 📦 Microservices Structure

```
┌─────────────────────────────────────────────────────────────┐
│                    CHRONO BACKEND                          │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   COMMONS       │  │ SERVICE REGISTRY│  │ API GATEWAY  │ │
│  │   LIBRARY       │  │   (Eureka)      │  │              │ │
│  │                 │  │                 │  │              │ │
│  │ • Constants     │  │ • Service       │  │ • Routing    │ │
│  │ • DTOs          │  │   Discovery     │  │ • Security   │ │
│  │ • Exceptions    │  │ • Health Checks │  │ • CORS       │ │
│  │ • Models        │  │ • Load Balancing│  │ • Rate Limit │ │
│  │ • Enums         │  │                 │  │              │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   AUTH SERVICE  │  │  USER SERVICE   │  │TENANT SERVICE│ │
│  │                 │  │                 │  │              │ │
│  │ • Authentication│  │ • User Mgmt     │  │ • Tenant     │ │
│  │ • Authorization │  │ • Profile Mgmt  │  │   Management │ │
│  │ • JWT Tokens    │  │ • Preferences   │  │ • Multi-     │ │
│  │ • Security      │  │ • Multi-tenant  │  │   tenancy    │ │
│  │                 │  │                 │  │ • Client Ops │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   MAPPER        │  │   ENGINE        │  │ ORCHESTRATOR │ │
│  │   SERVICE       │  │   SERVICE       │  │   SERVICE    │ │
│  │                 │  │                 │  │              │ │
│  │ • Data          │  │ • Business      │  │ • Workflow   │ │
│  │   Mapping       │  │   Logic         │  │   Orchestrate│ │
│  │ • Schema        │  │ • Processing    │  │ • Service    │ │
│  │   Validation    │  │ • Algorithms    │  │   Coordinate │ │
│  │                 │  │                 │  │ • Task       │ │
│  │                 │  │                 │  │   Schedule   │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
│  ┌─────────────────┐                                        │
│  │   ETL SERVICE   │                                        │
│  │                 │                                        │
│  │ • Data          │                                        │
│  │   Extraction    │                                        │
│  │ • Data          │                                        │
│  │   Loading       │                                        │
│  │ • Batch         │                                        │
│  │   Processing    │                                        │
│  └─────────────────┘                                        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 📚 Commons Library

### Purpose
The Commons library serves as the foundation for all microservices, providing shared resources, constants, DTOs, exceptions, and models to ensure consistency and reduce code duplication across the entire application.

### Structure
```
commons/
├── constants/
│   ├── ErrorCodes.java
│   ├── ErrorMessages.java
│   ├── SuccessMessages.java
│   ├── ApiConstants.java
│   └── ValidationConstants.java
├── enums/
│   ├── UserRole.java
│   ├── UserStatus.java
│   ├── ProcessingStatus.java
│   ├── ErrorType.java
│   └── AuditAction.java
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── UserCreateRequest.java
│   │   ├── MappingRequest.java
│   │   └── BatchProcessRequest.java
│   ├── response/
│   │   ├── LoginResponse.java
│   │   ├── UserResponse.java
│   │   ├── MappingResponse.java
│   │   └── BatchProcessResponse.java
│   └── common/
│       ├── PaginationRequest.java
│       ├── PaginationResponse.java
│       └── SearchCriteria.java
├── models/
│   ├── ApiResponse.java
│   ├── ErrorResponse.java
│   ├── SuccessResponse.java
│   ├── ValidationError.java
│   └── AuditInfo.java
├── exceptions/
│   ├── ChronoException.java
│   ├── ValidationException.java
│   ├── AuthenticationException.java
│   ├── AuthorizationException.java
│   ├── ResourceNotFoundException.java
│   ├── BusinessLogicException.java
│   └── ExternalServiceException.java
├── base/
│   ├── Auditable.java
│   ├── BaseEntity.java
│   └── BaseRepository.java
└── utils/
    ├── DateUtils.java
    ├── ValidationUtils.java
    ├── SecurityUtils.java
    └── JsonUtils.java
```

### Key Components

#### Constants
```java
public final class ErrorCodes {
    // Authentication & Authorization
    public static final String AUTH_INVALID_CREDENTIALS = "AUTH_001";
    public static final String AUTH_TOKEN_EXPIRED = "AUTH_002";
    public static final String AUTH_INSUFFICIENT_PERMISSIONS = "AUTH_003";
    
    // Validation
    public static final String VALIDATION_REQUIRED_FIELD = "VAL_001";
    public static final String VALIDATION_INVALID_FORMAT = "VAL_002";
    public static final String VALIDATION_INVALID_LENGTH = "VAL_003";
    
    // Business Logic
    public static final String BUSINESS_INVALID_MAPPING = "BUS_001";
    public static final String BUSINESS_PROCESSING_FAILED = "BUS_002";
    public static final String BUSINESS_EXTERNAL_SERVICE_ERROR = "BUS_003";
    
    // System
    public static final String SYSTEM_INTERNAL_ERROR = "SYS_001";
    public static final String SYSTEM_SERVICE_UNAVAILABLE = "SYS_002";
    public static final String SYSTEM_DATABASE_ERROR = "SYS_003";
}
```

#### Enums
```java
public enum UserRole {
    PLATFORM_ADMIN("Platform Administrator"),
    TENANT_ADMIN("Tenant Administrator"),
    TENANT_USER("Tenant User");
    
    private final String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

public enum ProcessingStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled");
    
    private final String displayName;
    
    ProcessingStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
```

#### DTOs
```java
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private List<ValidationError> errors;
    private String timestamp;
    private String requestId;
    
    // Constructors, getters, setters
}

public class ErrorResponse {
    private String errorCode;
    private String message;
    private String details;
    private String timestamp;
    private String requestId;
    private String path;
    
    // Constructors, getters, setters
}

public class LoginRequest {
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "Password is required")
    private String password;
    
    // Constructors, getters, setters
}
```

#### Exceptions
```java
public abstract class ChronoException extends RuntimeException {
    private final String errorCode;
    private final ErrorType errorType;
    
    protected ChronoException(String errorCode, String message, ErrorType errorType) {
        super(message);
        this.errorCode = errorCode;
        this.errorType = errorType;
    }
    
    // Getters
}

public class ValidationException extends ChronoException {
    private final List<ValidationError> validationErrors;
    
    public ValidationException(String errorCode, String message, List<ValidationError> validationErrors) {
        super(errorCode, message, ErrorType.VALIDATION);
        this.validationErrors = validationErrors;
    }
    
    // Getters
}

public class AuthenticationException extends ChronoException {
    public AuthenticationException(String errorCode, String message) {
        super(errorCode, message, ErrorType.AUTHENTICATION);
    }
}
```

#### Base Classes
```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class Auditable {
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;
    
    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy;
    
    // Getters, setters
}

@MappedSuperclass
public abstract class BaseEntity extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
    
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    
    // Getters, setters
}
```

## 🔧 Service Architecture

### Standard Service Structure
Each microservice follows a standardized structure:

```
service-name/
├── src/main/java/com/chrono/service/
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── CorsConfig.java
│   │   └── SwaggerConfig.java
│   ├── controller/
│   │   ├── BaseController.java
│   │   └── ServiceController.java
│   ├── service/
│   │   ├── BaseService.java
│   │   └── ServiceImplementation.java
│   ├── repository/
│   │   └── ServiceRepository.java
│   ├── entity/
│   │   └── ServiceEntity.java
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── exception/
│   │   └── GlobalExceptionHandler.java
│   └── util/
│       └── ServiceUtils.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── db/migration/
└── pom.xml
```

### Standard Components

#### Security Configuration
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

#### Global Exception Handler
```java
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, HttpServletRequest request) {
        log.error("Validation error: {}", ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .errorCode(ex.getErrorCode())
            .message(ex.getMessage())
            .details("Validation failed")
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .path(request.getRequestURI())
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        log.error("Authentication error: {}", ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .errorCode(ex.getErrorCode())
            .message(ex.getMessage())
            .details("Authentication failed")
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .path(request.getRequestURI())
            .build();
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        log.error("Resource not found: {}", ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .errorCode(ex.getErrorCode())
            .message(ex.getMessage())
            .details("Resource not found")
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .path(request.getRequestURI())
            .build();
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .errorCode(ErrorCodes.SYSTEM_INTERNAL_ERROR)
            .message("An unexpected error occurred")
            .details("Please contact support if the problem persists")
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .path(request.getRequestURI())
            .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
```

#### Base Controller
```java
@RestController
@RequestMapping("/api/v1")
@Slf4j
public abstract class BaseController {
    
    @Autowired
    protected HttpServletRequest request;
    
    protected String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
    
    protected String getCurrentTenantId() {
        // Extract tenant ID from JWT token or request header
        return request.getHeader("X-Tenant-ID");
    }
    
    protected ApiResponse<Object> createSuccessResponse(Object data, String message) {
        return ApiResponse.builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .build();
    }
    
    protected ApiResponse<Object> createErrorResponse(String message, List<ValidationError> errors) {
        return ApiResponse.builder()
            .success(false)
            .message(message)
            .errors(errors)
            .timestamp(LocalDateTime.now().toString())
            .requestId(request.getHeader("X-Request-ID"))
            .build();
    }
}
```

## 🔐 Security Architecture

### JWT Authentication
- **Token Structure**: Header, Payload (claims), Signature
- **Claims**: User ID, Tenant ID, Roles, Permissions, Expiration
- **Token Refresh**: Automatic token refresh mechanism
- **Token Validation**: Signature verification and claim validation

### Role-based Access Control
- **PLATFORM_ADMIN**: Full access to all resources
- **TENANT_ADMIN**: Access to tenant-specific resources
- **TENANT_USER**: Access to user-specific resources

### Multi-tenant Security
- **Tenant Isolation**: Complete data isolation between tenants
- **Tenant Validation**: Validate tenant access for all requests
- **Cross-tenant Prevention**: Prevent cross-tenant data access

## 📊 Database Architecture

### Multi-tenant Database Design
```sql
-- Tenant table
CREATE TABLE tenants (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) UNIQUE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Users table with tenant isolation
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    UNIQUE(tenant_id, username),
    UNIQUE(tenant_id, email)
);

-- Indexes for performance
CREATE INDEX idx_users_tenant_id ON users(tenant_id);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
```

### Auditing
- **Created/Updated Timestamps**: Automatic timestamp management
- **Created/Updated By**: Track user who made changes
- **Audit Trail**: Complete audit trail for compliance

## 🚀 Performance & Scalability

### Caching Strategy
- **Redis**: Distributed caching for session data and frequently accessed data
- **Local Caching**: Service-level caching for static data
- **Cache Invalidation**: Smart cache invalidation strategies

### Database Optimization
- **Connection Pooling**: HikariCP for efficient database connections
- **Query Optimization**: Optimized queries with proper indexing
- **Read Replicas**: Database read replicas for read-heavy operations

### Service Communication
- **Synchronous**: REST APIs for real-time communication
- **Asynchronous**: Message queues for background processing
- **Circuit Breaker**: Resilience patterns for external service calls

## 📈 Monitoring & Observability

### Health Checks
- **Service Health**: Individual service health monitoring
- **Database Health**: Database connectivity and performance
- **External Services**: Strategy One API health monitoring

### Metrics Collection
- **Application Metrics**: Response times, error rates, throughput
- **Business Metrics**: Processing volumes, success rates
- **Infrastructure Metrics**: CPU, memory, disk usage

### Logging
- **Structured Logging**: JSON format logs for easy parsing
- **Log Levels**: Appropriate log levels for different environments
- **Log Aggregation**: Centralized log collection and analysis

---

**Document Version**: 1.0.0  
**Last Updated**: January 2024  
**Next Review**: Quarterly
