import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { DashboardService } from '../../services/dashboard.service';

@Component({
  selector: 'app-upcoming-booking',
  standalone: true,
  imports: [CommonModule, CardModule, ButtonModule],
  templateUrl: './upcoming-booking.component.html',
  styleUrls: ['./upcoming-booking.component.scss']
})
export class UpcomingBookingComponent {
  booking: any = null;
  constructor(private service: DashboardService) {
    this.booking = this.service.getUpcoming();
  }
}
