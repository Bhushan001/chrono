import { Component, OnInit, OnDestroy, Input, Output, EventEmitter } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { LayoutService } from '../../../services/layout.service';
import { NavigationService } from '../../../services/navigation.service';
import { AuthService } from '../../../services/auth.service';
import { LayoutState } from '../../../interfaces/layout.interface';

@Component({
  selector: 'app-base-layout',
  templateUrl: './base-layout.component.html',
  styleUrls: ['./base-layout.component.scss'],
  standalone: false
})
export class BaseLayoutComponent implements OnInit, OnDestroy {
  @Input() showSidebar: boolean = true;
  @Input() showNavbar: boolean = true;
  @Input() showBreadcrumbs: boolean = true;
  @Input() showFooter: boolean = false;
  @Input() sidebarCollapsed: boolean = false;
  @Input() customClass: string = '';

  @Output() sidebarToggle = new EventEmitter<boolean>();
  @Output() routeChange = new EventEmitter<string>();

  layoutState: LayoutState = {
    sidebarCollapsed: false,
    isMobile: false,
    currentRoute: '',
    breadcrumbs: []
  };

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
    this.layoutState = this.layoutService.getLayoutState();
  }

  /**
   * Subscribe to layout changes
   */
  private subscribeToLayoutChanges(): void {
    // Subscribe to sidebar state changes
    this.layoutService.sidebarCollapsed$
      .pipe(takeUntil(this.destroy$))
      .subscribe(collapsed => {
        this.layoutState.sidebarCollapsed = collapsed;
        this.sidebarCollapsed = collapsed;
      });

    // Subscribe to mobile state changes
    this.layoutService.isMobile$
      .pipe(takeUntil(this.destroy$))
      .subscribe(isMobile => {
        this.layoutState.isMobile = isMobile;
      });

    // Subscribe to navigation state changes
    this.navigationService.navigationState$
      .pipe(takeUntil(this.destroy$))
      .subscribe(navState => {
        this.layoutState.currentRoute = navState.currentRoute;
        this.layoutState.breadcrumbs = navState.breadcrumbs;
        this.routeChange.emit(navState.currentRoute);
      });
  }

  /**
   * Toggle sidebar
   */
  onToggleSidebar(): void {
    this.layoutService.toggleSidebar();
    this.sidebarToggle.emit(this.layoutState.sidebarCollapsed);
  }

  /**
   * Handle sidebar collapse
   */
  onSidebarCollapse(collapsed: boolean): void {
    this.layoutService.setSidebarCollapsed(collapsed);
    this.sidebarCollapsed = collapsed;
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
    return !this.showSidebar || this.layoutService.shouldHideSidebar();
  }

  /**
   * Check if sidebar should be overlay
   */
  shouldOverlaySidebar(): boolean {
    return this.layoutService.shouldOverlaySidebar();
  }

  /**
   * Get layout classes
   */
  getLayoutClasses(): string {
    const classes = ['base-layout'];
    
    if (this.customClass) {
      classes.push(this.customClass);
    }
    
    if (this.layoutState.isMobile) {
      classes.push('mobile');
    }
    
    if (this.layoutState.sidebarCollapsed) {
      classes.push('sidebar-collapsed');
    }
    
    if (this.shouldOverlaySidebar()) {
      classes.push('sidebar-overlay');
    }
    
    return classes.join(' ');
  }

  /**
   * Get main content classes
   */
  getMainContentClasses(): string {
    return 'main-content';
  }
}
