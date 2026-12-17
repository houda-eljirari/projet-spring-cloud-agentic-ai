import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { keycloak } from '../../auth';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bg-dark">
      <div class="container-fluid">
        <span class="navbar-brand fw-bold text-primary">EBank Agentic AI</span>
        <ul class="navbar-nav me-auto">
          @if (isClient) {
            <li class="nav-item"><a class="nav-link" routerLink="/mes-credits" routerLinkActive="active">Mes crédits</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/notifications" routerLinkActive="active">Notifications</a></li>
          }
          @if (isConseiller) {
            <li class="nav-item"><a class="nav-link" routerLink="/conseiller" routerLinkActive="active">Demandes</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/customers" routerLinkActive="active">Clients</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/accounts" routerLinkActive="active">Comptes</a></li>
          }
            <li class="nav-item"><a class="nav-link" routerLink="/chat" routerLinkActive="active">Chatbot AI</a></li>
        </ul>
        <span class="navbar-text me-3">{{ username }}</span>
        <button class="btn btn-outline-light btn-sm" (click)="logout()">Déconnexion</button>
      </div>
    </nav>
  `
})
export class NavbarComponent {
  isClient = keycloak.hasRealmRole('CLIENT');
  isConseiller = keycloak.hasRealmRole('CONSEILLER');
  username = keycloak.tokenParsed?.['preferred_username'];

  logout(): void {
    keycloak.logout({ redirectUri: 'http://localhost:4200/' });
  }
}
