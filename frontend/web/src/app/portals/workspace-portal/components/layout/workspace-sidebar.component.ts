import { Component, Input, Output, EventEmitter, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { NavigationService } from '../../../../shared/services/navigation.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { ThemeService } from '../../../../shared/services/ui/theme.service';
import { NavigationItem } from '../../../../shared/interfaces/navigation.interface';
import { UserRole } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-workspace-sidebar',
  templateUrl: './workspace-sidebar.component.html',
  styleUrls: ['./workspace-sidebar.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceSidebarComponent implements OnInit, OnDestroy {
  @Input() collapsed: boolean = false;
  @Input() isMobile: boolean = false;
  @Output() toggleCollapse = new EventEmitter<void>();

  navigationItems: NavigationItem[] = [];
  expandedItems: string[] = [];
  activeItem: string = '';
  hoveredItem: string | null = null;
  tooltipPosition: { x: number; y: number } = { x: 0, y: 0 };

  private destroy$ = new Subject<void>();

  constructor(
    private navigationService: NavigationService,
    private authService: AuthService,
    private themeService: ThemeService,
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
    const userRole = this.authService.getCurrentUserRole() || UserRole.PLATFORM_USER;
    this.navigationItems = this.navigationService.getNavigationItemsForRole('workspace', userRole);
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
   * Handle item click
   */
  onItemClick(item: NavigationItem): void {
    if (item.disabled) return;
    
    if (item.children && item.children.length > 0) {
      this.onToggleExpansion(item.id);
    } else if (item.route) {
      this.onNavigate(item.route);
    }
  }

  /**
   * Handle item mouse enter for tooltips
   */
  onItemMouseEnter(event: MouseEvent, item: NavigationItem): void {
    if (this.collapsed && !this.isMobile) {
      this.hoveredItem = item.id;
      this.tooltipPosition = {
        x: event.clientX + 10,
        y: event.clientY - 10
      };
    }
  }

  /**
   * Handle item mouse leave
   */
  onItemMouseLeave(): void {
    this.hoveredItem = null;
  }

  /**
   * Force load navigation items
   */
  forceLoadNavigationItems(): void {
    this.initializeNavigation();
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
   * Get submenu classes
   */
  getSubmenuClasses(item: NavigationItem): string {
    const classes = ['submenu'];
    
    if (this.isItemExpanded(item.id)) {
      classes.push('expanded');
    }
    
    return classes.join(' ');
  }

  /**
   * Get animation delay for staggered animations
   */
  getAnimationDelay(index: number): string {
    return `${index * 50}ms`;
  }

  /**
   * Get navigation item animation class
   */
  getNavItemAnimationClass(index: number): string {
    return `nav-item-animated`;
  }

  /**
   * Get item classes with animations
   */
  getItemClasses(item: NavigationItem): string {
    const classes = ['nav-item', 'group', 'flex', 'items-center', 'px-2', 'py-2', 'text-sm', 'font-medium', 'rounded-md', 'transition-all', 'duration-200'];
    
    if (this.isItemActive(item.id)) {
      classes.push('active');
    }
    
    if (item.disabled) {
      classes.push('disabled');
    }
    
    return classes.join(' ');
  }

  /**
   * Get submenu item classes
   */
  getSubmenuItemClasses(subItem: NavigationItem): string {
    const classes = ['submenu-link', 'group', 'flex', 'items-center', 'px-2', 'py-2', 'text-sm', 'font-medium', 'rounded-md', 'transition-all', 'duration-200'];
    
    if (this.isItemActive(subItem.id)) {
      classes.push('active');
    }
    
    if (subItem.disabled) {
      classes.push('disabled');
    }
    
    return classes.join(' ');
  }

  /**
   * Get tooltip text for collapsed items
   */
  getTooltipText(itemId: string): string {
    const item = this.findNavigationItem(itemId);
    return item ? item.label : '';
  }

  /**
   * Find navigation item by ID
   */
  private findNavigationItem(itemId: string): NavigationItem | null {
    for (const item of this.navigationItems) {
      if (item.id === itemId) {
        return item;
      }
      if (item.children) {
        for (const child of item.children) {
          if (child.id === itemId) {
            return child;
          }
        }
      }
    }
    return null;
  }
}
