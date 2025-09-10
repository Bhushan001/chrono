import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

interface AnalyticsMetric {
  title: string;
  value: string;
  trend: string;
  trendType: 'up' | 'down' | 'stable';
  icon: string;
  color: string;
}

interface ChartData {
  label: string;
  value: number;
  color: string;
}

@Component({
  selector: 'app-workspace-analytics',
  templateUrl: './workspace-analytics.component.html',
  styleUrls: ['./workspace-analytics.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceAnalyticsComponent implements OnInit {
  metrics: AnalyticsMetric[] = [];
  processingData: ChartData[] = [];
  workflowData: ChartData[] = [];

  ngOnInit(): void {
    this.initializeMockData();
  }

  private initializeMockData(): void {
    // Mock metrics data
    this.metrics = [
      {
        title: 'Total Data Processed',
        value: '15.2 TB',
        trend: '+23%',
        trendType: 'up',
        icon: 'fas fa-database',
        color: 'purple'
      },
      {
        title: 'Average Processing Time',
        value: '3.4 min',
        trend: '-12%',
        trendType: 'down',
        icon: 'fas fa-clock',
        color: 'blue'
      },
      {
        title: 'Success Rate',
        value: '99.2%',
        trend: '+0.8%',
        trendType: 'up',
        icon: 'fas fa-check-circle',
        color: 'green'
      },
      {
        title: 'Active Workflows',
        value: '47',
        trend: '+5',
        trendType: 'up',
        icon: 'fas fa-cogs',
        color: 'orange'
      }
    ];

    // Mock processing data
    this.processingData = [
      { label: 'Data Extraction', value: 35, color: 'purple' },
      { label: 'Data Transformation', value: 28, color: 'blue' },
      { label: 'Data Loading', value: 22, color: 'green' },
      { label: 'Quality Checks', value: 15, color: 'orange' }
    ];

    // Mock workflow data
    this.workflowData = [
      { label: 'Completed', value: 85, color: 'green' },
      { label: 'In Progress', value: 12, color: 'blue' },
      { label: 'Failed', value: 3, color: 'red' }
    ];
  }

  getMetricIconClasses(metric: AnalyticsMetric): string {
    const baseClasses = 'w-12 h-12 rounded-lg flex items-center justify-center text-lg';
    const colorClasses = {
      purple: 'bg-purple-100 text-purple-600',
      blue: 'bg-blue-100 text-blue-600',
      green: 'bg-green-100 text-green-600',
      orange: 'bg-orange-100 text-orange-600'
    };
    return `${baseClasses} ${colorClasses[metric.color as keyof typeof colorClasses]}`;
  }

  getTrendClasses(trendType: string): string {
    const baseClasses = 'text-sm font-medium flex items-center';
    const typeClasses = {
      up: 'text-green-600',
      down: 'text-red-600',
      stable: 'text-gray-600'
    };
    return `${baseClasses} ${typeClasses[trendType as keyof typeof typeClasses]}`;
  }

  getTrendIcon(trendType: string): string {
    const icons = {
      up: 'fas fa-arrow-up',
      down: 'fas fa-arrow-down',
      stable: 'fas fa-minus'
    };
    return icons[trendType as keyof typeof icons];
  }

  getChartBarHeight(value: number): string {
    return `${value}%`;
  }

  getChartBarColor(color: string): string {
    const colors = {
      purple: 'bg-purple-500',
      blue: 'bg-blue-500',
      green: 'bg-green-500',
      orange: 'bg-orange-500',
      red: 'bg-red-500'
    };
    return colors[color as keyof typeof colors] || 'bg-gray-500';
  }
}
