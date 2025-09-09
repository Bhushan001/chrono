import { Injectable } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { BehaviorSubject, Observable } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import { 
  NavigationItem, 
  PortalNavigation, 
  NavigationState, 
  BreadcrumbItem,
  NavigationEvent 
} from '../interfaces/navigation.interface';
import { UserRole } from '../interfaces/user.interface';

@Injectable({
  providedIn: 'root'
})
export class NavigationService {
  private navigationStateSubject = new BehaviorSubject<NavigationState>({
    currentRoute: '',
    breadcrumbs: [],
    expandedItems: []
  });

  public navigationState$ = this.navigationStateSubject.asObservable();

  private readonly portalNavigation: PortalNavigation = {
    hub: [
      {
        id: 'dashboard',
        label: 'Dashboard',
        icon: 'fas fa-tachometer-alt',
        route: '/hub/dashboard',
        permissions: [UserRole.PLATFORM_ADMIN],
        order: 1
      },
      {
        id: 'tenant-management',
        label: 'Tenant Management',
        icon: 'fas fa-building',
        route: '/hub/tenants',
        permissions: [UserRole.PLATFORM_ADMIN],
        children: [
          {
            id: 'tenant-list',
            label: 'All Tenants',
            icon: 'fas fa-list',
            route: '/hub/tenants/list',
            permissions: [UserRole.PLATFORM_ADMIN],
            order: 1
          },
          {
            id: 'tenant-create',
            label: 'Create Tenant',
            icon: 'fas fa-plus',
            route: '/hub/tenants/create',
            permissions: [UserRole.PLATFORM_ADMIN],
            order: 2
          }
        ],
        order: 2
      },
      {
        id: 'user-management',
        label: 'User Management',
        icon: 'fas fa-users',
        route: '/hub/users',
        permissions: [UserRole.PLATFORM_ADMIN],
        order: 3
      },
      {
        id: 'system-settings',
        label: 'System Settings',
        icon: 'fas fa-cog',
        route: '/hub/settings',
        permissions: [UserRole.PLATFORM_ADMIN],
        order: 4
      },
      {
        id: 'audit-logs',
        label: 'Audit Logs',
        icon: 'fas fa-clipboard-list',
        route: '/hub/audit',
        permissions: [UserRole.PLATFORM_ADMIN],
        order: 5
      }
    ],
    console: [
      {
        id: 'dashboard',
        label: 'Dashboard',
        icon: 'fas fa-tachometer-alt',
        route: '/console/dashboard',
        permissions: [UserRole.PLATFORM_TENANT_ADMIN],
        order: 1
      },
      {
        id: 'user-management',
        label: 'User Management',
        icon: 'fas fa-users',
        route: '/console/users',
        permissions: [UserRole.PLATFORM_TENANT_ADMIN],
        order: 2
      },
      {
        id: 'mapping-configuration',
        label: 'Mapping Configuration',
        icon: 'fas fa-sitemap',
        route: '/console/mapping',
        permissions: [UserRole.PLATFORM_TENANT_ADMIN],
        order: 3
      },
      {
        id: 'workflow-settings',
        label: 'Workflow Settings',
        icon: 'fas fa-project-diagram',
        route: '/console/workflows',
        permissions: [UserRole.PLATFORM_TENANT_ADMIN],
        order: 4
      },
      {
        id: 'tenant-settings',
        label: 'Tenant Settings',
        icon: 'fas fa-cog',
        route: '/console/settings',
        permissions: [UserRole.PLATFORM_TENANT_ADMIN],
        order: 5
      }
    ],
    workspace: [
      {
        id: 'dashboard',
        label: 'Dashboard',
        icon: 'fas fa-tachometer-alt',
        route: '/workspace/dashboard',
        permissions: [UserRole.PLATFORM_USER],
        order: 1
      },
      {
        id: 'data-mapping',
        label: 'Data Mapping',
        icon: 'fas fa-sitemap',
        route: '/workspace/mapping',
        permissions: [UserRole.PLATFORM_USER],
        order: 2
      },
      {
        id: 'workflow-execution',
        label: 'Workflow Execution',
        icon: 'fas fa-play',
        route: '/workspace/workflows',
        permissions: [UserRole.PLATFORM_USER],
        order: 3
      },
      {
        id: 'data-processing',
        label: 'Data Processing',
        icon: 'fas fa-database',
        route: '/workspace/processing',
        permissions: [UserRole.PLATFORM_USER],
        order: 4
      },
      {
        id: 'reports',
        label: 'Reports',
        icon: 'fas fa-chart-bar',
        route: '/workspace/reports',
        permissions: [UserRole.PLATFORM_USER],
        order: 5
      }
    ]
  };

  constructor(private router: Router) {
    this.initializeRouteTracking();
  }

  /**
   * Initialize route tracking
   */
  private initializeRouteTracking(): void {
    this.router.events
      .pipe(
        filter(event => event instanceof NavigationEnd),
        map(event => event as NavigationEnd)
      )
      .subscribe(event => {
        this.updateNavigationState(event.url);
      });
  }

  /**
   * Get navigation items for a specific portal
   */
  getNavigationItems(portal: 'hub' | 'console' | 'workspace'): NavigationItem[] {
    return this.portalNavigation[portal] || [];
  }

