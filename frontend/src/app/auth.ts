import { HttpInterceptorFn } from '@angular/common/http';
import { inject, Injectable, InjectionToken } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';
import { from, switchMap } from 'rxjs';

export interface RuntimeConfig { gatewayUrl: string; keycloakUrl: string; realm: string; clientId: string; }
export const RUNTIME_CONFIG = new InjectionToken<RuntimeConfig>('Runtime configuration');

@Injectable({ providedIn: 'root' })
export class Session {
  private readonly keycloak = inject(Keycloak);

  get authenticated() { return this.keycloak.authenticated === true; }
  get username() { return this.keycloak.tokenParsed?.['preferred_username'] ?? ''; }
  get admin() { return this.keycloak.hasRealmRole('ADMIN'); }
  get canUseApi() { return this.admin || this.keycloak.hasRealmRole('USER'); }

  login() { return this.keycloak.login({ redirectUri: location.origin + '/' }); }
  logout() { return this.keycloak.logout({ redirectUri: location.origin + '/' }); }

  async accessToken() {
    if (!this.authenticated) throw new Error('Une connexion est nécessaire.');
    try {
      await this.keycloak.updateToken(30);
    } catch {
      throw new Error('La session a expiré. Rechargez la page pour vous reconnecter.');
    }
    if (!this.keycloak.token) throw new Error('La session a expiré.');
    return this.keycloak.token;
  }
}

export const accessGuard: CanActivateFn = route => {
  const session = inject(Session);
  const router = inject(Router);
  if (!session.authenticated) return router.createUrlTree(['/']);
  if (!session.canUseApi || (route.data['admin'] && !session.admin)) return router.createUrlTree(['/acces-refuse']);
  return true;
};

export const bearerInterceptor: HttpInterceptorFn = (request, next) => {
  const gateway = inject(RUNTIME_CONFIG).gatewayUrl;
  const session = inject(Session);
  if (!request.url.startsWith(`${gateway}/api/`)) return next(request);
  return from(session.accessToken()).pipe(switchMap(token => next(request.clone({
    setHeaders: { Authorization: `Bearer ${token}` },
  }))));
};
