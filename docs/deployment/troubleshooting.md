# Troubleshooting Guide - Chrono Application

## Overview

This document provides comprehensive troubleshooting guidance for common issues that may arise during the deployment and operation of the Chrono application.

## Quick Diagnostic Commands

### Health Check Commands
```bash
# Check all services health
curl -f http://localhost:8080/actuator/health

# Check specific service health
curl -f http://localhost:8081/actuator/health

# Check service registry
curl -f http://localhost:8761/eureka/apps

# Check database connectivity
docker-compose exec postgres pg_isready -U chrono_user

# Check service logs
docker-compose logs -f service-name
```

### System Resource Check
```bash
# Check disk space
df -h

# Check memory usage
free -h

# Check CPU usage
top

# Check network connectivity
netstat -tulpn | grep :8080
```

## Common Issues and Solutions

### 1. Service Startup Issues

#### Problem: Service fails to start
**Symptoms:**
- Service exits with error code
- Port already in use
- Database connection refused

**Diagnosis:**
```bash
# Check service status
docker-compose ps

# Check service logs
docker-compose logs service-name

# Check port usage
lsof -i :8080
netstat -tulpn | grep :8080

# Check database connectivity
docker-compose exec postgres pg_isready -U chrono_user
```

**Solutions:**

**Port Already in Use:**
```bash
# Find process using port
lsof -i :8080

# Kill process
kill -9 <PID>

# Or change port in docker-compose.yml
ports:
  - "8081:8080"  # Use different host port
```

**Database Connection Issues:**
```bash
# Check database status
docker-compose exec postgres pg_isready -U chrono_user

# Restart database
docker-compose restart postgres

# Check database logs
docker-compose logs postgres

# Verify database credentials
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "SELECT 1;"
```

**Memory Issues:**
```bash
# Check available memory
free -h

# Increase JVM heap size
environment:
  - JAVA_OPTS=-Xms512m -Xmx2g

# Or in docker-compose.yml
deploy:
  resources:
    limits:
      memory: 2G
```

#### Problem: Service Registry not accessible
**Symptoms:**
- Services fail to register
- Connection refused to Eureka

**Diagnosis:**
```bash
# Check service registry
curl -f http://localhost:8761/eureka/apps

# Check service registry logs
docker-compose logs service-registry
```

**Solutions:**
```bash
# Restart service registry
docker-compose restart service-registry

# Check network connectivity
docker network ls
docker network inspect chrono_chrono_network

# Verify Eureka configuration
# Check application.yml for correct Eureka URL
eureka:
  client:
    service-url:
      defaultZone: http://service-registry:8761/eureka/
```

### 2. Database Issues

#### Problem: Database connection timeout
**Symptoms:**
- Connection timeout errors
- HikariCP connection pool exhausted
- Slow database queries

**Diagnosis:**
```bash
# Check database performance
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "
SELECT 
    schemaname,
    tablename,
    attname,
    n_distinct,
    correlation
FROM pg_stats 
WHERE schemaname = 'public'
ORDER BY n_distinct DESC;
"

# Check active connections
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "
SELECT 
    datname,
    numbackends,
    xact_commit,
    xact_rollback,
    blks_read,
    blks_hit
FROM pg_stat_database;
"
```

**Solutions:**

**Connection Pool Configuration:**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 60000
```

**Database Performance Tuning:**
```sql
-- Add indexes for frequently queried columns
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_created_at ON users(created_at);

-- Analyze table statistics
ANALYZE users;

-- Check for slow queries
SELECT 
    query,
    calls,
    total_time,
    mean_time,
    rows
FROM pg_stat_statements 
ORDER BY mean_time DESC 
LIMIT 10;
```

#### Problem: Database migration failures
**Symptoms:**
- Migration scripts fail
- Schema mismatch errors
- Data integrity issues

**Diagnosis:**
```bash
# Check migration status
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "
SELECT * FROM flyway_schema_history ORDER BY installed_rank DESC;
"

# Check for migration errors
docker-compose logs service-name | grep -i migration
```

**Solutions:**
```bash
# Reset database (development only)
docker-compose down
docker volume rm chrono_postgres_data
docker-compose up -d postgres

# Run migrations manually
docker-compose exec postgres psql -U chrono_user -d chrono_dev -f /docker-entrypoint-initdb.d/init.sql

# Fix specific migration
# Edit migration script and re-run
```

### 3. API Gateway Issues

#### Problem: API Gateway routing failures
**Symptoms:**
- 404 errors for valid endpoints
- Service not found errors
- Routing configuration issues

**Diagnosis:**
```bash
# Check API Gateway logs
docker-compose logs api-gateway

