export interface LayoutConfig {
  sidebar: SidebarConfig;
  navbar: NavbarConfig;
  main: MainConfig;
}

export interface SidebarConfig {
  collapsed: boolean;
  items: SidebarItem[];
  showLogo: boolean;
  showUserInfo: boolean;
}

export interface NavbarConfig {
  showUserMenu: boolean;
  showNotifications: boolean;
  showSearch: boolean;
  showBreadcrumbs: boolean;
  showPageTitle: boolean;
}

export interface MainConfig {
  showBreadcrumbs: boolean;
  showPageHeader: boolean;
  showFooter: boolean;
  padding: string;
}

export interface SidebarItem {
  id: string;
  label: string;
  icon: string;
  route: string;
  children?: SidebarItem[];
  permissions?: string[];
  badge?: string;
  badgeColor?: string;
  disabled?: boolean;
}

export interface BreadcrumbItem {
  label: string;
  route?: string;
  active?: boolean;
}

export interface LayoutState {
  sidebarCollapsed: boolean;
  isMobile: boolean;
  currentRoute: string;
  breadcrumbs: BreadcrumbItem[];
}

export interface ResponsiveBreakpoints {
  mobile: number;
  tablet: number;
  desktop: number;
  largeDesktop: number;
}
