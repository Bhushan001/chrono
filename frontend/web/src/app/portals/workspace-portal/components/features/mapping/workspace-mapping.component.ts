import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

interface DataMapping {
  id: string;
  name: string;
  description: string;
  sourceSystem: string;
  targetSystem: string;
  status: 'active' | 'inactive' | 'draft';
  lastModified: string;
  fieldCount: number;
}

interface MappingField {
  id: string;
  sourceField: string;
  targetField: string;
  transformation: string;
  dataType: string;
  required: boolean;
  status: 'mapped' | 'unmapped' | 'error';
}

@Component({
  selector: 'app-workspace-mapping',
  templateUrl: './workspace-mapping.component.html',
  styleUrls: ['./workspace-mapping.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class WorkspaceMappingComponent implements OnInit {
  dataMappings: DataMapping[] = [];
  selectedMapping: DataMapping | null = null;
  mappingFields: MappingField[] = [];

  ngOnInit(): void {
    this.initializeMockData();
  }

  private initializeMockData(): void {
    // Mock data mappings
    this.dataMappings = [
      {
        id: '1',
        name: 'Customer Data Mapping',
        description: 'Map customer data from CRM to data warehouse',
        sourceSystem: 'Salesforce CRM',
        targetSystem: 'Data Warehouse',
        status: 'active',
        lastModified: '2 hours ago',
        fieldCount: 24
      },
      {
        id: '2',
        name: 'Product Catalog Sync',
        description: 'Synchronize product information across systems',
        sourceSystem: 'Product Management',
        targetSystem: 'E-commerce Platform',
        status: 'active',
        lastModified: '1 day ago',
        fieldCount: 18
      },
      {
        id: '3',
        name: 'Financial Transactions',
        description: 'Map financial transaction data for reporting',
        sourceSystem: 'Core Banking',
        targetSystem: 'Analytics Platform',
        status: 'draft',
        lastModified: '3 days ago',
        fieldCount: 12
      },
      {
        id: '4',
        name: 'User Profile Mapping',
        description: 'Map user profile data between applications',
        sourceSystem: 'Identity Provider',
        targetSystem: 'User Management',
        status: 'inactive',
        lastModified: '1 week ago',
        fieldCount: 8
      }
    ];

    // Mock mapping fields for selected mapping
    this.mappingFields = [
      {
        id: '1',
        sourceField: 'customer_id',
        targetField: 'client_id',
        transformation: 'Direct',
        dataType: 'string',
        required: true,
        status: 'mapped'
      },
      {
        id: '2',
        sourceField: 'first_name',
        targetField: 'given_name',
        transformation: 'Direct',
        dataType: 'string',
        required: true,
        status: 'mapped'
      },
      {
        id: '3',
        sourceField: 'last_name',
        targetField: 'family_name',
        transformation: 'Direct',
        dataType: 'string',
        required: true,
        status: 'mapped'
      },
      {
        id: '4',
        sourceField: 'email_address',
        targetField: 'email',
        transformation: 'Lowercase',
        dataType: 'string',
        required: true,
        status: 'mapped'
      },
      {
        id: '5',
        sourceField: 'phone_number',
        targetField: 'contact_phone',
        transformation: 'Format Phone',
        dataType: 'string',
        required: false,
        status: 'mapped'
      },
      {
        id: '6',
        sourceField: 'birth_date',
        targetField: 'date_of_birth',
        transformation: 'Date Format',
        dataType: 'date',
        required: false,
        status: 'error'
      },
      {
        id: '7',
        sourceField: 'company_name',
        targetField: '',
        transformation: '',
        dataType: 'string',
        required: false,
        status: 'unmapped'
      }
    ];
  }

  selectMapping(mapping: DataMapping): void {
    this.selectedMapping = mapping;
    // In a real application, you would fetch the fields for the selected mapping
  }

  getStatusClasses(status: string): string {
    const baseClasses = 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium';
    const statusClasses = {
      active: 'bg-green-100 text-green-800',
      inactive: 'bg-gray-100 text-gray-800',
      draft: 'bg-yellow-100 text-yellow-800'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getFieldStatusClasses(status: string): string {
    const baseClasses = 'inline-flex items-center px-2 py-1 rounded text-xs font-medium';
    const statusClasses = {
      mapped: 'bg-green-100 text-green-800',
      unmapped: 'bg-gray-100 text-gray-800',
      error: 'bg-red-100 text-red-800'
    };
    return `${baseClasses} ${statusClasses[status as keyof typeof statusClasses]}`;
  }

  getDataTypeClasses(dataType: string): string {
    const baseClasses = 'inline-flex items-center px-2 py-1 rounded text-xs font-medium';
    const typeClasses = {
      string: 'bg-blue-100 text-blue-800',
      number: 'bg-purple-100 text-purple-800',
      date: 'bg-orange-100 text-orange-800',
      boolean: 'bg-green-100 text-green-800'
    };
    return `${baseClasses} ${typeClasses[dataType as keyof typeof typeClasses]}`;
  }

  createMapping(): void {
    // In a real application, this would open a modal or navigate to create mapping
    console.log('Creating new data mapping');
  }

  editMapping(mapping: DataMapping): void {
    // In a real application, this would open the mapping editor
    console.log('Editing mapping:', mapping.name);
  }

  deleteMapping(mapping: DataMapping): void {
    // In a real application, this would show a confirmation dialog
    console.log('Deleting mapping:', mapping.name);
  }

  testMapping(mapping: DataMapping): void {
    // In a real application, this would test the mapping configuration
    console.log('Testing mapping:', mapping.name);
  }
}
