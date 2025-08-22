# Deployment Guide - Chrono Application

## Overview

This guide provides comprehensive instructions for deploying the Chrono application across different environments (development, staging, and production).

## Prerequisites

### System Requirements

- **Operating System**: Linux (Ubuntu 20.04+ recommended)
- **CPU**: 4+ cores
- **RAM**: 8GB minimum, 16GB recommended
- **Storage**: 50GB+ available space
- **Network**: Stable internet connection

### Required Software

- **Docker**: 20.10+
- **Docker Compose**: 2.0+
- **Java**: OpenJDK 17+
- **Node.js**: 18+
- **PostgreSQL**: 15+
- **Nginx**: 1.18+ (for production)

## Environment Configuration

### Environment Variables

Create environment-specific configuration files:

#### Development Environment (.env.dev)
```bash
# Application
APP_ENV=development
APP_NAME=chrono
APP_VERSION=1.0.0

# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chrono_dev
DB_USER=chrono_user
DB_PASSWORD=chrono_password

# JWT
JWT_SECRET=your-dev-jwt-secret-key
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Services
SERVICE_REGISTRY_PORT=8761
API_GATEWAY_PORT=8080
AUTH_SERVICE_PORT=8081
USER_SERVICE_PORT=8082
MAPPER_SERVICE_PORT=8083
ENGINE_SERVICE_PORT=8084
ORCHESTRATOR_SERVICE_PORT=8085
ETL_SERVICE_PORT=8086

# Frontend
FRONTEND_PORT=4200
FRONTEND_API_URL=http://localhost:8080/api/v1
```

#### Staging Environment (.env.staging)
```bash
# Application
APP_ENV=staging
APP_NAME=chrono
APP_VERSION=1.0.0

# Database
DB_HOST=staging-db.chrono.com
DB_PORT=5432
DB_NAME=chrono_staging
DB_USER=chrono_user
DB_PASSWORD=secure_staging_password

# JWT
JWT_SECRET=your-staging-jwt-secret-key
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Services
SERVICE_REGISTRY_PORT=8761
API_GATEWAY_PORT=8080
AUTH_SERVICE_PORT=8081
USER_SERVICE_PORT=8082
MAPPER_SERVICE_PORT=8083
ENGINE_SERVICE_PORT=8084
ORCHESTRATOR_SERVICE_PORT=8085
ETL_SERVICE_PORT=8086

# Frontend
FRONTEND_PORT=4200
FRONTEND_API_URL=https://staging-api.chrono.com/api/v1
```

#### Production Environment (.env.prod)
```bash
# Application
APP_ENV=production
APP_NAME=chrono
APP_VERSION=1.0.0

# Database
DB_HOST=prod-db.chrono.com
DB_PORT=5432
DB_NAME=chrono_prod
DB_USER=chrono_user
DB_PASSWORD=secure_production_password

# JWT
JWT_SECRET=your-production-jwt-secret-key
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Services
SERVICE_REGISTRY_PORT=8761
API_GATEWAY_PORT=8080
AUTH_SERVICE_PORT=8081
USER_SERVICE_PORT=8082
MAPPER_SERVICE_PORT=8083
ENGINE_SERVICE_PORT=8084
ORCHESTRATOR_SERVICE_PORT=8085
ETL_SERVICE_PORT=8086

# Frontend
FRONTEND_PORT=4200
FRONTEND_API_URL=https://api.chrono.com/api/v1
```

## Docker Deployment

### Docker Compose Configuration

