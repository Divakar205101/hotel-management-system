import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RoomSearchComponent } from './components/room-search/room-search.component';
import { SearchResultsComponent } from './components/search-results/search-results.component';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterModule, MatButtonModule, MatCardModule, MatIconModule, MatTooltipModule, RoomSearchComponent, SearchResultsComponent],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  isCollapsed = false;

  constructor(public readonly router: Router) {}

  get isSearchPage(): boolean {
    return this.router.url === '/search';
  }

  get isSearchResultsPage(): boolean {
    return this.router.url.startsWith('/search-results');
  }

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

}
