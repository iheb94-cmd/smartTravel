import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { ReservationService } from '../../services/reservation';
import { Reservation } from '../../../reservation.model';


@Component({
  selector: 'app-reservations-list',
  standalone: true,
  imports: [MatIconModule, DatePipe, DecimalPipe],
   styleUrl: './reservation.css',
  templateUrl: './reservation.html',
})
export class ReservationsListComponent implements OnInit {
  private service = inject(ReservationService);

  reservations = signal<Reservation[]>([]);
  loading = signal(true);
  errorMessage = signal('');
  searchTerm = signal('');

  filteredReservations = computed(() => {
    const q = this.searchTerm().trim().toLowerCase();
    if (!q) return this.reservations();
    return this.reservations().filter(r =>
      [r.nomOffre, r.userNom, r.userPrenom, r.userEmail, r.paymentRef, r.paymentStatus]
        .some(v => v?.toLowerCase().includes(q))
    );
  });

  ngOnInit(): void {
    this.service.getAll().subscribe({
      next: data => {
        this.reservations.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Impossible de charger les réservations.');
        this.loading.set(false);
      }
    });
  }

  onSearch(value: string): void {
    this.searchTerm.set(value);
  }

  statusClass(status: string | null): string {
  switch ((status ?? '').toUpperCase()) {
    case 'PAID': return 'statut-disponible';
    case 'FAILED': return 'statut-annule';
    default: return 'statut-complet';
  }
}
  
}