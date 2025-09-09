import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { User } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-hub-navbar',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="hub-navbar bg-white border-b border-gray-200 shadow-sm">
      <div class="navbar-content flex items-center justify-between h-16 px-6">
        <!-- Left Section -->
        <div class="navbar-left flex items-center space-x-4">
          <!-- Sidebar Toggle -->
          <button
            (click)="onToggleSidebar()"
            class="sidebar-toggle p-2 rounded-lg hover:bg-gray-100 transition-colors"
            aria-label="Toggle sidebar"
          >
            <i class="fas fa-bars text-gray-600 hover:text-gray-900 text-lg"></i>
          </button>

          <!-- Page Title -->
          <div class="page-title">
            <h1 class="text-lg font-semibold text-gray-900">Hub Dashboard</h1>
          </div>
        </div>

        <!-- Right Section -->
        <div class="navbar-right flex items-center space-x-4">
          <!-- Search -->
          <div class="search-container" *ngIf="showSearch">
            <div class="search-input-wrapper relative">
              <i class="fas fa-search absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 text-sm"></i>
              <input
                type="text"
                [(ngModel)]="searchTerm"
                (ngModelChange)="onSearch()"
                placeholder="Search..."
                class="pl-10 pr-4 py-2 w-64 border border-gray-300 rounded-lg focus:ring-2 focus:ring-hub-500 focus:border-transparent text-sm"
              />
            </div>
          </div>

          <!-- Notifications -->
          <div class="notification-container relative">
            <button
              (click)="onToggleNotifications()"
              [class]="getNotificationButtonClasses()"
              aria-label="Notifications"
            >
              <i class="fas fa-bell text-lg"></i>
              <span class="notification-badge absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                {{ notificationCount }}
              </span>
            </button>

            <!-- Notification Dropdown -->
            <div
              *ngIf="showNotifications"
              class="notification-dropdown absolute right-0 top-full mt-2 w-80 bg-white border border-gray-200 rounded-lg shadow-lg z-50"
            >
              <div class="dropdown-header flex items-center justify-between p-4 border-b border-gray-200">
                <h3 class="text-sm font-medium text-gray-900">Notifications</h3>
                <button
                  (click)="markAllAsRead()"
                  class="text-xs text-hub-600 hover:text-hub-800 transition-colors"
                >
                  Mark all as read
                </button>
              </div>
              <div class="dropdown-content max-h-64 overflow-y-auto">
                <div
                  *ngFor="let notification of notifications"
                  class="notification-item flex items-start space-x-3 p-4 hover:bg-gray-50 transition-colors"
                >
                  <div class="notification-icon flex-shrink-0 w-8 h-8 flex items-center justify-center">
                    <i [class]="getNotificationIcon(notification.type) + ' text-sm'"></i>
                  </div>
                  <div class="notification-content flex-1 min-w-0">
                    <p class="notification-title text-sm font-medium text-gray-900">
                      {{ notification.title }}
                    </p>
                    <p class="notification-time text-xs text-gray-500 mt-1">
                      {{ notification.time }}
                    </p>
                  </div>
                </div>
              </div>
              <div class="dropdown-footer p-4 border-t border-gray-200">
                <a href="#" class="text-sm text-hub-600 hover:text-hub-800 transition-colors">
                  View all notifications
                </a>
              </div>
            </div>
          </div>

          <!-- User Menu -->
          <div class="user-menu-container relative">
            <button
              (click)="onToggleUserMenu()"
              [class]="getUserMenuButtonClasses()"
            >
              <div class="user-avatar w-8 h-8 bg-hub-600 rounded-full flex items-center justify-center">
                <span class="avatar-text text-white text-sm font-medium">
                  {{ getUserInitials() }}
                </span>
              </div>
              <div class="user-info flex flex-col items-start" *ngIf="!collapsed">
                <span class="user-name text-sm font-medium text-gray-900">
                  {{ getUserDisplayName() }}
                </span>
                <span class="user-role text-xs text-gray-500">
                  {{ getUserRoleDisplay() }}
                </span>
              </div>
              <i class="fas fa-chevron-down text-gray-400 text-xs" *ngIf="!collapsed"></i>
            </button>

            <!-- User Dropdown -->
            <div
              *ngIf="showUserMenu"
              class="user-dropdown absolute right-0 top-full mt-2 w-64 bg-white border border-gray-200 rounded-lg shadow-lg z-50"
            >
              <div class="dropdown-header p-4 border-b border-gray-200">
                <div class="user-profile flex items-center space-x-3">
                  <div class="profile-avatar w-12 h-12 bg-hub-600 rounded-full flex items-center justify-center">
                    <span class="avatar-text text-white font-medium">
                      {{ getUserInitials() }}
                    </span>
                  </div>
                  <div class="profile-info flex-1 min-w-0">
                    <p class="profile-name text-sm font-medium text-gray-900 truncate">
                      {{ getUserDisplayName() }}
                    </p>
                    <p class="profile-email text-xs text-gray-500 truncate">
                      {{ user?.email }}
                    </p>
                  </div>
                </div>
              </div>
              <div class="dropdown-content py-2">
                <a href="#" class="dropdown-item flex items-center space-x-3 px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 transition-colors">
                  <i class="fas fa-user w-4 h-4 text-gray-400"></i>
                  <span>Profile</span>
                </a>
                <a href="#" class="dropdown-item flex items-center space-x-3 px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 transition-colors">
                  <i class="fas fa-cog w-4 h-4 text-gray-400"></i>
                  <span>Settings</span>
                </a>
                <a href="#" class="dropdown-item flex items-center space-x-3 px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 transition-colors">
                  <i class="fas fa-question-circle w-4 h-4 text-gray-400"></i>
                  <span>Help & Support</span>
                </a>
                <div class="border-t border-gray-200 my-2"></div>
                <button
                  (click)="onLogout()"
                  class="dropdown-item w-full flex items-center space-x-3 px-4 py-2 text-sm text-red-600 hover:bg-red-50 transition-colors"
                >
                  <i class="fas fa-sign-out-alt w-4 h-4 text-red-500"></i>
                  <span>Sign Out</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .hub-navbar {
      position: sticky;
      top: 0;
      z-index: 30;
    }

    .notification-dropdown,
    .user-dropdown {
      animation: fadeIn 0.2s ease-out;
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
        transform: translateY(-10px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    .notification-button.active {
      background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
      color: #1d4ed8;
    }

    .user-menu-button.active {
      background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
    }

    /* Mobile responsive */
    @media (max-width: 768px) {
      .search-container {
        display: none;
      }

      .user-info {
        display: none;
      }
    }
  `]
})
export class HubNavbarComponent {
  @Input() user: User | null = null;
  @Input() sidebarCollapsed: boolean = false;
  @Input() showSearch: boolean = true;
  @Output() toggleSidebar = new EventEmitter<void>();
  @Output() logout = new EventEmitter<void>();

  get collapsed(): boolean {
    return this.sidebarCollapsed;
  }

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
    if (!this.user?.fullName) return 'U';
    return this.user.fullName
      .split(' ')
      .map(name => name.charAt(0))
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  getUserDisplayName(): string {
    return this.user?.fullName || 'User';
  }

  getUserRoleDisplay(): string {
    if (!this.user?.role) return 'User';
    
    switch (this.user.role) {
      case 'PLATFORM_ADMIN':
        return 'Platform Administrator';
      case 'PLATFORM_TENANT_ADMIN':
        return 'Tenant Administrator';
      case 'PLATFORM_USER':
        return 'User';
      default:
        return 'User';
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