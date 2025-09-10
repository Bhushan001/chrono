import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-hub-system-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hub-system-settings.component.html',
  styleUrls: ['./hub-system-settings.component.scss']
})
export class HubSystemSettingsComponent implements OnInit {
  activeTab = 'general';
  settings: any = {};
  loading = false;

  ngOnInit(): void {
    this.loadSettings();
  }

  private loadSettings(): void {
    this.loading = true;
    
    // Simulate API call
    setTimeout(() => {
      this.settings = {
        general: {
          platformName: 'Chrono Platform',
          platformDescription: 'Enterprise data integration and management platform for multi-tenant organizations.',
          defaultTimezone: 'UTC',
          maintenanceMode: false
        },
        security: {
          sessionTimeout: 30,
          minPasswordLength: 8,
          twoFactorAuth: true,
          ipWhitelist: false
        },
        notifications: {
          emailNotifications: true,
          smsNotifications: false,
          systemAlerts: true,
          notificationFrequency: 'immediate'
        },
        dataManagement: {
          dataRetentionPeriod: 365,
          backupFrequency: 'daily',
          dataEncryption: true,
          auditLogging: true
        }
      };
      this.loading = false;
    }, 1000);
  }

  onTabChange(tab: string): void {
    this.activeTab = tab;
  }

  onSaveSettings(): void {
    console.log('Saving settings:', this.settings);
    // Implement save logic here
  }

  onToggleSetting(category: string, setting: string): void {
    this.settings[category][setting] = !this.settings[category][setting];
  }
}