#### docker-compose.yml
```yaml
version: '3.8'

services:
  # PostgreSQL Database
  postgres:
    image: postgres:15
    container_name: chrono_postgres
    environment:
      POSTGRES_DB: ${DB_NAME}
      POSTGRES_USER: ${DB_USER}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "${DB_PORT}:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./database/scripts:/docker-entrypoint-initdb.d
    networks:
      - chrono_network
    restart: unless-stopped

  # Service Registry
  service-registry:
    build:
      context: ./backend/service-registry
      dockerfile: Dockerfile
    container_name: chrono_service_registry
    environment:
      SPRING_PROFILES_ACTIVE: ${APP_ENV}
      SERVER_PORT: ${SERVICE_REGISTRY_PORT}
    ports:
      - "${SERVICE_REGISTRY_PORT}:${SERVICE_REGISTRY_PORT}"
    networks:
      - chrono_network
    depends_on:
      - postgres
    restart: unless-stopped

  # API Gateway
  api-gateway:
    build:
      context: ./backend/api-gateway
      dockerfile: Dockerfile
    container_name: chrono_api_gateway
    environment:
      SPRING_PROFILES_ACTIVE: ${APP_ENV}
      SERVER_PORT: ${API_GATEWAY_PORT}
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://service-registry:8761/eureka/
    ports:
      - "${API_GATEWAY_PORT}:${API_GATEWAY_PORT}"
    networks:
      - chrono_network
    depends_on:
      - service-registry
    restart: unless-stopped

  # Auth Service
  auth-service:
    build:
      context: ./backend/auth
      dockerfile: Dockerfile
    container_name: chrono_auth_service
    environment:
      SPRING_PROFILES_ACTIVE: ${APP_ENV}
      SERVER_PORT: ${AUTH_SERVICE_PORT}
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://service-registry:8761/eureka/
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/${DB_NAME}
      SPRING_DATASOURCE_USERNAME: ${DB_USER}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      JWT_EXPIRATION: ${JWT_EXPIRATION}
      JWT_REFRESH_EXPIRATION: ${JWT_REFRESH_EXPIRATION}
    ports:
      - "${AUTH_SERVICE_PORT}:${AUTH_SERVICE_PORT}"
    networks:
      - chrono_network
    depends_on:
      - service-registry
      - postgres
    restart: unless-stopped

  # User Service
  user-service:
    build:
      context: ./backend/user
      dockerfile: Dockerfile
    container_name: chrono_user_service
    environment:
      SPRING_PROFILES_ACTIVE: ${APP_ENV}
      SERVER_PORT: ${USER_SERVICE_PORT}
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://service-registry:8761/eureka/
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/${DB_NAME}
      SPRING_DATASOURCE_USERNAME: ${DB_USER}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    ports:
      - "${USER_SERVICE_PORT}:${USER_SERVICE_PORT}"
    networks:
      - chrono_network
    depends_on:
      - service-registry
      - postgres
    restart: unless-stopped

  # Frontend
  frontend:
    build:
      context: ./frontend/web
      dockerfile: Dockerfile
    container_name: chrono_frontend
    environment:
      REACT_APP_API_URL: ${FRONTEND_API_URL}
    ports:
      - "${FRONTEND_PORT}:80"
    networks:
      - chrono_network
    depends_on:
      - api-gateway
    restart: unless-stopped

  # Nginx (Production)
  nginx:
    image: nginx:alpine
    container_name: chrono_nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    networks:
      - chrono_network
    depends_on:
      - api-gateway
      - frontend
    restart: unless-stopped
    profiles:
      - production

volumes:
  postgres_data:

networks:
  chrono_network:
    driver: bridge
```

### Dockerfile Examples

#### Backend Service Dockerfile
```dockerfile
# Use OpenJDK 17 as base image
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Make mvnw executable
RUN chmod +x mvnw

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
RUN ./mvnw clean package -DskipTests

# Create runtime image
FROM openjdk:17-jre-slim

# Set working directory
WORKDIR /app

# Copy jar file from build stage
COPY --from=0 /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Set JVM options
ENV JAVA_OPTS="-Xms512m -Xmx2g -XX:+UseG1GC"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### Frontend Dockerfile
```dockerfile
# Build stage
FROM node:18-alpine as build

# Set working directory
WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies
RUN npm ci --only=production

# Copy source code
COPY . .

# Build the application
RUN npm run build

# Production stage
FROM nginx:alpine

# Copy built application
COPY --from=build /app/dist /usr/share/nginx/html

# Copy nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose port
EXPOSE 80

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
```

## Deployment Steps

### 1. Development Environment

```bash
# Clone repository
git clone https://github.com/your-org/chrono.git
cd chrono

