import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hub-user-management',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './hub-user-management.component.html',
  styleUrls: ['./hub-user-management.component.scss']
})
export class HubUserManagementComponent implements OnInit {
  users: any[] = [];
  loading = false;

  ngOnInit(): void {
    this.loadUsers();
  }

  private loadUsers(): void {
    this.loading = true;
    
    // Simulate API call
    setTimeout(() => {
      this.users = [
        {
          id: 1,
          name: 'John Smith',
          email: 'john.smith@globalfinance.com',
          tenant: 'Global Finance Ltd',
          tenantIndustry: 'Finance & Banking',
          role: 'admin',
          status: 'active',
          lastLogin: '2 hours ago',
          avatar: 'JS',
          avatarColor: 'blue'
        },
        {
          id: 2,
          name: 'Maria Johnson',
          email: 'maria.johnson@manufacturing.com',
          tenant: 'Manufacturing Co',
          tenantIndustry: 'Manufacturing',
          role: 'user',
          status: 'active',
          lastLogin: '1 day ago',
          avatar: 'MJ',
          avatarColor: 'green'
        },
        {
          id: 3,
          name: 'David Wilson',
          email: 'david.wilson@techstart.com',
          tenant: 'TechStart Inc',
          tenantIndustry: 'Technology',
          role: 'admin',
          status: 'pending',
          lastLogin: 'Never',
          avatar: 'DW',
          avatarColor: 'purple'
        },
        {
          id: 4,
          name: 'Sarah Brown',
          email: 'sarah.brown@retailsolutions.com',
          tenant: 'Retail Solutions',
          tenantIndustry: 'Retail & E-commerce',
          role: 'viewer',
          status: 'suspended',
          lastLogin: '1 week ago',
          avatar: 'SB',
          avatarColor: 'orange'
        },
        {
          id: 5,
          name: 'Michael Davis',
          email: 'michael.davis@edutech.edu',
          tenant: 'EduTech University',
          tenantIndustry: 'Education',
          role: 'admin',
          status: 'active',
          lastLogin: '30 minutes ago',
          avatar: 'MD',
          avatarColor: 'teal'
        }
      ];
      this.loading = false;
    }, 1000);
  }

  onViewUser(user: any): void {
    console.log('View user:', user);
  }

  onEditUser(user: any): void {
    console.log('Edit user:', user);
  }

  onDeleteUser(user: any): void {
    console.log('Delete user:', user);
  }
}
