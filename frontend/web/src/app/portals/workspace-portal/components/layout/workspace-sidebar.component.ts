import { Component, Input, Output, EventEmitter, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { NavigationService } from '../../../../shared/services/navigation.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { NavigationItem } from '../../../../shared/interfaces/navigation.interface';
import { UserRole } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-workspace-sidebar',
  templateUrl: './workspace-sidebar.component.html',
  styleUrls: ['./workspace-sidebar.component.scss'],
  standalone: false
})
export class WorkspaceSidebarComponent implements OnInit, OnDestroy {
  @Input() collapsed: boolean = false;
  @Input() isMobile: boolean = false;
  @Output() toggleCollapse = new EventEmitter<void>();

  navigationItems: NavigationItem[] = [];
  expandedItems: string[] = [];
  activeItem: string = '';

  private destroy$ = new Subject<void>();

  constructor(
    private navigationService: NavigationService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initializeNavigation();
    this.subscribeToNavigationChanges();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Initialize navigation items
   */
  private initializeNavigation(): void {
    const userRole = this.authService.getCurrentUserRole();
    if (userRole) {
      this.navigationItems = this.navigationService.getNavigationItemsForRole('workspace', userRole);
    }
  }

  /**
   * Subscribe to navigation changes
   */
  private subscribeToNavigationChanges(): void {
    this.navigationService.navigationState$
      .pipe(takeUntil(this.destroy$))
      .subscribe(navState => {
        this.activeItem = navState.activeItem || '';
        this.expandedItems = navState.expandedItems;
      });
  }

  /**
   * Toggle sidebar collapse
   */
  onToggleCollapse(): void {
    this.toggleCollapse.emit();
  }

  /**
   * Navigate to route
   */
  onNavigate(route: string): void {
    this.router.navigate([route]);
    
    // Close sidebar on mobile after navigation
    if (this.isMobile) {
      this.onToggleCollapse();
    }
  }

  /**
   * Toggle item expansion
   */
  onToggleExpansion(itemId: string): void {
    this.navigationService.toggleItemExpansion(itemId);
  }

  /**
   * Check if item is active
   */
  isItemActive(itemId: string): boolean {
    return this.navigationService.isItemActive(itemId);
  }

  /**
   * Check if item is expanded
   */
  isItemExpanded(itemId: string): boolean {
    return this.navigationService.isItemExpanded(itemId);
  }

  /**
   * Get item classes
   */
  getItemClasses(item: NavigationItem): string {
    const classes = ['nav-item'];
    
    if (this.isItemActive(item.id)) {
      classes.push('active');
    }
    
    if (item.disabled) {
      classes.push('disabled');
    }
    
    return classes.join(' ');
  }

  /**
   * Get submenu classes
   */
  getSubmenuClasses(item: NavigationItem): string {
    const classes = ['submenu'];
    
    if (this.isItemExpanded(item.id)) {
      classes.push('expanded');
    }
    
    return classes.join(' ');
  }
}
