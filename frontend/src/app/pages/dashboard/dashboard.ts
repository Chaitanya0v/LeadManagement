import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, map, of } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { DashboardService } from '../../core/dashboard.service';
import { FollowUpService } from '../../core/follow-up.service';
import {
  DashboardSummaryResponse,
  FollowUp,
  LEAD_STATUSES,
  LeadStatus,
} from '../../core/models';
import { apiErrorMessage, isOverdue, labelize } from '../../shared/format';
import { RevealDirective } from '../../shared/reveal.directive';

@Component({
  selector: 'app-dashboard',
  imports: [CurrencyPipe, RouterLink, RevealDirective],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly followUpService = inject(FollowUpService);
  private readonly auth = inject(AuthService);

  readonly summary = signal<DashboardSummaryResponse | null>(null);
  readonly nextFollowUps = signal<FollowUp[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly statuses = LEAD_STATUSES;
  readonly todayLabel = new Intl.DateTimeFormat(undefined, {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  }).format(new Date());

  readonly firstName = computed(
    () => this.auth.currentUser()?.fullName.trim().split(/\s+/)[0] ?? 'there',
  );
  readonly wonCount = computed(() => this.count('WON'));
  readonly winRate = computed(() => {
    const total = this.summary()?.totalLeads ?? 0;
    return total > 0 ? Math.round((this.wonCount() / total) * 100) : 0;
  });
  readonly totalStatusCount = computed(() =>
    this.statuses.reduce((sum, status) => sum + this.count(status), 0),
  );

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      summary: this.dashboardService.summary(),
      nextFollowUps: this.followUpService.my('PENDING', 0, 5).pipe(
        map((response) => response.content),
        catchError(() => of([])),
      ),
    }).subscribe({
      next: ({ summary, nextFollowUps }) => {
        this.summary.set(summary);
        this.nextFollowUps.set(nextFollowUps);
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not load the dashboard'));
        this.loading.set(false);
      },
    });
  }

  label(status: LeadStatus): string {
    return labelize(status);
  }

  count(status: LeadStatus): number {
    return this.summary()?.leadsByStatus[status] ?? 0;
  }

  share(status: LeadStatus): number {
    const total = this.totalStatusCount();
    return total > 0 ? (this.count(status) / total) * 100 : 0;
  }

  shortDue(value: string): string {
    const date = new Date(value.endsWith('Z') ? value : `${value}Z`);
    return new Intl.DateTimeFormat(undefined, {
      month: 'short',
      day: 'numeric',
      hour: 'numeric',
      minute: '2-digit',
    }).format(date);
  }

  overdue(followUp: FollowUp): boolean {
    return isOverdue(followUp.dueAt, followUp.status);
  }
}
