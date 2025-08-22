# API Documentation - Chrono Application

## Overview

This document provides comprehensive API documentation for the Chrono application, including all endpoints, request/response formats, authentication, and usage examples.

## Base URL

- **Development**: `http://localhost:8080/api/v1`
- **Staging**: `https://staging-api.chrono.com/api/v1`
- **Production**: `https://api.chrono.com/api/v1`

## Authentication

### JWT Token Authentication

All protected endpoints require a valid JWT token in the Authorization header:

```http
Authorization: Bearer <your-jwt-token>
```

### Token Format

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

## Common Response Format

### Success Response
```json
{
  "success": true,
  "data": {
    // Response data here
  },
  "message": "Operation completed successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Error Response
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable error message",
    "details": ["Additional error details"],
    "timestamp": "2024-01-15T10:30:00Z"
  },
  "data": null,
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Authentication Endpoints

### POST /auth/register

Register a new user account.

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "password": "Password123!"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 123,
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "message": "User registered successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `400 Bad Request` - Validation errors
- `409 Conflict` - Email already exists

### POST /auth/login

Authenticate user and receive access token.

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "Password123!"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": {
      "id": 123,
      "email": "john.doe@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "status": "ACTIVE"
    }
  },
  "message": "Login successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `400 Bad Request` - Invalid credentials
- `401 Unauthorized` - Authentication failed

### POST /auth/refresh

Refresh access token using refresh token.

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900
  },
  "message": "Token refreshed successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### POST /auth/logout

Logout user and invalidate tokens.

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": null,
  "message": "Logout successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## User Management Endpoints

### GET /users

Get paginated list of users.

**Query Parameters:**
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20, max: 100)
- `sort` (optional): Sort field and direction (e.g., "createdAt,desc")
- `search` (optional): Search term for email, firstName, lastName
- `status` (optional): Filter by user status (ACTIVE, INACTIVE, SUSPENDED)

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 123,
        "email": "john.doe@example.com",
        "firstName": "John",
        "lastName": "Doe",
        "status": "ACTIVE",
        "createdAt": "2024-01-15T10:30:00Z",
        "updatedAt": "2024-01-15T10:30:00Z"
      }
    ],
    "pagination": {
      "page": 0,
      "size": 20,
      "totalElements": 150,
      "totalPages": 8,
      "first": true,
      "last": false,
      "hasNext": true,
      "hasPrevious": false
    }
  },
  "message": "Users retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### GET /users/{id}

Get user by ID.

**Path Parameters:**
- `id`: User ID

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 123,
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "status": "ACTIVE",
    "profile": {
      "bio": "Software Developer",
      "avatarUrl": "https://example.com/avatar.jpg",
      "phoneNumber": "+1234567890"
    },
    "roles": [
      {
        "id": 1,
        "name": "USER",
        "description": "Regular user"
      }
    ],
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "User retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `404 Not Found` - User not found

### POST /users

Create a new user (Admin only).

**Request Body:**
```json
{
  "email": "jane.smith@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "password": "Password123!",
  "status": "ACTIVE",
  "roleIds": [1, 2]
}
```

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 124,
    "email": "jane.smith@example.com",
    "firstName": "Jane",
    "lastName": "Smith",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "message": "User created successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### PUT /users/{id}

Update user (full update).

**Path Parameters:**
- `id`: User ID

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "status": "ACTIVE",
  "roleIds": [1]
}
```

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 123,
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "status": "ACTIVE",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "User updated successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### PATCH /users/{id}

Update user (partial update).

**Path Parameters:**
- `id`: User ID

**Request Body:**
```json
{
  "firstName": "Johnny",
  "status": "INACTIVE"
}
```

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 123,
    "email": "john.doe@example.com",
    "firstName": "Johnny",
    "lastName": "Doe",
    "status": "INACTIVE",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "User updated successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### DELETE /users/{id}

Delete user (soft delete).

**Path Parameters:**
- `id`: User ID

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (204 No Content):**
```http
HTTP/1.1 204 No Content
```

## User Profile Endpoints

### GET /users/{id}/profile

Get user profile.

**Path Parameters:**
- `id`: User ID

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "userId": 123,
    "bio": "Software Developer with 5+ years of experience",
    "avatarUrl": "https://example.com/avatar.jpg",
    "phoneNumber": "+1234567890",
    "dateOfBirth": "1990-01-15",
    "location": "New York, NY",
    "website": "https://johndoe.com",
    "socialLinks": {
      "linkedin": "https://linkedin.com/in/johndoe",
      "twitter": "https://twitter.com/johndoe",
      "github": "https://github.com/johndoe"
    },
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "User profile retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### PUT /users/{id}/profile

Update user profile.

**Path Parameters:**
- `id`: User ID

**Request Body:**
```json
{
  "bio": "Updated bio information",
  "phoneNumber": "+1234567890",
  "location": "San Francisco, CA",
  "socialLinks": {
    "linkedin": "https://linkedin.com/in/johndoe",
    "github": "https://github.com/johndoe"
  }
}
```

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "userId": 123,
    "bio": "Updated bio information",
    "phoneNumber": "+1234567890",
    "location": "San Francisco, CA",
    "socialLinks": {
      "linkedin": "https://linkedin.com/in/johndoe",
      "github": "https://github.com/johndoe"
    },
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "User profile updated successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Role Management Endpoints

### GET /roles

