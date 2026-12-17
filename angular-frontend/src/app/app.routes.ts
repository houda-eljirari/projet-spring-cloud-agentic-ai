import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { CustomersComponent } from './components/customers/customers.component';
import { AccountsComponent } from './components/accounts/accounts.component';
import { ChatComponent } from './components/chat/chat.component';
import { MyCreditsComponent } from './components/my-credits/my-credits.component';
import { AdvisorComponent } from './components/advisor/advisor.component';
import { NotificationsComponent } from './components/notifications/notifications.component';
import { conseillerGuard, keycloak } from './auth';

const clientGuard: CanActivateFn = () =>
  keycloak.hasRealmRole('CLIENT') || inject(Router).createUrlTree(['/chat']);

export const routes: Routes = [
  { path: 'mes-credits', component: MyCreditsComponent, canActivate: [clientGuard] },
  { path: 'notifications', component: NotificationsComponent, canActivate: [clientGuard] },
  { path: 'conseiller', component: AdvisorComponent, canActivate: [conseillerGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [conseillerGuard] },
  { path: 'accounts', component: AccountsComponent, canActivate: [conseillerGuard] },
  { path: 'chat', component: ChatComponent },
  { path: '', redirectTo: '/chat', pathMatch: 'full' }
];
