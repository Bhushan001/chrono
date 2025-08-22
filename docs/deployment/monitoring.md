# Monitoring & Logging - Chrono Application

## Overview

This document outlines the comprehensive monitoring and logging strategy for the Chrono application, including metrics collection, alerting, log aggregation, and observability practices.

## Monitoring Architecture

### Monitoring Stack

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Application   │    │   Prometheus    │    │    Grafana      │
│   (Micrometer)  │───►│   (Metrics)     │───►│   (Dashboard)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Application   │    │   AlertManager  │    │   Elasticsearch │
│   (Logs)        │───►│   (Alerts)      │───►│   (Log Storage) │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Filebeat      │    │   Slack/Email   │    │   Kibana        │
│   (Log Shipper) │    │   (Notifications)│   │   (Log Viewer)  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## Metrics Collection

### Spring Boot Actuator Configuration

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,env,configprops
      base-path: /actuator
  endpoint:
    health:
      show-details: when-authorized
      show-components: always
    metrics:
      enabled: true
    prometheus:
      enabled: true
  metrics:
    export:
      prometheus:
        enabled: true
        descriptions: true
        step: 1m
    tags:
      application: ${spring.application.name}
      environment: ${spring.profiles.active}
    distribution:
      percentiles-histogram:
        http.server.requests: true
      percentiles:
        http.server.requests: 0.5, 0.95, 0.99
```

### Custom Metrics

```java
@Component
public class ApplicationMetrics {
    
    private final MeterRegistry meterRegistry;
    private final Counter userRegistrationCounter;
    private final Timer userLoginTimer;
    private final Gauge activeUsersGauge;
    
    public ApplicationMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // User registration counter
        this.userRegistrationCounter = Counter.builder("user.registrations")
                .description("Number of user registrations")
                .tag("application", "chrono")
                .register(meterRegistry);
        
        // User login timer
        this.userLoginTimer = Timer.builder("user.login.duration")
                .description("User login duration")
                .tag("application", "chrono")
                .register(meterRegistry);
        
        // Active users gauge
        this.activeUsersGauge = Gauge.builder("user.active.count")
                .description("Number of active users")
                .tag("application", "chrono")
                .register(meterRegistry, this, ApplicationMetrics::getActiveUserCount);
    }
    
    public void incrementUserRegistration() {
        userRegistrationCounter.increment();
    }
    
    public Timer.Sample startLoginTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void stopLoginTimer(Timer.Sample sample) {
        sample.stop(userLoginTimer);
    }
    
    private double getActiveUserCount() {
        // Implementation to get active user count
        return 0.0;
    }
}
```

### Business Metrics

```java
@Component
public class BusinessMetrics {
    
    private final MeterRegistry meterRegistry;
    
    public BusinessMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }
    
    public void recordUserAction(String action, String userId) {
        Counter.builder("user.action")
                .tag("action", action)
                .tag("user_id", userId)
                .register(meterRegistry)
                .increment();
    }
    
    public void recordApiCall(String endpoint, String method, int statusCode) {
        Counter.builder("api.calls")
                .tag("endpoint", endpoint)
                .tag("method", method)
                .tag("status", String.valueOf(statusCode))
                .register(meterRegistry)
                .increment();
    }
    
    public void recordDatabaseQuery(String table, String operation, long duration) {
        Timer.builder("database.query.duration")
                .tag("table", table)
                .tag("operation", operation)
                .register(meterRegistry)
                .record(duration, TimeUnit.MILLISECONDS);
    }
}
```

## Prometheus Configuration

### prometheus.yml

```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

rule_files:
  - "alert_rules.yml"

alerting:
  alertmanagers:
    - static_configs:
        - targets:
          - alertmanager:9093

scrape_configs:
  - job_name: 'chrono-services'
    static_configs:
      - targets: 
        - 'service-registry:8761'
        - 'api-gateway:8080'
        - 'auth-service:8081'
        - 'user-service:8082'
        - 'mapper-service:8083'
        - 'engine-service:8084'
        - 'orchestrator-service:8085'
        - 'etl-service:8086'
    metrics_path: '/actuator/prometheus'
    scrape_interval: 30s
    
  - job_name: 'postgres'
    static_configs:
      - targets: ['postgres-exporter:9187']
    scrape_interval: 30s
    
  - job_name: 'nginx'
    static_configs:
      - targets: ['nginx-exporter:9113']
    scrape_interval: 30s
