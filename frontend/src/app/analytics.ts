import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, effect, ElementRef, inject, OnDestroy, OnInit, signal, viewChild } from '@angular/core';
import { CategoryScale, Chart, Filler, Legend, LinearScale, LineController, LineElement, PointElement, Tooltip } from 'chart.js';
import { Api, errorText } from './api';
import { Session } from './auth';
import { OrderWindow } from './models';

Chart.register(CategoryScale, LinearScale, LineController, LineElement, PointElement, Filler, Legend, Tooltip);

@Component({ imports: [DatePipe, DecimalPipe], template: `
  <header class="page-heading"><div><h1>Analytics</h1><p>Commandes créées par fenêtre de 5 secondes.</p></div>
    <span class="pill stream-state" [attr.data-tone]="connection() === 'En direct' ? 'AVAILABLE' : 'IN_PRODUCTION'">{{ connection() }}</span>
  </header>
  @if (error()) { <p class="alert" role="status">{{ error() }}</p> }
  @if (latest(); as window) {
    <div class="stats-grid">
      <section class="panel stat"><h2>Dernière fenêtre</h2><strong class="stat-window">{{ window.windowStart | date:'HH:mm:ss':'UTC' }} – {{ window.windowEnd | date:'HH:mm:ss':'UTC' }}</strong><span class="muted">Heure UTC</span></section>
      <section class="panel stat"><h2>Commandes</h2><strong>{{ window.count }}</strong><span class="muted">Dans la dernière fenêtre</span></section>
      <section class="panel stat"><h2>Montant total</h2><strong>{{ window.total | number:'1.2-2' }}</strong><span class="muted">Dans la dernière fenêtre</span></section>
    </div>
  }
  <section class="panel">
    <header class="panel-heading"><div><h2>Commandes et montants</h2><span class="muted">Fenêtres UTC · 20 dernières</span></div></header>
    <div class="chart-area" [hidden]="!windows().length"><canvas #canvas role="img" aria-label="Graphique des commandes et des montants par fenêtre UTC"></canvas></div>
    @if (!windows().length) { <p class="empty">Les données apparaîtront dès la première commande.</p> }
  </section>
  <section class="panel">
    <header class="panel-heading"><h2>Fenêtres récentes</h2></header>
    <div class="table-scroll"><table><thead><tr><th>Début (UTC)</th><th>Fin (UTC)</th><th class="num">Commandes</th><th class="num">Montant total</th></tr></thead><tbody>
      @for (window of windows(); track window.windowStart) {
        <tr><td>{{ window.windowStart | date:'dd MMM y, HH:mm:ss':'UTC' }}</td><td>{{ window.windowEnd | date:'HH:mm:ss':'UTC' }}</td><td class="num">{{ window.count }}</td><td class="num">{{ window.total | number:'1.2-2' }}</td></tr>
      } @empty { <tr><td class="empty" colspan="4">Aucune fenêtre disponible.</td></tr> }
    </tbody></table></div>
  </section>
` })
export class AnalyticsPage implements OnInit, OnDestroy {
  private readonly api = inject(Api);
  private readonly session = inject(Session);
  private readonly canvas = viewChild<ElementRef<HTMLCanvasElement>>('canvas');
  private readonly lifetime = new AbortController();
  private chart?: Chart<'line'>;
  private retry?: ReturnType<typeof setTimeout>;
  readonly windows = signal<OrderWindow[]>([]);
  readonly latest = computed(() => this.windows()[0]);
  readonly connection = signal('Connexion…');
  readonly error = signal('');

  constructor() {
    effect(() => {
      const canvas = this.canvas()?.nativeElement;
      const windows = this.windows().slice().reverse();
      if (!canvas || !windows.length) return;
      const labels = windows.map(window => window.windowStart.slice(11, 19));
      const counts = windows.map(window => window.count);
      const totals = windows.map(window => window.total);
      if (!this.chart) {
        this.chart = new Chart(canvas, {
          type: 'line',
          data: { labels, datasets: [
            { label: 'Commandes', data: counts, yAxisID: 'count', borderColor: '#087468', backgroundColor: '#08746833', fill: true, tension: 0.18 },
            { label: 'Montant total', data: totals, yAxisID: 'total', borderColor: '#ae4a16', backgroundColor: '#ae4a16', tension: 0.18 },
          ] },
          options: { responsive: true, maintainAspectRatio: false, animation: false,
            interaction: { intersect: false, mode: 'index' },
            plugins: { legend: { position: 'top', align: 'start' } },
            scales: {
              count: { type: 'linear', position: 'left', beginAtZero: true, ticks: { precision: 0 } },
              total: { type: 'linear', position: 'right', beginAtZero: true, grid: { drawOnChartArea: false } },
            },
          },
        });
      } else {
        this.chart.data.labels = labels;
        this.chart.data.datasets[0].data = counts;
        this.chart.data.datasets[1].data = totals;
        this.chart.update();
      }
    });
  }

  ngOnInit() { void this.connect(); }
  ngOnDestroy() { this.lifetime.abort(); clearTimeout(this.retry); this.chart?.destroy(); }

  private merge(rows: OrderWindow[]) {
    const current = new Map(this.windows().map(window => [window.windowStart, window]));
    for (const window of rows) current.set(window.windowStart, window);
    this.windows.set([...current.values()].sort((a, b) => b.windowStart.localeCompare(a.windowStart)).slice(0, 20));
  }

  private async connect() {
    if (this.lifetime.signal.aborted) return;
    try {
      const history = await this.api.windows();
      if (this.lifetime.signal.aborted) return;
      this.merge(history);
      const token = await this.session.accessToken();
      const response = await fetch(`${this.api.base}/api/query/analytics/stream`, {
        headers: { Accept: 'text/event-stream', Authorization: `Bearer ${token}` }, signal: this.lifetime.signal,
      });
      if (!response.ok || !response.body || !response.headers.get('content-type')?.includes('text/event-stream')) {
        throw new Error(`Le flux Analytics est indisponible (HTTP ${response.status}).`);
      }
      this.connection.set('En direct');
      this.error.set('');
      await this.readStream(response.body);
      throw new Error('Le flux a été interrompu. Reconnexion en cours.');
    } catch (error) {
      if (this.lifetime.signal.aborted) return;
      this.connection.set('Reconnexion…');
      this.error.set(errorText(error));
      this.retry = setTimeout(() => void this.connect(), 3000);
    }
  }

  private async readStream(stream: ReadableStream<Uint8Array>) {
    const reader = stream.getReader();
    const decoder = new TextDecoder();
    let buffer = '';
    try {
      for (;;) {
        const { value, done } = await reader.read();
        if (done) return;
        buffer = (buffer + decoder.decode(value, { stream: true })).replace(/\r\n/g, '\n');
        const frames = buffer.split('\n\n');
        buffer = frames.pop() ?? '';
        for (const frame of frames) {
          const fields = frame.split('\n');
          if (!fields.includes('event:window') && !fields.includes('event: window')) continue;
          const data = fields.filter(line => line.startsWith('data:')).map(line => line.slice(5).trimStart()).join('\n');
          if (data) this.merge([JSON.parse(data) as OrderWindow]);
        }
      }
    } finally { reader.releaseLock(); }
  }
}
