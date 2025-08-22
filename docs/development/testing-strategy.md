# Testing Strategy - Chrono Application

## Overview

This document outlines the comprehensive testing strategy for the Chrono application, covering unit, integration, end-to-end, and performance testing approaches.

## Testing Pyramid

```
                    /\
                   /  \
                  / E2E \     (Few, High-level)
                 /______\
                /        \
               /Integration\  (Some, Mid-level)
              /____________\
             /              \
            /    Unit Tests  \  (Many, Low-level)
           /__________________\
```

## Unit Testing

### Backend Unit Tests

#### Service Layer Testing
```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserService userService;
    
    @Test
    void shouldCreateUser_WhenValidRequestProvided() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("john@example.com")
                .firstName("John")
                .lastName("Doe")
                .password("Password123!")
                .build();
        
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        
        // When
        UserDto result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
    }
}
```

#### Controller Layer Testing
```java
@WebMvcTest(UserController.class)
class UserControllerTest {
    
    @Autowired private MockMvc mockMvc;
    @MockBean private UserService userService;
    
    @Test
    void shouldReturnUser_WhenValidIdProvided() throws Exception {
        // Given
        UserDto userDto = UserDto.builder().id(1L).email("john@example.com").build();
        when(userService.findById(1L)).thenReturn(Optional.of(userDto));
        
        // When & Then
        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }
}
```

### Frontend Unit Tests

#### Component Testing
```typescript
describe('UserProfileComponent', () => {
  let component: UserProfileComponent;
  let fixture: ComponentFixture<UserProfileComponent>;
  let userService: jasmine.SpyObj<UserService>;

  beforeEach(async () => {
    const userServiceSpy = jasmine.createSpyObj('UserService', ['getUserById']);
    
    await TestBed.configureTestingModule({
      declarations: [UserProfileComponent],
      providers: [{ provide: UserService, useValue: userServiceSpy }]
    }).compileComponents();

    fixture = TestBed.createComponent(UserProfileComponent);
    component = fixture.componentInstance;
    userService = TestBed.inject(UserService) as jasmine.SpyObj<UserService>;
  });

  it('should load user on init', () => {
    // Given
    const mockUser = { id: 1, email: 'john@example.com' };
    userService.getUserById.and.returnValue(of(mockUser));

    // When
    component.userId = 1;
    component.ngOnInit();

    // Then
    expect(component.user).toEqual(mockUser);
  });
});
```

