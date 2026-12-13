import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService } from '../../services/dashboard.service';

@Component({
  selector: 'app-statistics-cards',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './statistics-cards.component.html',
  styleUrls: ['./statistics-cards.component.scss']
})
export class StatisticsCardsComponent {
  stats: any = {};
  constructor(private service: DashboardService) {
    this.stats = this.service.getStats();
  }
}
