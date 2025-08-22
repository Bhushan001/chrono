# Chrono Commons Library

## Overview

The Commons library is a shared component library for the Chrono microservices application. It provides common utilities, base classes, DTOs, exceptions, and constants that are used across all backend services.

## Features

- **Standardized API Responses**: Consistent response format across all services
- **Base Classes**: Common base classes for entities, repositories, services, and controllers
- **Exception Handling**: Comprehensive exception hierarchy with proper error codes
- **Validation Utilities**: Common validation functions and utilities
- **Date Utilities**: Date and time manipulation utilities
- **Constants**: API constants, error codes, and messages
- **Enums**: Common enums for user roles, processing status, etc.
- **Lombok Integration**: Extensive use of Lombok for reduced boilerplate

## Dependencies

```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- Spring Cloud -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
    </dependency>
    
    <!-- PostgreSQL -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
</dependencies>
```

## Package Structure

```
com.chrono.commons/
├── constants/          # API and error constants
├── enums/             # Common enums
├── dto/               # Data Transfer Objects
├── base/              # Base classes
├── exceptions/        # Custom exceptions
└── utils/             # Utility classes
```

## Key Components

### Constants

#### ApiConstants
Contains API endpoints, HTTP headers, content types, and other API-related constants.

```java
// API endpoints
public static final String API_BASE_PATH = "/api/v1";
public static final String AUTH_BASE_PATH = API_BASE_PATH + "/auth";

// HTTP headers
public static final String AUTHORIZATION_HEADER = "Authorization";
public static final String TENANT_ID_HEADER = "X-Tenant-ID";
```

#### ErrorConstants
Contains error codes and messages for consistent error handling.

```java
// Error codes
public static final String USER_NOT_FOUND = "USER-001";
public static final String VALIDATION_ERROR = "VAL-001";

// Error messages
public static final String MSG_USER_NOT_FOUND = "User not found.";
```

### Enums

#### UserRole
Defines user roles with access control methods.

```java
public enum UserRole {
    PLATFORM_ADMIN,
    TENANT_ADMIN,
    TENANT_USER,
    READ_ONLY,
    SYSTEM_USER;
    
    public boolean isAdmin() {
        return this == PLATFORM_ADMIN || this == TENANT_ADMIN;
    }
}
```

#### ProcessingStatus
Defines processing statuses with utility methods.

```java
public enum ProcessingStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED;
    
    public boolean isFinal() {
        return this == COMPLETED || this == FAILED;
    }
}
```

### DTOs

#### ApiResponse
Standardized API response wrapper.

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@EqualsAndHashCode
public class ApiResponse<T> {
    private boolean success;
    private int status;
    private String message;
    private T data;
    private List<ErrorResponse> errors;
    private LocalDateTime timestamp;
    private String correlationId;
    private PaginationInfo pagination;
}
```

#### ErrorResponse
Detailed error information with field errors.

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@EqualsAndHashCode
public class ErrorResponse {
    private String code;
    private String message;
    private List<FieldError> fieldErrors;
    private Map<String, Object> details;
    private LocalDateTime timestamp;
    private ErrorSeverity severity;
    private ErrorCategory category;
}
```

### Base Classes

#### BaseEntity
Base class for all JPA entities with common fields.

```java
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;
    
    @Version
    private Long version;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String updatedBy;
    
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;
}
```

#### BaseRepository
Base repository interface with common operations.

```java
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity, ID> extends JpaRepository<T, ID> {
    Optional<T> findByIdAndTenantId(ID id, String tenantId);
    List<T> findAllByTenantId(String tenantId);
    Page<T> findAllByTenantId(String tenantId, Pageable pageable);
    void softDeleteByIdAndTenantId(ID id, String tenantId, LocalDateTime deletedAt, String deletedBy);
}
```

#### BaseService
Base service class with common business logic.

```java
@Slf4j
public abstract class BaseService<T extends BaseEntity, ID> {
    protected final BaseRepository<T, ID> repository;
    
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id.toString()));
    }
    
    public T save(T entity) {
        log.debug("Saving {}: {}", getEntityName(), entity);
        return repository.save(entity);
    }
    
    protected abstract String getEntityName();
    protected abstract void updateEntityFields(T existingEntity, T newEntity);
    protected abstract String getCurrentUser();
}
```

#### BaseController
Base controller class with common REST operations.

```java
@Slf4j
public abstract class BaseController {
    protected <T> ResponseEntity<ApiResponse<T>> success(T data) {
        return ResponseEntity.ok(ApiResponse.success(data));
    }
    
    protected <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Resource created successfully"));
    }
    
    protected <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.notFound(message));
    }
}
```