# Copy environment file
cp .env.dev .env

# Build and start services
docker-compose up -d

# Verify services
docker-compose ps

# Check logs
docker-compose logs -f
```

### 2. Staging Environment

```bash
# Set environment
export ENV=staging

# Copy environment file
cp .env.staging .env

# Build images
docker-compose build

# Deploy to staging
docker-compose -f docker-compose.yml up -d

# Run database migrations
docker-compose exec postgres psql -U chrono_user -d chrono_staging -f /docker-entrypoint-initdb.d/init.sql

# Verify deployment
curl http://staging-api.chrono.com/health
```

### 3. Production Environment

```bash
# Set environment
export ENV=production

# Copy environment file
cp .env.prod .env

# Build images with production profile
docker-compose --profile production build

# Deploy to production
docker-compose --profile production up -d

# Run database migrations
docker-compose exec postgres psql -U chrono_user -d chrono_prod -f /docker-entrypoint-initdb.d/init.sql

# Verify deployment
curl https://api.chrono.com/health
```

## Kubernetes Deployment

### Namespace Configuration

```yaml
# namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: chrono
  labels:
    name: chrono
```

### ConfigMap and Secrets

```yaml
# config.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: chrono-config
  namespace: chrono
data:
  APP_ENV: "production"
  DB_HOST: "chrono-postgres"
  DB_PORT: "5432"
  DB_NAME: "chrono_prod"
  SERVICE_REGISTRY_PORT: "8761"
  API_GATEWAY_PORT: "8080"
---
apiVersion: v1
kind: Secret
metadata:
  name: chrono-secrets
  namespace: chrono
type: Opaque
data:
  DB_PASSWORD: <base64-encoded-password>
  JWT_SECRET: <base64-encoded-jwt-secret>
```

### PostgreSQL Deployment

```yaml
# postgres.yaml
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: chrono-postgres
  namespace: chrono
spec:
  serviceName: chrono-postgres
  replicas: 1
  selector:
    matchLabels:
      app: chrono-postgres
  template:
    metadata:
      labels:
        app: chrono-postgres
    spec:
      containers:
      - name: postgres
        image: postgres:15
        ports:
        - containerPort: 5432
        env:
        - name: POSTGRES_DB
          valueFrom:
            configMapKeyRef:
              name: chrono-config
              key: DB_NAME
        - name: POSTGRES_USER
          value: "chrono_user"
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: chrono-secrets
              key: DB_PASSWORD
        volumeMounts:
        - name: postgres-storage
          mountPath: /var/lib/postgresql/data
  volumeClaimTemplates:
  - metadata:
      name: postgres-storage
    spec:
      accessModes: ["ReadWriteOnce"]
      resources:
        requests:
          storage: 10Gi
---
apiVersion: v1
kind: Service
metadata:
  name: chrono-postgres
  namespace: chrono
spec:
  selector:
    app: chrono-postgres
  ports:
  - port: 5432
    targetPort: 5432
  type: ClusterIP
```

### Service Deployment

```yaml
# services.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: chrono-service-registry
  namespace: chrono
spec:
  replicas: 1
  selector:
    matchLabels:
      app: chrono-service-registry
  template:
    metadata:
      labels:
        app: chrono-service-registry
    spec:
      containers:
      - name: service-registry
        image: chrono/service-registry:latest
        ports:
        - containerPort: 8761
        env:
        - name: SPRING_PROFILES_ACTIVE
          valueFrom:
            configMapKeyRef:
              name: chrono-config
              key: APP_ENV
        - name: SERVER_PORT
          valueFrom:
            configMapKeyRef:
              name: chrono-config
              key: SERVICE_REGISTRY_PORT
---
apiVersion: v1
kind: Service
metadata:
  name: chrono-service-registry
  namespace: chrono
spec:
  selector:
    app: chrono-service-registry
  ports:
  - port: 8761
    targetPort: 8761
  type: ClusterIP