  /**
   * Get navigation items filtered by user role
   */
  getNavigationItemsForRole(portal: 'hub' | 'console' | 'workspace', userRole: UserRole): NavigationItem[] {
    const items = this.getNavigationItems(portal);
    return this.filterItemsByRole(items, userRole);
  }

  /**
   * Filter navigation items by user role
   */
  private filterItemsByRole(items: NavigationItem[], userRole: UserRole): NavigationItem[] {
    return items
      .filter(item => !item.permissions || item.permissions.includes(userRole))
      .map(item => ({
        ...item,
        children: item.children ? this.filterItemsByRole(item.children, userRole) : undefined
      }))
      .sort((a, b) => (a.order || 0) - (b.order || 0));
  }

  /**
   * Update navigation state based on current route
   */
  private updateNavigationState(route: string): void {
    const currentState = this.navigationStateSubject.value;
    const breadcrumbs = this.generateBreadcrumbs(route);
    const activeItem = this.findActiveItem(route);

    this.navigationStateSubject.next({
      ...currentState,
      currentRoute: route,
      previousRoute: currentState.currentRoute,
      breadcrumbs,
      activeItem
    });
  }

  /**
   * Generate breadcrumbs for current route
   */
  private generateBreadcrumbs(route: string): BreadcrumbItem[] {
    const breadcrumbs: BreadcrumbItem[] = [];
    const segments = route.split('/').filter(segment => segment);

    // Add home breadcrumb
    breadcrumbs.push({
      label: 'Home',
      route: '/',
      icon: 'fas fa-home'
    });

    // Add portal breadcrumb
    if (segments.length > 0) {
      const portal = segments[0];
      const portalLabel = this.getPortalLabel(portal);
      breadcrumbs.push({
        label: portalLabel,
        route: `/${portal}`,
        icon: this.getPortalIcon(portal)
      });
    }

    // Add page breadcrumb
    if (segments.length > 1) {
      const page = segments[1];
      const pageLabel = this.getPageLabel(page);
      breadcrumbs.push({
        label: pageLabel,
        route: route,
        active: true
      });
    }

    return breadcrumbs;
  }

  /**
   * Get portal label
   */
  private getPortalLabel(portal: string): string {
    const labels: Record<string, string> = {
      'hub': 'Hub',
      'console': 'Console',
      'workspace': 'Workspace'
    };
    return labels[portal] || portal;
  }

  /**
   * Get portal icon
   */
  private getPortalIcon(portal: string): string {
    const icons: Record<string, string> = {
      'hub': 'fas fa-cogs',
      'console': 'fas fa-desktop',
      'workspace': 'fas fa-briefcase'
    };
    return icons[portal] || 'fas fa-circle';
  }

  /**
   * Get page label
   */
  private getPageLabel(page: string): string {
    const labels: Record<string, string> = {
      'dashboard': 'Dashboard',
      'tenants': 'Tenants',
      'users': 'Users',
      'settings': 'Settings',
      'audit': 'Audit Logs',
      'mapping': 'Mapping',
      'workflows': 'Workflows',
      'processing': 'Processing',
      'reports': 'Reports'
    };
    return labels[page] || page.charAt(0).toUpperCase() + page.slice(1);
  }

  /**
   * Find active navigation item
   */
  private findActiveItem(route: string): string | undefined {
    const segments = route.split('/');
    const portal = segments[1] as 'hub' | 'console' | 'workspace';
    
    if (!portal) return undefined;

    const items = this.getNavigationItems(portal);
    return this.findActiveItemRecursive(items, route);
  }

  /**
   * Recursively find active item
   */
  private findActiveItemRecursive(items: NavigationItem[], route: string): string | undefined {
    for (const item of items) {
      if (item.route === route) {
        return item.id;
      }
      
      if (item.children) {
        const childActive = this.findActiveItemRecursive(item.children, route);
        if (childActive) {
          return childActive;
        }
      }
    }
    return undefined;
  }

  /**
   * Get current navigation state
   */
  getNavigationState(): NavigationState {
    return this.navigationStateSubject.value;
  }

  /**
   * Get current breadcrumbs
   */
  getBreadcrumbs(): BreadcrumbItem[] {
    return this.navigationStateSubject.value.breadcrumbs;
  }

  /**
   * Get current route
   */
  getCurrentRoute(): string {
    return this.navigationStateSubject.value.currentRoute;
  }

  /**
   * Navigate to route
   */
  navigateTo(route: string): void {
    this.router.navigate([route]);
  }

  /**
   * Navigate back
   */
  navigateBack(): void {
    window.history.back();
  }

  /**
   * Check if item is active
   */
  isItemActive(itemId: string): boolean {
    return this.navigationStateSubject.value.activeItem === itemId;
  }

  /**
   * Toggle item expansion
   */
  toggleItemExpansion(itemId: string): void {
    const currentState = this.navigationStateSubject.value;
    const expandedItems = [...currentState.expandedItems];
    
    const index = expandedItems.indexOf(itemId);
    if (index > -1) {
      expandedItems.splice(index, 1);
    } else {
      expandedItems.push(itemId);
    }

    this.navigationStateSubject.next({
      ...currentState,
      expandedItems
    });
  }

  /**
   * Check if item is expanded
   */
  isItemExpanded(itemId: string): boolean {
    return this.navigationStateSubject.value.expandedItems.includes(itemId);
  }
}
