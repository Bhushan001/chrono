import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hub-tenant-management',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './hub-tenant-management.component.html',
  styleUrls: ['./hub-tenant-management.component.scss']
})
export class HubTenantManagementComponent implements OnInit {
  tenants: any[] = [];
  loading = false;

  ngOnInit(): void {
    this.loadTenants();
  }

  private loadTenants(): void {
    this.loading = true;
    
    // Simulate API call
    setTimeout(() => {
      this.tenants = [
        {
          id: 1,
          name: 'Global Finance Ltd',
          industry: 'Finance & Banking',
          status: 'active',
          users: 45,
          createdDate: 'Jan 15, 2024',
          lastActivity: '2 hours ago',
          icon: 'fas fa-building',
          iconColor: 'blue'
        },
        {
          id: 2,
          name: 'Manufacturing Co',
          industry: 'Manufacturing',
          status: 'active',
          users: 28,
          createdDate: 'Feb 3, 2024',
          lastActivity: '1 day ago',
          icon: 'fas fa-industry',
          iconColor: 'green'
        },
        {
          id: 3,
          name: 'TechStart Inc',
          industry: 'Technology',
          status: 'pending',
          users: 8,
          createdDate: 'Mar 10, 2024',
          lastActivity: '3 days ago',
          icon: 'fas fa-laptop-code',
          iconColor: 'purple'
        },
        {
          id: 4,
          name: 'Retail Solutions',
          industry: 'Retail & E-commerce',
          status: 'suspended',
          users: 12,
          createdDate: 'Dec 20, 2023',
          lastActivity: '1 week ago',
          icon: 'fas fa-store',
          iconColor: 'orange'
        },
        {
          id: 5,
          name: 'EduTech University',
          industry: 'Education',
          status: 'active',
          users: 156,
          createdDate: 'Nov 8, 2023',
          lastActivity: '30 minutes ago',
          icon: 'fas fa-graduation-cap',
          iconColor: 'teal'
        },
        {
          id: 6,
          name: 'HealthCare Plus',
          industry: 'Healthcare',
          status: 'active',
          users: 89,
          createdDate: 'Sep 12, 2023',
          lastActivity: '4 hours ago',
          icon: 'fas fa-heart',
          iconColor: 'pink'
        }
      ];
      this.loading = false;
    }, 1000);
  }

  onViewTenant(tenant: any): void {
    console.log('View tenant:', tenant);
  }

  onEditTenant(tenant: any): void {
    console.log('Edit tenant:', tenant);
  }

  onManageTenant(tenant: any): void {
    console.log('Manage tenant:', tenant);
  }
}
