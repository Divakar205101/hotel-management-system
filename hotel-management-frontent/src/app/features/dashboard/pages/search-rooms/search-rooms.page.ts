import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RoomSearchComponent } from '../../components/room-search/room-search.component';

@Component({
  selector: 'app-search-rooms-page',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatIconModule, RoomSearchComponent],
  templateUrl: './search-rooms.page.html',
  styleUrls: ['./search-rooms.page.scss']
})
export class SearchRoomsPage {}
