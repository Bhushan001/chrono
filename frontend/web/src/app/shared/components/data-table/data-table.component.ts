import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

export interface Column {
  key: string;
  label: string;
  type?: 'text' | 'number' | 'date' | 'boolean' | 'badge' | 'actions' | 'custom';
  sortable?: boolean;
  filterable?: boolean;
  width?: string;
  align?: 'left' | 'center' | 'right';
  render?: (value: any, row: any) => string;
  customComponent?: any;
}

export interface PaginationConfig {
  page: number;
  limit: number;
  total: number;
  totalPages: number;
  showSizeChanger?: boolean;
  pageSizeOptions?: number[];
}

export interface SortConfig {
  field: string;
  direction: 'asc' | 'desc';
}

export interface FilterConfig {
  field: string;
  value: any;
  operator?: 'eq' | 'ne' | 'gt' | 'gte' | 'lt' | 'lte' | 'like' | 'in' | 'nin';
}

@Component({
  selector: 'app-data-table',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="data-table-container bg-white rounded-lg shadow-sm border border-gray-200">
      <!-- Header -->
      <div class="data-table-header p-4 border-b border-gray-200" *ngIf="showHeader">
        <div class="flex items-center justify-between">
          <div class="flex items-center space-x-4">
            <h3 class="text-lg font-semibold text-gray-900" *ngIf="title">{{ title }}</h3>
            <span class="text-sm text-gray-500" *ngIf="showTotal">
              Total: {{ pagination?.total || data.length }} items
            </span>
          </div>
          <div class="flex items-center space-x-2">
            <!-- Search -->
            <div class="relative" *ngIf="searchable">
              <input
                type="text"
                [(ngModel)]="searchTerm"
                (ngModelChange)="onSearch()"
                placeholder="Search..."
                class="pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm"
              />
              <i class="fas fa-search absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 text-sm"></i>
            </div>
            <!-- Refresh -->
            <button
              (click)="onRefresh()"
              class="p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded-lg transition-colors"
              title="Refresh"
            >
              <i class="fas fa-sync-alt text-sm"></i>
            </button>
          </div>
        </div>
      </div>

      <!-- Table -->
      <div class="data-table-wrapper overflow-x-auto">
        <table class="w-full">
          <thead class="bg-gray-50">
            <tr>
              <th
                *ngFor="let column of columns"
                [class]="getHeaderClasses(column)"
                [style.width]="column.width"
              >
                <div class="flex items-center space-x-2">
                  <span>{{ column.label }}</span>
                  <button
                    *ngIf="column.sortable"
                    (click)="onSort(column.key)"
                    class="text-gray-400 hover:text-gray-600 transition-colors"
                  >
                    <i class="fas fa-sort text-xs"></i>
                  </button>
                </div>
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200">
            <tr *ngFor="let row of data; trackBy: trackByFn" class="hover:bg-gray-50 transition-colors">
              <td
                *ngFor="let column of columns"
                [class]="getCellClasses(column)"
                [style.width]="column.width"
              >
                <ng-container [ngSwitch]="column.type">
                  <!-- Text -->
                  <span *ngSwitchCase="'text'">{{ getValue(row, column.key) }}</span>
                  
                  <!-- Number -->
                  <span *ngSwitchCase="'number'">{{ getValue(row, column.key) | number }}</span>
                  
                  <!-- Date -->
                  <span *ngSwitchCase="'date'">{{ getValue(row, column.key) | date:'medium' }}</span>
                  
                  <!-- Boolean -->
                  <span
                    *ngSwitchCase="'boolean'"
                    [class]="getValue(row, column.key) ? 'text-green-600' : 'text-red-600'"
                  >
                    <i [class]="getValue(row, column.key) ? 'fas fa-check' : 'fas fa-times'"></i>
                  </span>
                  
                  <!-- Badge -->
                  <span
                    *ngSwitchCase="'badge'"
                    [class]="getBadgeClasses(getValue(row, column.key))"
                  >
                    {{ getValue(row, column.key) }}
                  </span>
                  
                  <!-- Actions -->
                  <div *ngSwitchCase="'actions'" class="flex items-center space-x-2">
                    <button
                      *ngFor="let action of getActions(row)"
                      (click)="onAction(action, row)"
                      [class]="getActionClasses(action)"
                      [title]="action.tooltip"
                    >
                      <i [class]="action.icon"></i>
                    </button>
                  </div>
                  
                  <!-- Custom -->
                  <ng-container *ngSwitchCase="'custom'">
                    <ng-container *ngTemplateOutlet="column.customComponent; context: { $implicit: row, value: getValue(row, column.key) }"></ng-container>
                  </ng-container>
                  
                  <!-- Default -->
                  <span *ngSwitchDefault>{{ getValue(row, column.key) }}</span>
                </ng-container>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Empty State -->
      <div *ngIf="data.length === 0" class="p-8 text-center">
        <i class="fas fa-inbox text-4xl text-gray-300 mb-4"></i>
        <p class="text-gray-500 text-lg">No data available</p>
        <p class="text-gray-400 text-sm mt-2" *ngIf="emptyMessage">{{ emptyMessage }}</p>
      </div>

      <!-- Loading State -->
      <div *ngIf="loading" class="p-8 text-center">
        <div class="inline-flex items-center space-x-2">
          <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-blue-600"></div>
          <span class="text-gray-600">Loading...</span>
        </div>
      </div>

      <!-- Pagination -->
      <div *ngIf="pagination && pagination.totalPages > 1" class="p-4 border-t border-gray-200">
        <div class="flex items-center justify-between">
          <div class="flex items-center space-x-2">
            <span class="text-sm text-gray-700">Show</span>
            <select
              *ngIf="pagination.showSizeChanger"
              [(ngModel)]="pagination.limit"
              (ngModelChange)="onPageSizeChange()"
              class="border border-gray-300 rounded px-2 py-1 text-sm"
            >
              <option *ngFor="let size of pagination.pageSizeOptions" [value]="size">{{ size }}</option>
            </select>
            <span class="text-sm text-gray-700">entries</span>
          </div>
          
          <div class="flex items-center space-x-2">
            <button
              (click)="onPageChange(pagination.page - 1)"
              [disabled]="pagination.page <= 1"
              class="px-3 py-1 text-sm border border-gray-300 rounded hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Previous
            </button>
            
            <span class="text-sm text-gray-700">
              Page {{ pagination.page }} of {{ pagination.totalPages }}
            </span>
            
            <button
              (click)="onPageChange(pagination.page + 1)"
              [disabled]="pagination.page >= pagination.totalPages"
              class="px-3 py-1 text-sm border border-gray-300 rounded hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Next
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .data-table-container {
      min-height: 400px;
    }
    
    .data-table-wrapper {
      max-height: 600px;
      overflow-y: auto;
    }
    
    th, td {
      padding: 12px 16px;
      text-align: left;
    }
    
    th {
      font-weight: 600;
      font-size: 0.875rem;
      color: #374151;
      text-transform: uppercase;
      letter-spacing: 0.05em;
    }
    
    td {
      font-size: 0.875rem;
      color: #6b7280;
    }
  `]
})
export class DataTableComponent implements OnInit, OnChanges {
  @Input() data: any[] = [];
  @Input() columns: Column[] = [];
  @Input() loading: boolean = false;
  @Input() pagination?: PaginationConfig;
  @Input() searchable: boolean = true;
  @Input() showHeader: boolean = true;
  @Input() showTotal: boolean = true;
  @Input() title?: string;
  @Input() emptyMessage?: string;
  @Input() actions?: any[];

  @Output() sort = new EventEmitter<SortConfig>();
  @Output() search = new EventEmitter<string>();
  @Output() pageChange = new EventEmitter<number>();
  @Output() pageSizeChange = new EventEmitter<number>();
  @Output() refresh = new EventEmitter<void>();
  @Output() action = new EventEmitter<{action: any, row: any}>();

  searchTerm: string = '';
  currentSort?: SortConfig;

  ngOnInit(): void {
    if (!this.pagination) {
      this.pagination = {
        page: 1,
        limit: 10,
        total: this.data.length,
        totalPages: Math.ceil(this.data.length / 10),
        showSizeChanger: true,
        pageSizeOptions: [10, 25, 50, 100]
      };
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['data'] && this.pagination) {
      this.pagination.total = this.data.length;
      this.pagination.totalPages = Math.ceil(this.data.length / this.pagination.limit);
    }
  }

  getValue(row: any, key: string): any {
    return key.split('.').reduce((obj, k) => obj?.[k], row);
  }

  getHeaderClasses(column: Column): string {
    const classes = ['px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider'];
    
    if (column.align === 'center') {
      classes.push('text-center');
    } else if (column.align === 'right') {
      classes.push('text-right');
    }
    
    return classes.join(' ');
  }

  getCellClasses(column: Column): string {
    const classes = ['px-4 py-4 whitespace-nowrap text-sm'];
    
    if (column.align === 'center') {
      classes.push('text-center');
    } else if (column.align === 'right') {
      classes.push('text-right');
    }
    
    return classes.join(' ');
  }

  getBadgeClasses(value: any): string {
    const baseClasses = 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium';
    
    if (typeof value === 'string') {
      const lowerValue = value.toLowerCase();
      if (lowerValue.includes('active') || lowerValue.includes('success')) {
        return `${baseClasses} bg-green-100 text-green-800`;
      } else if (lowerValue.includes('inactive') || lowerValue.includes('error')) {
        return `${baseClasses} bg-red-100 text-red-800`;
      } else if (lowerValue.includes('pending') || lowerValue.includes('warning')) {
        return `${baseClasses} bg-yellow-100 text-yellow-800`;
      }
    }
    
    return `${baseClasses} bg-gray-100 text-gray-800`;
  }

  getActions(row: any): any[] {
    return this.actions || [];
  }

  getActionClasses(action: any): string {
    const baseClasses = 'p-1.5 rounded-lg transition-colors';
    
    switch (action.type) {
      case 'edit':
        return `${baseClasses} text-blue-600 hover:bg-blue-50`;
      case 'delete':
        return `${baseClasses} text-red-600 hover:bg-red-50`;
      case 'view':
        return `${baseClasses} text-gray-600 hover:bg-gray-50`;
      default:
        return `${baseClasses} text-gray-600 hover:bg-gray-50`;
    }
  }

  onSort(field: string): void {
    if (!this.currentSort || this.currentSort.field !== field) {
      this.currentSort = { field, direction: 'asc' };
    } else {
      this.currentSort.direction = this.currentSort.direction === 'asc' ? 'desc' : 'asc';
    }
    
    this.sort.emit(this.currentSort);
  }

  onSearch(): void {
    this.search.emit(this.searchTerm);
  }

  onPageChange(page: number): void {
    this.pageChange.emit(page);
  }

  onPageSizeChange(): void {
    this.pageSizeChange.emit(this.pagination!.limit);
  }

  onRefresh(): void {
    this.refresh.emit();
  }

  onAction(action: any, row: any): void {
    this.action.emit({ action, row });
  }

  trackByFn(index: number, item: any): any {
    return item.id || index;
  }
}
