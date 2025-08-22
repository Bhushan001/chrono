# Liquibase Setup & Configuration - Chrono Application

## 📋 Overview

Liquibase is used for database version control and migration management across all Chrono microservices. This document provides comprehensive setup instructions, configuration examples, and best practices for managing database schema changes.

## 🏗️ Liquibase Architecture

### Multi-Service Database Management
```
┌─────────────────────────────────────────────────────────────┐
│                    CHRONO DATABASE                          │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   AUTH SERVICE  │  │  USER SERVICE   │  │ MAPPER       │ │
│  │   LIQUIBASE     │  │   LIQUIBASE     │  │ SERVICE      │ │
│  │                 │  │                 │  │ LIQUIBASE    │ │
│  │ • Users         │  │ • User Profiles │  │              │ │
│  │ • Roles         │  │ • Preferences   │  │ • Mappings   │ │
│  │ • Permissions   │  │ • Audit Logs    │  │ • Schemas    │ │
│  │ • Sessions      │  │ • Settings      │  │ • Templates  │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   ENGINE        │  │ ORCHESTRATOR    │  │ ETL SERVICE  │ │
│  │   SERVICE       │  │   SERVICE       │  │ LIQUIBASE    │ │
│  │   LIQUIBASE     │  │   LIQUIBASE     │  │              │ │
│  │                 │  │                 │  │              │ │
│  │ • Processing    │  │ • Workflows     │  │ • ETL Jobs   │ │
│  │ • Algorithms    │  │ • Tasks         │  │ • Batches    │ │
│  │ • Results       │  │ • Schedules     │  │ • Logs       │ │
│  │ • Metrics       │  │ • Dependencies  │  │ • Status     │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 📦 Maven Configuration

### Commons Library (pom.xml)
```xml
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>
```

### Service-specific Configuration
Each service with database connections includes:

```xml
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>

<plugin>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-maven-plugin</artifactId>
    <version>${liquibase.version}</version>
    <configuration>
        <propertyFile>src/main/resources/liquibase.properties</propertyFile>
        <changeLogFile>src/main/resources/db/changelog/db.changelog-master.xml</changeLogFile>
    </configuration>
</plugin>
```

## ⚙️ Configuration Files

### 1. Liquibase Properties (liquibase.properties)
```properties
# Database connection
url=jdbc:postgresql://localhost:5432/chrono_db
username=chrono_user
password=chrono_password
driver=org.postgresql.Driver

# Change log file
changeLogFile=src/main/resources/db/changelog/db.changelog-master.xml

# Contexts
contexts=dev

# Labels
labels=core

# Output file for SQL generation
outputFile=target/liquibase/migrate.sql
```

### 2. Application Properties (application.yml)
```yaml
spring:
  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.xml
    contexts: ${LIQUIBASE_CONTEXTS:dev}
    labels: ${LIQUIBASE_LABELS:core}
    parameters:
      tenant_id: ${TENANT_ID:default}
    default-schema: public
    database-change-log-table: DATABASECHANGELOG
    database-change-log-lock-table: DATABASECHANGELOGLOCK
```

## 📁 Directory Structure

### Standard Service Structure
```
service-name/
├── src/main/resources/
│   ├── db/
│   │   ├── changelog/
│   │   │   ├── db.changelog-master.xml
│   │   │   ├── db.changelog-1.0.xml
│   │   │   ├── db.changelog-1.1.xml
│   │   │   └── db.changelog-1.2.xml
│   │   ├── changes/
│   │   │   ├── 001-create-users-table.sql
│   │   │   ├── 002-create-roles-table.sql
│   │   │   └── 003-add-indexes.sql
│   │   └── data/
│   │       ├── 001-insert-default-roles.sql
│   │       └── 002-insert-default-users.sql
│   └── liquibase.properties
└── pom.xml
```

## 📝 Change Log Files

### 1. Master Change Log (db.changelog-master.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
    http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.20.xsd">

    <!-- Include change logs -->
    <include file="db/changelog/db.changelog-1.0.xml" relativeToChangelogFile="true"/>
    <include file="db/changelog/db.changelog-1.1.xml" relativeToChangelogFile="true"/>
    <include file="db/changelog/db.changelog-1.2.xml" relativeToChangelogFile="true"/>

</databaseChangeLog>
```

