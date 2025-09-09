import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { map, take } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class GuestGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): Observable<boolean> | Promise<boolean> | boolean {
    console.log('GuestGuard: Checking access to', state.url);
    return this.authService.isAuthenticated$.pipe(
      take(1),
      map(isAuthenticated => {
        console.log('GuestGuard: User authenticated:', isAuthenticated);
        if (isAuthenticated) {
          // User is already authenticated, redirect to appropriate portal
          const userRole = this.authService.getCurrentUserRole();
          console.log('GuestGuard: Redirecting authenticated user with role:', userRole);
          this.redirectToUserPortal(userRole);
          return false;
        } else {
          // User is not authenticated, allow access to guest routes
          console.log('GuestGuard: Allowing access to guest route');
          return true;
        }
      })
    );
  }

  /**
   * Redirect user to appropriate portal based on role
   */
  private redirectToUserPortal(userRole: any): void {
    switch (userRole) {
      case 'PLATFORM_ADMIN':
        this.router.navigate(['/hub/dashboard']);
        break;
      case 'PLATFORM_TENANT_ADMIN':
        this.router.navigate(['/console/dashboard']);
        break;
      case 'PLATFORM_USER':
        this.router.navigate(['/workspace/dashboard']);
        break;
      default:
        this.router.navigate(['/landing']);
    }
  }
}
