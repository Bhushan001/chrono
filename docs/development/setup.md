# Development Setup

## Overview

This guide provides comprehensive instructions for setting up the Chrono application development environment. It covers all prerequisites, tools, and step-by-step setup procedures for both backend and frontend development.

## Prerequisites

### System Requirements

#### Operating System
- **macOS**: 10.15+ (Catalina or later)
- **Windows**: Windows 10/11 (64-bit)
- **Linux**: Ubuntu 20.04+, CentOS 8+, or RHEL 8+

#### Hardware Requirements
- **CPU**: Intel i5/AMD Ryzen 5 or better (4+ cores recommended)
- **RAM**: 8GB minimum, 16GB recommended
- **Storage**: 20GB free space minimum
- **Network**: Stable internet connection for dependency downloads

### Required Software

#### Java Development Kit (JDK)
- **Version**: OpenJDK 21 or Oracle JDK 21
- **Download**: [Adoptium](https://adoptium.net/) or [Oracle](https://www.oracle.com/java/technologies/downloads/)
- **Verification**: `java -version` should show version 21.x.x

#### Node.js and npm
- **Version**: Node.js 18+ and npm 9+
- **Download**: [Node.js Official](https://nodejs.org/)
- **Verification**: 
  ```bash
  node --version  # Should show v18.x.x or higher
  npm --version   # Should show 9.x.x or higher
  ```

#### PostgreSQL Database
- **Version**: PostgreSQL (latest stable version)
- **Download**: [PostgreSQL Official](https://www.postgresql.org/download/)
- **Alternative**: Docker container for development

#### Git
- **Version**: Git 2.30+
- **Download**: [Git Official](https://git-scm.com/)
- **Verification**: `git --version`

#### IDE/Editor
- **IntelliJ IDEA**: Community or Ultimate Edition
- **VS Code**: With recommended extensions
- **Alternative**: Eclipse, NetBeans, or any Java IDE

## Development Environment Setup

### 1. Clone the Repository

```bash
# Clone the main repository
git clone https://github.com/your-org/chrono.git
cd chrono

# Verify the structure
ls -la
```

Expected directory structure:
```
chrono/
├── backend/
├── frontend/
├── docs/
├── database/
└── implementation_plan.md
```

### 2. Database Setup

#### Option A: Local PostgreSQL Installation

1. **Install PostgreSQL**:
   ```bash
   # macOS (using Homebrew)
   brew install postgresql@15
   brew services start postgresql@15
   
   # Ubuntu/Debian
   sudo apt update
   sudo apt install postgresql postgresql-contrib
   sudo systemctl start postgresql
   sudo systemctl enable postgresql
   
   # Windows
   # Download and install from https://www.postgresql.org/download/windows/
   ```

2. **Create Database and User**:
   ```bash
   # Connect to PostgreSQL as superuser
   sudo -u postgres psql
   
   # Create database and user
   CREATE DATABASE chrono_db;
   CREATE USER chrono_user WITH PASSWORD 'chrono_password';
   GRANT ALL PRIVILEGES ON DATABASE chrono_db TO chrono_user;
   ALTER USER chrono_user CREATEDB;
   \q
   ```

3. **Verify Connection**:
   ```bash
   psql -h localhost -U chrono_user -d chrono_db
   # Enter password when prompted
   ```

#### Option B: Docker PostgreSQL (Recommended for Development)

1. **Create Docker Compose File**:
   ```bash
   # Create docker-compose.yml in project root
   cat > docker-compose.yml << EOF
   version: '3.8'
   services:
     postgres:
       image: postgres:15
       container_name: chrono_postgres
       environment:
         POSTGRES_DB: chrono_db
         POSTGRES_USER: chrono_user
         POSTGRES_PASSWORD: chrono_password
       ports:
         - "5432:5432"
       volumes:
         - postgres_data:/var/lib/postgresql/data
         - ./database/scripts:/docker-entrypoint-initdb.d
       networks:
         - chrono_network
   
   volumes:
     postgres_data:
   
   networks:
     chrono_network:
       driver: bridge
   EOF
   ```

2. **Start PostgreSQL Container**:
   ```bash
   docker-compose up -d postgres
   
   # Verify container is running
   docker ps
   
   # Check logs
   docker logs chrono_postgres
   ```

3. **Initialize Database Schema**:
   ```bash
   # Run database initialization scripts
   psql -h localhost -U chrono_user -d chrono_db -f database/scripts/init.sql
   ```

### 3. Backend Setup

#### Step 1: Import Projects into IntelliJ IDEA

1. **Open IntelliJ IDEA**
2. **Import Projects**:
   - File → Open → Select `chrono/backend/commons`
   - Repeat for each service directory
   - Or use "Open as Project" for the entire backend folder

3. **Configure Maven Settings**:
   ```xml
   <!-- settings.xml in ~/.m2/ -->
   <settings>
     <profiles>
       <profile>
         <id>chrono</id>
         <properties>
           <java.version>17</java.version>
           <maven.compiler.source>17</maven.compiler.source>
           <maven.compiler.target>17</maven.compiler.target>
         </properties>
       </profile>
     </profiles>
     <activeProfiles>
       <activeProfile>chrono</activeProfile>
     </activeProfiles>
   </settings>
   ```

#### Step 2: Build Commons Library

```bash
cd backend/commons
mvn clean install
```

#### Step 3: Configure Service Properties

Create `application-dev.yml` for each service:

**Service Registry** (`backend/service-registry/src/main/resources/application-dev.yml`):
```yaml
server:
  port: 8761

spring:
  application:
    name: service-registry
  cloud:
    netflix:
      eureka:
        server:
          enable-self-preservation: false
          eviction-interval-timer-in-ms: 1000
        client:
          register-with-eureka: false
          fetch-registry: false
```

**API Gateway** (`backend/api-gateway/src/main/resources/application-dev.yml`):
```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/v1/auth/**
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/v1/users/**
        # Add other service routes
    netflix:
      eureka:
        client:
          service-url:
            defaultZone: http://localhost:8761/eureka/

logging:
  level:
    org.springframework.cloud.gateway: DEBUG
```

**Auth Service** (`backend/auth/src/main/resources/application-dev.yml`):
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
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
  cloud:
    netflix:
      eureka:
        client:
          service-url:
            defaultZone: http://localhost:8761/eureka/

jwt:
  secret: your-super-secret-jwt-key-for-development-only
  expiration: 900000 # 15 minutes
  refresh-expiration: 604800000 # 7 days

logging:
  level:
    com.chrono.auth: DEBUG
```

#### Step 4: Start Services in Order

1. **Start Service Registry**:
   ```bash
   cd backend/service-registry
   mvn spring-boot:run
   # Verify at http://localhost:8761
   ```

2. **Start API Gateway**:
   ```bash
   cd backend/api-gateway
   mvn spring-boot:run
   # Verify at http://localhost:8080
   ```

3. **Start Auth Service**:
   ```bash
   cd backend/auth
   mvn spring-boot:run
   # Verify at http://localhost:8081/actuator/health
   ```

4. **Start Other Services**:
   ```bash
   # User Service
   cd backend/user && mvn spring-boot:run
   
   # Mapper Service
   cd backend/mapper && mvn spring-boot:run
   
   # Engine Service
   cd backend/engine && mvn spring-boot:run
   
   # Orchestrator Service
   cd backend/orchestrator && mvn spring-boot:run
   
   # ETL Service
   cd backend/etl && mvn spring-boot:run
   ```

### 4. Frontend Setup

#### Step 1: Install Angular CLI

```bash
# Install Angular CLI globally
npm install -g @angular/cli@latest

# Verify installation
ng version
```

#### Step 2: Setup Frontend Project

```bash
cd frontend/web

# Install dependencies
npm install

# Verify TailwindCSS installation
npm list tailwindcss
```

#### Step 3: Configure Environment

Create `src/environments/environment.ts`:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api/v1',
  authUrl: 'http://localhost:8080/api/v1/auth',
  userUrl: 'http://localhost:8080/api/v1/users',
  mapperUrl: 'http://localhost:8080/api/v1/mapper',
  engineUrl: 'http://localhost:8080/api/v1/engine',
  orchestratorUrl: 'http://localhost:8080/api/v1/orchestrator',
  etlUrl: 'http://localhost:8080/api/v1/etl'
};
```

#### Step 4: Start Frontend Development Server

```bash
# Start development server
ng serve

# Verify at http://localhost:4200
```

### 5. Development Tools Setup

#### IntelliJ IDEA Configuration

1. **Install Recommended Plugins**:
   - Spring Boot
   - Spring Security
   - Database Tools and SQL
   - Docker
   - Git Integration
   - Maven Integration

2. **Configure Code Style**:
   - File → Settings → Editor → Code Style
   - Import project code style settings

3. **Configure Run Configurations**:
   - Create run configurations for each service
   - Set VM options: `-Dspring.profiles.active=dev`

#### VS Code Configuration

1. **Install Extensions**:
   ```json
   {
     "recommendations": [
       "ms-vscode.vscode-typescript-next",
       "angular.ng-template",
       "bradlc.vscode-tailwindcss",
       "ms-vscode.vscode-json",
       "redhat.java",
       "vscjava.vscode-spring-boot-dashboard",
       "vscjava.vscode-spring-initializr"
     ]
   }
   ```

2. **Workspace Settings**:
   ```json
   {
     "typescript.preferences.importModuleSpecifier": "relative",
     "editor.formatOnSave": true,
     "editor.codeActionsOnSave": {
       "source.organizeImports": true
     }
   }
   ```

#### Database Tools

1. **pgAdmin** (PostgreSQL GUI):
   - Download from [pgAdmin](https://www.pgadmin.org/)
   - Connect to localhost:5432
   - Database: chrono_db
   - Username: chrono_user

2. **DBeaver** (Universal Database Tool):
   - Download from [DBeaver](https://dbeaver.io/)
   - Connect to PostgreSQL
   - Browse and manage database

## Verification and Testing

### 1. Service Health Checks

```bash
# Service Registry
curl http://localhost:8761/actuator/health

# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8081/actuator/health

# User Service
curl http://localhost:8082/actuator/health
```

### 2. Database Connection Test

```bash
# Test database connection
psql -h localhost -U chrono_user -d chrono_db -c "SELECT version();"
```

### 3. Frontend Build Test

```bash
cd frontend/web
ng build --configuration development
```

### 4. API Endpoint Testing

```bash
# Test API Gateway routing
curl http://localhost:8080/api/v1/auth/health

# Test service discovery
curl http://localhost:8761/eureka/apps
```

## Troubleshooting

### Common Issues

#### 1. Port Conflicts
```bash
# Check what's using a port
lsof -i :8080
netstat -tulpn | grep :8080

# Kill process if needed
kill -9 <PID>
```

#### 2. Database Connection Issues
```bash
# Check PostgreSQL status
sudo systemctl status postgresql

# Check connection
psql -h localhost -U chrono_user -d chrono_db

# Reset password if needed
sudo -u postgres psql -c "ALTER USER chrono_user PASSWORD 'chrono_password';"
```

#### 3. Maven Build Issues
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

#### 4. Angular Build Issues
```bash
# Clear cache
npm cache clean --force
rm -rf node_modules package-lock.json
npm install

# Update Angular CLI
npm update -g @angular/cli
```

### Performance Optimization

#### 1. JVM Tuning
```bash
# Add to VM options for development
-Xms512m -Xmx2g -XX:+UseG1GC -XX:+UseStringDeduplication
```

#### 2. Database Performance
```sql
-- Enable query logging for development
ALTER SYSTEM SET log_statement = 'all';
ALTER SYSTEM SET log_min_duration_statement = 1000;
SELECT pg_reload_conf();
```

#### 3. Frontend Performance
```bash
# Enable source maps for debugging
ng serve --source-map

# Disable source maps for production
ng build --source-map=false
```

## Development Workflow

### 1. Daily Development Routine

```bash
# Start development environment
docker-compose up -d postgres
cd backend/service-registry && mvn spring-boot:run &
cd backend/api-gateway && mvn spring-boot:run &
cd backend/auth && mvn spring-boot:run &
cd frontend/web && ng serve
```

### 2. Code Quality Checks

```bash
# Backend
mvn clean verify
mvn spotbugs:check
mvn checkstyle:check

# Frontend
ng lint
ng test --watch=false
ng e2e
```

### 3. Database Migrations

```bash
# Apply migrations using Liquibase
mvn liquibase:update

# Rollback if needed
mvn liquibase:rollback -Dliquibase.rollbackCount=1

# Generate changelog from existing database
mvn liquibase:diff

# Validate changelog
mvn liquibase:validate
```

## Next Steps

1. **Complete Setup Verification**: Run all health checks
2. **Explore Codebase**: Review architecture and implementation
3. **Run Tests**: Execute unit and integration tests
4. **Start Development**: Begin feature development
5. **Join Team Communication**: Connect with development team

## Support and Resources

### Documentation
- [Architecture Documentation](./../architecture/)
- [API Documentation](./../development/api-documentation.md)
- [Coding Standards](./coding-standards.md)

### Tools and References
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Angular Documentation](https://angular.io/docs)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [TailwindCSS Documentation](https://tailwindcss.com/docs)

### Team Communication
- **Slack Channel**: #chrono-development
- **Email**: dev-team@chrono.com
- **Issue Tracker**: GitHub Issues
- **Wiki**: Internal development wiki

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: Development Team
