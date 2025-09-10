import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

interface WorkflowOrchestration {
  id: string;
  name: string;
  description: string;
  status: 'running' | 'paused' | 'completed' | 'failed';
  schedule: string;
  lastRun: string;
  nextRun: string;
  steps: number;
  successRate: number;
}

interface OrchestrationStep {
  id: string;
  name: string;
  type: 'etl' | 'mapping' | 'validation' | 'notification';
  status: 'pending' | 'running' | 'completed' | 'failed' | 'skipped';
  duration: string;
  dependencies: string[];
}

@Component({
  selector: 'app-workspace-orchestration',
  templateUrl: './workspace-orchestration.component.html',
  styleUrls: ['./workspace-orchestration.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceOrchestrationComponent implements OnInit {
  orchestrations: WorkflowOrchestration[] = [];
  selectedOrchestration: WorkflowOrchestration | null = null;
  orchestrationSteps: OrchestrationStep[] = [];

  ngOnInit(): void {
    this.initializeMockData();
  }

  private initializeMockData(): void {
    // Mock workflow orchestrations
    this.orchestrations = [
      {
        id: '1',
        name: 'Daily Data Pipeline',
        description: 'Complete daily data processing and validation workflow',
        status: 'running',
        schedule: 'Daily at 2:00 AM',
        lastRun: 'Today 2:00 AM',
        nextRun: 'Tomorrow 2:00 AM',
        steps: 8,
        successRate: 95.5
      },
      {
        id: '2',
        name: 'Weekly Analytics Refresh',
        description: 'Generate weekly analytics reports and dashboards',
        status: 'completed',
        schedule: 'Weekly on Sunday 6:00 AM',
        lastRun: 'Yesterday 6:00 AM',
        nextRun: 'Next Sunday 6:00 AM',
        steps: 12,
        successRate: 98.2
      },
      {
        id: '3',
        name: 'Real-time Data Sync',
        description: 'Continuous synchronization of real-time data streams',
        status: 'paused',
        schedule: 'Continuous',
        lastRun: '2 hours ago',
        nextRun: 'Manual start required',
        steps: 5,
        successRate: 99.1
      },
      {
        id: '4',
        name: 'Monthly Data Archive',
        description: 'Archive and compress monthly data for long-term storage',
        status: 'failed',
        schedule: 'Monthly on 1st at 11:00 PM',
        lastRun: '3 days ago',
        nextRun: 'Next month 1st at 11:00 PM',
        steps: 6,
        successRate: 87.3
      }
    ];

    // Mock orchestration steps for selected workflow
    this.orchestrationSteps = [
      {
        id: '1',
        name: 'Data Extraction',
        type: 'etl',
        status: 'completed',
        duration: '5m 23s',
        dependencies: []
      },
      {
        id: '2',
        name: 'Data Validation',
        type: 'validation',
        status: 'completed',
        duration: '2m 15s',
        dependencies: ['1']
      },
      {
        id: '3',
        name: 'Customer Data Mapping',
        type: 'mapping',
        status: 'completed',
        duration: '3m 42s',
        dependencies: ['2']
      },
      {
        id: '4',
        name: 'Product Data Mapping',
        type: 'mapping',
        status: 'running',
        duration: '1m 30s',
        dependencies: ['2']
      },
      {
        id: '5',
        name: 'Data Transformation',
        type: 'etl',
        status: 'pending',
        duration: '0s',
        dependencies: ['3', '4']
      },
      {
        id: '6',
        name: 'Data Loading',
        type: 'etl',
        status: 'pending',
        duration: '0s',
        dependencies: ['5']
      },
      {
        id: '7',
        name: 'Quality Checks',
        type: 'validation',
        status: 'pending',
        duration: '0s',
        dependencies: ['6']
      },
      {
        id: '8',
        name: 'Completion Notification',
        type: 'notification',
        status: 'pending',
        duration: '0s',
        dependencies: ['7']
      }
    ];
  }

  selectOrchestration(orchestration: WorkflowOrchestration): void {
    this.selectedOrchestration = orchestration;
    // In a real application, you would fetch the steps for the selected orchestration
  }

  getStatusClasses(status: string): string {
    const baseClasses = 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium';
    const statusClasses = {
      running: 'bg-blue-100 text-blue-800',
      paused: 'bg-yellow-100 text-yellow-800',
      completed: 'bg-green-100 text-green-800',
      failed: 'bg-red-100 text-red-800'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getStepStatusClasses(status: string): string {
    const baseClasses = 'flex items-center justify-center w-8 h-8 rounded-full text-sm font-medium';
    const statusClasses = {
      pending: 'bg-gray-100 text-gray-600',
      running: 'bg-blue-100 text-blue-600',
      completed: 'bg-green-100 text-green-600',
      failed: 'bg-red-100 text-red-600',
      skipped: 'bg-yellow-100 text-yellow-600'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getStepStatusIcon(status: string): string {
    const icons = {
      pending: 'fas fa-clock',
      running: 'fas fa-spinner fa-spin',
      completed: 'fas fa-check',
      failed: 'fas fa-times',
      skipped: 'fas fa-forward'
    };
    return icons[status as keyof typeof icons];
  }

  getStepTypeClasses(type: string): string {
    const baseClasses = 'inline-flex items-center px-2 py-1 rounded text-xs font-medium';
    const typeClasses = {
      etl: 'bg-purple-100 text-purple-800',
      mapping: 'bg-blue-100 text-blue-800',
      validation: 'bg-green-100 text-green-800',
      notification: 'bg-orange-100 text-orange-800'
    };
    return `${baseClasses} ${typeClasses[type as keyof typeof typeClasses]}`;
  }

  getSuccessRateClasses(successRate: number): string {
    if (successRate >= 95) return 'text-green-600';
    if (successRate >= 85) return 'text-yellow-600';
    return 'text-red-600';
  }

  startOrchestration(orchestration: WorkflowOrchestration): void {
    // In a real application, this would start the orchestration
    console.log('Starting orchestration:', orchestration.name);
  }

  pauseOrchestration(orchestration: WorkflowOrchestration): void {
    // In a real application, this would pause the orchestration
    console.log('Pausing orchestration:', orchestration.name);
  }

  stopOrchestration(orchestration: WorkflowOrchestration): void {
    // In a real application, this would stop the orchestration
    console.log('Stopping orchestration:', orchestration.name);
  }

  retryOrchestration(orchestration: WorkflowOrchestration): void {
    // In a real application, this would retry the failed orchestration
    console.log('Retrying orchestration:', orchestration.name);
  }
}
