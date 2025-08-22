# Portal Architecture - Chrono Application

## 🌐 Overview

The Chrono application implements a multi-tenant portal architecture with three distinct portals, each serving different user roles and providing appropriate functionality based on user permissions and responsibilities.

## 🏗️ Portal Structure

```
┌─────────────────────────────────────────────────────────────┐
│                    CHRONO PLATFORM                          │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐ │
│  │   SHARED PORTAL │  │ SUPER ADMIN     │  │ ADMIN PORTAL │ │
│  │   (Public)      │  │ PORTAL          │  │              │ │
│  │                 │  │                 │  │              │ │
│  │ • Landing Page  │  │ • Client Mgmt   │  │ • User Mgmt  │ │
│  │ • Signup        │  │ • Admin Mgmt    │  │ • Analytics  │ │
│  │ • Login         │  │ • Platform Mgmt │  │ • Audit      │ │
│  │ • FAQ           │  │ • Billing       │  │ • Config     │ │
│  │ • System Info   │  │ • Monitoring    │  │              │ │
│  │ • Contact Us    │  │                 │  │              │ │
│  └─────────────────┘  └─────────────────┘  └──────────────┘ │
│                                                             │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │              USER PORTAL                                │ │
│  │                                                         │ │
│  │ • Data Mapping    • Data Parsing    • API Orchestration │ │
│  │ • Data Persistence • Batch Processing                   │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 🎯 Portal Details

### 1. **Shared Portal** (Public Access)

#### Purpose
The shared portal serves as the public-facing interface for the Chrono platform, providing information, authentication, and onboarding capabilities.

#### Features
- **Landing Page**: Product overview, value proposition, and call-to-action
- **Signup Page**: Client registration and onboarding process
- **Login Page**: Multi-tenant authentication with role-based routing
- **FAQ Page**: Frequently asked questions and support information
- **System Info Page**: Platform status, uptime, and system information
- **Contact Us Page**: Support contact information and inquiry forms
- **Header & Footer**: Consistent branding and navigation elements

#### Access Control
- **Public Access**: No authentication required
- **Authentication**: Required for login and signup
- **Role-based Routing**: Redirects users to appropriate portal after login

#### Technical Implementation
- **Angular 19**: Standalone components with TailwindCSS
- **Responsive Design**: Mobile-first approach
- **SEO Optimized**: Search engine optimization for public pages
- **Performance**: Optimized for fast loading and user experience

### 2. **Super Admin Portal** (PLATFORM_ADMIN)

#### Purpose
The super admin portal provides platform-level administration capabilities for managing the entire Chrono ecosystem, including all clients, administrators, and system configurations.

#### Features

##### Client Management
- **Add Clients**: Onboard new financial institutions
- **Edit Clients**: Modify client information and configurations
- **Client Status**: Activate/deactivate client accounts
- **Client Analytics**: Platform-wide client performance metrics

##### Admin Management
- **Add Admins**: Create tenant administrators for clients
- **Edit Admins**: Modify admin permissions and configurations
- **Admin Status**: Activate/deactivate admin accounts
- **Admin Analytics**: Admin performance and activity metrics

##### User Management
- **Add Users**: Create users for any client organization
- **Edit Users**: Modify user information and permissions
- **User Status**: Activate/deactivate user accounts
- **User Analytics**: Platform-wide user activity metrics

##### Platform Monitoring
- **System Health**: Real-time system performance monitoring
- **Usage Analytics**: Platform-wide usage statistics
- **Error Tracking**: System error monitoring and alerting
- **Performance Metrics**: Response times, throughput, availability

##### Billing Management
- **Client Billing**: Track usage and generate invoices
- **Payment Processing**: Manage payment collection
- **Billing Analytics**: Revenue and usage analytics
- **Subscription Management**: Manage client subscriptions

##### System Configuration
- **Platform Settings**: Global platform configurations
- **Feature Flags**: Enable/disable platform features
- **Security Settings**: Platform-level security configurations
- **Integration Settings**: Global integration configurations

#### Access Control
- **Authentication**: Required
- **Authorization**: PLATFORM_ADMIN role required
- **Multi-factor Authentication**: Enhanced security for super admin access
- **Audit Logging**: Complete audit trail for all super admin actions

### 3. **Admin Portal** (TENANT_ADMIN)

#### Purpose
The admin portal provides client-specific administration capabilities for managing users, configurations, and operations within a specific client organization.

#### Features

##### User Management
- **Add Users**: Create users within the client organization
- **Edit Users**: Modify user information and permissions
- **User Status**: Activate/deactivate user accounts
- **User Analytics**: Client-specific user activity metrics

##### Client Configuration
- **Mapping Configuration**: Configure data mapping settings
- **Integration Settings**: Manage LOS and Strategy One integrations
- **Security Settings**: Client-specific security configurations
- **Branding**: Customize client portal branding

##### Analytics Dashboard
- **Processing Metrics**: Loan processing performance metrics
- **User Activity**: User engagement and activity analytics
- **Error Tracking**: Client-specific error monitoring
- **Compliance Reports**: Regulatory compliance reporting

##### Audit Management
- **Audit Trails**: View complete audit trails for client operations
- **Compliance Reports**: Generate compliance and regulatory reports
- **Data Retention**: Manage data retention policies
- **Security Logs**: View security-related logs and events

##### Integration Management
- **LOS Integration**: Configure and manage LOS system integrations
- **Strategy One Integration**: Manage Strategy One Engine integration
- **API Configuration**: Configure external API connections
- **Integration Testing**: Test and validate integrations

#### Access Control
- **Authentication**: Required
- **Authorization**: TENANT_ADMIN role required
- **Tenant Isolation**: Access limited to client-specific data
- **Audit Logging**: Complete audit trail for admin actions

### 4. **User Portal** (TENANT_USER)

#### Purpose
The user portal provides the core functionality for loan processing operations, including all five main features of the Chrono platform.

#### Features

##### Data Mapping
- **Visual Mapping Interface**: Drag-and-drop mapping between LOS and Strategy One
- **Schema Visualization**: Side-by-side display of input and output schemas
- **Mapping Validation**: Real-time validation of mapping configurations
- **Version Control**: Track mapping changes and maintain versions
- **Template Library**: Access to pre-built mapping templates

##### Data Parsing
- **Schema Validation**: Validate data against defined schemas
- **Data Transformation**: Transform data between different formats
- **Error Handling**: Comprehensive error reporting and handling
- **Data Quality Checks**: Ensure data integrity and completeness
- **Format Standardization**: Standardize data formats

##### API Orchestration
- **External API Management**: Configure and manage external API connections
- **Request/Response Handling**: Transform API requests and responses
- **Error Recovery**: Handle API failures and implement retry logic
- **Rate Limiting**: Manage API call limits and throttling
- **API Monitoring**: Track API performance and availability

##### Data Persistence
- **Audit Configuration**: Configure audit trail settings
- **Data Storage**: Configure data storage and retention policies
- **Backup Management**: Manage data backup and recovery
- **Data Export**: Export data for analysis and reporting
- **Compliance Reporting**: Generate compliance reports

##### Batch Processing
- **Bulk Operations**: Process multiple loan applications in batches
- **Scheduled Jobs**: Create and manage scheduled batch jobs
- **Progress Tracking**: Monitor batch processing progress
- **Error Handling**: Handle batch processing errors
- **Performance Optimization**: Optimize batch processing performance

#### Access Control
- **Authentication**: Required
- **Authorization**: TENANT_USER role required
- **Tenant Isolation**: Access limited to client-specific data and features
- **Feature-based Access**: Access to all five core features

## 🔐 User Roles & Permissions

### Role Hierarchy
```
PLATFORM_ADMIN (Super Admin)
├── TENANT_ADMIN (Client Admin)
│   └── TENANT_USER (End User)
└── TENANT_ADMIN (Client Admin)
    └── TENANT_USER (End User)
