import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { LayoutService } from '../../../../shared/services/layout.service';
import { NavigationService } from '../../../../shared/services/navigation.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { User } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-workspace-layout',
  templateUrl: './workspace-layout.component.html',
  styleUrls: ['./workspace-layout.component.scss'],
  standalone: false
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
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.initializeLayout();
    this.subscribeToLayoutChanges();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Initialize layout state
   */
  private initializeLayout(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.sidebarCollapsed = this.layoutService.getSidebarState();
    this.isMobile = this.layoutService.isMobile();
    this.breadcrumbs = this.navigationService.getBreadcrumbs();
  }

  /**
   * Subscribe to layout changes
   */
  private subscribeToLayoutChanges(): void {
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
}