### 2. Version Change Log (db.changelog-1.0.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
    http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.20.xsd">

    <!-- Create tenants table -->
    <changeSet id="001" author="chrono-team">
        <createTable tableName="tenants">
            <column name="id" type="VARCHAR(36)">
                <constraints primaryKey="true" nullable="false"/>
            </column>
            <column name="name" type="VARCHAR(255)">
                <constraints nullable="false"/>
            </column>
            <column name="domain" type="VARCHAR(255)">
                <constraints unique="true"/>
            </column>
            <column name="status" type="VARCHAR(20)" defaultValue="ACTIVE">
                <constraints nullable="false"/>
            </column>
            <column name="created_at" type="TIMESTAMP" defaultValueComputed="CURRENT_TIMESTAMP">
                <constraints nullable="false"/>
            </column>
            <column name="updated_at" type="TIMESTAMP" defaultValueComputed="CURRENT_TIMESTAMP">
                <constraints nullable="false"/>
            </column>
        </createTable>
        
        <rollback>
            <dropTable tableName="tenants"/>
        </rollback>
    </changeSet>

    <!-- Create users table -->
    <changeSet id="002" author="chrono-team">
        <createTable tableName="users">
            <column name="id" type="VARCHAR(36)">
                <constraints primaryKey="true" nullable="false"/>
            </column>
            <column name="tenant_id" type="VARCHAR(36)">
                <constraints nullable="false" foreignKeyName="fk_users_tenant" references="tenants(id)"/>
            </column>
            <column name="username" type="VARCHAR(255)">
                <constraints nullable="false"/>
            </column>
            <column name="email" type="VARCHAR(255)">
                <constraints nullable="false"/>
            </column>
            <column name="password_hash" type="VARCHAR(255)">
                <constraints nullable="false"/>
            </column>
            <column name="role" type="VARCHAR(20)">
                <constraints nullable="false"/>
            </column>
            <column name="status" type="VARCHAR(20)" defaultValue="ACTIVE">
                <constraints nullable="false"/>
            </column>
            <column name="created_at" type="TIMESTAMP" defaultValueComputed="CURRENT_TIMESTAMP">
                <constraints nullable="false"/>
            </column>
            <column name="updated_at" type="TIMESTAMP" defaultValueComputed="CURRENT_TIMESTAMP">
                <constraints nullable="false"/>
            </column>
            <column name="created_by" type="VARCHAR(255)"/>
            <column name="updated_by" type="VARCHAR(255)"/>
        </createTable>
        
        <rollback>
            <dropTable tableName="users"/>
        </rollback>
    </changeSet>

    <!-- Create indexes -->
    <changeSet id="003" author="chrono-team">
        <createIndex tableName="users" indexName="idx_users_tenant_id">
            <column name="tenant_id"/>
        </createIndex>
        
        <createIndex tableName="users" indexName="idx_users_username">
            <column name="username"/>
        </createIndex>
        
        <createIndex tableName="users" indexName="idx_users_email">
            <column name="email"/>
        </createIndex>
        
        <rollback>
            <dropIndex tableName="users" indexName="idx_users_tenant_id"/>
            <dropIndex tableName="users" indexName="idx_users_username"/>
            <dropIndex tableName="users" indexName="idx_users_email"/>
        </rollback>
    </changeSet>

    <!-- Insert default data -->
    <changeSet id="004" author="chrono-team">
        <insert tableName="tenants">
            <column name="id" value="default-tenant"/>
            <column name="name" value="Default Tenant"/>
            <column name="domain" value="default.chrono.com"/>
            <column name="status" value="ACTIVE"/>
        </insert>
        
        <rollback>
            <delete tableName="tenants">
                <where>id = 'default-tenant'</where>
            </delete>
        </rollback>
    </changeSet>

</databaseChangeLog>
```

## 🔧 Maven Commands

### Basic Commands
```bash
# Update database to latest version
mvn liquibase:update

# Rollback last change set
mvn liquibase:rollback -Dliquibase.rollbackCount=1

# Rollback to specific tag
mvn liquibase:rollback -Dliquibase.rollbackTag=v1.0

# Generate SQL without executing
mvn liquibase:updateSQL

# Validate change log
mvn liquibase:validate

# Generate documentation
mvn liquibase:dbDoc
```

### Advanced Commands
```bash
# Diff between database and change log
mvn liquibase:diff

# Generate change log from existing database
mvn liquibase:generateChangeLog

# Tag current database state
mvn liquibase:tag -Dliquibase.tag=v1.1

