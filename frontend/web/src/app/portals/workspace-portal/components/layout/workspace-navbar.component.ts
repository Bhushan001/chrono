import { Component, Input, Output, EventEmitter, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { User } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-workspace-navbar',
  templateUrl: './workspace-navbar.component.html',
  styleUrls: ['./workspace-navbar.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceNavbarComponent {
  @Input() user: User | null = null;
  @Input() sidebarCollapsed: boolean = false;
  @Output() toggleSidebar = new EventEmitter<void>();
  @Output() logout = new EventEmitter<void>();

  showUserMenu = false;
  showNotifications = false;

  /**
   * Toggle sidebar
   */
  onToggleSidebar(): void {
    this.toggleSidebar.emit();
  }

  /**
   * Toggle user menu
   */
  onToggleUserMenu(): void {
    this.showUserMenu = !this.showUserMenu;
  }

  /**
   * Toggle notifications
   */
  onToggleNotifications(): void {
    this.showNotifications = !this.showNotifications;
  }

  /**
   * Handle logout
   */
  onLogout(): void {
    this.logout.emit();
  }

  /**
   * Close dropdowns when clicking outside
   */
  @HostListener('document:click', ['$event'])
  onDocumentClick(event: Event): void {
    const target = event.target as HTMLElement;
    
    if (!target.closest('.user-menu') && !target.closest('.notification-menu')) {
      this.showUserMenu = false;
      this.showNotifications = false;
    }
  }

  /**
   * Get user initials
   */
  getUserInitials(): string {
    if (!this.user?.fullName) return 'U';
    
    const names = this.user.fullName.split(' ');
    if (names.length >= 2) {
      return (names[0][0] + names[1][0]).toUpperCase();
    }
    return names[0][0].toUpperCase();
  }

  /**
   * Get user display name
   */
  getUserDisplayName(): string {
    return this.user?.fullName || 'User';
  }

  /**
   * Get user role display
   */
  getUserRoleDisplay(): string {
    if (!this.user?.role) return '';
    
    switch (this.user.role) {
      case 'PLATFORM_ADMIN':
        return 'Platform Administrator';
      case 'PLATFORM_TENANT_ADMIN':
        return 'Tenant Administrator';
      case 'PLATFORM_USER':
        return 'User';
      default:
        return this.user.role;
    }
  }
}
