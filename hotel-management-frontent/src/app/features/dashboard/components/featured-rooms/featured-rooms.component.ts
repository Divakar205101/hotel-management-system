import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService } from '../../services/dashboard.service';

@Component({
  selector: 'app-featured-rooms',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './featured-rooms.component.html',
  styleUrls: ['./featured-rooms.component.scss']
})
export class FeaturedRoomsComponent {
  rooms = [] as any[];
  constructor(private service: DashboardService) {
    this.rooms = this.service.getFeaturedRooms();
  }
}
