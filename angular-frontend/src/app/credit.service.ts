import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

export interface Credit {
  reference: string;
  clientUsername: string;
  amount: number;
  durationMonths: number;
  channel: 'ANGULAR' | 'TELEGRAM';
  status: 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE';
  createdAt: string;
  decisionReason: string | null;
}

export interface Dashboard {
  pending: number;
  accepted: number;
  rejected: number;
  averageDecisionMinutes: number | null;
}

@Injectable({ providedIn: 'root' })
export class CreditService {
  private http = inject(HttpClient);
  private api = 'http://localhost:8080/credit-service/api';

  create(amount: number, durationMonths: number) {
    return this.http.post<Credit>(`${this.api}/credits`, { amount, durationMonths });
  }

  linkCode() {
    return this.http.post<{ code: string }>(`${this.api}/telegram/link-code`, {});
  }

  mine() {
    return this.http.get<Credit[]>(`${this.api}/credits/mine`);
  }

  all() {
    return this.http.get<Credit[]>(`${this.api}/credits`);
  }

  decide(reference: string, accepted: boolean, reason: string) {
    return this.http.post<Credit>(`${this.api}/credits/${reference}/decision`, { accepted, reason });
  }

  dashboard(from: string, to: string) {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<Dashboard>(`${this.api}/dashboard`, { params });
  }
}
