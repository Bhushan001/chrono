import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { map, take } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';
import { PermissionService } from '../services/permission.service';
import { UserRole } from '../interfaces/user.interface';

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private permissionService: PermissionService,
    private router: Router
  ) {}

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): Observable<boolean> | Promise<boolean> | boolean {
    // DISABLED FOR MOCK DATA DEVELOPMENT
    // Always allow access during development with mock data
    return true;
    
    // Original implementation (commented out for development):
    // return this.authService.isAuthenticated$.pipe(
    //   take(1),
    //   map(isAuthenticated => {
    //     if (!isAuthenticated) {
    //       this.router.navigate(['/login'], { 
    //         queryParams: { returnUrl: state.url } 
    //       });
    //       return false;
    //     }

    //     const userRole = this.authService.getCurrentUserRole();
    //     if (!userRole) {
    //       this.router.navigate(['/landing']);
    //       return false;
    //     }

    //     // Check if route has role requirements
    //     const requiredRoles = route.data['roles'] as UserRole[];
    //     if (requiredRoles && requiredRoles.length > 0) {
    //       if (!requiredRoles.includes(userRole)) {
    //         this.redirectToUserPortal(userRole);
    //         return false;
    //       }
    //     }

    //     // Check if route has permission requirements
    //     const requiredPermissions = route.data['permissions'] as string[];
    //     if (requiredPermissions && requiredPermissions.length > 0) {
    //       if (!this.permissionService.hasAllPermissions(requiredPermissions)) {
    //         this.redirectToUserPortal(userRole);
    //         return false;
    //       }
    //     }

    //     // Check portal access
    //     if (!this.canAccessPortal(state.url, userRole)) {
    //       this.redirectToUserPortal(userRole);
    //       return false;
    //     }

    //     return true;
    //   })
    // );
  }

  /**
   * Check if user can access the portal based on URL
   */
  private canAccessPortal(url: string, userRole: UserRole): boolean {
    if (url.startsWith('/hub')) {
      return userRole === UserRole.PLATFORM_ADMIN;
    }
    if (url.startsWith('/console')) {
      return userRole === UserRole.PLATFORM_TENANT_ADMIN;
    }
    if (url.startsWith('/workspace')) {
      return userRole === UserRole.PLATFORM_USER;
    }
    return true; // Allow access to other routes
  }

  /**
   * Redirect user to appropriate portal based on role
   */
  private redirectToUserPortal(userRole: UserRole): void {
    switch (userRole) {
      case UserRole.PLATFORM_ADMIN:
        this.router.navigate(['/hub/dashboard']);
        break;
      case UserRole.PLATFORM_TENANT_ADMIN:
        this.router.navigate(['/console/dashboard']);
        break;
      case UserRole.PLATFORM_USER:
        this.router.navigate(['/workspace/dashboard']);
        break;
      default:
        this.router.navigate(['/landing']);
    }
  }
}