```

### Permission Matrix

| Feature | PLATFORM_ADMIN | TENANT_ADMIN | TENANT_USER |
|---------|----------------|--------------|-------------|
| **Client Management** | ✅ Full Access | ❌ No Access | ❌ No Access |
| **Admin Management** | ✅ Full Access | ❌ No Access | ❌ No Access |
| **User Management** | ✅ All Clients | ✅ Own Client | ❌ No Access |
| **Platform Monitoring** | ✅ Full Access | ❌ No Access | ❌ No Access |
| **Billing Management** | ✅ Full Access | ❌ No Access | ❌ No Access |
| **System Configuration** | ✅ Full Access | ❌ No Access | ❌ No Access |
| **Client Configuration** | ✅ All Clients | ✅ Own Client | ❌ No Access |
| **Analytics Dashboard** | ✅ Platform-wide | ✅ Client-specific | ❌ No Access |
| **Audit Management** | ✅ Platform-wide | ✅ Client-specific | ❌ No Access |
| **Integration Management** | ✅ Platform-wide | ✅ Own Client | ❌ No Access |
| **Data Mapping** | ❌ No Access | ❌ No Access | ✅ Full Access |
| **Data Parsing** | ❌ No Access | ❌ No Access | ✅ Full Access |
| **API Orchestration** | ❌ No Access | ❌ No Access | ✅ Full Access |
| **Data Persistence** | ❌ No Access | ❌ No Access | ✅ Full Access |
| **Batch Processing** | ❌ No Access | ❌ No Access | ✅ Full Access |

## 🚀 Technical Implementation

### Frontend Architecture
- **Angular 19**: Standalone components for modular development
- **TailwindCSS**: Utility-first CSS framework for consistent styling
- **Material Icons**: Icon library for UI elements
- **Responsive Design**: Mobile-first approach for all portals

### Authentication & Authorization
- **JWT Tokens**: Stateless authentication with role-based claims
- **Role-based Access Control**: Granular permissions based on user roles
- **Multi-factor Authentication**: Enhanced security for admin access
- **Session Management**: Secure session handling and timeout

### Multi-tenant Implementation
- **Tenant Isolation**: Complete data and configuration isolation
- **Dynamic Routing**: Role-based portal routing after authentication
- **Shared Components**: Reusable components across portals
- **Tenant-specific Branding**: Customizable branding per client

### Security Considerations
- **Data Encryption**: Encrypt sensitive data at rest and in transit
- **Access Logging**: Complete audit trail for all user actions
- **Input Validation**: Comprehensive input validation and sanitization
- **CSRF Protection**: Cross-site request forgery protection
- **XSS Prevention**: Cross-site scripting prevention measures

## 📱 User Experience

### Navigation Flow
1. **Landing Page**: User visits shared portal landing page
2. **Authentication**: User logs in through shared portal
3. **Role Detection**: System detects user role and permissions
4. **Portal Routing**: User is redirected to appropriate portal
5. **Feature Access**: User accesses features based on role permissions

### Responsive Design
- **Desktop**: Full-featured interface with advanced capabilities
- **Tablet**: Optimized interface for tablet devices
- **Mobile**: Simplified interface for mobile devices
- **Progressive Enhancement**: Enhanced features for capable devices

### Accessibility
- **WCAG 2.1 Compliance**: Web Content Accessibility Guidelines
- **Keyboard Navigation**: Full keyboard navigation support
- **Screen Reader Support**: Compatibility with screen readers
- **Color Contrast**: Adequate color contrast for readability

---

**Document Version**: 1.0.0  
**Last Updated**: January 2024  
**Next Review**: Quarterly
