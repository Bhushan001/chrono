# System Architecture

## Overview

The Chrono application follows a microservices architecture pattern with clear separation of concerns, service discovery, and centralized API gateway. The system is designed for scalability, maintainability, and high availability.

## Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        A[Angular 19 Frontend]
    end
    
    subgraph "Gateway Layer"
        B[API Gateway<br/>Port: 8080]
    end
    
    subgraph "Service Discovery"
        C[Eureka Server<br/>Port: 8761]
    end
    
    subgraph "Core Services"
        D[Auth Service<br/>Port: 8081]
        E[User Service<br/>Port: 8082]
        F[Tenant Service<br/>Port: 8084]
        G[Mapper Service<br/>Port: 8083]
    end
    
    subgraph "Business Services"
        H[Engine Service<br/>Port: 8085]
        I[Orchestrator Service<br/>Port: 8086]
        J[ETL Service<br/>Port: 8087]
    end
    
    subgraph "Data Layer"
        K[(PostgreSQL<br/>Port: 5432)]
    end
    
    subgraph "Shared Components"
        L[Commons Library]
    end
    
    A --> B
    B --> C
    B --> D
    B --> E
    B --> F
    B --> G
    B --> H
    B --> I
    B --> J
    
    D --> C
    E --> C
    F --> C
    G --> C
    H --> C
    I --> C
    J --> C
    
    E --> K
    F --> K
    H --> K
    J --> K
    
    D --> L
    E --> L
    F --> L
    G --> L
    H --> L
    I --> L
    J --> L