```

### Alert Rules (alert_rules.yml)

```yaml
groups:
  - name: chrono_alerts
    rules:
      # High error rate
      - alert: HighErrorRate
        expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.1
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"
          description: "Error rate is {{ $value }} errors per second"
      
      # High response time
      - alert: HighResponseTime
        expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 2
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "High response time detected"
          description: "95th percentile response time is {{ $value }} seconds"
      
      # Service down
      - alert: ServiceDown
        expr: up == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Service {{ $labels.instance }} is down"
          description: "Service has been down for more than 1 minute"
      
      # High memory usage
      - alert: HighMemoryUsage
        expr: (jvm_memory_used_bytes / jvm_memory_max_bytes) > 0.8
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High memory usage detected"
          description: "Memory usage is {{ $value | humanizePercentage }}"
      
      # High CPU usage
      - alert: HighCPUUsage
        expr: rate(process_cpu_usage[5m]) > 0.8
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High CPU usage detected"
          description: "CPU usage is {{ $value | humanizePercentage }}"
      
      # Database connection issues
      - alert: DatabaseConnectionIssues
        expr: rate(hikaricp_connections_timeout_total[5m]) > 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Database connection issues detected"
          description: "Database connection timeouts are occurring"
```

## Grafana Dashboards

### Application Overview Dashboard

```json
{
  "dashboard": {
    "title": "Chrono Application Overview",
    "panels": [
      {
        "title": "Request Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_requests_total[5m])",
            "legendFormat": "{{method}} {{endpoint}}"
          }
        ],
        "yAxes": [
          {
            "label": "Requests per second"
          }
        ]
      },
      {
        "title": "Response Time",
        "type": "graph",
        "targets": [
          {
            "expr": "histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))",
            "legendFormat": "95th percentile"
          },
          {
            "expr": "histogram_quantile(0.50, rate(http_server_requests_seconds_bucket[5m]))",
            "legendFormat": "50th percentile"
          }
        ],
        "yAxes": [
          {
            "label": "Response time (seconds)"
          }
        ]
      },
      {
        "title": "Error Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_requests_total{status=~\"5..\"}[5m])",
            "legendFormat": "5xx errors"
          },
          {
            "expr": "rate(http_requests_total{status=~\"4..\"}[5m])",
            "legendFormat": "4xx errors"
          }
        ],
        "yAxes": [
          {
            "label": "Errors per second"
          }
        ]
      },
      {
        "title": "Active Users",
        "type": "stat",
        "targets": [
          {
            "expr": "user_active_count",
            "legendFormat": "Active Users"
          }
        ]
      },
      {
        "title": "User Registrations",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(user_registrations_total[5m])",
            "legendFormat": "Registrations per second"
          }
        ],
        "yAxes": [
          {
            "label": "Registrations per second"
          }
        ]
      }
    ]
  }
}
```

### Service Health Dashboard

```json
{
  "dashboard": {
    "title": "Service Health Dashboard",
    "panels": [
      {
        "title": "Service Status",
        "type": "stat",
        "targets": [
          {
            "expr": "up",
            "legendFormat": "{{instance}}"
          }
        ],
        "fieldConfig": {
          "defaults": {
            "color": {
              "mode": "thresholds"
            },
            "thresholds": {
              "steps": [
                {"color": "red", "value": 0},
                {"color": "green", "value": 1}
              ]
            }
          }
        }
      },
      {
        "title": "Memory Usage",
        "type": "graph",
        "targets": [
          {
            "expr": "jvm_memory_used_bytes / jvm_memory_max_bytes",
            "legendFormat": "{{instance}}"
          }
        ],
        "yAxes": [
          {
            "label": "Memory usage (%)",
            "unit": "percent"
          }
        ]
      },
      {
        "title": "CPU Usage",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(process_cpu_usage[5m])",
            "legendFormat": "{{instance}}"
          }
        ],
        "yAxes": [
          {
            "label": "CPU usage (%)",
            "unit": "percent"
          }
        ]
      },
      {
        "title": "Database Connections",
        "type": "graph",
        "targets": [
          {
            "expr": "hikaricp_connections_active",
            "legendFormat": "Active connections"
          },
          {
            "expr": "hikaricp_connections_idle",
            "legendFormat": "Idle connections"
          }
        ],
        "yAxes": [
          {
            "label": "Connections"
          }
        ]
      }
    ]
  }
}
```

## Logging Strategy

### Logback Configuration

```xml
<!-- logback-spring.xml -->
<configuration>
    <springProfile name="dev">
        <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>
        
        <root level="DEBUG">
            <appender-ref ref="CONSOLE"/>
        </root>
    </springProfile>
    
    <springProfile name="staging,prod">
        <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
            <file>logs/chrono.log</file>
            <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
                <fileNamePattern>logs/chrono.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
                <timeBasedFileNamingAndTriggeringPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                    <maxFileSize>100MB</maxFileSize>
                </timeBasedFileNamingAndTriggeringPolicy>
                <maxHistory>30</maxHistory>
            </rollingPolicy>
            <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
                <providers>
                    <timestamp/>
                    <logLevel/>
                    <loggerName/>
                    <message/>
                    <mdc/>
                    <stackTrace/>
                </providers>
            </encoder>
        </appender>
        
        <appender name="ERROR_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
            <file>logs/chrono-error.log</file>
            <filter class="ch.qos.logback.classic.filter.LevelFilter">
                <level>ERROR</level>
                <onMatch>ACCEPT</onMatch>
                <onMismatch>DENY</onMismatch>
            </filter>
            <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
                <fileNamePattern>logs/chrono-error.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
                <timeBasedFileNamingAndTriggeringPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                    <maxFileSize>100MB</maxFileSize>
                </timeBasedFileNamingAndTriggeringPolicy>
                <maxHistory>90</maxHistory>
            </rollingPolicy>
            <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
                <providers>
                    <timestamp/>
                    <logLevel/>
                    <loggerName/>
                    <message/>
                    <mdc/>
                    <stackTrace/>
                </providers>
            </encoder>
        </appender>
        
        <root level="INFO">
            <appender-ref ref="FILE"/>
            <appender-ref ref="ERROR_FILE"/>
        </root>
    </springProfile>
