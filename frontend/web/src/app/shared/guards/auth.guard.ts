import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { map, take } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(
    private authService: AuthService,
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
    //     if (isAuthenticated) {
    //       return true;
    //     } else {
    //       // Store the attempted URL for redirecting after login
    //       this.router.navigate(['/login'], { 
    //         queryParams: { returnUrl: state.url } 
    //       });
    //       return false;
    //     }
    //   })
    // );
  }
}
