# Coding Standards - Chrono Application

## Overview

This document outlines the coding standards and best practices for the Chrono application development. It covers Java, Spring Boot, Angular, and general development guidelines.

## Java Coding Standards

### General Principles

1. **Clean Code**: Write readable, maintainable, and self-documenting code
2. **SOLID Principles**: Follow Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion principles
3. **DRY (Don't Repeat Yourself)**: Avoid code duplication
4. **KISS (Keep It Simple, Stupid)**: Prefer simple solutions over complex ones

### Naming Conventions

#### Classes and Interfaces
- Use PascalCase for class and interface names
- Use descriptive names that indicate purpose
- Examples: `UserService`, `AuthenticationController`, `BaseEntity`

#### Methods and Variables
- Use camelCase for method and variable names
- Use descriptive names that indicate purpose
- Examples: `findUserById()`, `userRepository`, `isActive`

#### Constants
- Use UPPER_SNAKE_CASE for constants
- Examples: `MAX_RETRY_ATTEMPTS`, `DEFAULT_PAGE_SIZE`

#### Packages
- Use lowercase for package names
- Use reverse domain notation: `com.chrono.service`
- Examples: `com.chrono.auth.controller`, `com.chrono.user.service`

### Code Organization

#### Package Structure
```
com.chrono.{service}/
├── controller/     # REST controllers
├── service/        # Business logic services
├── repository/     # Data access layer
├── entity/         # JPA entities
├── dto/           # Data Transfer Objects
├── config/        # Configuration classes
├── exception/     # Custom exceptions
└── util/          # Utility classes
```

#### Class Structure
1. **Static imports** (if any)
2. **Package declaration**
3. **Import statements**
4. **Class-level annotations**
5. **Class declaration**
6. **Constants**
7. **Instance variables**
8. **Constructors**
9. **Public methods**
10. **Protected methods**
11. **Private methods**

### Lombok Usage

#### Required Annotations

**For DTOs and Models:**
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@EqualsAndHashCode
public class UserDto {
    // fields
}
```

**For Entities:**
```java
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Auditable {
    // fields
}
```

**For Services:**
```java
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService extends BaseService<User, Long> {
    // implementation
}
```

**For Controllers:**
```java
@RestController
@RequestMapping("/api/v1/users")
@Slf4j
@RequiredArgsConstructor
public class UserController extends BaseController {
    // implementation
}
```

#### Lombok Best Practices

1. **Use `@Data` sparingly**: Only for simple DTOs and value objects
2. **Prefer `@Getter` and `@Setter`**: For more control over access
3. **Use `@Builder`**: For complex object construction
4. **Use `@Slf4j`**: For logging instead of manual logger creation
5. **Use `@RequiredArgsConstructor`**: For dependency injection
6. **Use `@ToString` and `@EqualsAndHashCode`**: For proper object comparison

### Exception Handling

#### Custom Exceptions
- Extend `ChronoException` for all custom exceptions
- Use descriptive error codes and messages
- Include appropriate HTTP status codes

```java
public class UserNotFoundException extends ChronoException {
    public UserNotFoundException(Long userId) {
        super(ErrorConstants.USER_NOT_FOUND, 
              String.format("User with ID %d not found", userId), 
              404);
    }
}
```

#### Exception Handling in Controllers
- Use `@ExceptionHandler` for specific exceptions
- Extend `BaseController` for common exception handling
- Log exceptions appropriately
- Return standardized error responses

### Validation

#### Bean Validation
- Use `@Valid` for request validation
- Use `@Validated` for service-level validation
- Define custom validation annotations when needed

```java
@PostMapping
public ResponseEntity<ApiResponse<UserDto>> createUser(
    @Valid @RequestBody CreateUserRequest request) {
    // implementation
}
```

#### Custom Validation
- Use `ValidationUtils` for common validation operations
- Create custom validators for complex business rules
- Validate at service layer for business logic validation

### Logging

#### Logging Levels
- **ERROR**: For errors that need immediate attention
- **WARN**: For potentially harmful situations
- **INFO**: For general application flow
- **DEBUG**: For detailed debugging information
- **TRACE**: For very detailed debugging information

#### Logging Best Practices
- Use structured logging with appropriate context
- Include correlation IDs for request tracking
- Log at appropriate levels
- Avoid logging sensitive information

```java
@Slf4j
public class UserService {
    public User findUser(Long id) {
        log.debug("Finding user with ID: {}", id);
        // implementation
        log.info("User found: {}", user.getUsername());
        return user;
    }
}
```

### Testing

#### Unit Testing
- Use JUnit 5 for unit tests
- Use Mockito for mocking dependencies
- Test all public methods
- Use descriptive test names

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    void shouldFindUserById() {
        // given
        Long userId = 1L;
        User user = User.builder().id(userId).username("test").build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // when
        User result = userService.findById(userId);
        
        // then
        assertThat(result).isEqualTo(user);
        verify(userRepository).findById(userId);
    }
}
```

#### Integration Testing
- Use `@SpringBootTest` for integration tests
- Use `@Testcontainers` for database tests
- Test complete workflows
- Use `@Transactional` for test data cleanup

### Database Access

#### Repository Pattern
- Extend `BaseRepository` for common operations
- Use Spring Data JPA for simple queries
- Use `@Query` for complex queries
- Use `@Modifying` for update/delete operations

```java
@Repository
public interface UserRepository extends BaseRepository<User, Long> {
    Optional<User> findByUsername(String username);
    
    @Query("SELECT u FROM User u WHERE u.email = ?1 AND u.tenantId = ?2")
    Optional<User> findByEmailAndTenantId(String email, String tenantId);
}
```

#### Entity Design
- Extend `BaseEntity` for common fields
- Use appropriate JPA annotations
- Implement proper relationships
- Use optimistic locking with `@Version`

### Security

#### Authentication and Authorization
- Use Spring Security for authentication
- Implement JWT-based authentication
- Use role-based access control (RBAC)
- Validate permissions at service layer

#### Input Validation
- Validate all user inputs
- Use Bean Validation annotations
- Sanitize inputs to prevent injection attacks
- Use parameterized queries

### Performance

#### Caching
- Use Spring Cache for method-level caching
- Cache frequently accessed data
- Use appropriate cache eviction strategies
- Monitor cache hit rates

#### Database Optimization
- Use appropriate indexes
- Optimize queries for performance
- Use pagination for large datasets
- Use connection pooling

### Documentation

#### Code Documentation
- Use JavaDoc for public APIs
- Document complex business logic
- Keep documentation up to date
- Use meaningful comments

```java
/**
 * Creates a new user with the specified details.
 * 
 * @param request The user creation request
 * @return The created user DTO
 * @throws ValidationException if the request is invalid
 * @throws UserAlreadyExistsException if a user with the same email already exists
 */
public UserDto createUser(CreateUserRequest request) {
    // implementation
}
```

#### API Documentation
- Use OpenAPI/Swagger for API documentation
- Document all endpoints, parameters, and responses
- Include example requests and responses
- Keep documentation synchronized with code

## Angular Coding Standards

### General Principles

1. **Component-Based Architecture**: Use Angular components for UI elements
2. **TypeScript**: Use TypeScript for type safety
3. **Reactive Programming**: Use RxJS for asynchronous operations
4. **Single Responsibility**: Each component/service should have one responsibility

### Naming Conventions

#### Components
- Use PascalCase for component names
- Use descriptive names that indicate purpose
- Examples: `UserListComponent`, `AuthenticationService`

#### Files
- Use kebab-case for file names
- Use descriptive names that indicate purpose
- Examples: `user-list.component.ts`, `authentication.service.ts`

### Component Structure

#### Component Class
```typescript
@Component({
  selector: 'app-user-list',
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.scss']
})
export class UserListComponent implements OnInit, OnDestroy {
  // properties
  // constructor
  // lifecycle hooks
  // methods
}
```

#### Template Structure
```html
<!-- Component template -->
<div class="user-list">
  <!-- Header -->
  <div class="header">
    <h2>Users</h2>
  </div>
  
  <!-- Content -->
  <div class="content">
    <!-- User list -->
  </div>
  
  <!-- Footer -->
  <div class="footer">
    <!-- Pagination -->
  </div>
</div>
```

### Service Design

#### Service Structure
```typescript
@Injectable({
  providedIn: 'root'
})
export class UserService {
  private readonly apiUrl = environment.apiUrl + '/users';
  
  constructor(private http: HttpClient) {}
  
  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(this.apiUrl);
  }
}
```

### State Management

#### Using Services for State
- Use services for shared state
- Use BehaviorSubject for reactive state
- Implement proper error handling
- Use appropriate lifecycle hooks

### Error Handling

#### Global Error Handling
- Use Angular's ErrorHandler for global error handling
- Implement proper error boundaries
- Show user-friendly error messages
- Log errors appropriately

### Testing

#### Unit Testing
- Use Jasmine and Karma for unit tests
- Test all public methods
- Use TestBed for dependency injection
- Mock external dependencies

```typescript
describe('UserService', () => {
  let service: UserService;
  let httpMock: HttpTestingController;
  
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [UserService]
    });
    service = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });
  
  it('should retrieve users', () => {
    const mockUsers = [{ id: 1, name: 'John' }];
    
    service.getUsers().subscribe(users => {
      expect(users).toEqual(mockUsers);
    });
    
    const req = httpMock.expectOne('/api/users');
    expect(req.request.method).toBe('GET');
    req.flush(mockUsers);
  });
});
```

## General Development Guidelines

### Version Control

#### Git Workflow
- Use feature branches for development
- Write descriptive commit messages
- Use conventional commit format
- Review code before merging

#### Commit Message Format
```
type(scope): description

[optional body]

[optional footer]
```

Examples:
- `feat(auth): add JWT authentication`
- `fix(user): resolve user creation validation issue`
- `docs(api): update API documentation`

### Code Review

#### Review Checklist
- [ ] Code follows coding standards
- [ ] Tests are included and passing
- [ ] Documentation is updated
- [ ] Security considerations are addressed
- [ ] Performance implications are considered
- [ ] Error handling is appropriate

### Documentation

#### Required Documentation
- API documentation (OpenAPI/Swagger)
- Architecture documentation
- Deployment documentation
- User guides (if applicable)

#### Documentation Standards
- Use clear and concise language
- Include examples where appropriate
- Keep documentation up to date
- Use consistent formatting

### Security

#### Security Checklist
- [ ] Input validation is implemented
- [ ] Authentication is properly configured
- [ ] Authorization is enforced
- [ ] Sensitive data is encrypted
- [ ] Logs don't contain sensitive information
- [ ] Dependencies are up to date

### Performance

#### Performance Guidelines
- Use appropriate caching strategies
- Optimize database queries
- Minimize network requests
- Use lazy loading where appropriate
- Monitor application performance

### Monitoring and Logging

#### Monitoring
- Implement health checks
- Monitor application metrics
- Set up alerting for critical issues
- Track user experience metrics

#### Logging
- Use structured logging
- Include correlation IDs
- Log at appropriate levels
- Implement log aggregation

---

**Note**: These coding standards should be followed by all developers working on the Chrono application. Regular code reviews should ensure compliance with these standards.