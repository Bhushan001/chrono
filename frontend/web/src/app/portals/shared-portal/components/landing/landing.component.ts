import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-landing',
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.scss'],
  standalone: false
})
export class LandingComponent {
  constructor(private router: Router) { }

  onSignUp() {
    this.router.navigate(['/signup']);
  }

  onSignIn() {
    this.router.navigate(['/login']);
  }
}
