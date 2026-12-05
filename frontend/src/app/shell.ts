import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Session } from './auth';

@Component({
  selector: 'app-root', imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <a class="skip" href="#contenu">Aller au contenu</a>
    <div class="shell" [class.guest]="!session.authenticated">
      <aside class="sidebar" aria-label="Navigation principale">
        <a class="brand" routerLink="/" aria-label="Order Management, accueil">
          <span class="brand-mark" aria-hidden="true"><i></i><i></i><i></i></span>
          <span>Order<br><strong>Management</strong></span>
        </a>
        @if (session.authenticated && session.canUseApi) {
          <nav>
            <a routerLink="/commandes" routerLinkActive="active" ariaCurrentWhenActive="page"><span aria-hidden="true">▤</span> Commandes</a>
            <a routerLink="/clients" routerLinkActive="active" ariaCurrentWhenActive="page"><span aria-hidden="true">◉</span> Clients</a>
            <a routerLink="/catalogue" routerLinkActive="active" ariaCurrentWhenActive="page"><span aria-hidden="true">◫</span> Catalogue</a>
            <a routerLink="/analytics" routerLinkActive="active" ariaCurrentWhenActive="page"><span aria-hidden="true">▥</span> Analytics</a>
          </nav>
        }
        <p class="sidebar-foot">Projet ENSET</p>
      </aside>
      <div class="workspace">
        <header class="topbar">
          <span class="topbar-title">Gestion des commandes</span>
          @if (session.authenticated) {
            <div class="account">
              <span class="avatar" aria-hidden="true">{{ session.username.slice(0, 1).toUpperCase() }}</span>
              <span class="account-name"><strong>{{ session.username }}</strong><small>{{ session.admin ? 'Administrateur' : 'Utilisateur' }}</small></span>
              <button class="button plain" type="button" (click)="session.logout()">Déconnexion</button>
            </div>
          } @else {
            <button class="button plain" type="button" (click)="session.login()">Connexion</button>
          }
        </header>
        <main id="contenu" class="content"><router-outlet /></main>
      </div>
    </div>
  `,
})
export class AppShell { readonly session = inject(Session); }

@Component({ imports: [RouterLink], template: `
  <section class="welcome panel">
    <div class="welcome-copy">
      <h1>Gestion des commandes</h1>
      <p>Consultez les commandes, les clients et le catalogue. Suivez les commandes créées en temps réel.</p>
      @if (session.authenticated) {
        <a class="button primary" routerLink="/commandes">Voir les commandes</a>
      } @else {
        <button class="button primary" type="button" (click)="session.login()">Se connecter avec Keycloak</button>
      }
    </div>
  </section>
` })
export class HomePage { readonly session = inject(Session); }

@Component({ imports: [RouterLink], template: `
  <section class="panel welcome"><div class="welcome-copy">
    <h1>Accès refusé</h1><p>Votre rôle ne permet pas d’ouvrir cette page.</p>
    <a class="button primary" routerLink="/">Retour à l’accueil</a>
  </div></section>
` })
export class AccessDenied {}
