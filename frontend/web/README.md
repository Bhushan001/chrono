# Chrono Frontend - Portal Architecture

This Angular application implements a multi-portal architecture with 4 distinct portals for different user types.

## Portal Structure

### 1. Shared Portal (`/`)
- **Purpose**: Landing page, login, and signup
- **Component**: `SharedPortalComponent`
- **Features**:
  - Landing page with product overview
  - User authentication (login/signup)
  - Public marketing content

### 2. Platform Admin Portal (`/hub`)
- **Purpose**: Platform administration and management
- **Component**: `PlatformAdminPortalComponent`
- **Features**:
  - Dashboard with platform metrics
  - Client management
  - System monitoring
  - Billing & revenue tracking
  - Platform settings

### 3. Tenant Admin Portal (`/console`)
- **Purpose**: Tenant-level administration
- **Component**: `TenantAdminPortalComponent`
- **Features**:
  - Organization dashboard
  - User management
  - Tenant management
  - Organization settings
  - Audit logs

### 4. Tenant User Portal (`/workspace`)
- **Purpose**: End-user workspace for data operations
- **Component**: `TenantUserPortalComponent`
- **Features**:
  - Personal workspace dashboard
  - Data mapping tools
  - ETL processing
  - Workflow orchestration
  - Analytics & reports

## Navigation

- **Root (`/`)**: Shared portal (landing page)
- **Login (`/login`)**: Shared portal (login page)
- **Signup (`/signup`)**: Shared portal (signup page)
- **Hub (`/hub`)**: Platform admin portal
- **Console (`/console`)**: Tenant admin portal
- **Workspace (`/workspace`)**: Tenant user portal

## Development

### Running the Application
```bash
ng serve
```

### Building for Production
```bash
ng build --prod
```

## Architecture Notes

- Each portal is a self-contained component with its own navigation
- Portals use consistent styling patterns but different color schemes
- All portals are responsive and mobile-friendly
- Authentication and routing guards can be added as needed
- The architecture supports easy addition of new features to each portal
