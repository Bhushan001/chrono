import { Injectable } from '@angular/core';
import { User, UserRole, AuthResponse } from '../interfaces/user.interface';

@Injectable({
  providedIn: 'root'
})
export class MockDataService {
  
  /**
   * Get mock user data for different roles
   */
  getMockUsers(): { [key in UserRole]: User } {
    return {
      [UserRole.PLATFORM_ADMIN]: {
        id: '1',
        email: 'admin@chrono.com',
        fullName: 'John Admin',
        role: UserRole.PLATFORM_ADMIN,
        tenantId: undefined,
        isActive: true,
        createdAt: new Date('2024-01-01'),
        updatedAt: new Date('2024-01-01')
      },
      [UserRole.PLATFORM_TENANT_ADMIN]: {
        id: '2',
        email: 'tenant@acmecorp.com',
        fullName: 'Jane Tenant Admin',
        role: UserRole.PLATFORM_TENANT_ADMIN,
        tenantId: 'tenant-001',
        isActive: true,
        createdAt: new Date('2024-01-01'),
        updatedAt: new Date('2024-01-01')
      },
      [UserRole.PLATFORM_USER]: {
        id: '3',
        email: 'user@acmecorp.com',
        fullName: 'Bob User',
        role: UserRole.PLATFORM_USER,
        tenantId: 'tenant-001',
        isActive: true,
        createdAt: new Date('2024-01-01'),
        updatedAt: new Date('2024-01-01')
      }
    };
  }

  /**
   * Get mock signup data for different roles
   */
  getMockSignupData(): { [key in UserRole]: any } {
    return {
      [UserRole.PLATFORM_ADMIN]: {
        email: 'admin@chrono.com',
        password: 'Admin123!',
        confirmPassword: 'Admin123!',
        fullName: 'John Admin',
        company: 'Chrono Platform',
        role: UserRole.PLATFORM_ADMIN
      },
      [UserRole.PLATFORM_TENANT_ADMIN]: {
        email: 'tenant@acmecorp.com',
        password: 'Tenant123!',
        confirmPassword: 'Tenant123!',
        fullName: 'Jane Tenant Admin',
        company: 'ACME Corporation',
        role: UserRole.PLATFORM_TENANT_ADMIN
      },
      [UserRole.PLATFORM_USER]: {
        email: 'user@acmecorp.com',
        password: 'User123!',
        confirmPassword: 'User123!',
        fullName: 'Bob User',
        company: 'ACME Corporation',
        role: UserRole.PLATFORM_USER
      }
    };
  }

  /**
   * Get comprehensive mock signup data for role-specific forms
   */
  getSignupDataByRole(role: UserRole): any {
    const baseData = this.getMockSignupData()[role];
    
    switch (role) {
      case UserRole.PLATFORM_ADMIN:
        return {
          ...baseData,
          jobTitle: 'Chief Technology Officer',
          phoneNumber: '+1 (555) 123-4567'
        };
      
      case UserRole.PLATFORM_TENANT_ADMIN:
        return {
          ...baseData,
          department: 'Information Technology',
          jobTitle: 'IT Director',
          phoneNumber: '+1 (555) 234-5678'
        };
      
      case UserRole.PLATFORM_USER:
        return {
          ...baseData,
          department: 'Data Analytics',
          jobTitle: 'Data Analyst'
        };
      
      default:
        return baseData;
    }
  }

  /**
   * Get mock login credentials for different roles
   */
  getMockLoginCredentials(): { [key in UserRole]: any } {
    return {
      [UserRole.PLATFORM_ADMIN]: {
        email: 'admin@chrono.com',
        password: 'Admin123!'
      },
      [UserRole.PLATFORM_TENANT_ADMIN]: {
        email: 'tenant@acmecorp.com',
        password: 'Tenant123!'
      },
      [UserRole.PLATFORM_USER]: {
        email: 'user@acmecorp.com',
        password: 'User123!'
      }
    };
  }

  /**
   * Get mock auth response for a user
   */
  getMockAuthResponse(user: User): AuthResponse {
    return {
      accessToken: `mock-token-${user.id}-${Date.now()}`,
      refreshToken: `mock-refresh-${user.id}-${Date.now()}`,
      user: user,
      expiresIn: 3600 // 1 hour
    };
  }

  /**
   * Get user by role
   */
  getUserByRole(role: UserRole): User {
    return this.getMockUsers()[role];
  }


  /**
   * Get login credentials by role
   */
  getLoginCredentialsByRole(role: UserRole): any {
    return this.getMockLoginCredentials()[role];
  }
}
