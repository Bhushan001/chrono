import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export type PortalTheme = 'hub' | 'console' | 'workspace';

export interface ThemeConfig {
  portal: PortalTheme;
  primary: string;
  secondary: string;
  accent: string;
  success: string;
  warning: string;
  error: string;
  background: string;
  surface: string;
  text: string;
  textSecondary: string;
  border: string;
}

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private currentThemeSubject = new BehaviorSubject<PortalTheme>('hub');
  public currentTheme$ = this.currentThemeSubject.asObservable();

  private readonly themeConfigs: Record<PortalTheme, ThemeConfig> = {
    hub: {
      portal: 'hub',
      primary: 'hub-600',
      secondary: 'secondary-500',
      accent: 'hub-500',
      success: 'success-500',
      warning: 'warning-500',
      error: 'error-500',
      background: 'gray-50',
      surface: 'white',
      text: 'gray-900',
      textSecondary: 'gray-600',
      border: 'gray-200'
    },
    console: {
      portal: 'console',
      primary: 'console-600',
      secondary: 'secondary-500',
      accent: 'console-500',
      success: 'success-500',
      warning: 'warning-500',
      error: 'error-500',
      background: 'gray-50',
      surface: 'white',
      text: 'gray-900',
      textSecondary: 'gray-600',
      border: 'gray-200'
    },
    workspace: {
      portal: 'workspace',
      primary: 'workspace-600',
      secondary: 'secondary-500',
      accent: 'workspace-500',
      success: 'success-500',
      warning: 'warning-500',
      error: 'error-500',
      background: 'gray-50',
      surface: 'white',
      text: 'gray-900',
      textSecondary: 'gray-600',
      border: 'gray-200'
    }
  };

  constructor() {
    this.initializeTheme();
  }

  /**
   * Initialize theme from localStorage or default
   */
  private initializeTheme(): void {
    const savedTheme = localStorage.getItem('chrono-portal-theme') as PortalTheme;
    if (savedTheme && this.isValidTheme(savedTheme)) {
      this.setTheme(savedTheme);
    } else {
      this.setTheme('hub');
    }
  }

  /**
   * Set current theme
   */
  setTheme(theme: PortalTheme): void {
    if (this.isValidTheme(theme)) {
      this.currentThemeSubject.next(theme);
      localStorage.setItem('chrono-portal-theme', theme);
      this.applyThemeToDocument(theme);
    }
  }

  /**
   * Get current theme
   */
  getCurrentTheme(): PortalTheme {
    return this.currentThemeSubject.value;
  }

  /**
   * Get theme configuration
   */
  getThemeConfig(theme?: PortalTheme): ThemeConfig {
    const currentTheme = theme || this.getCurrentTheme();
    return this.themeConfigs[currentTheme];
  }

  /**
   * Get theme configuration as CSS classes
   */
  getThemeClasses(theme?: PortalTheme): Record<string, string> {
    const config = this.getThemeConfig(theme);
    return {
      'bg-primary': `bg-${config.primary}`,
      'bg-secondary': `bg-${config.secondary}`,
      'bg-accent': `bg-${config.accent}`,
      'bg-success': `bg-${config.success}`,
      'bg-warning': `bg-${config.warning}`,
      'bg-error': `bg-${config.error}`,
      'bg-background': `bg-${config.background}`,
      'bg-surface': `bg-${config.surface}`,
      'text-primary': `text-${config.primary}`,
      'text-secondary': `text-${config.secondary}`,
      'text-accent': `text-${config.accent}`,
      'text-success': `text-${config.success}`,
      'text-warning': `text-${config.warning}`,
      'text-error': `text-${config.error}`,
      'text-main': `text-${config.text}`,
      'text-secondary-text': `text-${config.textSecondary}`,
      'border-primary': `border-${config.primary}`,
      'border-secondary': `border-${config.secondary}`,
      'border-default': `border-${config.border}`
    };
  }

  /**
   * Apply theme to document root
   */
  private applyThemeToDocument(theme: PortalTheme): void {
    const root = document.documentElement;
    root.setAttribute('data-theme', theme);
    root.className = root.className.replace(/theme-\w+/g, '');
    root.classList.add(`theme-${theme}`);
  }

  /**
   * Check if theme is valid
   */
  private isValidTheme(theme: string): theme is PortalTheme {
    return ['hub', 'console', 'workspace'].includes(theme);
  }

  /**
   * Get portal theme from route
   */
  getThemeFromRoute(route: string): PortalTheme {
    if (route.startsWith('/hub')) return 'hub';
    if (route.startsWith('/console')) return 'console';
    if (route.startsWith('/workspace')) return 'workspace';
    return 'hub'; // default
  }

  /**
   * Set theme based on route
   */
  setThemeFromRoute(route: string): void {
    const theme = this.getThemeFromRoute(route);
    this.setTheme(theme);
  }
}
