# API Design

## Overview

The Chrono application follows RESTful API design principles with consistent patterns across all microservices. All APIs are versioned, documented using OpenAPI 3.0, and follow standardized response formats.

## API Design Principles

### 1. RESTful Design
- **Resource-based URLs**: Use nouns, not verbs
- **HTTP Methods**: GET, POST, PUT, DELETE, PATCH
- **Stateless**: No client session stored on server
- **Cacheable**: Appropriate cache headers
- **Layered System**: Client cannot tell if connected directly to server

### 2. Consistent Patterns
- **URL Structure**: `/api/v1/{resource}`
- **Response Format**: Standardized JSON structure
- **Error Handling**: Consistent error response format
- **Pagination**: Standard pagination parameters
- **Filtering**: Query parameter-based filtering
- **Sorting**: Query parameter-based sorting

### 3. Security
- **Authentication**: JWT Bearer tokens
- **Authorization**: Role-based access control
- **Rate Limiting**: Per-user and per-endpoint limits
- **Input Validation**: Comprehensive request validation
- **CORS**: Cross-origin resource sharing configuration

## API Gateway Configuration

### Base URL Structure
```
https://api.chrono.com/api/v1/
```

### Service Routing
```yaml
# API Gateway Routes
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
```

## Standard Response Format

