import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-console-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './console-dashboard.component.html',
  styleUrls: ['./console-dashboard.component.scss']
})
export class ConsoleDashboardComponent implements OnInit {
  stats = [
    {
      title: 'Total Users',
      value: '24',
      change: '+12%',
      changeType: 'positive',
      icon: 'fas fa-users',
      color: 'blue'
    },
    {
      title: 'Active Workflows',
      value: '8',
      change: '+3',
      changeType: 'positive',
      icon: 'fas fa-cogs',
      color: 'green'
    },
    {
      title: 'Data Mappings',
      value: '15',
      change: '+2',
      changeType: 'positive',
      icon: 'fas fa-sitemap',
      color: 'purple'
    },
    {
      title: 'Processing Time',
      value: '2.4s',
      change: '-0.3s',
      changeType: 'positive',
      icon: 'fas fa-clock',
      color: 'orange'
    }
  ];

  recentActivities = [
    {
      type: 'user',
      message: 'New user John Doe added to tenant',
      time: '5 minutes ago',
      icon: 'fas fa-user-plus',
      color: 'green'
    },
    {
      type: 'workflow',
      message: 'Workflow "Loan Processing" configuration updated',
      time: '1 hour ago',
      icon: 'fas fa-cog',
      color: 'blue'
    },
    {
      type: 'mapping',
      message: 'Data mapping "LOS to Strategy One" modified',
      time: '2 hours ago',
      icon: 'fas fa-sitemap',
      color: 'purple'
    },
    {
      type: 'system',
      message: 'System maintenance completed successfully',
      time: '3 hours ago',
      icon: 'fas fa-tools',
      color: 'orange'
    }
  ];

  quickActions = [
    {
      title: 'Add User',
      description: 'Add a new user to your tenant',
      icon: 'fas fa-user-plus',
      color: 'blue',
      route: '/console/users'
    },
    {
      title: 'Configure Mapping',
      description: 'Set up data mapping configurations',
      icon: 'fas fa-sitemap',
      color: 'green',
      route: '/console/mapping'
    },
    {
      title: 'Manage Workflows',
      description: 'Configure workflow settings',
      icon: 'fas fa-cogs',
      color: 'purple',
      route: '/console/workflows'
    },
    {
      title: 'Tenant Settings',
      description: 'Update tenant-specific settings',
      icon: 'fas fa-cog',
      color: 'orange',
      route: '/console/settings'
    }
  ];

  constructor() { }

  ngOnInit(): void {
    // Initialize dashboard data
  }

  getStatCardClasses(stat: any): string {
    const classes = ['console-card', 'console-card-body', 'p-6'];
    
    if (stat.color) {
      classes.push(`border-l-4 border-${stat.color}-500`);
    }
    
    return classes.join(' ');
  }

  getStatIconClasses(stat: any): string {
    const classes = ['text-2xl'];
    
    if (stat.color) {
      classes.push(`text-${stat.color}-500`);
    }
    
    return classes.join(' ');
  }

  getChangeClasses(changeType: string): string {
    return changeType === 'positive' 
      ? 'text-green-600 bg-green-100' 
      : 'text-red-600 bg-red-100';
  }

  getActivityIconClasses(activity: any): string {
    const classes = ['w-8 h-8 rounded-full flex items-center justify-center text-sm'];
    
    if (activity.color) {
      classes.push(`bg-${activity.color}-100 text-${activity.color}-600`);
    }
    
    return classes.join(' ');
  }

  getActionCardClasses(action: any): string {
    const classes = ['console-card', 'console-card-body', 'p-6', 'cursor-pointer', 'hover:shadow-md', 'transition-shadow'];
    
    if (action.color) {
      classes.push(`border-l-4 border-${action.color}-500`);
    }
    
    return classes.join(' ');
  }

  getActionIconClasses(action: any): string {
    const classes = ['text-2xl', 'mb-3'];
    
    if (action.color) {
      classes.push(`text-${action.color}-500`);
    }
    
    return classes.join(' ');
  }
}
