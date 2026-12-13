import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AvatarModule } from 'primeng/avatar';
import { BadgeModule } from 'primeng/badge';
import { MenuModule } from 'primeng/menu';

@Component({
  selector: 'app-customer-header',
  standalone: true,
  imports: [CommonModule, RouterModule, AvatarModule, BadgeModule, MenuModule],
  templateUrl: './customer-header.component.html',
  styleUrls: ['./customer-header.component.scss']
})
export class CustomerHeaderComponent {
  user = { name: 'John Doe', membership: 'Silver Member', avatar: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200&q=60&auto=format&fit=crop' };
  menuItems = [
    { label: 'My Profile', icon: 'pi pi-user' },
    { label: 'My Bookings', icon: 'pi pi-calendar' },
    { label: 'Payment History', icon: 'pi pi-credit-card' },
    { label: 'Logout', icon: 'pi pi-sign-out' }
  ];
}
