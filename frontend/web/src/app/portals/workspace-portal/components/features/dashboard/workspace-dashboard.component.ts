import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

interface DashboardStat {
  title: string;
  value: string;
  change: string;
  changeType: 'positive' | 'negative' | 'neutral';
  icon: string;
  color: string;
}

interface RecentActivity {
  id: string;
  type: string;
  message: string;
  timestamp: string;
  status: 'success' | 'warning' | 'error' | 'info';
}

interface QuickAction {
  title: string;
  description: string;
  icon: string;
  route: string;
  color: string;
}

@Component({
  selector: 'app-workspace-dashboard',
  templateUrl: './workspace-dashboard.component.html',
  styleUrls: ['./workspace-dashboard.component.scss'],
  standalone: true,
  imports: [CommonModule, RouterModule]
})
export class WorkspaceDashboardComponent implements OnInit {
  stats: DashboardStat[] = [];
  recentActivities: RecentActivity[] = [];
  quickActions: QuickAction[] = [];

  ngOnInit(): void {
    this.initializeMockData();
  }

  private initializeMockData(): void {
    // Mock stats data
    this.stats = [
      {
        title: 'Active Workflows',
        value: '24',
        change: '+12%',
        changeType: 'positive',
        icon: 'fas fa-cogs',
        color: 'purple'
      },
      {
        title: 'Data Processed',
        value: '2.4TB',
        change: '+8%',
        changeType: 'positive',
        icon: 'fas fa-database',
        color: 'blue'
      },
      {
        title: 'Success Rate',
        value: '98.5%',
        change: '+2.1%',
        changeType: 'positive',
        icon: 'fas fa-chart-line',
        color: 'green'
      },
      {
        title: 'Processing Time',
        value: '4.2min',
        change: '-15%',
        changeType: 'positive',
        icon: 'fas fa-clock',
        color: 'orange'
      }
    ];

    // Mock recent activities
    this.recentActivities = [
      {
        id: '1',
        type: 'workflow',
        message: 'Data transformation workflow completed successfully',
        timestamp: '2 minutes ago',
        status: 'success'
      },
      {
        id: '2',
        type: 'mapping',
        message: 'New data mapping configuration created',
        timestamp: '15 minutes ago',
        status: 'info'
      },
      {
        id: '3',
        type: 'etl',
        message: 'ETL process started for batch processing',
        timestamp: '1 hour ago',
        status: 'info'
      },
      {
        id: '4',
        type: 'orchestration',
        message: 'Workflow orchestration scheduled for tomorrow',
        timestamp: '2 hours ago',
        status: 'info'
      }
    ];

    // Mock quick actions
    this.quickActions = [
      {
        title: 'Create Workflow',
        description: 'Set up a new data processing workflow',
        icon: 'fas fa-plus-circle',
        route: '/workspace/workflows',
        color: 'purple'
      },
      {
        title: 'Data Mapping',
        description: 'Configure data field mappings',
        icon: 'fas fa-sitemap',
        route: '/workspace/mapping',
        color: 'blue'
      },
      {
        title: 'ETL Process',
        description: 'Start extract, transform, load process',
        icon: 'fas fa-exchange-alt',
        route: '/workspace/etl',
        color: 'green'
      },
      {
        title: 'Analytics',
        description: 'View processing analytics and reports',
        icon: 'fas fa-chart-bar',
        route: '/workspace/analytics',
        color: 'orange'
      }
    ];
  }

  getStatIconClasses(stat: DashboardStat): string {
    const baseClasses = 'w-8 h-8 rounded-full flex items-center justify-center text-sm';
    const colorClasses = {
      purple: 'bg-purple-100 text-purple-600',
      blue: 'bg-blue-100 text-blue-600',
      green: 'bg-green-100 text-green-600',
      orange: 'bg-orange-100 text-orange-600'
    };
    return `${baseClasses} ${colorClasses[stat.color as keyof typeof colorClasses]}`;
  }

  getChangeClasses(changeType: string): string {
    const baseClasses = 'text-xs font-medium';
    const typeClasses = {
      positive: 'text-green-600',
      negative: 'text-red-600',
      neutral: 'text-gray-600'
    };
    return `${baseClasses} ${typeClasses[changeType as keyof typeof typeClasses]}`;
  }

  getActivityIconClasses(activity: RecentActivity): string {
    const baseClasses = 'w-8 h-8 rounded-full flex items-center justify-center text-sm';
    const statusClasses = {
      success: 'bg-green-100 text-green-600',
      warning: 'bg-yellow-100 text-yellow-600',
      error: 'bg-red-100 text-red-600',
      info: 'bg-blue-100 text-blue-600'
    };
    return `${baseClasses} ${statusClasses[activity.status]}`;
  }

  getQuickActionClasses(action: QuickAction): string {
    const baseClasses = 'p-6 rounded-lg border-2 border-dashed transition-all duration-200 hover:border-solid hover:shadow-md';
    const colorClasses = {
      purple: 'border-purple-200 hover:border-purple-300 hover:bg-purple-50',
      blue: 'border-blue-200 hover:border-blue-300 hover:bg-blue-50',
      green: 'border-green-200 hover:border-green-300 hover:bg-green-50',
      orange: 'border-orange-200 hover:border-orange-300 hover:bg-orange-50'
    };
    return `${baseClasses} ${colorClasses[action.color as keyof typeof colorClasses]}`;
  }
}
