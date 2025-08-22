-- Chrono Database Initialization Script
-- This script initializes the database with basic schemas and extensions

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- Create schemas for different services
CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS user_management;
CREATE SCHEMA IF NOT EXISTS mapper;
CREATE SCHEMA IF NOT EXISTS engine;
CREATE SCHEMA IF NOT EXISTS orchestrator;
CREATE SCHEMA IF NOT EXISTS etl;
CREATE SCHEMA IF NOT EXISTS audit;

-- Set search path
SET search_path TO public, auth, user_management, mapper, engine, orchestrator, etl, audit;

-- Create audit log table
CREATE TABLE IF NOT EXISTS audit.audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    table_name VARCHAR(255) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    old_values JSONB,
    new_values JSONB,
    changed_by VARCHAR(255),
    changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address INET,
    user_agent TEXT
);

-- Create index on audit logs
CREATE INDEX IF NOT EXISTS idx_audit_logs_table_name ON audit.audit_logs(table_name);
CREATE INDEX IF NOT EXISTS idx_audit_logs_changed_at ON audit.audit_logs(changed_at);
CREATE INDEX IF NOT EXISTS idx_audit_logs_changed_by ON audit.audit_logs(changed_by);

-- Create function to automatically log changes
CREATE OR REPLACE FUNCTION audit.audit_trigger_function()
RETURNS TRIGGER AS $$
DECLARE
    old_data JSONB;
    new_data JSONB;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        old_data = to_jsonb(OLD);
        new_data = to_jsonb(NEW);
    ELSIF TG_OP = 'DELETE' THEN
        old_data = to_jsonb(OLD);
        new_data = NULL;
    ELSIF TG_OP = 'INSERT' THEN
        old_data = NULL;
        new_data = to_jsonb(NEW);
    END IF;

    INSERT INTO audit.audit_logs (
        table_name,
        operation,
        old_values,
        new_values,
        changed_by,
        ip_address
    ) VALUES (
        TG_TABLE_NAME,
        TG_OP,
        old_data,
        new_data,
        current_setting('app.current_user', true),
        inet_client_addr()
    );

    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Create a comment
COMMENT ON SCHEMA audit IS 'Schema for audit logging functionality';
COMMENT ON TABLE audit.audit_logs IS 'Table to store audit logs for all database changes';
COMMENT ON FUNCTION audit.audit_trigger_function() IS 'Function to automatically log database changes';

-- Grant permissions
GRANT USAGE ON SCHEMA audit TO chrono_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA audit TO chrono_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA audit TO chrono_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA audit TO chrono_user;

-- Grant permissions to all schemas
GRANT USAGE ON SCHEMA auth TO chrono_user;
GRANT USAGE ON SCHEMA user_management TO chrono_user;
GRANT USAGE ON SCHEMA mapper TO chrono_user;
GRANT USAGE ON SCHEMA engine TO chrono_user;
GRANT USAGE ON SCHEMA orchestrator TO chrono_user;
GRANT USAGE ON SCHEMA etl TO chrono_user;

-- Create a function to set current user for audit logging
CREATE OR REPLACE FUNCTION audit.set_current_user(username VARCHAR)
RETURNS VOID AS $$
BEGIN
    PERFORM set_config('app.current_user', username, false);
END;
$$ LANGUAGE plpgsql;

-- Grant execute permission on the function
GRANT EXECUTE ON FUNCTION audit.set_current_user(VARCHAR) TO chrono_user;
