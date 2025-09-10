import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-console-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './console-users.component.html',
  styleUrls: ['./console-users.component.scss']
})
export class ConsoleUsersComponent implements OnInit {
  users = [
    {
      id: 1,
      name: 'John Doe',
      email: 'john.doe@example.com',
      role: 'TENANT_USER',
      status: 'active',
      lastLogin: '2024-01-15 10:30',
      avatar: null
    },
    {
      id: 2,
      name: 'Jane Smith',
      email: 'jane.smith@example.com',
      role: 'TENANT_USER',
      status: 'active',
      lastLogin: '2024-01-15 09:15',
      avatar: null
    },
    {
      id: 3,
      name: 'Mike Johnson',
      email: 'mike.johnson@example.com',
      role: 'TENANT_USER',
      status: 'inactive',
      lastLogin: '2024-01-10 14:20',
      avatar: null
    }
  ];

  searchTerm = '';
  selectedRole = '';
  selectedStatus = '';

  constructor() { }

  ngOnInit(): void {
    // Initialize users data
  }

  getFilteredUsers() {
    return this.users.filter(user => {
      const matchesSearch = user.name.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
                           user.email.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesRole = !this.selectedRole || user.role === this.selectedRole;
      const matchesStatus = !this.selectedStatus || user.status === this.selectedStatus;
      
      return matchesSearch && matchesRole && matchesStatus;
    });
  }

  getUserInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').toUpperCase();
  }

  getStatusBadgeClasses(status: string): string {
    return status === 'active' 
      ? 'console-badge-success' 
      : 'console-badge-gray';
  }

  getRoleDisplay(role: string): string {
    switch (role) {
      case 'TENANT_USER':
        return 'User';
      case 'TENANT_ADMIN':
        return 'Admin';
      default:
        return role;
    }
  }

  onAddUser(): void {
    // TODO: Implement add user functionality
    console.log('Add user clicked');
  }

  onEditUser(user: any): void {
    // TODO: Implement edit user functionality
    console.log('Edit user clicked', user);
  }

  onDeleteUser(user: any): void {
    // TODO: Implement delete user functionality
    console.log('Delete user clicked', user);
  }

  onToggleUserStatus(user: any): void {
    // TODO: Implement toggle user status functionality
    user.status = user.status === 'active' ? 'inactive' : 'active';
    console.log('Toggle user status', user);
  }
}
