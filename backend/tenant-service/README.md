# Tenant Service

Tenant Management service for the Chrono microservices platform.

## Overview

The Tenant Service provides comprehensive tenant (client organization) management for the Chrono multi-tenant system. It handles the creation, management, and configuration of client organizations, ensuring proper data isolation and access control across the platform.

## Features

### Tenant Management
- Create, update, and delete tenant organizations
- Tenant status management (Active, Suspended, Pending, etc.)
- Domain-based tenant identification
- Tenant configuration management
- Contact information management

### Multi-tenancy Support
- Complete tenant data isolation
- Tenant-aware user count tracking
- Tenant validation for cross-service operations
- Configurable tenant limits and quotas

### Administrative Features
- Tenant statistics and analytics
- Bulk tenant operations
- Search and filtering capabilities
- Tenant usage monitoring

## Database Schema

The service uses Liquibase for database migrations and creates the following structure:

### Tenants Table (tenant_service.tenants)
- **BaseEntity fields**: id, tenant_id, version, created_at, updated_at, created_by, updated_by, deleted, deleted_at
- **Tenant fields**: name, domain, status, contact_email, contact_phone, description, address_line1, address_line2, city, state, postal_code, country, timezone, max_users, current_users, configuration

## API Endpoints

### Administrative Endpoints (PLATFORM_ADMIN only)
- `POST /api/v1/tenants` - Create new tenant
- `GET /api/v1/tenants` - Get all tenants (paginated)
- `GET /api/v1/tenants/{id}` - Get tenant by ID
- `GET /api/v1/tenants/domain/{domain}` - Get tenant by domain
- `PUT /api/v1/tenants/{id}` - Update tenant
- `DELETE /api/v1/tenants/{id}` - Delete tenant (soft delete)

### Status Management
- `PUT /api/v1/tenants/{id}/activate` - Activate tenant
- `PUT /api/v1/tenants/{id}/suspend` - Suspend tenant
- `PUT /api/v1/tenants/{id}/archive` - Archive tenant

### Search and Filtering
- `GET /api/v1/tenants/active` - Get active tenants
- `GET /api/v1/tenants/status/{status}` - Get tenants by status
- `GET /api/v1/tenants/search?searchTerm=` - Search tenants

### Validation and Availability
- `GET /api/v1/tenants/check-domain?domain=` - Check domain availability
- `GET /api/v1/tenants/check-name?name=` - Check tenant name availability

### Analytics and Monitoring
- `GET /api/v1/tenants/statistics` - Get tenant statistics
- `GET /api/v1/tenants/approaching-limit?percentage=` - Get tenants approaching user limits

### Configuration Management
- `GET /api/v1/tenants/{id}/configuration` - Get tenant configuration
- `PUT /api/v1/tenants/{id}/configuration` - Update tenant configuration

### Internal Service Endpoints
- `GET /api/v1/tenants/{tenantId}/validate` - Validate tenant is active
- `POST /api/v1/tenants/{tenantId}/users/increment` - Increment user count
- `POST /api/v1/tenants/{tenantId}/users/decrement` - Decrement user count

## Configuration

### Application Properties
```yaml
server:
  port: 8084

app:
  tenant:
    default-timezone: UTC
    max-users-default: 1000
    user-limit-warning-percentage: 80.0
```

### Database Configuration
- **Database**: PostgreSQL
- **Schema**: tenant_service
- **Migration Tool**: Liquibase

### Security
- **Authentication**: JWT-based authentication via API Gateway
- **Authorization**: Role-based access control (PLATFORM_ADMIN required)
- **Internal Endpoints**: Open for service-to-service communication

## Multi-tenancy Architecture

### Tenant Identification
- Each tenant has a unique domain (e.g., "bankofamerica.com")
- Tenants are identified by their domain in API requests
- Tenant ID is used as the tenant identifier across services

### Data Isolation
- Tenant service manages the master tenant registry
- Other services validate tenant existence via this service
- User count tracking ensures tenant limits are enforced

### Service Integration
- **User Service**: Calls tenant service for user count tracking
- **Auth Service**: Validates tenant status during registration
- **All Services**: Can validate tenant existence and status

## Monitoring and Health

### Health Checks
- **Application Health**: `/actuator/health`
- **Database Health**: Included in health endpoint
- **Custom Health Indicators**: Tenant-specific health metrics

### Metrics
- Tenant creation/deletion rates
- Active tenant count
- User distribution across tenants
- Tenant status distribution

## Development

### Local Development
1. Ensure PostgreSQL is running
2. Create database: `chrono_tenant_db`
3. Run the application: `mvn spring-boot:run`
4. Access API documentation: `http://localhost:8084/swagger-ui.html`

### Testing
- **Unit Tests**: Service and repository layer tests
- **Integration Tests**: Full API endpoint tests
- **Test Database**: H2 in-memory database for tests

## Deployment

### Docker Support
- Dockerfile included for containerization
- Environment-specific configurations
- Health check endpoints for container orchestration

### Environment Variables
- `DATABASE_URL` - PostgreSQL connection URL
- `DATABASE_USERNAME` - Database username
- `DATABASE_PASSWORD` - Database password
- `EUREKA_SERVER_URL` - Service registry URL
- `JWT_SECRET` - JWT signing secret

## Security Considerations

### Access Control
- All administrative endpoints require PLATFORM_ADMIN role
- Internal service endpoints are unprotected for inter-service communication
- Tenant validation prevents unauthorized cross-tenant access

### Data Protection
- Soft delete for tenant data retention
- Audit trails for all tenant operations
- Configuration data encryption support

## Related Services

- **User Service**: Manages users within tenants
- **Auth Service**: Handles tenant-aware authentication
- **API Gateway**: Routes requests and validates JWT tokens
- **Service Registry**: Service discovery and load balancing

## Support

For issues or questions related to the Tenant Service, please refer to the main project documentation or contact the development team.
