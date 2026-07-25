import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatGridListModule } from '@angular/material/grid-list';
import { DashboardLayoutComponent } from './dashboard-layout.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatGridListModule, DashboardLayoutComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent {
  public readonly cards = [
    {
      title: 'Active Reservations',
      description: 'View all active hotel bookings and manage customer arrivals.'
    },
    {
      title: 'Guest Profiles',
      description: 'Access guest details, preferences, and stay history quickly.'
    },
    {
      title: 'Revenue Snapshot',
      description: 'Track current revenue, occupancy, and room performance.'
    },
    {
      title: 'System Settings',
      description: 'Update hotel policies, room types, and staff access controls.'
    }
  ];
}
