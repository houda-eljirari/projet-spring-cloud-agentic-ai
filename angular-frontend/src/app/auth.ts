import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';
import { from, switchMap } from 'rxjs';

export const keycloak = new Keycloak({
  url: 'http://localhost:8180',
  realm: 'ebank',
  clientId: 'ebank-angular'
});

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('http://localhost:8080/')) {
    return next(req);
  }
  return from(keycloak.updateToken(30)).pipe(
    switchMap(() => next(req.clone({ setHeaders: { Authorization: `Bearer ${keycloak.token}` } })))
  );
};

export const conseillerGuard: CanActivateFn = () =>
  keycloak.hasRealmRole('CONSEILLER') || inject(Router).createUrlTree(['/chat']);
