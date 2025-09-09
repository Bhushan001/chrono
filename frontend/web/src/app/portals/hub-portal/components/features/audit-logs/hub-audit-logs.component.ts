import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hub-audit-logs',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './hub-audit-logs.component.html',
  styleUrls: ['./hub-audit-logs.component.scss']
})
export class HubAuditLogsComponent implements OnInit {
  auditLogs: any[] = [];
  loading = false;

  ngOnInit(): void {
    this.loadAuditLogs();
  }

  private loadAuditLogs(): void {
    this.loading = true;
    
    // Simulate API call
    setTimeout(() => {
      this.auditLogs = [
        {
          id: 1,
          timestamp: '2024-03-15 14:30:25',
          user: {
            name: 'John Smith',
            email: 'john.smith@globalfinance.com',
            avatar: 'JS',
            avatarColor: 'blue'
          },
          action: 'login',
          resource: 'Hub Portal',
          ipAddress: '192.168.1.100',
          status: 'success',
          details: 'User logged in successfully'
        },
        {
          id: 2,
          timestamp: '2024-03-15 14:25:10',
          user: {
            name: 'Maria Johnson',
            email: 'maria.johnson@manufacturing.com',
            avatar: 'MJ',
            avatarColor: 'green'
          },
          action: 'create',
          resource: 'User Account',
          ipAddress: '192.168.1.101',
          status: 'success',
          details: 'Created new user: david.wilson@techstart.com'
        },
        {
          id: 3,
          timestamp: '2024-03-15 14:20:45',
          user: {
            name: 'David Wilson',
            email: 'david.wilson@techstart.com',
            avatar: 'DW',
            avatarColor: 'purple'
          },
          action: 'update',
          resource: 'Tenant Settings',
          ipAddress: '192.168.1.102',
          status: 'success',
          details: 'Updated tenant configuration'
        },
        {
          id: 4,
          timestamp: '2024-03-15 14:15:30',
          user: {
            name: 'Sarah Brown',
            email: 'sarah.brown@retailsolutions.com',
            avatar: 'SB',
            avatarColor: 'orange'
          },
          action: 'delete',
          resource: 'Data Mapping',
          ipAddress: '192.168.1.103',
          status: 'failed',
          details: 'Insufficient permissions to delete mapping'
        },
        {
          id: 5,
          timestamp: '2024-03-15 14:10:15',
          user: {
            name: 'Michael Davis',
            email: 'michael.davis@edutech.edu',
            avatar: 'MD',
            avatarColor: 'teal'
          },
          action: 'logout',
          resource: 'Hub Portal',
          ipAddress: '192.168.1.104',
          status: 'success',
          details: 'User logged out successfully'
        },
        {
          id: 6,
          timestamp: '2024-03-15 14:05:00',
          user: {
            name: 'Admin Bot',
            email: 'system@chrono.com',
            avatar: 'AB',
            avatarColor: 'pink'
          },
          action: 'system',
          resource: 'Database Backup',
          ipAddress: '127.0.0.1',
          status: 'success',
          details: 'Automated backup completed successfully'
        }
      ];
      this.loading = false;
    }, 1000);
  }

  onExportLogs(): void {
    console.log('Exporting audit logs...');
  }

  onRefreshLogs(): void {
    this.loadAuditLogs();
  }

  onFilterLogs(): void {
    console.log('Filtering audit logs...');
  }
}
