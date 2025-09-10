# Hub Portal Assets

This directory contains static resources for the Hub Portal, including mock data, images, icons, and documents.

## Directory Structure

```
assets/
├── mock-data/          # Mock data files for development and testing
├── images/            # Images and graphics
├── icons/             # Icon files
├── documents/         # Static documents and files
└── README.md          # This file
```

## Mock Data Files

### `mock-data/users.json`
Contains mock user data including:
- Platform administrators
- Tenant administrators  
- Regular users
- User profiles and settings

### `mock-data/tenants.json`
Contains mock tenant data including:
- Tenant information and settings
- Contact details
- Usage statistics
- Feature configurations

### `mock-data/notifications.json`
Contains mock notification data including:
- System notifications
- User activity notifications
- Alert notifications
- Notification metadata

### `mock-data/dashboard-stats.json`
Contains mock dashboard statistics including:
- System overview metrics
- Recent activity logs
- System health status
- Usage metrics and trends

### `mock-data/audit-logs.json`
Contains mock audit log data including:
- User actions and activities
- System events
- Security events
- API call logs

## Usage

These mock data files can be imported and used in Hub Portal components for development and testing purposes:

```typescript
import usersData from '../assets/mock-data/users.json';
import tenantsData from '../assets/mock-data/tenants.json';
import notificationsData from '../assets/mock-data/notifications.json';
import dashboardStats from '../assets/mock-data/dashboard-stats.json';
import auditLogs from '../assets/mock-data/audit-logs.json';
```

## File Organization

- **mock-data/**: JSON files containing structured mock data
- **images/**: PNG, JPG, SVG image files
- **icons/**: Icon files (SVG, ICO, etc.)
- **documents/**: PDF, DOC, TXT document files

## Best Practices

1. **Naming Convention**: Use kebab-case for file names
2. **JSON Structure**: Maintain consistent structure across similar data files
3. **Data Validation**: Ensure mock data follows the same structure as real API responses
4. **Version Control**: Keep mock data files in version control for team consistency
5. **Documentation**: Update this README when adding new asset types or files

## Adding New Mock Data

When adding new mock data files:

1. Create the JSON file in the appropriate subdirectory
2. Follow the existing data structure patterns
3. Include realistic but anonymized data
4. Update this README with file description
5. Consider adding TypeScript interfaces for the data structure

## Production Considerations

- Mock data files are included in the build and should be replaced with real API calls in production
- Consider using environment variables to switch between mock and real data
- Implement proper error handling when transitioning from mock to real data