```

### Ingress Configuration

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: chrono-ingress
  namespace: chrono
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
    cert-manager.io/cluster-issuer: letsencrypt-prod
spec:
  tls:
  - hosts:
    - api.chrono.com
    - app.chrono.com
    secretName: chrono-tls
  rules:
  - host: api.chrono.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: chrono-api-gateway
            port:
              number: 8080
  - host: app.chrono.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: chrono-frontend
            port:
              number: 80
```

## Monitoring and Logging

### Prometheus Configuration

```yaml
# prometheus.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: prometheus-config
  namespace: chrono
data:
  prometheus.yml: |
    global:
      scrape_interval: 15s
    scrape_configs:
    - job_name: 'chrono-services'
      static_configs:
      - targets: ['chrono-service-registry:8761', 'chrono-api-gateway:8080']
```

### Grafana Dashboard

```json
{
  "dashboard": {
    "title": "Chrono Application Metrics",
    "panels": [
      {
        "title": "Service Response Time",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_request_duration_seconds_sum[5m])",
            "legendFormat": "{{service}}"
          }
        ]
      },
      {
        "title": "Error Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_requests_total{status=~\"5..\"}[5m])",
            "legendFormat": "{{service}}"
          }
        ]
      }
    ]
  }
}
```

## Backup and Recovery

### Database Backup

```bash
#!/bin/bash
# backup.sh

# Set variables
DB_HOST="localhost"
DB_NAME="chrono_prod"
DB_USER="chrono_user"
BACKUP_DIR="/backups"
DATE=$(date +%Y%m%d_%H%M%S)

# Create backup
pg_dump -h $DB_HOST -U $DB_USER -d $DB_NAME > $BACKUP_DIR/chrono_backup_$DATE.sql

# Compress backup
gzip $BACKUP_DIR/chrono_backup_$DATE.sql

# Keep only last 7 days of backups
find $BACKUP_DIR -name "chrono_backup_*.sql.gz" -mtime +7 -delete
```

### Database Recovery

```bash
#!/bin/bash
# restore.sh

# Set variables
DB_HOST="localhost"
DB_NAME="chrono_prod"
DB_USER="chrono_user"
BACKUP_FILE="$1"

# Restore database
gunzip -c $BACKUP_FILE | psql -h $DB_HOST -U $DB_USER -d $DB_NAME
```

## Security Considerations

### SSL/TLS Configuration

```nginx
# nginx.conf
server {
    listen 443 ssl http2;
    server_name api.chrono.com;

    ssl_certificate /etc/nginx/ssl/api.chrono.com.crt;
    ssl_certificate_key /etc/nginx/ssl/api.chrono.com.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512;
    ssl_prefer_server_ciphers off;

    location / {
        proxy_pass http://chrono-api-gateway:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### Network Security

```yaml
# network-policy.yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: chrono-network-policy
  namespace: chrono
spec:
  podSelector:
    matchLabels:
      app: chrono
  policyTypes:
  - Ingress
  - Egress
  ingress:
  - from:
    - namespaceSelector:
        matchLabels:
          name: chrono
    ports:
    - protocol: TCP
      port: 8080
  egress:
  - to:
    - namespaceSelector:
        matchLabels:
          name: chrono
    ports:
    - protocol: TCP
      port: 5432
```

## Troubleshooting

### Common Issues

#### Service Not Starting
```bash
# Check service logs
docker-compose logs service-name

# Check service status
docker-compose ps

# Restart service
docker-compose restart service-name
```

#### Database Connection Issues
```bash
# Check database connectivity
docker-compose exec postgres pg_isready -U chrono_user

# Check database logs
docker-compose logs postgres

# Connect to database
docker-compose exec postgres psql -U chrono_user -d chrono_prod
```

#### Memory Issues
```bash
# Check memory usage
docker stats

# Increase memory limits
docker-compose up -d --scale service-name=2
```

### Health Checks

```bash
# Check all services health
curl http://localhost:8080/actuator/health

# Check specific service
curl http://localhost:8081/actuator/health

# Check service registry
curl http://localhost:8761/eureka/apps
```

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: DevOps Team