Get all available roles.

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "USER",
      "description": "Regular user with basic permissions",
      "permissions": ["READ_PROFILE", "UPDATE_PROFILE"]
    },
    {
      "id": 2,
      "name": "ADMIN",
      "description": "Administrator with full permissions",
      "permissions": ["READ_ALL", "WRITE_ALL", "DELETE_ALL"]
    }
  ],
  "message": "Roles retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### GET /roles/{id}

Get role by ID.

**Path Parameters:**
- `id`: Role ID

**Headers:**
```http
Authorization: Bearer <access-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "USER",
    "description": "Regular user with basic permissions",
    "permissions": ["READ_PROFILE", "UPDATE_PROFILE"],
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "message": "Role retrieved successfully",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Health Check Endpoints

### GET /health

Get application health status.

**Response (200 OK):**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 499963174912,
        "free": 419430400000,
        "threshold": 10485760
      }
    }
  }
}
```

### GET /actuator/health

Get detailed health information (Spring Boot Actuator).

**Response (200 OK):**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 499963174912,
        "free": 419430400000,
        "threshold": 10485760
      }
    }
  }
}
```

## Error Codes

### Common Error Codes

| Code | Description |
|------|-------------|
| `VALIDATION_ERROR` | Request validation failed |
| `UNAUTHORIZED` | Authentication required |
| `FORBIDDEN` | Insufficient permissions |
| `RESOURCE_NOT_FOUND` | Requested resource not found |
| `RESOURCE_ALREADY_EXISTS` | Resource already exists |
| `INTERNAL_SERVER_ERROR` | Internal server error |
| `SERVICE_UNAVAILABLE` | Service temporarily unavailable |

### Validation Error Example

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      "Email is required",
      "Email must be a valid email address",
      "Password must be at least 8 characters long",
      "Password must contain at least one uppercase letter"
    ],
    "timestamp": "2024-01-15T10:30:00Z"
  },
  "data": null,
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Rate Limiting

API endpoints are rate-limited to prevent abuse:

- **Authentication endpoints**: 5 requests per minute per IP
- **User management endpoints**: 100 requests per minute per user
- **Profile endpoints**: 50 requests per minute per user

Rate limit headers are included in responses:

```http
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1642234567
```

## Pagination

List endpoints support pagination with the following parameters:

- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 20, max: 100)
- `sort`: Sort field and direction (e.g., "createdAt,desc")

Pagination metadata is included in responses:

```json
{
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "first": true,
    "last": false,
    "hasNext": true,
    "hasPrevious": false
  }
}
```

## Filtering and Sorting

### Filtering

Use query parameters to filter results:

```http
GET /api/v1/users?status=ACTIVE&createdAfter=2024-01-01
```

### Sorting

Use the `sort` parameter for sorting:

```http
GET /api/v1/users?sort=createdAt,desc&sort=firstName,asc
```

### Search

Use the `search` parameter for text search:

```http
GET /api/v1/users?search=john&searchFields=firstName,lastName,email
```

## SDK Examples

### JavaScript/TypeScript

```typescript
class ChronoAPI {
  private baseUrl: string;
  private accessToken: string | null = null;

  constructor(baseUrl: string) {
    this.baseUrl = baseUrl;
  }

  async login(email: string, password: string) {
    const response = await fetch(`${this.baseUrl}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });

    const data = await response.json();
    if (data.success) {
      this.accessToken = data.data.accessToken;
    }
    return data;
  }

  async getUsers(params?: UserQueryParams) {
    const queryString = new URLSearchParams(params).toString();
    const response = await fetch(`${this.baseUrl}/users?${queryString}`, {
      headers: {
        'Authorization': `Bearer ${this.accessToken}`,
      },
    });

    return response.json();
  }

  async getUserById(id: number) {
    const response = await fetch(`${this.baseUrl}/users/${id}`, {
      headers: {
        'Authorization': `Bearer ${this.accessToken}`,
      },
    });

    return response.json();
  }
}

// Usage
const api = new ChronoAPI('http://localhost:8080/api/v1');
await api.login('john@example.com', 'password');
const users = await api.getUsers({ page: 0, size: 20 });
```

### Python

```python
import requests
from typing import Optional, Dict, Any

class ChronoAPI:
    def __init__(self, base_url: str):
        self.base_url = base_url
        self.access_token = None

    def login(self, email: str, password: str) -> Dict[str, Any]:
        response = requests.post(
            f"{self.base_url}/auth/login",
            json={"email": email, "password": password}
        )
        data = response.json()
        if data["success"]:
            self.access_token = data["data"]["accessToken"]
        return data

    def get_users(self, params: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        headers = {"Authorization": f"Bearer {self.access_token}"} if self.access_token else {}
        response = requests.get(f"{self.base_url}/users", params=params, headers=headers)
        return response.json()

    def get_user_by_id(self, user_id: int) -> Dict[str, Any]:
        headers = {"Authorization": f"Bearer {self.access_token}"} if self.access_token else {}
        response = requests.get(f"{self.base_url}/users/{user_id}", headers=headers)
        return response.json()

# Usage
api = ChronoAPI("http://localhost:8080/api/v1")
api.login("john@example.com", "password")
users = api.get_users({"page": 0, "size": 20})
```

## Webhook Integration

### Webhook Configuration

Configure webhooks to receive real-time notifications:

```json
{
  "url": "https://your-app.com/webhooks/chrono",
  "events": ["user.created", "user.updated", "user.deleted"],
  "secret": "your-webhook-secret"
}
```

### Webhook Payload

```json
{
  "event": "user.created",
  "timestamp": "2024-01-15T10:30:00Z",
  "data": {
    "id": 123,
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }
}
```

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: Development Team