### Exceptions

#### ChronoException
Base exception class for all custom exceptions.

```java
@Getter
public class ChronoException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;
}
```

#### ResourceNotFoundException
Exception for when resources are not found.

```java
public class ResourceNotFoundException extends ChronoException {
    public ResourceNotFoundException(String resourceType, String identifier) {
        super(ErrorConstants.NOT_FOUND, 
              String.format("%s with identifier '%s' not found", resourceType, identifier), 
              404);
    }
}
```

#### ValidationException
Exception for validation errors.

```java
public class ValidationException extends ChronoException {
    private final List<ErrorResponse.FieldError> fieldErrors;
}
```

### Utilities

#### DateUtils
Date and time manipulation utilities.

```java
public final class DateUtils {
    public static LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
    
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern(ApiConstants.DATETIME_FORMAT));
    }
    
    public static int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, today()).getYears();
    }
}
```

#### ValidationUtils
Common validation utilities.

```java
public final class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(String.format("Field '%s' is required", fieldName));
        }
    }
    
    public static void validateEmail(String email, String fieldName) {
        if (email != null && !email.trim().isEmpty() && !isValidEmail(email)) {
            throw new ValidationException(String.format("Field '%s' must be a valid email address", fieldName));
        }
    }
}
```

## Usage Examples

### Creating an Entity

```java
@Entity
@Table(name = "users")
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class User extends BaseEntity {
    @Column(name = "username", nullable = false, unique = true)
    private String username;
    
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;
}
```

### Creating a Repository

```java
@Repository
public interface UserRepository extends BaseRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
}
```

### Creating a Service

```java
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService extends BaseService<User, Long> {
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        super(userRepository);
    }
    
    @Override
    protected String getEntityName() {
        return "User";
    }
    
    @Override
    protected void updateEntityFields(User existingUser, User newUser) {
        existingUser.setUsername(newUser.getUsername());
        existingUser.setEmail(newUser.getEmail());
        existingUser.setRole(newUser.getRole());
    }
    
    @Override
    protected String getCurrentUser() {
        // Implementation to get current user from security context
        return "system";
    }
    
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username: " + username));
    }
}
```

### Creating a Controller

```java
@RestController
@RequestMapping("/api/v1/users")
@Slf4j
@RequiredArgsConstructor
public class UserController extends BaseController {
    private final UserService userService;
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUser(@PathVariable Long id) {
        User user = userService.findById(id);
        UserDto userDto = UserDto.fromEntity(user);
        return success(userDto);
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .role(request.getRole())
                .tenantId(getTenantId())
                .build();
        
        User savedUser = userService.save(user);
        UserDto userDto = UserDto.fromEntity(savedUser);
        return created(userDto);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return noContent();
    }
}
```

### Creating a DTO

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@EqualsAndHashCode
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private AuditInfo auditInfo;
    
    public static UserDto fromEntity(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .auditInfo(AuditInfo.builder()
                        .createdAt(user.getCreatedAt())
                        .updatedAt(user.getUpdatedAt())
                        .createdBy(user.getCreatedBy())
                        .updatedBy(user.getUpdatedBy())
                        .tenantId(user.getTenantId())
                        .version(user.getVersion())
                        .deleted(user.isDeleted())
                        .build())
                .build();
    }
}
```

## Building and Installation

### Prerequisites
- Java 21
- Maven 3.8+

### Build
```bash
cd backend/commons
mvn clean install
```

### Usage in Other Services
Add the Commons library as a dependency in your service's `pom.xml`:

```xml
<dependency>
    <groupId>com.chrono</groupId>
    <artifactId>commons</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Best Practices

1. **Extend Base Classes**: Always extend the appropriate base classes for entities, repositories, services, and controllers
2. **Use Lombok**: Leverage Lombok annotations to reduce boilerplate code
3. **Consistent Error Handling**: Use the provided exception classes and error codes
4. **Validation**: Use ValidationUtils for common validation operations
5. **Audit Trail**: Always implement audit information in entities
6. **Multi-tenancy**: Use tenant ID for data isolation
7. **Logging**: Use @Slf4j for consistent logging

## Contributing

When contributing to the Commons library:

1. Follow the coding standards
2. Add comprehensive tests
3. Update documentation
4. Ensure backward compatibility
5. Use appropriate Lombok annotations
6. Follow the package structure

## Versioning

The Commons library follows semantic versioning (SemVer):
- **Major**: Breaking changes
- **Minor**: New features (backward compatible)
- **Patch**: Bug fixes (backward compatible)

---

For more information, see the main project documentation.