# Test routing
curl -v http://localhost:8080/api/v1/users

# Check service discovery
curl http://localhost:8761/eureka/apps
```

**Solutions:**

**Route Configuration:**
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/v1/users/**
          filters:
            - StripPrefix=1
```

**Service Discovery Issues:**
```bash
# Restart API Gateway
docker-compose restart api-gateway

# Check service registration
curl http://localhost:8761/eureka/apps/user-service

# Verify service health
curl http://localhost:8082/actuator/health
```

#### Problem: CORS issues
**Symptoms:**
- CORS errors in browser
- Preflight request failures
- Cross-origin blocked

**Diagnosis:**
```bash
# Check CORS headers
curl -H "Origin: http://localhost:4200" \
     -H "Access-Control-Request-Method: POST" \
     -H "Access-Control-Request-Headers: Content-Type" \
     -X OPTIONS \
     http://localhost:8080/api/v1/users
```

**Solutions:**
```yaml
# API Gateway CORS configuration
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowedOrigins: "http://localhost:4200"
            allowedMethods: "GET,POST,PUT,DELETE,PATCH,OPTIONS"
            allowedHeaders: "*"
            allowCredentials: true
```

### 4. Authentication Issues

#### Problem: JWT token validation failures
**Symptoms:**
- 401 Unauthorized errors
- Token expired errors
- Invalid signature errors

**Diagnosis:**
```bash
# Check JWT configuration
docker-compose logs auth-service | grep -i jwt

# Test authentication endpoint
curl -X POST http://localhost:8080/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"test@example.com","password":"password"}'
```

**Solutions:**

**JWT Configuration:**
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days
```

**Token Refresh:**
```bash
# Refresh token
curl -X POST http://localhost:8080/api/v1/auth/refresh \
     -H "Content-Type: application/json" \
     -d '{"refreshToken":"your-refresh-token"}'
```

#### Problem: Password encryption issues
**Symptoms:**
- Password verification failures
- BCrypt encoding errors
- Authentication failures

**Diagnosis:**
```bash
# Check BCrypt configuration
docker-compose logs auth-service | grep -i bcrypt

# Test password encoding
docker-compose exec auth-service java -cp /app/app.jar \
     org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
```

**Solutions:**
```yaml
# BCrypt configuration
security:
  bcrypt:
    strength: 12
```

### 5. Frontend Issues

#### Problem: Frontend build failures
**Symptoms:**
- Angular build errors
- Dependency issues
- TypeScript compilation errors

**Diagnosis:**
```bash
# Check frontend logs
docker-compose logs frontend

# Build frontend locally
cd frontend/web
npm install
ng build

# Check for dependency issues
npm audit
npm outdated
```

**Solutions:**

**Dependency Issues:**
```bash
# Clear npm cache
npm cache clean --force

# Remove node_modules and reinstall
rm -rf node_modules package-lock.json
npm install

# Update dependencies
npm update
```

**Build Configuration:**
```json
// angular.json
{
  "projects": {
    "chrono": {
      "architect": {
        "build": {
          "options": {
            "optimization": true,
            "outputHashing": "all",
            "sourceMap": false,
            "extractCss": true
          }
        }
      }
    }
  }
}
```

#### Problem: API communication issues
**Symptoms:**
- CORS errors
- Network timeout errors
- API endpoint not found

**Diagnosis:**
```bash
# Check browser console for errors
# Check network tab in browser dev tools

# Test API endpoints
curl -v http://localhost:8080/api/v1/users

# Check environment configuration
cat frontend/web/src/environments/environment.ts
```

**Solutions:**

**Environment Configuration:**
```typescript
// environment.ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api/v1'
};
```

**HTTP Interceptor:**
```typescript
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = localStorage.getItem('accessToken');
    
    if (token) {
      req = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
    }
    
    return next.handle(req);
  }
}
```

### 6. Performance Issues

#### Problem: Slow response times
**Symptoms:**
- High response times
- Timeout errors
- Poor user experience

**Diagnosis:**
```bash
# Check application metrics
curl http://localhost:8080/actuator/metrics/http.server.requests

# Check database performance
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "
SELECT 
    query,
    calls,
    total_time,
    mean_time
FROM pg_stat_statements 
ORDER BY mean_time DESC 
LIMIT 10;
"
```

**Solutions:**

**JVM Tuning:**
```bash
# Increase heap size
JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC -XX:+UseStringDeduplication"

