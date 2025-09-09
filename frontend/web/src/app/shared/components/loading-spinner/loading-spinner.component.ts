import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="loading-spinner-container" [class]="containerClass">
      <div class="loading-spinner" [class]="spinnerClass">
        <div class="spinner-circle"></div>
      </div>
      <p *ngIf="message" class="loading-message" [class]="messageClass">{{ message }}</p>
    </div>
  `,
  styles: [`
    .loading-spinner-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 2rem;
    }

    .loading-spinner {
      position: relative;
    }

    .spinner-circle {
      width: 2rem;
      height: 2rem;
      border: 2px solid #e5e7eb;
      border-top: 2px solid #3b82f6;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }

    .spinner-sm .spinner-circle {
      width: 1rem;
      height: 1rem;
      border-width: 1px;
    }

    .spinner-lg .spinner-circle {
      width: 3rem;
      height: 3rem;
      border-width: 3px;
    }

    .spinner-xl .spinner-circle {
      width: 4rem;
      height: 4rem;
      border-width: 4px;
    }

    .loading-message {
      margin-top: 1rem;
      color: #6b7280;
      font-size: 0.875rem;
    }

    .loading-message-sm {
      font-size: 0.75rem;
    }

    .loading-message-lg {
      font-size: 1rem;
    }

    @keyframes spin {
      0% { transform: rotate(0deg); }
      100% { transform: rotate(360deg); }
    }

    /* Portal-specific colors */
    .spinner-hub .spinner-circle {
      border-top-color: #2563eb;
    }

    .spinner-console .spinner-circle {
      border-top-color: #7c3aed;
    }

    .spinner-workspace .spinner-circle {
      border-top-color: #059669;
    }
  `]
})
export class LoadingSpinnerComponent {
  @Input() size: 'sm' | 'md' | 'lg' | 'xl' = 'md';
  @Input() portal: 'hub' | 'console' | 'workspace' = 'hub';
  @Input() message?: string;
  @Input() fullScreen: boolean = false;

  get containerClass(): string {
    const classes = ['loading-spinner-container'];
    
    if (this.fullScreen) {
      classes.push('fixed inset-0 bg-white bg-opacity-75 z-50');
    }
    
    return classes.join(' ');
  }

  get spinnerClass(): string {
    const classes = ['loading-spinner'];
    
    if (this.size !== 'md') {
      classes.push(`spinner-${this.size}`);
    }
    
    classes.push(`spinner-${this.portal}`);
    
    return classes.join(' ');
  }

  get messageClass(): string {
    const classes = ['loading-message'];
    
    if (this.size === 'sm') {
      classes.push('loading-message-sm');
    } else if (this.size === 'lg' || this.size === 'xl') {
      classes.push('loading-message-lg');
    }
    
    return classes.join(' ');
  }
}
