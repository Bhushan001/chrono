import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-console-mapping',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './console-mapping.component.html',
  styleUrls: ['./console-mapping.component.scss']
})
export class ConsoleMappingComponent implements OnInit {
  mappings = [
    {
      id: 1,
      name: 'LOS to Strategy One',
      description: 'Standard mapping for loan origination systems',
      status: 'active',
      lastModified: '2024-01-15 10:30',
      version: 'v2.1'
    },
    {
      id: 2,
      name: 'Custom Field Mapping',
      description: 'Custom field mappings for specific requirements',
      status: 'draft',
      lastModified: '2024-01-14 15:20',
      version: 'v1.3'
    }
  ];

  constructor() { }

  ngOnInit(): void {
    // Initialize mapping data
  }

  getStatusBadgeClasses(status: string): string {
    switch (status) {
      case 'active':
        return 'console-badge-success';
      case 'draft':
        return 'console-badge-warning';
      case 'inactive':
        return 'console-badge-gray';
      default:
        return 'console-badge-gray';
    }
  }
}
