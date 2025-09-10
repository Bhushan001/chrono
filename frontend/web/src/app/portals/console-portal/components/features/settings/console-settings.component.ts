import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-console-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './console-settings.component.html',
  styleUrls: ['./console-settings.component.scss']
})
export class ConsoleSettingsComponent implements OnInit {
  settings = {
    tenantName: 'Acme Financial Corp',
    tenantCode: 'ACME001',
    timezone: 'America/New_York',
    dateFormat: 'MM/DD/YYYY',
    notifications: {
      email: true,
      sms: false,
      push: true
    },
    security: {
      twoFactor: true,
      sessionTimeout: 30,
      passwordPolicy: 'strong'
    }
  };

  constructor() { }

  ngOnInit(): void {
    // Initialize settings data
  }

  onSaveSettings(): void {
    // TODO: Implement save settings functionality
    console.log('Settings saved', this.settings);
  }

  onResetSettings(): void {
    // TODO: Implement reset settings functionality
    console.log('Settings reset');
  }
}