### Success Response
```json
{
  "success": true,
  "data": {
    // Response data
  },
  "message": "Operation completed successfully",
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

### Error Response
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      {
        "field": "email",
        "message": "Invalid email format"
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

### Paginated Response
```json
{
  "success": true,
  "data": {
    "content": [
      // Array of items
    ],
    "pagination": {
      "page": 1,
      "size": 20,
      "totalElements": 100,
      "totalPages": 5,
      "hasNext": true,
      "hasPrevious": false
    }
  },
  "message": "Data retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

## Service API Specifications

### 1. Auth Service API

#### Base URL: `/api/v1/auth`

#### Authentication Endpoints

**POST /auth/login**
```yaml
summary: Authenticate user and get access token
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - username
          - password
        properties:
          username:
            type: string
            description: Username or email
          password:
            type: string
            description: User password
responses:
  200:
    description: Authentication successful
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                accessToken:
                  type: string
                refreshToken:
                  type: string
                expiresIn:
                  type: integer
                tokenType:
                  type: string
                  default: "Bearer"
                user:
                  $ref: '#/components/schemas/User'
  401:
    description: Invalid credentials
  422:
    description: Validation error
```

**POST /auth/register**
```yaml
summary: Register new user
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - username
          - email
          - password
          - firstName
          - lastName
        properties:
          username:
            type: string
            minLength: 3
            maxLength: 50
          email:
            type: string
            format: email
          password:
            type: string
            minLength: 8
          firstName:
            type: string
            maxLength: 100
          lastName:
            type: string
            maxLength: 100
          phone:
            type: string
            pattern: '^\+?[1-9]\d{1,14}$'
responses:
  201:
    description: User registered successfully
  409:
    description: Username or email already exists
  422:
    description: Validation error
```

**POST /auth/refresh**
```yaml
summary: Refresh access token
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - refreshToken
        properties:
          refreshToken:
            type: string
responses:
  200:
    description: Token refreshed successfully
  401:
    description: Invalid refresh token
```

**POST /auth/logout**
```yaml
summary: Logout user and invalidate tokens
security:
  - BearerAuth: []
responses:
  200:
    description: Logout successful
  401:
    description: Unauthorized
```

**GET /auth/validate**
```yaml
summary: Validate access token
security:
  - BearerAuth: []
responses:
  200:
    description: Token is valid
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                user:
                  $ref: '#/components/schemas/User'
  401:
    description: Invalid token
```

### 2. User Service API

#### Base URL: `/api/v1/users`

#### User Management Endpoints

**GET /users/{id}**
```yaml
summary: Get user by ID
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
      format: int64
security:
  - BearerAuth: []
responses:
  200:
    description: User found
    content:
      application/json:
        schema:
          $ref: '#/components/schemas/User'
  404:
    description: User not found
  401:
    description: Unauthorized
```

**PUT /users/{id}**
```yaml
summary: Update user profile
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
      format: int64
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        properties:
          firstName:
            type: string
            maxLength: 100
          lastName:
            type: string
            maxLength: 100
          phone:
            type: string
            pattern: '^\+?[1-9]\d{1,14}$'
security:
  - BearerAuth: []
responses:
  200:
    description: User updated successfully
  404:
    description: User not found
  422:
    description: Validation error
```

**DELETE /users/{id}**
```yaml
summary: Delete user
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
      format: int64
security:
  - BearerAuth: []
responses:
  204:
    description: User deleted successfully
  404:
    description: User not found
```

**GET /users/search**
```yaml
summary: Search users with pagination and filtering
parameters:
  - name: page
    in: query
    schema:
      type: integer
      default: 0
      minimum: 0
  - name: size
    in: query
    schema:
      type: integer
      default: 20
      minimum: 1
      maximum: 100
  - name: username
    in: query
    schema:
      type: string
  - name: email
    in: query
    schema:
      type: string
  - name: isActive
    in: query
    schema:
      type: boolean
  - name: sort
    in: query
    schema:
      type: string
      enum: [username, email, createdAt, lastLoginAt]
      default: createdAt
  - name: direction
    in: query
    schema:
      type: string
      enum: [asc, desc]
      default: desc
security:
  - BearerAuth: []
responses:
  200:
    description: Users found
    content:
      application/json:
        schema:
          $ref: '#/components/schemas/PaginatedUserResponse'
```

#### User Preferences Endpoints

**GET /users/{id}/preferences**
```yaml
summary: Get user preferences
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
      format: int64
security:
  - BearerAuth: []
responses:
  200:
    description: User preferences
    content:
      application/json:
        schema:
          type: object
          additionalProperties: true
```

**PUT /users/{id}/preferences**
```yaml
summary: Update user preferences
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
      format: int64
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        additionalProperties: true
security:
  - BearerAuth: []
responses:
  200:
    description: Preferences updated successfully
```

### 3. Mapper Service API

#### Base URL: `/api/v1/mapper`

#### Data Mapping Endpoints

**POST /mapper/transform**
```yaml
summary: Transform data using mapping rules
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - sourceData
          - mappingRules
        properties:
          sourceData:
            type: object
            description: Source data to transform
          mappingRules:
            type: object
            description: Mapping configuration
          options:
            type: object
            description: Transformation options
security:
  - BearerAuth: []
responses:
  200:
    description: Data transformed successfully
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              description: Transformed data
            metadata:
              type: object
              properties:
                transformationTime:
                  type: number
                recordsProcessed:
                  type: integer
```

**POST /mapper/validate**
```yaml
summary: Validate data against schema
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - data
          - schema
        properties:
          data:
            type: object
            description: Data to validate
          schema:
            type: object
            description: JSON schema for validation
security:
  - BearerAuth: []
responses:
  200:
    description: Validation result
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            valid:
              type: boolean
            errors:
              type: array
              items:
                type: object
                properties:
                  field:
                    type: string
                  message:
                    type: string
```

**GET /mapper/schemas**
```yaml
summary: Get available mapping schemas
parameters:
  - name: type
    in: query
    schema:
      type: string
      enum: [source, target, transformation]
security:
  - BearerAuth: []
responses:
  200:
    description: Available schemas
    content:
      application/json:
        schema:
          type: array
          items:
            type: object
            properties:
              name:
                type: string
              description:
                type: string
              schema:
                type: object
```

### 4. Engine Service API

#### Base URL: `/api/v1/engine`

#### Business Logic Processing Endpoints

**POST /engine/process**
```yaml
summary: Process business logic
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - processType
          - inputData
        properties:
          processType:
            type: string
            enum: [calculation, analysis, transformation, validation]
          inputData:
            type: object
            description: Input data for processing
          options:
            type: object
            description: Processing options
security:
  - BearerAuth: []
responses:
  202:
    description: Processing started
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                jobId:
                  type: string
                status:
                  type: string
                  enum: [PENDING, RUNNING, COMPLETED, FAILED]
```

**GET /engine/status/{jobId}**
```yaml
summary: Get processing job status
parameters:
  - name: jobId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: Job status
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                jobId:
                  type: string
                status:
                  type: string
                progress:
                  type: number
                  minimum: 0
                  maximum: 100
                estimatedCompletion:
                  type: string
                  format: date-time
```

**GET /engine/results/{jobId}**
```yaml
summary: Get processing results
parameters:
  - name: jobId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: Processing results
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                jobId:
                  type: string
                status:
                  type: string
                results:
                  type: object
                metadata:
                  type: object
                  properties:
                    processingTime:
                      type: number
                    recordsProcessed:
                      type: integer
```

### 5. Orchestrator Service API

#### Base URL: `/api/v1/orchestrator`

#### Workflow Management Endpoints

**POST /orchestrator/workflow**
```yaml
summary: Start new workflow
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - name
          - steps
        properties:
          name:
            type: string
            maxLength: 255
          description:
            type: string
          steps:
            type: array
            items:
              type: object
              required:
                - name
                - type
                - order
              properties:
                name:
                  type: string
                type:
                  type: string
                  enum: [http, script, decision, parallel]
                order:
                  type: integer
                  minimum: 1
                config:
                  type: object
security:
  - BearerAuth: []
responses:
  202:
    description: Workflow started
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                workflowId:
                  type: string
                status:
                  type: string
                  enum: [PENDING, RUNNING, COMPLETED, FAILED, CANCELLED]
```

**GET /orchestrator/status/{workflowId}**
```yaml
summary: Get workflow status
parameters:
  - name: workflowId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: Workflow status
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                workflowId:
                  type: string
                name:
                  type: string
                status:
                  type: string
                currentStep:
                  type: integer
                totalSteps:
                  type: integer
                steps:
                  type: array
                  items:
                    type: object
                    properties:
                      name:
                        type: string
                      status:
                        type: string
                      startedAt:
                        type: string
                        format: date-time
                      completedAt:
                        type: string
                        format: date-time
```

**PUT /orchestrator/pause/{workflowId}**
```yaml
summary: Pause workflow
parameters:
  - name: workflowId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: Workflow paused
  404:
    description: Workflow not found
```

**PUT /orchestrator/resume/{workflowId}**
```yaml
summary: Resume workflow
parameters:
  - name: workflowId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: Workflow resumed
  404:
    description: Workflow not found
```

### 6. ETL Service API

#### Base URL: `/api/v1/etl`

#### ETL Job Management Endpoints

**POST /etl/extract**
```yaml
summary: Extract data from source
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - sourceType
          - sourceConfig
        properties:
          sourceType:
            type: string
            enum: [database, file, api, message_queue]
          sourceConfig:
            type: object
            description: Source configuration
          options:
            type: object
            description: Extraction options
security:
  - BearerAuth: []
responses:
  202:
    description: Extraction started
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                jobId:
                  type: string
                status:
                  type: string
```

**POST /etl/transform**
```yaml
summary: Transform extracted data
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - jobId
          - transformationRules
        properties:
          jobId:
            type: string
            description: ID of extraction job
          transformationRules:
            type: object
            description: Transformation configuration
          options:
            type: object
            description: Transformation options
security:
  - BearerAuth: []
responses:
  202:
    description: Transformation started
```

**POST /etl/load**
```yaml
summary: Load transformed data to target
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - jobId
          - targetType
          - targetConfig
        properties:
          jobId:
            type: string
            description: ID of transformation job
          targetType:
            type: string
            enum: [database, file, api, message_queue]
          targetConfig:
            type: object
            description: Target configuration
          options:
            type: object
            description: Loading options
security:
  - BearerAuth: []
responses:
  202:
    description: Loading started
```

**POST /etl/batch**
```yaml
summary: Execute complete ETL batch job
requestBody:
  required: true
  content:
    application/json:
      schema:
        type: object
        required:
          - jobName
          - sourceConfig
          - targetConfig
        properties:
          jobName:
            type: string
            maxLength: 255
          sourceConfig:
            type: object
            required:
              - type
              - config
            properties:
              type:
                type: string
                enum: [database, file, api, message_queue]
              config:
                type: object
          targetConfig:
            type: object
            required:
              - type
              - config
            properties:
              type:
                type: string
                enum: [database, file, api, message_queue]
              config:
                type: object
          transformationConfig:
            type: object
            description: Transformation rules
          schedule:
            type: object
            description: Job scheduling configuration
security:
  - BearerAuth: []
responses:
  202:
    description: ETL job started
```

**GET /etl/status/{jobId}**
```yaml
summary: Get ETL job status
parameters:
  - name: jobId
    in: path
    required: true
    schema:
      type: string
security:
  - BearerAuth: []
responses:
  200:
    description: ETL job status
    content:
      application/json:
        schema:
          type: object
          properties:
            success:
              type: boolean
            data:
              type: object
              properties:
                jobId:
                  type: string
                jobName:
                  type: string
                status:
                  type: string
                  enum: [PENDING, RUNNING, COMPLETED, FAILED, CANCELLED]
                phase:
                  type: string
                  enum: [EXTRACT, TRANSFORM, LOAD]
                progress:
                  type: number
                  minimum: 0
                  maximum: 100
                recordsProcessed:
                  type: integer
                recordsFailed:
                  type: integer
                startedAt:
                  type: string
                  format: date-time
                estimatedCompletion:
                  type: string
                  format: date-time
```

## Common Components

### Schemas

**User**
```yaml
User:
  type: object
  properties:
    id:
      type: integer
      format: int64
    username:
      type: string
    email:
      type: string
      format: email
    firstName:
      type: string
    lastName:
      type: string
    phone:
      type: string
    isActive:
      type: boolean
    createdAt:
      type: string
      format: date-time
    updatedAt:
      type: string
      format: date-time
    lastLoginAt:
      type: string
      format: date-time
    roles:
      type: array
      items:
        type: string
```

**PaginatedUserResponse**
```yaml
PaginatedUserResponse:
  type: object
  properties:
    success:
      type: boolean
    data:
      type: object
      properties:
        content:
          type: array
          items:
            $ref: '#/components/schemas/User'
        pagination:
          type: object
          properties:
            page:
              type: integer
            size:
              type: integer
            totalElements:
              type: integer
            totalPages:
              type: integer
            hasNext:
              type: boolean
            hasPrevious:
              type: boolean
```

### Security Schemes

**BearerAuth**
```yaml
BearerAuth:
  type: http
  scheme: bearer
  bearerFormat: JWT
```

## Error Codes

### Standard Error Codes
- **400**: Bad Request - Invalid request format
- **401**: Unauthorized - Authentication required
- **403**: Forbidden - Insufficient permissions
- **404**: Not Found - Resource not found
- **409**: Conflict - Resource conflict
- **422**: Unprocessable Entity - Validation error
- **429**: Too Many Requests - Rate limit exceeded
- **500**: Internal Server Error - Server error
- **503**: Service Unavailable - Service temporarily unavailable

### Custom Error Codes
- **AUTH_001**: Invalid credentials
- **AUTH_002**: Token expired
- **AUTH_003**: Token invalid
- **USER_001**: User not found
- **USER_002**: Username already exists
- **USER_003**: Email already exists
- **VALIDATION_001**: Required field missing
- **VALIDATION_002**: Invalid field format
- **BUSINESS_001**: Business rule violation
- **BUSINESS_002**: Insufficient permissions

## Rate Limiting

### Rate Limit Headers
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1642233600
```

### Rate Limit Rules
- **Authentication endpoints**: 10 requests per minute
- **User management**: 100 requests per minute
- **Data processing**: 50 requests per minute
- **File uploads**: 10 requests per minute
- **General endpoints**: 1000 requests per hour

## CORS Configuration

```yaml
cors:
  allowedOrigins:
    - "http://localhost:4200"
    - "https://app.chrono.com"
  allowedMethods:
    - GET
    - POST
    - PUT
    - DELETE
    - PATCH
    - OPTIONS
  allowedHeaders:
    - Authorization
    - Content-Type
    - X-Requested-With
  allowCredentials: true
  maxAge: 3600
```

## API Versioning Strategy

### Versioning Approach
- **URL Path Versioning**: `/api/v1/`, `/api/v2/`
- **Backward Compatibility**: Maintain for 12 months
- **Deprecation Notice**: 6 months advance notice
- **Version Lifecycle**: 18 months per version

### Version Migration
1. **Announcement**: 6 months before deprecation
2. **Documentation**: Update API docs
3. **Client Migration**: Support both versions
4. **Deprecation**: Remove old version
5. **Cleanup**: Remove deprecated code

## API Documentation

### OpenAPI Specification
- **Version**: 3.0.3
- **Format**: YAML
- **Hosting**: Swagger UI
- **Access**: `/api-docs` endpoint

### Documentation Features
- **Interactive Testing**: Try API endpoints
- **Request/Response Examples**: Sample data
- **Authentication**: Bearer token support
- **Schema Validation**: Request validation
- **Error Responses**: All error scenarios

## Testing Strategy

### API Testing
- **Unit Tests**: Individual endpoint testing
- **Integration Tests**: Service interaction testing
- **Contract Tests**: API contract validation
- **Performance Tests**: Load and stress testing
- **Security Tests**: Authentication and authorization

### Test Data
- **Fixtures**: Predefined test data
- **Factories**: Dynamic test data generation
- **Cleanup**: Automatic test data cleanup
- **Isolation**: Test data isolation

## Monitoring and Observability

### Metrics
- **Request Count**: Total requests per endpoint
- **Response Time**: Average response time
- **Error Rate**: Error percentage
- **Throughput**: Requests per second

### Logging
- **Request Logging**: All API requests
- **Error Logging**: Detailed error information
- **Performance Logging**: Slow query logging
- **Audit Logging**: Security-related events

### Tracing
- **Request Tracing**: End-to-end request tracking
- **Service Tracing**: Inter-service communication
- **Performance Tracing**: Bottleneck identification
- **Error Tracing**: Error propagation tracking
