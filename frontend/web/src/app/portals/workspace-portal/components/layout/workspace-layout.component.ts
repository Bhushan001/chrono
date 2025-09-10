import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { LayoutService } from '../../../../shared/services/layout.service';
import { NavigationService } from '../../../../shared/services/navigation.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { ThemeService } from '../../../../shared/services/ui/theme.service';
import { MockDataService } from '../../../../shared/services/mock-data.service';
import { User, UserRole } from '../../../../shared/interfaces/user.interface';
import { WorkspaceSidebarComponent } from './workspace-sidebar.component';
import { WorkspaceNavbarComponent } from './workspace-navbar.component';

@Component({
  selector: 'app-workspace-layout',
  templateUrl: './workspace-layout.component.html',
  styleUrls: ['./workspace-layout.component.scss'],
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, WorkspaceSidebarComponent, WorkspaceNavbarComponent]
})
export class WorkspaceLayoutComponent implements OnInit, OnDestroy {
  currentUser: User | null = null;
  sidebarCollapsed = false;
  isMobile = false;
  breadcrumbs: any[] = [];

  private destroy$ = new Subject<void>();

  constructor(
    private layoutService: LayoutService,
    private navigationService: NavigationService,
    private authService: AuthService,
    private themeService: ThemeService,
    private mockDataService: MockDataService
  ) {}

  ngOnInit(): void {
    this.setupTheme();
    this.initializeLayout();
    this.subscribeToServices();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Setup theme for workspace portal
   */
  private setupTheme(): void {
    this.themeService.setTheme('workspace');
  }

  /**
   * Initialize layout state
   */
  private initializeLayout(): void {
    this.initializeMockUser();
    this.currentUser = this.authService.getCurrentUser();
    this.sidebarCollapsed = this.layoutService.getSidebarState();
    this.isMobile = this.layoutService.isMobile();
    this.breadcrumbs = this.navigationService.getBreadcrumbs();
  }

  /**
   * Initialize mock user for development
   */
  private initializeMockUser(): void {
    const mockUser = this.mockDataService.getUserByRole(UserRole.PLATFORM_USER);
    this.authService.setCurrentUser(mockUser);
  }

  /**
   * Subscribe to services
   */
  private subscribeToServices(): void {
    // Subscribe to sidebar state changes
    this.layoutService.sidebarCollapsed$
      .pipe(takeUntil(this.destroy$))
      .subscribe(collapsed => {
        this.sidebarCollapsed = collapsed;
      });

    // Subscribe to mobile state changes
    this.layoutService.isMobile$
      .pipe(takeUntil(this.destroy$))
      .subscribe(isMobile => {
        this.isMobile = isMobile;
      });

    // Subscribe to navigation state changes
    this.navigationService.navigationState$
      .pipe(takeUntil(this.destroy$))
      .subscribe(navState => {
        this.breadcrumbs = navState.breadcrumbs;
      });

    // Subscribe to user changes
    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe(user => {
        this.currentUser = user;
      });

    // Subscribe to theme changes
    this.themeService.currentTheme$
      .pipe(takeUntil(this.destroy$))
      .subscribe(theme => {
        // Handle theme changes if needed
      });
  }

  /**
   * Toggle sidebar
   */
  onToggleSidebar(): void {
    this.layoutService.toggleSidebar();
  }

  /**
   * Handle logout
   */
  onLogout(): void {
    this.authService.logout();
  }

  /**
   * Get sidebar width
   */
  getSidebarWidth(): string {
    return this.layoutService.getSidebarWidth();
  }

  /**
   * Get main content margin
   */
  getMainContentMargin(): string {
    return this.layoutService.getMainContentMargin();
  }

  /**
   * Check if sidebar should be hidden
   */
  shouldHideSidebar(): boolean {
    return this.layoutService.shouldHideSidebar();
  }

  /**
   * Check if sidebar should be overlay
   */
  shouldOverlaySidebar(): boolean {
    return this.layoutService.shouldOverlaySidebar();
  }

  /**
   * Get sidebar classes
   */
  getSidebarClasses(): string {
    return this.sidebarCollapsed ? 'workspace-sidebar-collapsed' : 'workspace-sidebar-expanded';
  }

  /**
   * Get main content classes
   */
  getMainContentClasses(): string {
    return this.sidebarCollapsed ? 'workspace-main-collapsed' : 'workspace-main-expanded';
  }

  /**
   * Get theme classes
   */
  getThemeClasses(): string {
    return 'theme-workspace';
  }
}
