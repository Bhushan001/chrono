# Database Design

## Overview

The Chrono application uses PostgreSQL as the primary database with a well-normalized schema design. The database supports multiple microservices while maintaining data consistency and referential integrity.

## Database Architecture

```mermaid
erDiagram
    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar first_name
        varchar last_name
        varchar phone
        boolean is_active
        timestamp created_at
        timestamp updated_at
        timestamp last_login_at
    }
    
    ROLES {
        bigint id PK
        varchar name UK
        varchar description
        boolean is_active
        timestamp created_at
        timestamp updated_at
    }
    
    USER_ROLES {
        bigint id PK
        bigint user_id FK
        bigint role_id FK
        timestamp created_at
    }
    
    USER_PREFERENCES {
        bigint id PK
        bigint user_id FK
        varchar preference_key
        text preference_value
        timestamp created_at
        timestamp updated_at
    }
    
    AUTH_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token_hash
        varchar refresh_token_hash
        timestamp expires_at
        timestamp created_at
        boolean is_revoked
    }
    
    WORKFLOWS {
        bigint id PK
        varchar name
        varchar description
        varchar status
        bigint created_by FK
        timestamp created_at
        timestamp updated_at
        timestamp started_at
        timestamp completed_at
    }
    
    WORKFLOW_STEPS {
        bigint id PK
        bigint workflow_id FK
        varchar step_name
        varchar step_type
        varchar status
        integer step_order
        jsonb step_config
        timestamp created_at
        timestamp updated_at
        timestamp started_at
        timestamp completed_at
    }
    
    PROCESSING_JOBS {
        bigint id PK
        varchar job_name
        varchar job_type
        varchar status
        bigint created_by FK
        jsonb job_config
        jsonb job_result
        timestamp created_at
        timestamp updated_at
        timestamp started_at
        timestamp completed_at
    }
    
    ETL_JOBS {
        bigint id PK
        varchar job_name
        varchar source_type
        varchar target_type
        varchar status
        bigint created_by FK
        jsonb source_config
        jsonb target_config
        jsonb transformation_config
        integer records_processed
        integer records_failed
        timestamp created_at
        timestamp updated_at
        timestamp started_at
        timestamp completed_at
    }
    
    DATA_MAPPINGS {
        bigint id PK
        varchar mapping_name
        varchar source_schema
        varchar target_schema
        jsonb mapping_rules
        boolean is_active
        bigint created_by FK
        timestamp created_at
        timestamp updated_at
    }
    
    AUDIT_LOGS {
        bigint id PK
        varchar entity_type
        bigint entity_id
        varchar action
        bigint user_id FK
        jsonb old_values
        jsonb new_values
        varchar ip_address
        timestamp created_at
    }

    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned_to
    USERS ||--o{ USER_PREFERENCES : has
    USERS ||--o{ AUTH_TOKENS : owns
    USERS ||--o{ WORKFLOWS : creates
    USERS ||--o{ PROCESSING_JOBS : creates
    USERS ||--o{ ETL_JOBS : creates
    USERS ||--o{ DATA_MAPPINGS : creates
    USERS ||--o{ AUDIT_LOGS : performs
    WORKFLOWS ||--o{ WORKFLOW_STEPS : contains
```

## Table Schemas

### 1. Users Table

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    
    CONSTRAINT chk_username_length CHECK (LENGTH(username) >= 3),
    CONSTRAINT chk_email_format CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);

-- Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_active ON users(is_active);
```

### 2. Roles Table

```sql
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_roles_name ON roles(name);
CREATE INDEX idx_roles_active ON roles(is_active);
```

### 3. User Roles Table

```sql
CREATE TABLE user_roles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, role_id)
);

-- Indexes
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);
```

### 4. User Preferences Table

```sql
CREATE TABLE user_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    preference_key VARCHAR(100) NOT NULL,
    preference_value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, preference_key)
);

-- Indexes
CREATE INDEX idx_user_preferences_user_id ON user_preferences(user_id);
CREATE INDEX idx_user_preferences_key ON user_preferences(preference_key);
```

### 5. Auth Tokens Table

```sql
CREATE TABLE auth_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(255) NOT NULL,
    refresh_token_hash VARCHAR(255),
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_revoked BOOLEAN DEFAULT false
);

