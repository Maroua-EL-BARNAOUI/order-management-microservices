import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideKeycloak } from 'keycloak-angular';
import { AppShell } from './app/shell';
import { bearerInterceptor, RUNTIME_CONFIG, RuntimeConfig } from './app/auth';
import { routes } from './app/routes';

registerLocaleData(localeFr);

async function main() {
  const response = await fetch('/config.json', { cache: 'no-store' });
  if (!response.ok) throw new Error('Configuration du frontend indisponible.');
  const config: RuntimeConfig = await response.json();
  config.gatewayUrl = config.gatewayUrl.replace(/\/$/, '');
  await bootstrapApplication(AppShell, { providers: [
    { provide: LOCALE_ID, useValue: 'fr' },
    { provide: RUNTIME_CONFIG, useValue: config },
    provideRouter(routes), provideHttpClient(withInterceptors([bearerInterceptor])),
    provideKeycloak({
      config: { url: config.keycloakUrl, realm: config.realm, clientId: config.clientId },
      initOptions: { onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false },
    }),
  ] });
}

main().catch(() => {
  const message = document.createElement('p');
  message.className = 'bootstrap-error';
  message.textContent = 'Le portail n’a pas pu démarrer. Vérifiez les services locaux puis rechargez la page.';
  document.body.append(message);
});
