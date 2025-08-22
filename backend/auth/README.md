# Auth Service

Authentication and Authorization service for the Chrono microservices platform.

## Overview

The Auth Service provides:
- User registration and authentication
- JWT token generation and validation
- Role-based access control
- Account management (lock/unlock, password reset)
- Multi-tenant support

## Features

### Authentication
- User registration with validation
- Login with username/email and password
- JWT access and refresh tokens
- Password encryption using BCrypt
- Account lockout after failed attempts

### Authorization
- Role-based access control (PLATFORM_ADMIN, TENANT_ADMIN, TENANT_USER)
- JWT token validation
- Method-level security with @PreAuthorize

### Multi-tenancy
- Tenant-aware user management
- Default tenant support
- Tenant isolation for user operations

### Security
- Password hashing with BCrypt
- JWT token security
- Account lockout protection
- Input validation and sanitization

## Database Schema

The service uses Liquibase for database migrations and creates the following structure:

### Users Table (auth.users)
- **BaseEntity fields**: id, tenant_id, version, created_at, updated_at, created_by, updated_by, deleted, deleted_at, deleted_by
- **User fields**: username, email, password, first_name, last_name, role, is_enabled, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, last_login, failed_login_attempts, account_locked_until

## API Endpoints

### Public Endpoints
- `POST /auth/register` - Register new user
- `POST /auth/login` - User login
- `POST /auth/refresh` - Refresh access token
- `POST /auth/logout` - User logout
- `POST /auth/validate` - Validate JWT token
- `POST /auth/reset-password` - Request password reset
- `GET /auth/health` - Health check

### Protected Endpoints
- `POST /auth/change-password` - Change user password (TENANT_USER, TENANT_ADMIN, PLATFORM_ADMIN)
- `POST /auth/lock-account` - Lock user account (PLATFORM_ADMIN)
- `POST /auth/unlock-account` - Unlock user account (PLATFORM_ADMIN)

## Default Users

The service creates default users during initialization:

1. **Platform Administrator**
   - Username: `admin`
   - Email: `admin@chrono.com`
   - Password: `password`
   - Role: `PLATFORM_ADMIN`

2. **Tenant Administrator**
   - Username: `tenant_admin`
   - Email: `tenant.admin@chrono.com`
   - Password: `password`
   - Role: `TENANT_ADMIN`

3. **Demo User**
   - Username: `user`
   - Email: `user@chrono.com`
   - Password: `password`
   - Role: `TENANT_USER`

## Configuration

### Application Properties
```yaml
server:
  port: 8081

spring:
  application:
    name: auth-service
  datasource:
    url: jdbc:postgresql://localhost:5432/chrono_db
    username: chrono_user
    password: chrono_password
  jpa:
    default-schema: auth
  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.xml

jwt:
  secret: your-super-secret-jwt-key-change-in-production
  expiration: 86400000

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

## Recent Fixes

### 1. BaseEntity Integration
- **Issue**: User entity wasn't properly extending BaseEntity
- **Fix**: Added @SuperBuilder and @NoArgsConstructor annotations
- **Impact**: Proper inheritance and tenant support

### 2. Liquibase Migrations
- **Issue**: Missing database migration system
- **Fix**: Added Liquibase dependency and migration files
- **Impact**: Version-controlled database schema changes

### 3. Tenant Support
- **Issue**: No multi-tenant support
- **Fix**: Added tenant-aware repository methods and tenant context
- **Impact**: Multi-tenant user management

### 4. JPA Auditing
- **Issue**: Missing audit fields population
- **Fix**: Added @EnableJpaAuditing and AuditorAware configuration
- **Impact**: Automatic audit trail for all entities

### 5. Repository Methods
- **Issue**: Repository methods didn't handle soft deletes
- **Fix**: Updated all queries to include `deleted = false` condition
- **Impact**: Proper soft delete functionality

### 6. Default Users
- **Issue**: No default users for testing
- **Fix**: Added Liquibase migration to create default users
- **Impact**: Ready-to-use demo environment

## Testing

Run the integration tests:
```bash
mvn test -Dspring.profiles.active=test
```

The tests verify:
- User registration and login
- JWT token generation
- Duplicate username/email handling
- Default user creation
- Health endpoint functionality

## Dependencies

- Spring Boot 3.2.5
- Spring Security
- Spring Data JPA
- Liquibase
- PostgreSQL
- Redis
- JWT (jjwt)
- Lombok
- Eureka Client

## Build and Run

```bash
# Build the service
mvn clean package

# Run the service
java -jar target/auth-1.0.0.jar

# Or with Maven
mvn spring-boot:run
```

## Docker

```bash
# Build Docker image
docker build -t chrono-auth .

# Run with Docker Compose
docker-compose up auth-service
```

## Monitoring

The service exposes metrics via Spring Boot Actuator:
- Health checks: `/actuator/health`
- Metrics: `/actuator/metrics`
- Prometheus: `/actuator/prometheus`

## Security Considerations

1. **JWT Secret**: Change the default JWT secret in production
2. **Password Policy**: Implement stronger password requirements
3. **Rate Limiting**: Add rate limiting for login attempts
4. **HTTPS**: Use HTTPS in production
5. **Token Expiration**: Configure appropriate token expiration times
6. **Audit Logging**: Monitor authentication events