</configuration>
```

### Structured Logging

```java
@Slf4j
@Component
public class UserService {
    
    public UserDto createUser(CreateUserRequest request) {
        log.info("Creating new user", 
                kv("email", request.getEmail()),
                kv("firstName", request.getFirstName()),
                kv("lastName", request.getLastName()));
        
        try {
            // Implementation
            User user = userRepository.save(buildUser(request));
            
            log.info("User created successfully", 
                    kv("userId", user.getId()),
                    kv("email", user.getEmail()));
            
            return UserMapper.toDto(user);
        } catch (Exception e) {
            log.error("Failed to create user", 
                    kv("email", request.getEmail()),
                    kv("error", e.getMessage()),
                    e);
            throw e;
        }
    }
    
    public Optional<UserDto> findById(Long id) {
        log.debug("Finding user by ID", kv("userId", id));
        
        Optional<User> user = userRepository.findById(id);
        
        if (user.isPresent()) {
            log.debug("User found", kv("userId", id));
        } else {
            log.warn("User not found", kv("userId", id));
        }
        
        return user.map(UserMapper::toDto);
    }
}
```

### Log Correlation

```java
@Component
public class LogCorrelationFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String correlationId = httpRequest.getHeader("X-Correlation-ID");
        
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        
        MDC.put("correlationId", correlationId);
        
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
```

## Log Aggregation

### Filebeat Configuration

```yaml
# filebeat.yml
filebeat.inputs:
  - type: log
    enabled: true
    paths:
      - /var/log/chrono/*.log
    fields:
      application: chrono
      environment: production
    fields_under_root: true
    multiline:
      pattern: '^[0-9]{4}-[0-9]{2}-[0-9]{2}'
      negate: true
      match: after

processors:
  - add_host_metadata:
      when.not.contains.tags: forwarded
  - add_cloud_metadata: ~
  - add_docker_metadata: ~
  - add_kubernetes_metadata: ~

output.elasticsearch:
  hosts: ["elasticsearch:9200"]
  index: "chrono-logs-%{+yyyy.MM.dd}"

setup.kibana:
  host: "kibana:5601"
```

### Elasticsearch Index Template

```json
{
  "index_patterns": ["chrono-logs-*"],
  "settings": {
    "number_of_shards": 3,
    "number_of_replicas": 1,
    "index.refresh_interval": "5s"
  },
  "mappings": {
    "properties": {
      "@timestamp": {
        "type": "date"
      },
      "level": {
        "type": "keyword"
      },
      "logger_name": {
        "type": "keyword"
      },
      "message": {
        "type": "text"
      },
      "correlationId": {
        "type": "keyword"
      },
      "userId": {
        "type": "keyword"
      },
      "email": {
        "type": "keyword"
      },
      "application": {
        "type": "keyword"
      },
      "environment": {
        "type": "keyword"
      }
    }
  }
}
```

## Alerting

### AlertManager Configuration

```yaml
# alertmanager.yml
global:
  resolve_timeout: 5m
  slack_api_url: 'https://hooks.slack.com/services/YOUR_SLACK_WEBHOOK'

route:
  group_by: ['alertname']
  group_wait: 10s
  group_interval: 10s
  repeat_interval: 1h
  receiver: 'slack-notifications'
  routes:
    - match:
        severity: critical
      receiver: 'pager-duty-critical'
      continue: true

receivers:
  - name: 'slack-notifications'
    slack_configs:
      - channel: '#chrono-alerts'
        title: '{{ template "slack.title" . }}'
        text: '{{ template "slack.text" . }}'
        send_resolved: true

  - name: 'pager-duty-critical'
    pagerduty_configs:
      - service_key: YOUR_PAGERDUTY_SERVICE_KEY
        description: '{{ template "pagerduty.description" . }}'
        severity: '{{ if eq .CommonLabels.severity "critical" }}critical{{ else }}warning{{ end }}'
```

### Alert Templates

```yaml
# slack.title.tmpl
[{{ .Status | toUpper }}{{ if eq .Status "firing" }}:{{ .Alerts.Firing | len }}{{ end }}] {{ .CommonLabels.alertname }}

# slack.text.tmpl
{{ range .Alerts }}
*Alert:* {{ .Annotations.summary }}
*Description:* {{ .Annotations.description }}
*Severity:* {{ .Labels.severity }}
*Instance:* {{ .Labels.instance }}
*Started:* {{ .StartsAt | since }}
{{ end }}

# pagerduty.description.tmpl
{{ range .Alerts }}
Alert: {{ .Annotations.summary }}
Description: {{ .Annotations.description }}
Severity: {{ .Labels.severity }}
Instance: {{ .Labels.instance }}
{{ end }}
```

## Health Checks

### Custom Health Indicators

```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    private final DataSource dataSource;
    
    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT 1")) {
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return Health.up()
                                .withDetail("database", "PostgreSQL")
                                .withDetail("status", "Connected")
                                .build();
                    }
                }
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("error", e.getMessage())
                    .build();
        }
        
        return Health.down()
                .withDetail("database", "PostgreSQL")
                .withDetail("error", "Health check failed")
                .build();
    }
}
```

### Service Health Check

```java
@Component
public class ServiceHealthIndicator implements HealthIndicator {
    
    private final RestTemplate restTemplate;
    private final String serviceUrl;
    
    public ServiceHealthIndicator(RestTemplate restTemplate, 
                                @Value("${service.url}") String serviceUrl) {
        this.restTemplate = restTemplate;
        this.serviceUrl = serviceUrl;
    }
    
    @Override
    public Health health() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    serviceUrl + "/actuator/health", String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return Health.up()
                        .withDetail("service", serviceUrl)
                        .withDetail("status", "Available")
                        .build();
            } else {
                return Health.down()
                        .withDetail("service", serviceUrl)
                        .withDetail("status", "Unavailable")
                        .withDetail("responseCode", response.getStatusCodeValue())
                        .build();
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("service", serviceUrl)
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
```

## Performance Monitoring

### APM Integration

```java
@Configuration
public class APMConfiguration {
    
    @Bean
    public ElasticApmTracer elasticApmTracer() {
        return ElasticApmTracer.builder()
                .serviceName("chrono-application")
                .serviceVersion("1.0.0")
                .environment(System.getProperty("spring.profiles.active", "dev"))
                .build();
    }
    
    @Bean
    public TransactionCustomizer transactionCustomizer() {
        return transaction -> {
            transaction.setCustomContext("user.id", getCurrentUserId());
            transaction.setCustomContext("correlation.id", getCorrelationId());
        };
    }
}
```

### Custom Spans

```java
@Aspect
@Component
public class PerformanceMonitoringAspect {
    
    private final ElasticApmTracer tracer;
    
    public PerformanceMonitoringAspect(ElasticApmTracer tracer) {
        this.tracer = tracer;
    }
    
    @Around("@annotation(Monitored)")
    public Object monitorMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        Span span = tracer.startSpan("method", "custom", joinPoint.getSignature().getName());
        
        try {
            Object result = joinPoint.proceed();
            span.setOutcome(Outcome.SUCCESS);
            return result;
        } catch (Exception e) {
            span.setOutcome(Outcome.FAILURE);
            span.captureException(e);
            throw e;
        } finally {
            span.end();
        }
    }
}
```

---

**Last Updated**: January 2024
**Version**: 1.0.0
**Maintainer**: DevOps Team