-- Indexes
CREATE INDEX idx_auth_tokens_user_id ON auth_tokens(user_id);
CREATE INDEX idx_auth_tokens_hash ON auth_tokens(token_hash);
CREATE INDEX idx_auth_tokens_expires ON auth_tokens(expires_at);
CREATE INDEX idx_auth_tokens_revoked ON auth_tokens(is_revoked);
```

### 6. Workflows Table

```sql
CREATE TABLE workflows (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    
    CONSTRAINT chk_workflow_status CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

-- Indexes
CREATE INDEX idx_workflows_status ON workflows(status);
CREATE INDEX idx_workflows_created_by ON workflows(created_by);
CREATE INDEX idx_workflows_created_at ON workflows(created_at);
```

### 7. Workflow Steps Table

```sql
CREATE TABLE workflow_steps (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
    step_name VARCHAR(255) NOT NULL,
    step_type VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    step_order INTEGER NOT NULL,
    step_config JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    
    CONSTRAINT chk_step_status CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'SKIPPED')),
    CONSTRAINT chk_step_order CHECK (step_order > 0)
);

-- Indexes
CREATE INDEX idx_workflow_steps_workflow_id ON workflow_steps(workflow_id);
CREATE INDEX idx_workflow_steps_status ON workflow_steps(status);
CREATE INDEX idx_workflow_steps_order ON workflow_steps(workflow_id, step_order);
```

### 8. Processing Jobs Table

```sql
CREATE TABLE processing_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(255) NOT NULL,
    job_type VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_by BIGINT NOT NULL REFERENCES users(id),
    job_config JSONB,
    job_result JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    
    CONSTRAINT chk_job_status CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

-- Indexes
CREATE INDEX idx_processing_jobs_status ON processing_jobs(status);
CREATE INDEX idx_processing_jobs_type ON processing_jobs(job_type);
CREATE INDEX idx_processing_jobs_created_by ON processing_jobs(created_by);
CREATE INDEX idx_processing_jobs_created_at ON processing_jobs(created_at);
```

### 9. ETL Jobs Table

```sql
CREATE TABLE etl_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(255) NOT NULL,
    source_type VARCHAR(100) NOT NULL,
    target_type VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_by BIGINT NOT NULL REFERENCES users(id),
    source_config JSONB,
    target_config JSONB,
    transformation_config JSONB,
    records_processed INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    
    CONSTRAINT chk_etl_status CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    CONSTRAINT chk_records_positive CHECK (records_processed >= 0 AND records_failed >= 0)
);

