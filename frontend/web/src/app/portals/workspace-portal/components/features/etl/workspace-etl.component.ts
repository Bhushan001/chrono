import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

interface ETLProcess {
  id: string;
  name: string;
  description: string;
  status: 'running' | 'completed' | 'failed' | 'scheduled';
  progress: number;
  lastRun: string;
  nextRun: string;
  recordsProcessed: number;
}

interface ETLStep {
  name: string;
  status: 'pending' | 'running' | 'completed' | 'failed';
  duration: string;
  records: number;
}

@Component({
  selector: 'app-workspace-etl',
  templateUrl: './workspace-etl.component.html',
  styleUrls: ['./workspace-etl.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceEtlComponent implements OnInit {
  etlProcesses: ETLProcess[] = [];
  selectedProcess: ETLProcess | null = null;
  etlSteps: ETLStep[] = [];

  ngOnInit(): void {
    this.initializeMockData();
  }

  private initializeMockData(): void {
    // Mock ETL processes
    this.etlProcesses = [
      {
        id: '1',
        name: 'Customer Data Import',
        description: 'Daily import of customer data from CRM system',
        status: 'running',
        progress: 65,
        lastRun: '2 hours ago',
        nextRun: 'Tomorrow 2:00 AM',
        recordsProcessed: 15420
      },
      {
        id: '2',
        name: 'Financial Transactions',
        description: 'Process financial transaction data',
        status: 'completed',
        progress: 100,
        lastRun: '1 hour ago',
        nextRun: 'Tomorrow 3:00 AM',
        recordsProcessed: 8930
      },
      {
        id: '3',
        name: 'Product Catalog Sync',
        description: 'Synchronize product catalog with external systems',
        status: 'scheduled',
        progress: 0,
        lastRun: 'Yesterday 11:00 PM',
        nextRun: 'Today 6:00 PM',
        recordsProcessed: 0
      },
      {
        id: '4',
        name: 'Analytics Data Pipeline',
        description: 'Process analytics data for reporting',
        status: 'failed',
        progress: 30,
        lastRun: '3 hours ago',
        nextRun: 'Today 4:00 PM',
        recordsProcessed: 5420
      }
    ];

    // Mock ETL steps for selected process
    this.etlSteps = [
      {
        name: 'Data Extraction',
        status: 'completed',
        duration: '2m 15s',
        records: 15420
      },
      {
        name: 'Data Validation',
        status: 'completed',
        duration: '1m 30s',
        records: 15420
      },
      {
        name: 'Data Transformation',
        status: 'running',
        duration: '3m 45s',
        records: 10020
      },
      {
        name: 'Data Loading',
        status: 'pending',
        duration: '0s',
        records: 0
      }
    ];
  }

  selectProcess(process: ETLProcess): void {
    this.selectedProcess = process;
    // In a real application, you would fetch the steps for the selected process
  }

  getStatusClasses(status: string): string {
    const baseClasses = 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium';
    const statusClasses = {
      running: 'bg-blue-100 text-blue-800',
      completed: 'bg-green-100 text-green-800',
      failed: 'bg-red-100 text-red-800',
      scheduled: 'bg-yellow-100 text-yellow-800'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getStepStatusClasses(status: string): string {
    const baseClasses = 'flex items-center justify-center w-6 h-6 rounded-full text-xs font-medium';
    const statusClasses = {
      pending: 'bg-gray-100 text-gray-600',
      running: 'bg-blue-100 text-blue-600',
      completed: 'bg-green-100 text-green-600',
      failed: 'bg-red-100 text-red-600'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getStepStatusIcon(status: string): string {
    const icons = {
      pending: 'fas fa-clock',
      running: 'fas fa-spinner fa-spin',
      completed: 'fas fa-check',
      failed: 'fas fa-times'
    };
    return icons[status as keyof typeof icons];
  }

  getProgressBarColor(status: string): string {
    const colors = {
      running: 'bg-blue-500',
      completed: 'bg-green-500',
      failed: 'bg-red-500',
      scheduled: 'bg-yellow-500'
    };
    return colors[status as keyof typeof colors] || 'bg-gray-500';
  }

  startProcess(process: ETLProcess): void {
    // In a real application, this would trigger the ETL process
    console.log('Starting ETL process:', process.name);
  }

  stopProcess(process: ETLProcess): void {
    // In a real application, this would stop the ETL process
    console.log('Stopping ETL process:', process.name);
  }

  retryProcess(process: ETLProcess): void {
    // In a real application, this would retry the failed ETL process
    console.log('Retrying ETL process:', process.name);
  }
}