#### Service Testing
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

  it('should get user by id', () => {
    // Given
    const mockUser = { id: 1, email: 'john@example.com' };

    // When
    service.getUserById(1).subscribe(user => {
      expect(user).toEqual(mockUser);
    });

    // Then
    const req = httpMock.expectOne('/api/v1/users/1');
    expect(req.request.method).toBe('GET');
    req.flush(mockUser);
  });
});
```

## Integration Testing

### Backend Integration Tests

#### Repository Integration
```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIntegrationTest {
    
    @Autowired private UserRepository userRepository;
    @Autowired private TestEntityManager entityManager;
    
    @Test
    void shouldFindUserByEmail_WhenUserExists() {
        // Given
        User user = User.builder()
                .email("john@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();
        entityManager.persistAndFlush(user);
        
        // When
        Optional<User> result = userRepository.findByEmail("john@example.com");
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("john@example.com");
    }
}
```

#### API Integration Tests
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class UserApiIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreateAndRetrieveUser() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("john@example.com")
                .firstName("John")
                .lastName("Doe")
                .password("Password123!")
                .build();
        
        // When - Create user
        ResponseEntity<ApiResponse<UserDto>> createResponse = restTemplate.postForEntity(
                "/api/v1/users", request, new ParameterizedTypeReference<ApiResponse<UserDto>>() {});
        
        // Then
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        
        // When - Retrieve user
        Long userId = createResponse.getBody().getData().getId();
        ResponseEntity<ApiResponse<UserDto>> getResponse = restTemplate.getForEntity(
                "/api/v1/users/" + userId, new ParameterizedTypeReference<ApiResponse<UserDto>>() {});
        
        // Then
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
```

## End-to-End Testing

### Cypress E2E Tests
```typescript
describe('User Management', () => {
  beforeEach(() => {
    cy.visit('/login');
  });

  it('should allow user to register and login', () => {
    // Register new user
    cy.visit('/register');
    cy.get('[data-testid=email-input]').type('test@example.com');
    cy.get('[data-testid=firstName-input]').type('John');
    cy.get('[data-testid=lastName-input]').type('Doe');
    cy.get('[data-testid=password-input]').type('Password123!');
    cy.get('[data-testid=register-button]').click();
    
    // Verify registration success
    cy.url().should('include', '/login');
    cy.get('[data-testid=success-message]').should('contain', 'Registration successful');
    
    // Login
    cy.get('[data-testid=email-input]').type('test@example.com');
    cy.get('[data-testid=password-input]').type('Password123!');
    cy.get('[data-testid=login-button]').click();
    
    // Verify login success
    cy.url().should('include', '/dashboard');
    cy.get('[data-testid=user-menu]').should('contain', 'John Doe');
  });

  it('should display user profile', () => {
    // Login first
    cy.login('test@example.com', 'Password123!');
    
    // Navigate to profile
    cy.visit('/profile');
    
    // Verify profile data
    cy.get('[data-testid=user-email]').should('contain', 'test@example.com');
    cy.get('[data-testid=user-name]').should('contain', 'John Doe');
  });
});
```

### Playwright E2E Tests
```typescript
import { test, expect } from '@playwright/test';

test.describe('User Authentication', () => {
  test('should register and login successfully', async ({ page }) => {
    // Register
    await page.goto('/register');
    await page.fill('[data-testid=email-input]', 'test@example.com');
    await page.fill('[data-testid=firstName-input]', 'John');
    await page.fill('[data-testid=lastName-input]', 'Doe');
    await page.fill('[data-testid=password-input]', 'Password123!');
    await page.click('[data-testid=register-button]');
    
    // Verify registration
    await expect(page).toHaveURL(/.*login/);
    await expect(page.locator('[data-testid=success-message]')).toContainText('Registration successful');
    
    // Login
    await page.fill('[data-testid=email-input]', 'test@example.com');
    await page.fill('[data-testid=password-input]', 'Password123!');
    await page.click('[data-testid=login-button]');
    
    // Verify login
    await expect(page).toHaveURL(/.*dashboard/);
    await expect(page.locator('[data-testid=user-menu]')).toContainText('John Doe');
  });
});
```

## Performance Testing

### Load Testing with JMeter
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2" properties="5.0">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="User API Load Test">
      <elementProp name="TestPlan.arguments" elementType="Arguments">
        <collectionProp name="Arguments.arguments"/>
      </elementProp>
      <boolProp name="TestPlan.functional_mode">false</boolProp>
      <stringProp name="TestPlan.comments"></stringProp>
      <boolProp name="TestPlan.tearDown_on_shutdown">true</boolProp>
      <boolProp name="TestPlan.serialize_threadgroups">false</boolProp>
    </TestPlan>
    <hashTree>
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="User API Thread Group">
        <elementProp name="ThreadGroup.main_controller" elementType="LoopController">
          <boolProp name="LoopController.continue_forever">false</boolProp>
          <stringProp name="LoopController.loops">10</stringProp>
        </elementProp>
        <stringProp name="ThreadGroup.num_threads">50</stringProp>
        <stringProp name="ThreadGroup.ramp_time">10</stringProp>
        <boolProp name="ThreadGroup.scheduler">false</boolProp>
        <stringProp name="ThreadGroup.duration"></stringProp>
        <stringProp name="ThreadGroup.delay"></stringProp>
      </ThreadGroup>
      <hashTree>
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="Get Users">
          <elementProp name="HTTPsampler.Arguments" elementType="Arguments">
            <collectionProp name="Arguments.arguments"/>
          </elementProp>
          <stringProp name="HTTPSampler.domain">localhost</stringProp>
          <stringProp name="HTTPSampler.port">8080</stringProp>
          <stringProp name="HTTPSampler.protocol">http</stringProp>
          <stringProp name="HTTPSampler.path">/api/v1/users</stringProp>
          <stringProp name="HTTPSampler.method">GET</stringProp>
        </HTTPSamplerProxy>
        <hashTree/>
      </hashTree>
    </hashTree>
  </hashTree>
</jmeterTestPlan>
```

### Performance Testing with Artillery
```yaml
config:
  target: 'http://localhost:8080'
  phases:
    - duration: 60
      arrivalRate: 10
      name: "Warm up"
    - duration: 300
      arrivalRate: 50
      name: "Sustained load"
    - duration: 60
      arrivalRate: 100
      name: "Peak load"

scenarios:
  - name: "User API Flow"
    weight: 70
    flow:
      - get:
          url: "/api/v1/users"
          expect:
            - statusCode: 200
      - think: 1
      - get:
          url: "/api/v1/users/1"
          expect:
            - statusCode: 200

  - name: "User Creation Flow"
    weight: 30
    flow:
      - post:
          url: "/api/v1/users"
          json:
            email: "test@example.com"
            firstName: "John"
            lastName: "Doe"
            password: "Password123!"
          expect:
            - statusCode: 201
```

## Security Testing

### OWASP ZAP Security Testing
```bash
# Run ZAP security scan
zap-cli quick-scan --self-contained \
  --spider http://localhost:4200 \
  --ajax-spider \
  --scan \
  --alert-level High \
  --auto
```

### Security Test Cases
```java
@SpringBootTest
class SecurityIntegrationTest {
    
    @Autowired private TestRestTemplate restTemplate;
    
    @Test
    void shouldRequireAuthentication_ForProtectedEndpoints() {
        // Given - No authentication
        
        // When & Then
        ResponseEntity<String> response = restTemplate.getForEntity("/api/v1/users", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
    
    @Test
    void shouldPreventSqlInjection() {
        // Given
        String maliciousInput = "'; DROP TABLE users; --";
        
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/users?search=" + maliciousInput, String.class);
        
        // Then
        assertThat(response.getStatusCode()).isNotEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    @Test
    void shouldPreventXssAttack() {
        // Given
        String xssPayload = "<script>alert('xss')</script>";
        
        // When
        CreateUserRequest request = CreateUserRequest.builder()
                .firstName(xssPayload)
                .email("test@example.com")
                .build();
        
        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/users", request, String.class);
        
        // Then
        assertThat(response.getBody()).doesNotContain("<script>");
    }
}
```

## Test Data Management

### Test Data Builders
```java
public class UserTestDataBuilder {
    
    public static User.UserBuilder aUser() {
        return User.builder()
                .email("john.doe@example.com")
                .firstName("John")
                .lastName("Doe")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now());
    }
    
    public static CreateUserRequest.CreateUserRequestBuilder aCreateUserRequest() {
        return CreateUserRequest.builder()
                .email("john.doe@example.com")
                .firstName("John")
                .lastName("Doe")
                .password("Password123!");
    }
}
```

### Test Database Setup
```java
@TestConfiguration
public class TestDatabaseConfig {
    
    @Bean
    @Primary
    public DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:test-schema.sql")
                .addScript("classpath:test-data.sql")
                .build();
    }
}
```

## Test Automation

### CI/CD Pipeline Integration
```yaml
# GitHub Actions workflow
name: Test Suite

on: [push, pull_request]

jobs:
  unit-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up Java
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run unit tests
        run: mvn test
      - name: Upload coverage
        uses: codecov/codecov-action@v3

  integration-tests:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:15
        env:
          POSTGRES_PASSWORD: postgres
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
    steps:
      - uses: actions/checkout@v3
      - name: Run integration tests
        run: mvn verify -Dspring.profiles.active=test

  e2e-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: Install dependencies
        run: npm ci
      - name: Run E2E tests
        run: npm run e2e
```

## Test Reporting

### Coverage Reports
```xml
<!-- Maven Surefire Plugin -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.0.0</version>
    <configuration>
        <includes>
            <include>**/*Test.java</include>
        </includes>
    </configuration>
</plugin>

<!-- JaCoCo Coverage -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.8</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## Testing Best Practices

### Test Organization
- Group tests by functionality
- Use descriptive test names
- Follow AAA pattern (Arrange, Act, Assert)
- Keep tests independent and isolated
- Use meaningful test data

### Test Maintenance
- Update tests when requirements change
- Remove obsolete tests
- Refactor test code regularly
- Monitor test execution time
- Review test coverage metrics

### Test Environment
- Use separate test databases
- Mock external dependencies
- Use test containers for integration tests
- Configure test-specific properties
- Clean up test data after each test

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: Development Team
