import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hub-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="hub-dashboard p-6">
      <!-- Page Header -->
      <div class="page-header mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-2">Hub Dashboard</h1>
        <p class="text-gray-600">Platform administration overview and system monitoring</p>
      </div>

      <!-- Statistics Cards -->
      <div class="stats-grid grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="stat-card bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">Total Tenants</p>
              <p class="text-3xl font-bold text-gray-900">24</p>
              <p class="text-sm text-green-600 flex items-center mt-1">
                <i class="fas fa-arrow-up mr-1"></i>
                22 active
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-building text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="stat-card bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">Total Users</p>
              <p class="text-3xl font-bold text-gray-900">156</p>
              <p class="text-sm text-green-600 flex items-center mt-1">
                <i class="fas fa-arrow-up mr-1"></i>
                142 active
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-users text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="stat-card bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">Data Mappings</p>
              <p class="text-3xl font-bold text-gray-900">89</p>
              <p class="text-sm text-green-600 flex items-center mt-1">
                <i class="fas fa-check mr-1"></i>
                76 completed
              </p>
            </div>
            <div class="w-12 h-12 bg-hub-100 rounded-lg flex items-center justify-center">
              <i class="fas fa-sitemap text-hub-600 text-xl"></i>
            </div>
          </div>
        </div>

        <div class="stat-card bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-600">System Uptime</p>
              <p class="text-3xl font-bold text-gray-900">99.9%</p>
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
            <div class="space-y-4">
              <div class="activity-item flex items-start space-x-3">
                <div class="w-8 h-8 bg-hub-100 rounded-full flex items-center justify-center flex-shrink-0">
                  <i class="fas fa-sign-in-alt text-hub-600 text-sm"></i>
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-gray-900">User Login</p>
                  <p class="text-sm text-gray-600">John Smith logged in from Acme Corporation</p>
                  <p class="text-xs text-gray-500 mt-1">2 minutes ago</p>
                </div>
              </div>

              <div class="activity-item flex items-start space-x-3">
                <div class="w-8 h-8 bg-green-100 rounded-full flex items-center justify-center flex-shrink-0">
                  <i class="fas fa-building text-green-600 text-sm"></i>
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-gray-900">New Tenant</p>
                  <p class="text-sm text-gray-600">Manufacturing Co tenant was created</p>
                  <p class="text-xs text-gray-500 mt-1">1 hour ago</p>
                </div>
              </div>

              <div class="activity-item flex items-start space-x-3">
                <div class="w-8 h-8 bg-yellow-100 rounded-full flex items-center justify-center flex-shrink-0">
                  <i class="fas fa-exclamation-triangle text-yellow-600 text-sm"></i>
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-gray-900">System Alert</p>
                  <p class="text-sm text-gray-600">High memory usage detected on server-01</p>
                  <p class="text-xs text-gray-500 mt-1">3 hours ago</p>
                </div>
              </div>
            </div>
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
            <div class="space-y-4">
              <div class="tenant-item flex items-center justify-between">
                <div class="flex items-center space-x-3">
                  <div class="w-10 h-10 bg-hub-100 rounded-lg flex items-center justify-center">
                    <i class="fas fa-building text-hub-600"></i>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-900">Global Finance Ltd</p>
                    <p class="text-xs text-gray-500">45 users</p>
                  </div>
                </div>
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Active
                </span>
              </div>

              <div class="tenant-item flex items-center justify-between">
                <div class="flex items-center space-x-3">
                  <div class="w-10 h-10 bg-hub-100 rounded-lg flex items-center justify-center">
                    <i class="fas fa-building text-hub-600"></i>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-900">Acme Corporation</p>
                    <p class="text-xs text-gray-500">25 users</p>
                  </div>
                </div>
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Active
                </span>
              </div>

              <div class="tenant-item flex items-center justify-between">
                <div class="flex items-center space-x-3">
                  <div class="w-10 h-10 bg-hub-100 rounded-lg flex items-center justify-center">
                    <i class="fas fa-building text-hub-600"></i>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-900">TechStart Inc</p>
                    <p class="text-xs text-gray-500">8 users</p>
                  </div>
                </div>
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Active
                </span>
              </div>
            </div>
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
export class HubDashboardComponent implements OnInit {
  loading = false;

  ngOnInit(): void {
    // Initialize dashboard data
    this.loadDashboardData();
  }

  private loadDashboardData(): void {
    this.loading = true;
    
    // Simulate API call
    setTimeout(() => {
      this.loading = false;
    }, 1000);
  }
}
