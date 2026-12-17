import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';

interface Notification { id: number; reference: string; message: string; createdAt: string; }

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [DatePipe],
  template: `
    <div class="container mt-4">
      <h4>Mes notifications</h4>
      <button class="btn btn-outline-primary btn-sm mb-2" (click)="load()">Actualiser</button>
      @if (error) { <div class="alert alert-danger">{{ error }}</div> }
      <ul class="list-group">
        @for (n of notifications; track n.id) {
          <li class="list-group-item">{{ n.message }} <small class="text-muted">({{ n.createdAt | date:'dd/MM/yyyy HH:mm' }})</small></li>
        } @empty {
          <li class="list-group-item">Aucune notification.</li>
        }
      </ul>
    </div>
  `
})
export class NotificationsComponent implements OnInit {
  private http = inject(HttpClient);
  notifications: Notification[] = [];
  error = '';

  ngOnInit() { this.load(); }

  load() {
    this.http.get<Notification[]>('http://localhost:8080/notification-service/api/notifications/mine').subscribe({
      next: data => { this.notifications = data; this.error = ''; },
      error: () => this.error = 'Service de notifications indisponible.'
    });
  }
}
