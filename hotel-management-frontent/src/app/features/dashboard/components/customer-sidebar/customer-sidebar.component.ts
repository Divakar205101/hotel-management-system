import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../../../../core/services/auth-service';

@Component({
  selector: 'app-customer-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, MatCardModule, MatTooltipModule],
  templateUrl: './customer-sidebar.component.html',
  styleUrls: ['./customer-sidebar.component.scss']
})
export class CustomerSidebarComponent {
  isCollapsed = false;
  readonly currentUser$;

  menu = [
    { label: 'Dashboard', path: '/dashboard', icon: 'dashboard', section: 'MAIN' },
    { label: 'Search Rooms', path: '/search', icon: 'search', section: 'MAIN' },
    { label: 'My Bookings', path: '/bookings', icon: 'calendar_month', section: 'PERSONAL' },
    { label: 'Wishlist', path: '/wishlist', icon: 'favorite_border', section: 'PERSONAL' },
    { label: 'Rewards', path: '/rewards', icon: 'card_giftcard', section: 'PERSONAL' },
    { label: 'Offers', path: '/offers', icon: 'local_offer', section: 'PERSONAL' },
    { label: 'Profile', path: '/profile', icon: 'person_outline', section: 'ACCOUNT' },
    { label: 'Payment Methods', path: '/payments', icon: 'credit_card', section: 'ACCOUNT' },
    { label: 'Support', path: '/support', icon: 'support_agent', section: 'ACCOUNT' },
  ];

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router
  ) {
    this.currentUser$ = this.authService.currentUser$;
  }

  logout(event?: Event): void {
    event?.preventDefault();
    event?.stopPropagation();

    this.authService.logout();
    window.location.replace('/login');
  }
}