# Add to docker-compose.yml
environment:
  - JAVA_OPTS=-Xms1g -Xmx2g -XX:+UseG1GC
```

**Database Optimization:**
```sql
-- Add indexes
CREATE INDEX CONCURRENTLY idx_users_email ON users(email);
CREATE INDEX CONCURRENTLY idx_users_created_at ON users(created_at);

-- Analyze tables
ANALYZE users;

-- Check for slow queries
SELECT 
    query,
    calls,
    total_time,
    mean_time
FROM pg_stat_statements 
WHERE mean_time > 1000
ORDER BY mean_time DESC;
```

#### Problem: Memory leaks
**Symptoms:**
- Increasing memory usage
- OutOfMemoryError
- Application crashes

**Diagnosis:**
```bash
# Check memory usage
docker stats

# Check JVM memory
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Generate heap dump
docker-compose exec service-name jmap -dump:format=b,file=/tmp/heap.hprof <PID>
```

**Solutions:**

**Memory Configuration:**
```yaml
# application.yml
spring:
  jpa:
    properties:
      hibernate:
        jdbc:
          batch_size: 50
          fetch_size: 50
        cache:
          use_second_level_cache: true
          use_query_cache: true
```

**Garbage Collection Tuning:**
```bash
JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+UseStringDeduplication"
```

### 7. Security Issues

#### Problem: Security vulnerabilities
**Symptoms:**
- Security scan failures
- CVE alerts
- Dependency vulnerabilities

**Diagnosis:**
```bash
# Check for security vulnerabilities
npm audit
mvn dependency:check

# Check Docker image vulnerabilities
docker scan chrono/service-name:latest
```

**Solutions:**

**Update Dependencies:**
```bash
# Update npm packages
npm audit fix
npm update

# Update Maven dependencies
mvn versions:use-latest-versions
mvn dependency:resolve
```

**Security Headers:**
```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .headers()
                .frameOptions().deny()
                .contentTypeOptions()
                .and()
                .httpStrictTransportSecurity()
                .and()
                .contentSecurityPolicy("default-src 'self'");
        return http.build();
    }
}
```

## Monitoring and Alerting

### Health Check Scripts

```bash
#!/bin/bash
# health-check.sh

# Check all services
services=("service-registry" "api-gateway" "auth-service" "user-service")

for service in "${services[@]}"; do
    echo "Checking $service..."
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "✓ $service is healthy"
    else
        echo "✗ $service is unhealthy"
        exit 1
    fi
done

echo "All services are healthy"
```

### Log Analysis Scripts

```bash
#!/bin/bash
# log-analyzer.sh

# Analyze error logs
echo "=== Error Analysis ==="
docker-compose logs --tail=1000 | grep -i error | wc -l

# Analyze slow queries
echo "=== Slow Query Analysis ==="
docker-compose exec postgres psql -U chrono_user -d chrono_dev -c "
SELECT 
    query,
    calls,
    total_time,
    mean_time
FROM pg_stat_statements 
WHERE mean_time > 1000
ORDER BY mean_time DESC 
LIMIT 10;
"
```

## Emergency Procedures

### Service Recovery

```bash
# Emergency restart all services
docker-compose down
docker-compose up -d

# Restart specific service
docker-compose restart service-name

# Scale service
docker-compose up -d --scale service-name=2
```

### Database Recovery

```bash
# Backup database
docker-compose exec postgres pg_dump -U chrono_user chrono_prod > backup.sql

# Restore database
docker-compose exec -T postgres psql -U chrono_user chrono_prod < backup.sql

# Reset database (development only)
docker-compose down
docker volume rm chrono_postgres_data
docker-compose up -d postgres
```

### Rollback Procedure

```bash
# Rollback to previous version
docker-compose down
docker image tag chrono/service-name:previous chrono/service-name:latest
docker-compose up -d

# Or use specific version
docker-compose up -d --no-deps service-name
```

## Support and Escalation

### Contact Information

- **Development Team**: dev-team@chrono.com
- **DevOps Team**: devops@chrono.com
- **Emergency Contact**: oncall@chrono.com

### Escalation Matrix

1. **Level 1**: Development Team (0-2 hours)
2. **Level 2**: DevOps Team (2-4 hours)
3. **Level 3**: System Administrator (4-8 hours)
4. **Level 4**: External Support (8+ hours)

### Documentation Links

- [Architecture Documentation](../architecture/)
- [API Documentation](../development/api-documentation.md)
- [Deployment Guide](./deployment-guide.md)
- [Monitoring Guide](./monitoring.md)

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: DevOps Team
