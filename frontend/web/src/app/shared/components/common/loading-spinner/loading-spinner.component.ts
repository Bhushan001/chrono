import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  templateUrl: './loading-spinner.component.html',
  styleUrls: ['./loading-spinner.component.scss'],
  standalone: false
})
export class LoadingSpinnerComponent {
  @Input() size: 'sm' | 'md' | 'lg' | 'xl' = 'md';
  @Input() color: 'primary' | 'secondary' | 'white' | 'gray' = 'primary';
  @Input() text: string = '';
  @Input() overlay: boolean = false;
  @Input() fullScreen: boolean = false;

  getSizeClasses(): string {
    const sizeMap = {
      sm: 'w-4 h-4',
      md: 'w-8 h-8',
      lg: 'w-12 h-12',
      xl: 'w-16 h-16'
    };
    return sizeMap[this.size];
  }

  getColorClasses(): string {
    const colorMap = {
      primary: 'text-blue-600',
      secondary: 'text-gray-600',
      white: 'text-white',
      gray: 'text-gray-400'
    };
    return colorMap[this.color];
  }

  getContainerClasses(): string {
    const classes = ['loading-spinner-container'];
    
    if (this.overlay) {
      classes.push('overlay');
    }
    
    if (this.fullScreen) {
      classes.push('full-screen');
    }
    
    return classes.join(' ');
  }
}
