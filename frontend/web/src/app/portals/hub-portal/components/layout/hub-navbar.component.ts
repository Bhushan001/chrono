import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { User } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-hub-navbar',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hub-navbar.component.html',
  styleUrls: ['./hub-navbar.component.scss']
})
export class HubNavbarComponent {
  @Input() user: User | null = null;
  @Input() sidebarCollapsed: boolean = false;
  @Input() showSearch: boolean = true;
  @Output() toggleSidebar = new EventEmitter<void>();
  @Output() logout = new EventEmitter<void>();


  showUserMenu = false;
  showNotifications = false;
  searchTerm = '';
  notificationCount = 3;

  notifications = [
    {
      type: 'user',
      title: 'New tenant registered',
      time: '2 minutes ago'
    },
    {
      type: 'warning',
      title: 'System maintenance scheduled',
      time: '1 hour ago'
    },
    {
      type: 'success',
      title: 'Backup completed successfully',
      time: '3 hours ago'
    }
  ];

  onToggleSidebar(): void {
    this.toggleSidebar.emit();
  }

  onToggleUserMenu(): void {
    this.showUserMenu = !this.showUserMenu;
    if (this.showUserMenu) {
      this.showNotifications = false;
    }
  }

  onToggleNotifications(): void {
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      this.showUserMenu = false;
    }
  }

  onSearch(): void {
    // Implement search functionality
    console.log('Search term:', this.searchTerm);
  }

  onLogout(): void {
    this.logout.emit();
  }

  markAllAsRead(): void {
    this.notificationCount = 0;
    this.showNotifications = false;
  }

  getUserInitials(): string {
    if (!this.user?.fullName) return 'JA'; // Default to "John Admin" initials
    return this.user.fullName
      .split(' ')
      .map(name => name.charAt(0))
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  getUserDisplayName(): string {
    return this.user?.fullName || 'John Admin';
  }

  getUserRoleDisplay(): string {
    if (!this.user?.role) return 'Platform Administrator';
    
    switch (this.user.role) {
      case 'PLATFORM_ADMIN':
        return 'Platform Administrator';
      case 'PLATFORM_TENANT_ADMIN':
        return 'Tenant Administrator';
      case 'PLATFORM_USER':
        return 'User';
      default:
        return 'Platform Administrator';
    }
  }

  getNotificationButtonClasses(): string {
    const classes = ['notification-button relative p-2 rounded-lg transition-colors'];
    
    if (this.showNotifications) {
      classes.push('active');
    } else {
      classes.push('text-gray-600 hover:bg-gray-100');
    }
    
    return classes.join(' ');
  }

  getUserMenuButtonClasses(): string {
    const classes = ['user-menu-button flex items-center space-x-3 p-2 rounded-lg transition-colors'];
    
    if (this.showUserMenu) {
      classes.push('active');
    } else {
      classes.push('text-gray-700 hover:bg-gray-100');
    }
    
    return classes.join(' ');
  }

  getNotificationIcon(type: string): string {
    switch (type) {
      case 'user':
        return 'fas fa-user-plus text-hub-500';
      case 'warning':
        return 'fas fa-exclamation-triangle text-warning-500';
      case 'success':
        return 'fas fa-check-circle text-success-500';
      default:
        return 'fas fa-info-circle text-gray-500';
    }
  }
}