# Clear checksums (use with caution)
mvn liquibase:clearChecksums

# Future rollback SQL
mvn liquibase:futureRollbackSQL
```

## 🚀 Service-Specific Configurations

### Auth Service
```xml
<!-- db/changelog/db.changelog-master.xml -->
<include file="db/changelog/auth/db.changelog-auth-1.0.xml" relativeToChangelogFile="true"/>
<include file="db/changelog/auth/db.changelog-auth-1.1.xml" relativeToChangelogFile="true"/>
```

### User Service
```xml
<!-- db/changelog/db.changelog-master.xml -->
<include file="db/changelog/user/db.changelog-user-1.0.xml" relativeToChangelogFile="true"/>
<include file="db/changelog/user/db.changelog-user-1.1.xml" relativeToChangelogFile="true"/>
```

### Mapper Service
```xml
<!-- db/changelog/db.changelog-master.xml -->
<include file="db/changelog/mapper/db.changelog-mapper-1.0.xml" relativeToChangelogFile="true"/>
<include file="db/changelog/mapper/db.changelog-mapper-1.1.xml" relativeToChangelogFile="true"/>
```

## 🔄 Migration Workflow

### Development Workflow
1. **Create Change Set**: Add new change set to appropriate change log
2. **Test Locally**: Run `mvn liquibase:update` on local database
3. **Validate**: Run `mvn liquibase:validate` to check change log
4. **Commit**: Commit change log files to version control
5. **Deploy**: Deploy to staging environment
6. **Test**: Verify changes in staging
7. **Production**: Deploy to production environment

### Change Set Best Practices
```xml
<changeSet id="unique-id" author="developer-name" runAlways="false" runOnChange="false">
    <!-- Always include rollback -->
    <rollback>
        <!-- Rollback SQL or XML -->
    </rollback>
    
    <!-- Use preconditions for safety -->
    <preConditions onFail="MARK_RAN">
        <tableExists tableName="existing_table"/>
    </preConditions>
    
    <!-- Add comments for clarity -->
    <comment>Add new column for user preferences</comment>
</changeSet>
```

## 🔒 Multi-Tenant Considerations

### Tenant Isolation
```xml
<!-- Use contexts for tenant-specific changes -->
<changeSet id="tenant-specific" author="chrono-team" context="tenant-setup">
    <sql>CREATE SCHEMA IF NOT EXISTS ${tenant_id}</sql>
    <rollback>
        <sql>DROP SCHEMA IF EXISTS ${tenant_id} CASCADE</sql>
    </rollback>
</changeSet>
```

### Environment-Specific Changes
```xml
<!-- Use labels for environment-specific changes -->
<changeSet id="dev-only" author="chrono-team" labels="dev">
    <insert tableName="test_data">
        <column name="id" value="test-1"/>
        <column name="name" value="Test Data"/>
    </insert>
</changeSet>
```

## 📊 Monitoring & Maintenance

### Database Change Log Tables
```sql
-- Check applied changes
SELECT * FROM DATABASECHANGELOG ORDER BY DATEEXECUTED DESC;

-- Check change log lock
SELECT * FROM DATABASECHANGELOGLOCK;

-- Check for failed changes
SELECT * FROM DATABASECHANGELOG WHERE EXECTYPE = 'FAILED';
```

### Health Checks
```yaml
# application.yml
management:
  health:
    liquibase:
      enabled: true
```

## 🚨 Troubleshooting

### Common Issues

#### 1. Checksum Mismatch
```bash
# Clear checksums (use with caution)
mvn liquibase:clearChecksums
```

#### 2. Lock Issues
```sql
-- Clear lock manually
DELETE FROM DATABASECHANGELOGLOCK;
```

#### 3. Rollback Issues
```bash
# Generate rollback SQL
mvn liquibase:futureRollbackSQL

# Manual rollback
mvn liquibase:rollback -Dliquibase.rollbackCount=1
```

### Best Practices
1. **Always include rollback**: Every change set should have a rollback
2. **Use meaningful IDs**: Use descriptive change set IDs
3. **Test rollbacks**: Always test rollback functionality
4. **Version control**: Keep all change logs in version control
5. **Backup before migration**: Always backup production database
6. **Use contexts and labels**: For environment-specific changes
7. **Document changes**: Add comments to change sets

---

**Document Version**: 1.0.0  
**Last Updated**: January 2024  
**Next Review**: Quarterly
