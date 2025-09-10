import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { HubDataService } from '../../../services/hub-data.service';
import { DashboardStats, RecentActivity, Tenant } from '../../../models';

@Component({
  selector: 'app-hub-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="hub-page">
      <!-- Page Header -->
      <div class="hub-page-header">
        <h1 class="hub-page-title">Hub Dashboard</h1>
        <p class="hub-page-subtitle">Platform administration overview and system monitoring</p>
      </div>

      <!-- Statistics Cards -->
      <div class="hub-grid-4 mb-8" *ngIf="dashboardStats && !loading">
        <div class="hub-card hub-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">Total Tenants</p>
              <p class="text-3xl font-bold text-gray-900">{{ dashboardStats.overview.totalTenants }}</p>
              <p class="text-sm text-green-600 flex items-center mt-1">
                <i class="fas fa-arrow-up mr-1"></i>
                {{ dashboardStats.overview.activeTenants }} active
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-building text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="hub-card hub-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">Total Users</p>
              <p class="text-3xl font-bold text-gray-900">{{ dashboardStats.overview.totalUsers }}</p>
              <p class="text-sm text-green-600 flex items-center mt-1">
                <i class="fas fa-arrow-up mr-1"></i>
                {{ dashboardStats.overview.activeUsers }} active
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-users text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="hub-card hub-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">API Calls</p>
              <p class="text-3xl font-bold text-gray-900">{{ dashboardStats.overview.totalApiCalls | number }}</p>
              <p class="text-sm text-blue-600 flex items-center mt-1">
                <i class="fas fa-exchange-alt mr-1"></i>
                This month
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-sitemap text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="hub-card hub-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">System Uptime</p>
              <p class="text-3xl font-bold text-gray-900">{{ dashboardStats.overview.systemUptime }}</p>
              <p class="text-sm text-gray-600 flex items-center mt-1">
                <i class="fas fa-clock mr-1"></i>
                Last backup: 2 hours ago
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-server text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>
      </div>

      <!-- Loading State -->
      <div class="hub-grid-4 mb-8" *ngIf="loading">
        <div class="hub-card hub-card-body" *ngFor="let i of [1,2,3,4]">
          <div class="animate-pulse">
            <div class="flex items-center justify-between">
              <div class="flex-1">
                <div class="h-4 bg-gray-200 rounded w-24 mb-2"></div>
                <div class="h-8 bg-gray-200 rounded w-16 mb-2"></div>
                <div class="h-3 bg-gray-200 rounded w-20"></div>
              </div>
              <div class="w-12 h-12 bg-gray-200 rounded-lg"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Content Grid -->
      <div class="content-grid grid grid-cols-1 lg:grid-cols-2 gap-8">
        <!-- Recent Activity -->
        <div class="activity-card bg-white rounded-lg shadow-sm border border-gray-200">
          <div class="p-6 border-b border-gray-200">
            <div class="flex items-center justify-between">
              <h3 class="text-lg font-semibold text-gray-900">Recent Activity</h3>
              <a href="#" class="text-sm text-hub-600 hover:text-hub-800 ">
                View All →
              </a>
            </div>
          </div>
          <div class="p-6">
            <div class="space-y-4" *ngIf="recentActivity.length > 0; else noActivity">
              <div class="activity-item flex items-start space-x-3" *ngFor="let activity of recentActivity">
                <div class="w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0" [class]="getActivityIconBg(activity.type)">
                  <i [class]="getActivityIcon(activity.type) + ' text-sm'"></i>
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-gray-900">{{ activity.description }}</p>
                  <p class="text-xs text-gray-500 mt-1">{{ formatTimestamp(activity.timestamp) }}</p>
                </div>
              </div>
            </div>
            <ng-template #noActivity>
              <div class="text-center py-8">
                <i class="fas fa-history text-gray-300 text-3xl mb-2"></i>
                <p class="text-gray-500">No recent activity</p>
              </div>
            </ng-template>
          </div>
        </div>

        <!-- Top Tenants -->
        <div class="tenants-card bg-white rounded-lg shadow-sm border border-gray-200">
          <div class="p-6 border-b border-gray-200">
            <div class="flex items-center justify-between">
              <h3 class="text-lg font-semibold text-gray-900">Top Tenants</h3>
              <a href="#" class="text-sm text-hub-600 hover:text-hub-800 ">
                View All →
              </a>
            </div>
          </div>
          <div class="p-6">
            <div class="space-y-4" *ngIf="topTenants.length > 0; else noTenants">
              <div class="tenant-item flex items-center justify-between" *ngFor="let tenant of topTenants">
                <div class="flex items-center space-x-3">
                  <div class="w-10 h-10 bg-hub-100 rounded-lg flex items-center justify-center">
                    <i class="fas fa-building text-hub-600"></i>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-900">{{ tenant.name }}</p>
                    <p class="text-xs text-gray-500">{{ tenant.usage.totalUsers }} users</p>
                  </div>
                </div>
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium" [class]="getTenantStatusClass(tenant.status)">
                  {{ tenant.status }}
                </span>
              </div>
            </div>
            <ng-template #noTenants>
              <div class="text-center py-8">
                <i class="fas fa-building text-gray-300 text-3xl mb-2"></i>
                <p class="text-gray-500">No tenants found</p>
              </div>
            </ng-template>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .hub-dashboard {
      min-height: calc(100vh - 8rem);
    }

  `]
})
export class HubDashboardComponent implements OnInit, OnDestroy {
  loading = false;
  dashboardStats: DashboardStats | null = null;
  recentActivity: RecentActivity[] = [];
  topTenants: Tenant[] = [];

  private destroy$ = new Subject<void>();

  constructor(private hubDataService: HubDataService) {}

  ngOnInit(): void {
    this.loadDashboardData();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadDashboardData(): void {
    this.loading = true;
    
    // Load dashboard statistics
    this.hubDataService.getDashboardStats()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (stats) => {
          this.dashboardStats = stats;
          this.recentActivity = stats.recentActivity;
          this.loading = false;
        },
        error: (error) => {
          console.error('Error loading dashboard stats:', error);
          this.loading = false;
        }
      });

    // Load top tenants
    this.hubDataService.getTenants({ limit: 3 })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.topTenants = response.tenants;
        },
        error: (error) => {
          console.error('Error loading tenants:', error);
        }
      });
  }

  getActivityIcon(type: string): string {
    switch (type) {
      case 'user_login':
        return 'fas fa-sign-in-alt text-hub-600';
      case 'tenant_registration':
        return 'fas fa-building text-green-600';
      case 'api_call':
        return 'fas fa-exchange-alt text-blue-600';
      case 'user_created':
        return 'fas fa-user-plus text-purple-600';
      case 'system_maintenance':
        return 'fas fa-tools text-yellow-600';
      case 'backup_completed':
        return 'fas fa-database text-green-600';
      case 'security_alert':
        return 'fas fa-shield-alt text-red-600';
      default:
        return 'fas fa-info-circle text-gray-600';
    }
  }

  getActivityIconBg(type: string): string {
    switch (type) {
      case 'user_login':
        return 'bg-hub-100';
      case 'tenant_registration':
        return 'bg-green-100';
      case 'api_call':
        return 'bg-blue-100';
      case 'user_created':
        return 'bg-purple-100';
      case 'system_maintenance':
        return 'bg-yellow-100';
      case 'backup_completed':
        return 'bg-green-100';
      case 'security_alert':
        return 'bg-red-100';
      default:
        return 'bg-gray-100';
    }
  }

  getTenantStatusClass(status: string): string {
    switch (status) {
      case 'ACTIVE':
        return 'bg-green-100 text-green-800';
      case 'PENDING':
        return 'bg-yellow-100 text-yellow-800';
      case 'SUSPENDED':
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  }

  formatTimestamp(timestamp: string): string {
    const date = new Date(timestamp);
    const now = new Date();
    const diffInMinutes = Math.floor((now.getTime() - date.getTime()) / (1000 * 60));
    
    if (diffInMinutes < 1) {
      return 'Just now';
    } else if (diffInMinutes < 60) {
      return `${diffInMinutes} minute${diffInMinutes > 1 ? 's' : ''} ago`;
    } else if (diffInMinutes < 1440) {
      const hours = Math.floor(diffInMinutes / 60);
      return `${hours} hour${hours > 1 ? 's' : ''} ago`;
    } else {
      const days = Math.floor(diffInMinutes / 1440);
      return `${days} day${days > 1 ? 's' : ''} ago`;
    }
  }
}
