import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-shared-navbar',
  templateUrl: './shared-navbar.component.html',
  styleUrls: ['./shared-navbar.component.scss'],
  standalone: false
})
export class SharedNavbarComponent {
  isMenuOpen = false;

  constructor(private router: Router) { }

  toggleMenu() {
    this.isMenuOpen = !this.isMenuOpen;
    // Add/remove active class to mobile menu button
    const menuBtn = document.querySelector('.mobile-menu-btn') as HTMLElement;
    if (menuBtn) {
      if (this.isMenuOpen) {
        menuBtn.classList.add('active');
      } else {
        menuBtn.classList.remove('active');
      }
    }
  }

  navigateToLanding() {
    this.router.navigate(['/']);
    this.isMenuOpen = false;
    this.closeMobileMenu();
  }

  navigateToLogin() {
    this.router.navigate(['/login']);
    this.isMenuOpen = false;
    this.closeMobileMenu();
  }

  navigateToSignup() {
    this.router.navigate(['/signup']);
    this.isMenuOpen = false;
    this.closeMobileMenu();
  }

  private closeMobileMenu() {
    this.isMenuOpen = false;
    const menuBtn = document.querySelector('.mobile-menu-btn') as HTMLElement;
    if (menuBtn) {
      menuBtn.classList.remove('active');
    }
  }
}
