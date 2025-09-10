import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { ThemeService, PortalTheme } from '../../../../shared/services/ui/theme.service';
import { LayoutService } from '../../../../shared/services/layout.service';
import { NavigationService } from '../../../../shared/services/navigation.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { MockDataService } from '../../../../shared/services/mock-data.service';
import { User, UserRole } from '../../../../shared/interfaces/user.interface';
import { ConsoleSidebarComponent } from './console-sidebar.component';
import { ConsoleNavbarComponent } from './console-navbar.component';

@Component({
  selector: 'app-console-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, ConsoleSidebarComponent, ConsoleNavbarComponent],
  templateUrl: './console-layout.component.html',
  styleUrl: './console-layout.component.scss'
})
export class ConsoleLayoutComponent implements OnInit, OnDestroy {
  currentUser: User | null = null;
  sidebarCollapsed = false;
  isMobile = false;
  breadcrumbs: any[] = [];
  currentTheme: PortalTheme = 'console';

  private destroy$ = new Subject<void>();

  constructor(
    private themeService: ThemeService,
    private layoutService: LayoutService,
    private navigationService: NavigationService,
    private authService: AuthService,
    private mockDataService: MockDataService
  ) {}

  ngOnInit(): void {
    this.initializeLayout();
    this.subscribeToServices();
    this.setupTheme();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private initializeLayout(): void {
    this.currentUser = this.authService.getCurrentUser();
    
    // If no user is set, initialize with mock tenant admin user for development
    if (!this.currentUser) {
      this.initializeMockUser();
    }
    
    this.sidebarCollapsed = this.layoutService.getSidebarState();
    this.isMobile = this.layoutService.isMobile();
    this.breadcrumbs = this.navigationService.getBreadcrumbs();
  }

  private initializeMockUser(): void {
    const mockUser = this.mockDataService.getUserByRole(UserRole.PLATFORM_TENANT_ADMIN);
    const mockAuthResponse = this.mockDataService.getMockAuthResponse(mockUser);
    this.authService.setMockAuthData(mockAuthResponse);
    this.currentUser = mockUser;
    console.log('Initialized mock user for console portal:', mockUser);
  }

  private subscribeToServices(): void {
    // Layout service subscriptions
    this.layoutService.sidebarCollapsed$
      .pipe(takeUntil(this.destroy$))
      .subscribe(collapsed => {
        this.sidebarCollapsed = collapsed;
      });

    this.layoutService.isMobile$
      .pipe(takeUntil(this.destroy$))
      .subscribe(isMobile => {
        this.isMobile = isMobile;
      });

    // Navigation service subscriptions
    this.navigationService.navigationState$
      .pipe(takeUntil(this.destroy$))
      .subscribe(navState => {
        this.breadcrumbs = navState.breadcrumbs;
      });

    // Auth service subscriptions
    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe(user => {
        this.currentUser = user;
      });

    // Theme service subscriptions
    this.themeService.currentTheme$
      .pipe(takeUntil(this.destroy$))
      .subscribe(theme => {
        this.currentTheme = theme;
      });
  }

  private setupTheme(): void {
    this.themeService.setTheme('console');
  }

  onToggleSidebar(): void {
    this.layoutService.toggleSidebar();
  }

  onLogout(): void {
    this.authService.logout();
  }

  getSidebarWidth(): string {
    return this.layoutService.getSidebarWidth();
  }

  getSidebarClasses(): string {
    const classes = ['console-sidebar-container'];
    
    if (this.sidebarCollapsed) {
      classes.push('collapsed');
    }
    
    if (this.isMobile && !this.sidebarCollapsed) {
      classes.push('mobile-open');
    }
    
    return classes.join(' ');
  }

  getMainContentClasses(): string {
    const classes = ['main-content-wrapper'];
    
    if (this.isMobile) {
      classes.push('mobile');
    } else {
      classes.push('desktop');
      if (this.sidebarCollapsed) {
        classes.push('collapsed');
      }
    }
    
    return classes.join(' ');
  }

  getThemeClasses(): string {
    return `theme-${this.currentTheme}`;
  }
}
