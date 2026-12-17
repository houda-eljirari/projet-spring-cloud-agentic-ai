import { Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Credit, CreditService } from '../../credit.service';

@Component({
  selector: 'app-my-credits',
  standalone: true,
  imports: [FormsModule, DatePipe, DecimalPipe],
  template: `
    <div class="container mt-4">
      <div class="alert alert-light border">
        <button class="btn btn-outline-primary btn-sm" (click)="link()">Lier mon Telegram</button>
        @if (code) { <span class="ms-3">Envoyez au bot : <strong>/lier {{ code }}</strong> (valable 10 minutes)</span> }
      </div>
      <h4>Nouvelle demande de crédit</h4>
      <div class="row g-2 mb-3">
        <div class="col-md-4">
          <label class="form-label">Montant (1 000 à 1 000 000)</label>
          <input type="number" class="form-control" [(ngModel)]="amount" [disabled]="confirming">
        </div>
        <div class="col-md-4">
          <label class="form-label">Durée en mois (6 à 360)</label>
          <input type="number" class="form-control" [(ngModel)]="months" [disabled]="confirming">
        </div>
      </div>

      @if (!confirming) {
        <button class="btn btn-primary" (click)="confirming = true" [disabled]="!valid()">Continuer</button>
      } @else {
        <div class="alert alert-warning">
          Confirmer une demande de {{ amount | number }} sur {{ months }} mois ?
          <button class="btn btn-success btn-sm ms-3" (click)="submit()" [disabled]="sending">Confirmer</button>
          <button class="btn btn-secondary btn-sm ms-2" (click)="confirming = false">Annuler</button>
        </div>
      }
      @if (message) { <div class="alert alert-info mt-3">{{ message }}</div> }

      <h4 class="mt-4">Mes demandes</h4>
      <button class="btn btn-outline-primary btn-sm mb-2" (click)="load()">Actualiser</button>
      <div class="table-responsive">
        <table class="table table-striped">
          <thead><tr><th>Référence</th><th>Montant</th><th>Mois</th><th>Canal</th><th>Dépôt</th><th>Statut</th><th>Motif</th></tr></thead>
          <tbody>
            @for (c of credits; track c.reference) {
              <tr>
                <td>{{ c.reference }}</td><td>{{ c.amount | number }}</td><td>{{ c.durationMonths }}</td>
                <td>{{ c.channel }}</td><td>{{ c.createdAt | date:'dd/MM/yyyy HH:mm' }}</td>
                <td>{{ c.status }}</td><td>{{ c.decisionReason }}</td>
              </tr>
            } @empty {
              <tr><td colspan="7">Aucune demande.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class MyCreditsComponent implements OnInit {
  private service = inject(CreditService);
  credits: Credit[] = [];
  amount: number | null = null;
  months: number | null = null;
  confirming = false;
  sending = false;
  message = '';

  code = '';

  ngOnInit() { this.load(); }

  link() {
    this.service.linkCode().subscribe({
      next: r => this.code = r.code,
      error: () => this.message = 'Impossible de générer le code.'
    });
  }

  valid() {
    return !!this.amount && this.amount >= 1000 && this.amount <= 1000000
      && !!this.months && Number.isInteger(this.months) && this.months >= 6 && this.months <= 360;
  }

  load() {
    this.service.mine().subscribe({
      next: data => this.credits = data,
      error: () => this.message = 'Impossible de charger vos demandes.'
    });
  }

  submit() {
    this.sending = true;
    this.service.create(this.amount!, this.months!).subscribe({
      next: c => {
        this.message = `Demande enregistrée. Référence : ${c.reference}`;
        this.amount = this.months = null;
        this.confirming = this.sending = false;
        this.load();
      },
      error: () => {
        this.message = 'Le dépôt a échoué. Vérifiez "Mes demandes" avant de réessayer.';
        this.confirming = this.sending = false;
      }
    });
  }
}