```

## Component Details

### 1. Client Layer

#### Angular 19 Frontend
- **Technology**: Angular 19 with standalone components
- **Styling**: TailwindCSS for responsive design
- **Icons**: Material Design Icons
- **Port**: 4200 (development)
- **Responsibilities**:
  - User interface rendering
  - Client-side routing
  - State management
  - API communication
  - Authentication UI

### 2. Gateway Layer

#### API Gateway (Spring Cloud Gateway)
- **Technology**: Spring Cloud Gateway
- **Port**: 8080
- **Responsibilities**:
  - Single entry point for all client requests
  - Route configuration and load balancing
  - Authentication and authorization
  - Rate limiting and throttling
  - CORS handling
  - Request/response transformation
  - API versioning

**Key Features**:
- Dynamic routing based on service discovery
- JWT token validation
- Request logging and monitoring
- Circuit breaker integration
- Response caching

### 3. Service Discovery

#### Eureka Server
- **Technology**: Netflix Eureka Server
- **Port**: 8761
- **Responsibilities**:
  - Service registration and discovery
  - Health monitoring
  - Load balancing support
  - Service metadata management

**Features**:
- Self-preservation mode
- Health check endpoints
- Service instance metadata
- Client-side load balancing

### 4. Core Services

#### Auth Service
- **Technology**: Spring Boot with Spring Security
- **Port**: 8081
- **Database**: PostgreSQL (user credentials)
- **Responsibilities**:
  - User authentication
  - JWT token generation and validation
  - Password management
  - Role-based access control
  - Session management

**Key Endpoints**:
- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `POST /auth/refresh` - Token refresh
- `POST /auth/logout` - User logout
- `GET /auth/validate` - Token validation

#### User Service
- **Technology**: Spring Boot with Spring Data JPA
- **Port**: 8082
- **Database**: PostgreSQL
- **Responsibilities**:
  - User profile management
  - User preferences
  - User CRUD operations
  - User search and filtering

**Key Endpoints**:
- `GET /users/{id}` - Get user profile
- `PUT /users/{id}` - Update user profile
- `DELETE /users/{id}` - Delete user
- `GET /users/search` - Search users
- `PUT /users/{id}/preferences` - Update preferences

#### Tenant Service
- **Technology**: Spring Boot with Spring Data JPA
- **Port**: 8084
- **Database**: PostgreSQL
- **Responsibilities**:
  - Tenant (client) management
  - Multi-tenancy orchestration
  - Client organization CRUD operations
  - Tenant configuration management
  - User count tracking per tenant

**Key Endpoints**:
- `POST /tenants` - Create new tenant
- `GET /tenants/{id}` - Get tenant details
- `PUT /tenants/{id}` - Update tenant
- `DELETE /tenants/{id}` - Delete tenant (soft delete)
- `GET /tenants/active` - Get active tenants
- `PUT /tenants/{id}/activate` - Activate tenant
- `PUT /tenants/{id}/suspend` - Suspend tenant
- `GET /tenants/{tenantId}/validate` - Validate tenant status
- `POST /tenants/{tenantId}/users/increment` - Increment user count
- `POST /tenants/{tenantId}/users/decrement` - Decrement user count

#### Mapper Service
- **Technology**: Spring Boot
- **Port**: 8083
- **Responsibilities**:
  - Data transformation and mapping
  - Format conversions
  - Schema transformations
  - Data validation

**Key Endpoints**:
- `POST /mapper/transform` - Transform data
- `POST /mapper/validate` - Validate data
- `GET /mapper/schemas` - Get available schemas
- `POST /mapper/convert` - Convert formats

### 5. Business Services

#### Engine Service
- **Technology**: Spring Boot with Spring Data JPA
- **Port**: 8085
- **Database**: PostgreSQL
- **Responsibilities**:
  - Core business logic processing
  - Algorithm execution
  - Data processing workflows
  - Business rule engine

**Key Endpoints**:
- `POST /engine/process` - Process business logic
- `GET /engine/status/{id}` - Get processing status
- `POST /engine/execute` - Execute algorithms
- `GET /engine/results/{id}` - Get results

#### Orchestrator Service
- **Technology**: Spring Boot
- **Port**: 8086
- **Responsibilities**:
  - Workflow orchestration
  - Service coordination
  - Task scheduling
  - Process management

**Key Endpoints**:
- `POST /orchestrator/workflow` - Start workflow
- `GET /orchestrator/status/{id}` - Get workflow status
- `PUT /orchestrator/pause/{id}` - Pause workflow
- `PUT /orchestrator/resume/{id}` - Resume workflow

#### ETL Service
- **Technology**: Spring Boot with Spring Data JPA
- **Port**: 8087
- **Database**: PostgreSQL
- **Responsibilities**:
  - Data extraction from various sources
  - Data transformation and cleaning
  - Data loading to target systems
  - Batch processing

**Key Endpoints**:
- `POST /etl/extract` - Extract data
- `POST /etl/transform` - Transform data
- `POST /etl/load` - Load data
- `POST /etl/batch` - Execute batch job
- `GET /etl/status/{id}` - Get job status

### 6. Data Layer

#### PostgreSQL Database
- **Version**: 15+
- **Port**: 5432
- **Responsibilities**:
  - Primary data storage
  - Transaction management
  - Data consistency
  - Backup and recovery

**Key Features**:
- ACID compliance
- JSON support
- Full-text search
- Partitioning
- Replication support

### 7. Shared Components

#### Commons Library
- **Technology**: Maven project
- **Responsibilities**:
  - Shared DTOs and models
  - Utility classes
  - Constants and enums
  - Exception handlers
  - Response wrappers
  - Common configurations

## Communication Patterns

### 1. Synchronous Communication
- **HTTP/REST**: Primary communication protocol
- **JSON**: Data exchange format
- **Service-to-Service**: Direct HTTP calls between services

### 2. Asynchronous Communication
- **Future Implementation**: Message queues (RabbitMQ/Kafka)
- **Event-driven**: Service events and notifications
- **Background Processing**: Long-running tasks

### 3. Service Discovery
- **Client-side**: Services discover each other via Eureka
- **Load Balancing**: Client-side load balancing with Ribbon
- **Health Checks**: Regular health check endpoints

## Security Architecture

### 1. Authentication
- **JWT Tokens**: Stateless authentication
- **Token Refresh**: Automatic token renewal
- **Password Security**: BCrypt encryption

### 2. Authorization
- **Role-based Access Control (RBAC)**
- **API-level Security**: Method-level security
- **Resource-level Security**: Data access control

### 3. Data Security
- **HTTPS**: Encrypted communication
- **Input Validation**: Request sanitization
- **SQL Injection Prevention**: Parameterized queries

## Scalability Considerations

### 1. Horizontal Scaling
- **Stateless Services**: All services are stateless
- **Load Balancing**: Multiple instances per service
- **Database Scaling**: Read replicas and sharding

### 2. Performance Optimization
- **Caching**: Redis for session and data caching
- **Connection Pooling**: HikariCP for database connections
- **Response Compression**: GZIP compression

### 3. Monitoring and Observability
- **Health Checks**: Service health monitoring
- **Metrics**: Micrometer for application metrics
- **Logging**: Structured logging with correlation IDs
- **Tracing**: Distributed tracing (future)

## Deployment Architecture

### 1. Local Development
- **Individual Services**: Run in IntelliJ IDEA
- **Local Database**: PostgreSQL on localhost
- **Service Discovery**: Eureka server locally

### 2. Future Production Deployment
- **Containerization**: Docker containers
- **Orchestration**: Kubernetes
- **CI/CD**: Automated deployment pipeline
- **Monitoring**: Prometheus and Grafana

## Technology Stack Summary

| Component | Technology | Version |
|-----------|------------|---------|
| Frontend | Angular | 19 |
| API Gateway | Spring Cloud Gateway | 4.x |
| Service Discovery | Netflix Eureka | 4.x |
| Backend Services | Spring Boot | 3.x |
| Database | PostgreSQL | 15+ |
| Build Tool | Maven | 3.8+ |
| Language | Java | 17+ |
| Styling | TailwindCSS | Latest |
| Icons | Material Icons | Latest |

## Next Steps

1. **Database Design**: Define detailed database schemas
2. **API Specifications**: Create OpenAPI specifications
3. **Security Implementation**: Implement authentication and authorization
4. **Service Implementation**: Develop individual microservices
5. **Integration Testing**: Test service interactions
6. **Performance Testing**: Load and stress testing
7. **Deployment Automation**: CI/CD pipeline setup
