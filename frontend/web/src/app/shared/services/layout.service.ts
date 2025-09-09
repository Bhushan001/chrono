import { Injectable } from '@angular/core';
import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { LayoutState, ResponsiveBreakpoints } from '../interfaces/layout.interface';

@Injectable({
  providedIn: 'root'
})
export class LayoutService {
  private sidebarCollapsedSubject = new BehaviorSubject<boolean>(false);
  private isMobileSubject = new BehaviorSubject<boolean>(false);
  private currentRouteSubject = new BehaviorSubject<string>('');
  private breadcrumbsSubject = new BehaviorSubject<any[]>([]);

  public sidebarCollapsed$ = this.sidebarCollapsedSubject.asObservable();
  public isMobile$ = this.isMobileSubject.asObservable();
  public currentRoute$ = this.currentRouteSubject.asObservable();
  public breadcrumbs$ = this.breadcrumbsSubject.asObservable();

  private readonly breakpoints: ResponsiveBreakpoints = {
    mobile: 768,
    tablet: 1024,
    desktop: 1280,
    largeDesktop: 1536
  };

  constructor(private breakpointObserver: BreakpointObserver) {
    this.initializeResponsiveDesign();
  }

  /**
   * Initialize responsive design monitoring
   */
  private initializeResponsiveDesign(): void {
    // Monitor mobile breakpoint
    this.breakpointObserver.observe([`(max-width: ${this.breakpoints.mobile}px)`])
      .pipe(map(result => result.matches))
      .subscribe(isMobile => {
        this.isMobileSubject.next(isMobile);
        
        // Auto-collapse sidebar on mobile
        if (isMobile) {
          this.sidebarCollapsedSubject.next(true);
        }
      });

    // Monitor tablet breakpoint
    this.breakpointObserver.observe([`(min-width: ${this.breakpoints.mobile + 1}px) and (max-width: ${this.breakpoints.tablet}px)`])
      .pipe(map(result => result.matches))
      .subscribe(isTablet => {
        // Auto-collapse sidebar on tablet if it was collapsed
        if (isTablet && this.sidebarCollapsedSubject.value) {
          this.sidebarCollapsedSubject.next(true);
        }
      });
  }

  /**
   * Toggle sidebar collapsed state
   */
  toggleSidebar(): void {
    const currentState = this.sidebarCollapsedSubject.value;
    this.sidebarCollapsedSubject.next(!currentState);
  }

  /**
   * Set sidebar collapsed state
   */
  setSidebarCollapsed(collapsed: boolean): void {
    this.sidebarCollapsedSubject.next(collapsed);
  }

  /**
   * Get current sidebar state
   */
  getSidebarState(): boolean {
    return this.sidebarCollapsedSubject.value;
  }

  /**
   * Check if current device is mobile
   */
  isMobile(): boolean {
    return this.isMobileSubject.value;
  }

  /**
   * Check if current device is tablet
   */
  isTablet(): Observable<boolean> {
    return this.breakpointObserver.observe([`(min-width: ${this.breakpoints.mobile + 1}px) and (max-width: ${this.breakpoints.tablet}px)`])
      .pipe(map(result => result.matches));
  }

  /**
   * Check if current device is desktop
   */
  isDesktop(): Observable<boolean> {
    return this.breakpointObserver.observe([`(min-width: ${this.breakpoints.desktop}px)`])
      .pipe(map(result => result.matches));
  }

  /**
   * Set current route
   */
  setCurrentRoute(route: string): void {
    this.currentRouteSubject.next(route);
  }

  /**
   * Get current route
   */
  getCurrentRoute(): string {
    return this.currentRouteSubject.value;
  }

  /**
   * Set breadcrumbs
   */
  setBreadcrumbs(breadcrumbs: any[]): void {
    this.breadcrumbsSubject.next(breadcrumbs);
  }

  /**
   * Get current breadcrumbs
   */
  getBreadcrumbs(): any[] {
    return this.breadcrumbsSubject.value;
  }

  /**
   * Get layout state
   */
  getLayoutState(): LayoutState {
    return {
      sidebarCollapsed: this.sidebarCollapsedSubject.value,
      isMobile: this.isMobileSubject.value,
      currentRoute: this.currentRouteSubject.value,
      breadcrumbs: this.breadcrumbsSubject.value
    };
  }

  /**
   * Get responsive breakpoints
   */
  getBreakpoints(): ResponsiveBreakpoints {
    return this.breakpoints;
  }

  /**
   * Check if sidebar should be hidden on current device
   */
  shouldHideSidebar(): boolean {
    return this.isMobile();
  }

  /**
   * Check if sidebar should be overlay on current device
   */
  shouldOverlaySidebar(): boolean {
    return this.isMobile();
  }

  /**
   * Get sidebar width based on current state
   */
  getSidebarWidth(): string {
    if (this.isMobile()) {
      return '100%';
    }
    
    return this.sidebarCollapsedSubject.value ? '4rem' : '16rem';
  }

  /**
   * Get main content margin based on sidebar state
   */
  getMainContentMargin(): string {
    if (this.isMobile() || this.shouldOverlaySidebar()) {
      return '0';
    }
    
    return this.sidebarCollapsedSubject.value ? '4rem' : '16rem';
  }

  /**
   * Reset layout to default state
   */
  resetLayout(): void {
    this.sidebarCollapsedSubject.next(false);
    this.currentRouteSubject.next('');
    this.breadcrumbsSubject.next([]);
  }
}
