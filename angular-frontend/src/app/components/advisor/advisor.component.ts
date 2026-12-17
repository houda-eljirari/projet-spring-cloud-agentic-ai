import { Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Credit, CreditService, Dashboard } from '../../credit.service';

@Component({
  selector: 'app-advisor',
  standalone: true,
  imports: [FormsModule, DatePipe, DecimalPipe],
  template: `
    <div class="container mt-4">
      <h4>Tableau de bord</h4>
      <div class="row g-2 mb-3">
        <div class="col-md-3"><label class="form-label">Du</label><input type="date" class="form-control" [(ngModel)]="from"></div>
        <div class="col-md-3"><label class="form-label">Au</label><input type="date" class="form-control" [(ngModel)]="to"></div>
        <div class="col-md-3 align-self-end"><button class="btn btn-primary" (click)="load()">Filtrer / Actualiser</button></div>
      </div>

      @if (stats) {
        <div class="row g-2 text-center mb-4">
          <div class="col-6 col-md-3"><div class="card p-3">En attente<h3>{{ stats.pending }}</h3></div></div>
          <div class="col-6 col-md-3"><div class="card p-3">Acceptées<h3>{{ stats.accepted }}</h3></div></div>
          <div class="col-6 col-md-3"><div class="card p-3">Refusées<h3>{{ stats.rejected }}</h3></div></div>
          <div class="col-6 col-md-3"><div class="card p-3">Délai moyen (min)
            <h3>{{ stats.averageDecisionMinutes === null ? '-' : (stats.averageDecisionMinutes | number:'1.0-1') }}</h3></div></div>
        </div>
      }
      @if (message) { <div class="alert alert-info">{{ message }}</div> }

      <h4>Toutes les demandes</h4>
      <div class="table-responsive">
        <table class="table table-striped align-middle">
          <thead><tr><th>Référence</th><th>Client</th><th>Montant</th><th>Mois</th><th>Canal</th><th>Dépôt</th><th>Statut</th><th>Motif et décision</th></tr></thead>
          <tbody>
            @for (c of credits; track c.reference) {
              <tr>
                <td>{{ c.reference }}</td><td>{{ c.clientUsername }}</td><td>{{ c.amount | number }}</td>
                <td>{{ c.durationMonths }}</td><td>{{ c.channel }}</td>
                <td>{{ c.createdAt | date:'dd/MM/yyyy HH:mm' }}</td><td>{{ c.status }}</td>
                <td>
                  @if (c.status === 'EN_ATTENTE') {
                    <div class="input-group input-group-sm">
                      <input class="form-control" placeholder="Motif" maxlength="500" [(ngModel)]="reasons[c.reference]">
                      <button class="btn btn-success" [disabled]="!reasons[c.reference]?.trim()" (click)="decide(c, true)">Accepter</button>
                      <button class="btn btn-danger" [disabled]="!reasons[c.reference]?.trim()" (click)="decide(c, false)">Refuser</button>
                    </div>
                  } @else {
                    {{ c.decisionReason }}
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="8">Aucune demande.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class AdvisorComponent implements OnInit {
  private service = inject(CreditService);
  credits: Credit[] = [];
  stats: Dashboard | null = null;
  reasons: Record<string, string> = {};
  from = '';
  to = '';
  message = '';

  ngOnInit() { this.load(); }

  load() {
    this.service.all().subscribe({
      next: data => this.credits = data,
      error: () => this.message = 'Impossible de charger les demandes.'
    });
    this.service.dashboard(this.from, this.to).subscribe({
      next: data => this.stats = data,
      error: () => this.message = 'Impossible de charger le tableau de bord.'
    });
  }

  decide(c: Credit, accepted: boolean) {
    this.service.decide(c.reference, accepted, this.reasons[c.reference].trim()).subscribe({
      next: () => { this.message = `Décision enregistrée pour ${c.reference}.`; this.load(); },
      error: () => { this.message = `Décision impossible pour ${c.reference}.`; this.load(); }
    });
  }
}
