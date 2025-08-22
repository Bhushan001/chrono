# Chrono Service Registry

## Overview

The Service Registry is a Netflix Eureka Server that provides service discovery for the Chrono microservices architecture. It allows services to register themselves and discover other services without hard-coded hostnames and ports.

## Features

- **Service Discovery**: Automatic registration and discovery of microservices
- **Health Monitoring**: Built-in health checks for registered services
- **Load Balancing**: Client-side load balancing support
- **High Availability**: Self-preservation mode for production environments
- **Security**: Basic authentication for admin operations
- **Monitoring**: Actuator endpoints for health and metrics

## Configuration

### Default Configuration
- **Port**: 8761
- **Admin Credentials**: admin/admin123 (change in production)
- **Self Registration**: Disabled (server doesn't register with itself)

### Environment Profiles

#### Development (`application-dev.yml`)
- Enhanced logging for debugging
- Faster eviction intervals for quick testing
- Self-preservation disabled
- All actuator endpoints exposed

#### Production (`application-prod.yml`)
- Secure configuration with environment variables
- Self-preservation enabled
- Limited actuator endpoints
- File logging enabled

### Environment Variables (Production)

| Variable | Default | Description |
|----------|---------|-------------|
| `EUREKA_USERNAME` | admin | Admin username |
| `EUREKA_PASSWORD` | changeme | Admin password |
| `EUREKA_HOSTNAME` | localhost | Server hostname |
| `EUREKA_ZONE` | primary | Availability zone |
| `EUREKA_DEFAULT_ZONE` | http://localhost:8761/eureka/ | Eureka service URL |

## Running the Service

### Development
```bash
# Run with development profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or using jar
java -jar target/service-registry-1.0.0.jar --spring.profiles.active=dev
```

### Production
```bash
# Set environment variables
export EUREKA_USERNAME=admin
export EUREKA_PASSWORD=your-secure-password
export EUREKA_HOSTNAME=your-hostname

# Run with production profile
java -jar target/service-registry-1.0.0.jar --spring.profiles.active=prod
```

## API Endpoints

### Eureka Dashboard
- **URL**: http://localhost:8761
- **Description**: Web-based dashboard showing registered services

### Actuator Endpoints
- **Health**: http://localhost:8761/actuator/health
- **Info**: http://localhost:8761/actuator/info
- **Metrics**: http://localhost:8761/actuator/metrics

### Service Registration
- **URL**: http://localhost:8761/eureka/apps
- **Method**: GET - List all registered services
- **Method**: POST - Register a new service

## Client Configuration

To register a service with Eureka, add these properties to the client application:

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
```

## Security

### Basic Authentication
- Username: `admin`
- Password: `admin123` (development) / Environment variable (production)

### Endpoints Security
- Eureka dashboard: Protected with basic auth
- Actuator endpoints: Open in development, restricted in production
- Service registration: Open for microservices

## Monitoring

### Health Checks
The service provides health information at `/actuator/health`:

```json
{
  "status": "UP",
  "components": {
    "eureka": {
      "status": "UP",
      "details": {
        "applications": 2
      }
    }
  }
}
```

### Metrics
Available metrics include:
- JVM metrics
- HTTP request metrics
- Eureka-specific metrics
- Custom application metrics

## Troubleshooting

### Common Issues

1. **Services not appearing in dashboard**
   - Check client configuration
   - Verify network connectivity
   - Check application logs

2. **Self-preservation mode warnings**
   - Normal in development with few services
   - Disable for development: `eureka.server.enable-self-preservation=false`

3. **Authentication failures**
   - Verify credentials in environment variables
   - Check security configuration

### Logging

Enable debug logging for troubleshooting:

```yaml
logging:
  level:
    com.chrono: DEBUG
    org.springframework.cloud.netflix.eureka: DEBUG
```

## Development

### Building
```bash
mvn clean install
```

### Testing
```bash
mvn test
```

### Running Tests
```bash
# Unit tests
mvn test

# Integration tests
mvn verify
```

## Dependencies

- Spring Boot 3.2.5
- Spring Cloud 2023.0.0
- Netflix Eureka Server
- Spring Security
- Spring Boot Actuator

## Contributing

1. Follow the coding standards defined in the main project
2. Add tests for new functionality
3. Update documentation for configuration changes
4. Ensure compatibility with other Chrono services

---

For more information about the Chrono project, see the main project documentation.
