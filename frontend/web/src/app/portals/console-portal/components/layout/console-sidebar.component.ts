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
  selector: 'app-console-sidebar',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './console-sidebar.component.html',
  styleUrls: ['./console-sidebar.component.scss']
})
export class ConsoleSidebarComponent implements OnInit, OnDestroy {
  @Input() collapsed: boolean = false;
  @Input() isMobile: boolean = false;
  @Output() toggleCollapse = new EventEmitter<void>();

  navigationItems: NavigationItem[] = [];
  expandedItems: string[] = [];
  activeItem: string = '';
  hoveredItem: NavigationItem | null = null;
  tooltipPosition = { x: 0, y: 0 };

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

  private initializeNavigation(): void {
    const userRole = this.authService.getCurrentUserRole();
    if (userRole) {
      this.navigationItems = this.navigationService.getNavigationItemsForRole('console', userRole);
    } else {
      // Fallback for development/testing
      this.navigationItems = this.navigationService.getNavigationItemsForRole('console', UserRole.PLATFORM_TENANT_ADMIN);
    }
  }

  private subscribeToNavigationChanges(): void {
    this.navigationService.navigationState$
      .pipe(takeUntil(this.destroy$))
      .subscribe(navState => {
        this.activeItem = navState.activeItem || '';
        this.expandedItems = navState.expandedItems;
      });
  }

  onItemClick(item: NavigationItem): void {
    if (item.disabled) return;

    if (item.children && item.children.length > 0) {
      this.onToggleExpansion(item.id);
    } else {
      this.onNavigate(item.route);
    }
  }

  onNavigate(route: string): void {
    this.router.navigate([route]);

    if (this.isMobile) {
      this.onToggleCollapse();
    }
  }

  onToggleExpansion(itemId: string): void {
    this.navigationService.toggleItemExpansion(itemId);
  }

  onToggleCollapse(): void {
    this.toggleCollapse.emit();
  }

  isItemActive(itemId: string): boolean {
    return this.navigationService.isItemActive(itemId);
  }

  isItemExpanded(itemId: string): boolean {
    return this.navigationService.isItemExpanded(itemId);
  }

  getItemClasses(item: NavigationItem): string {
    const classes = ['nav-item'];

    if (this.isItemActive(item.id)) {
      classes.push('active');
    }

    if (item.disabled) {
      classes.push('disabled opacity-50 cursor-not-allowed');
    } else {
      classes.push('text-gray-700 hover:bg-gray-50 hover:text-gray-900');
    }

    return classes.join(' ');
  }

  getSubmenuItemClasses(item: NavigationItem): string {
    const classes = ['submenu-link'];

    if (this.isItemActive(item.id)) {
      classes.push('active');
    }

    if (item.disabled) {
      classes.push('disabled opacity-50 cursor-not-allowed');
    } else {
      classes.push('text-gray-600 hover:bg-gray-50 hover:text-gray-900');
    }

    return classes.join(' ');
  }

  // Tooltip functionality for collapsed state
  onItemMouseEnter(item: NavigationItem, event: MouseEvent): void {
    if (this.collapsed) {
      this.hoveredItem = item;
      const rect = (event.target as HTMLElement).getBoundingClientRect();
      this.tooltipPosition = {
        x: rect.right + 8,
        y: rect.top + (rect.height / 2) - 12
      };
    }
  }

  onItemMouseLeave(): void {
    if (this.collapsed) {
      this.hoveredItem = null;
    }
  }

  // Force load navigation items for debugging
  forceLoadNavigationItems(): void {
    this.navigationItems = this.navigationService.getNavigationItemsForRole('console', UserRole.PLATFORM_TENANT_ADMIN);
  }

  // Get animation delay for staggered effect
  getAnimationDelay(index: number): string {
    if (this.collapsed) {
      // For collapse, use immediate staggered timing
      return `${index * 0.02}s`;
    } else {
      // For expand, minimal delay for smooth appearance
      return `${0.1 + (index * 0.02)}s`;
    }
  }

  // Get animation class for navigation items
  getNavItemAnimationClass(index: number): string {
    return `nav-item-animated`;
  }
}