-- Indexes
CREATE INDEX idx_etl_jobs_status ON etl_jobs(status);
CREATE INDEX idx_etl_jobs_source_type ON etl_jobs(source_type);
CREATE INDEX idx_etl_jobs_target_type ON etl_jobs(target_type);
CREATE INDEX idx_etl_jobs_created_by ON etl_jobs(created_by);
```

### 10. Data Mappings Table

```sql
CREATE TABLE data_mappings (
    id BIGSERIAL PRIMARY KEY,
    mapping_name VARCHAR(255) NOT NULL,
    source_schema TEXT NOT NULL,
    target_schema TEXT NOT NULL,
    mapping_rules JSONB NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_data_mappings_name ON data_mappings(mapping_name);
CREATE INDEX idx_data_mappings_active ON data_mappings(is_active);
CREATE INDEX idx_data_mappings_created_by ON data_mappings(created_by);
```

### 11. Audit Logs Table

```sql
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    user_id BIGINT REFERENCES users(id),
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
```

## Database Functions and Triggers

### 1. Updated At Trigger Function

```sql
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';
```

### 2. Apply Updated At Trigger

```sql
-- Apply to all tables with updated_at column
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_roles_updated_at BEFORE UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_preferences_updated_at BEFORE UPDATE ON user_preferences
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_workflows_updated_at BEFORE UPDATE ON workflows
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_workflow_steps_updated_at BEFORE UPDATE ON workflow_steps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_processing_jobs_updated_at BEFORE UPDATE ON processing_jobs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_etl_jobs_updated_at BEFORE UPDATE ON etl_jobs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_data_mappings_updated_at BEFORE UPDATE ON data_mappings
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

### 3. Audit Log Trigger Function

```sql
CREATE OR REPLACE FUNCTION audit_trigger_function()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_logs (entity_type, entity_id, action, user_id, new_values, ip_address)
        VALUES (TG_TABLE_NAME, NEW.id, 'INSERT', COALESCE(NEW.created_by, NEW.user_id), to_jsonb(NEW), inet_client_addr());
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_logs (entity_type, entity_id, action, user_id, old_values, new_values, ip_address)
        VALUES (TG_TABLE_NAME, NEW.id, 'UPDATE', COALESCE(NEW.created_by, NEW.user_id), to_jsonb(OLD), to_jsonb(NEW), inet_client_addr());
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_logs (entity_type, entity_id, action, user_id, old_values, ip_address)
        VALUES (TG_TABLE_NAME, OLD.id, 'DELETE', COALESCE(OLD.created_by, OLD.user_id), to_jsonb(OLD), inet_client_addr());
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$ language 'plpgsql';
```

## Database Views

### 1. User Summary View

```sql
CREATE VIEW user_summary AS
SELECT 
    u.id,
    u.username,
    u.email,
    u.first_name,
    u.last_name,
    u.is_active,
    u.created_at,
    u.last_login_at,
    array_agg(r.name) as roles,
    COUNT(up.id) as preference_count
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
LEFT JOIN user_preferences up ON u.id = up.user_id
GROUP BY u.id, u.username, u.email, u.first_name, u.last_name, u.is_active, u.created_at, u.last_login_at;
```

### 2. Workflow Summary View

```sql
CREATE VIEW workflow_summary AS
SELECT 
    w.id,
    w.name,
    w.description,
    w.status,
    w.created_at,
    w.started_at,
    w.completed_at,
    u.username as created_by,
    COUNT(ws.id) as total_steps,
    COUNT(CASE WHEN ws.status = 'COMPLETED' THEN 1 END) as completed_steps,
    COUNT(CASE WHEN ws.status = 'FAILED' THEN 1 END) as failed_steps
FROM workflows w
LEFT JOIN users u ON w.created_by = u.id
LEFT JOIN workflow_steps ws ON w.id = ws.workflow_id
GROUP BY w.id, w.name, w.description, w.status, w.created_at, w.started_at, w.completed_at, u.username;
```

## Data Partitioning Strategy

### 1. Audit Logs Partitioning

```sql
-- Partition audit_logs by month
CREATE TABLE audit_logs_2024_01 PARTITION OF audit_logs
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');

CREATE TABLE audit_logs_2024_02 PARTITION OF audit_logs
    FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');

-- Continue for other months...
```

## Backup and Recovery Strategy

### 1. Backup Strategy
- **Full Backup**: Daily at 2:00 AM
- **Incremental Backup**: Every 4 hours
- **WAL Archiving**: Continuous
- **Retention**: 30 days for full backups, 7 days for incremental

### 2. Recovery Strategy
- **Point-in-time Recovery**: Up to 7 days back
- **Disaster Recovery**: RTO < 4 hours, RPO < 1 hour
- **Testing**: Monthly recovery drills

## Performance Optimization

### 1. Indexing Strategy
- Primary keys on all tables
- Foreign key indexes
- Composite indexes for common queries
- Partial indexes for filtered queries

### 2. Query Optimization
- Use prepared statements
- Implement connection pooling
- Monitor slow queries
- Regular VACUUM and ANALYZE

### 3. Configuration Tuning
```sql
-- Recommended PostgreSQL settings
shared_buffers = 256MB
effective_cache_size = 1GB
work_mem = 4MB
maintenance_work_mem = 64MB
checkpoint_completion_target = 0.9
wal_buffers = 16MB
default_statistics_target = 100
```

## Security Considerations

### 1. Row Level Security (RLS)
```sql
-- Enable RLS on sensitive tables
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_preferences ENABLE ROW LEVEL SECURITY;

-- Create policies
CREATE POLICY users_own_data ON users
    FOR ALL USING (id = current_setting('app.current_user_id')::bigint);
```

### 2. Data Encryption
- **At Rest**: Tablespace encryption
- **In Transit**: SSL/TLS connections
- **Application Level**: Sensitive data encryption

### 3. Access Control
- **Database Users**: Service-specific users
- **Permissions**: Principle of least privilege
- **Connection Limits**: Per-user connection limits

## Monitoring and Maintenance

### 1. Health Checks
```sql
-- Database health check query
SELECT 
    schemaname,
    tablename,
    attname,
    n_distinct,
    correlation
FROM pg_stats 
WHERE schemaname = 'public'
ORDER BY tablename, attname;
```

### 2. Maintenance Tasks
- **VACUUM**: Weekly
- **ANALYZE**: After significant data changes
- **REINDEX**: Monthly
- **Statistics Update**: Weekly

### 3. Performance Monitoring
- Query execution time monitoring
- Connection pool monitoring
- Disk space monitoring
- Lock monitoring

## Migration Strategy

### 1. Version Control
- All schema changes in version-controlled SQL files
- Migration scripts for each version
- Rollback scripts for each migration

### 2. Deployment Process
1. Backup current database
2. Run migration scripts
3. Verify data integrity
4. Update application version
5. Monitor for issues

### 3. Testing
- Migration testing on staging environment
- Data integrity verification
- Performance impact assessment
- Rollback testing
