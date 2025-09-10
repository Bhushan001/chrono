import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-console-workflows',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './console-workflows.component.html',
  styleUrls: ['./console-workflows.component.scss']
})
export class ConsoleWorkflowsComponent implements OnInit {
  workflows = [
    {
      id: 1,
      name: 'Loan Processing Workflow',
      description: 'Standard workflow for processing loan applications',
      status: 'active',
      steps: 5,
      lastRun: '2024-01-15 10:30'
    },
    {
      id: 2,
      name: 'Data Validation Workflow',
      description: 'Validates incoming data before processing',
      status: 'active',
      steps: 3,
      lastRun: '2024-01-15 09:15'
    }
  ];

  constructor() { }

  ngOnInit(): void {
    // Initialize workflow data
  }

  getStatusBadgeClasses(status: string): string {
    return status === 'active' 
      ? 'console-badge-success' 
      : 'console-badge-gray';
  }
}
