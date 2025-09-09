import { UserRole } from './user.interface';

export interface NavigationItem {
  id: string;
  label: string;
  icon: string;
  route: string;
  children?: NavigationItem[];
  permissions?: UserRole[];
  badge?: string;
  badgeColor?: string;
  disabled?: boolean;
  order?: number;
}

export interface PortalNavigation {
  hub: NavigationItem[];
  console: NavigationItem[];
  workspace: NavigationItem[];
}

export interface NavigationState {
  currentRoute: string;
  previousRoute?: string;
  breadcrumbs: BreadcrumbItem[];
  activeItem?: string;
  expandedItems: string[];
}

export interface BreadcrumbItem {
  label: string;
  route?: string;
  active?: boolean;
  icon?: string;
}

export interface RouteGuard {
  canActivate: boolean;
  redirectTo?: string;
  message?: string;
}

export interface NavigationEvent {
  type: 'navigate' | 'back' | 'forward' | 'refresh';
  route: string;
  timestamp: Date;
  userAgent?: string;
}
