import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FollowUpService } from '../../core/follow-up.service';
import { FollowUp, FollowUpStatus } from '../../core/models';
import { apiErrorMessage, isOverdue, labelize } from '../../shared/format';
import { RevealDirective } from '../../shared/reveal.directive';
import { UtcDatePipe } from '../../shared/utc-date.pipe';

@Component({
  selector: 'app-follow-ups',
  imports: [RouterLink, UtcDatePipe, RevealDirective],
  templateUrl: './follow-ups.html',
  styleUrl: './follow-ups.scss',
})
export class FollowUps implements OnInit {
  private readonly followUpService = inject(FollowUpService);

  readonly status = signal<FollowUpStatus>('PENDING');
  readonly followUps = signal<FollowUp[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly updatingId = signal<number | null>(null);
  readonly page = signal(0);
  readonly size = 20;
  readonly totalElements = signal(0);
  readonly totalPages = signal(0);

  readonly statuses: FollowUpStatus[] = ['PENDING', 'COMPLETED', 'CANCELLED'];

  readonly groups = computed(() => {
    const groups = new Map<string, { key: string; label: string; items: FollowUp[] }>();

    for (const followUp of this.followUps()) {
      const key = this.localDate(followUp.dueAt);
      const group = groups.get(key) ?? {
        key,
        label: this.dayLabel(key),
        items: [],
      };
      group.items.push(followUp);
      groups.set(key, group);
    }

    return [...groups.values()].sort((a, b) => a.key.localeCompare(b.key));
  });

  ngOnInit(): void {
    this.load();
  }

  setStatus(status: FollowUpStatus): void {
    this.status.set(status);
    this.page.set(0);
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    this.followUpService.my(this.status(), this.page(), this.size).subscribe({
      next: (response) => {
        this.followUps.set(response.content);
        this.totalElements.set(response.totalElements);
        this.totalPages.set(response.totalPages);
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not load follow-ups'));
        this.loading.set(false);
      },
    });
  }

  updateStatus(followUp: FollowUp, status: FollowUpStatus): void {
    this.updatingId.set(followUp.id);
    this.error.set('');

    this.followUpService.update(followUp.id, { status }).subscribe({
      next: () => {
        this.updatingId.set(null);
        this.load();
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not update the follow-up'));
        this.updatingId.set(null);
      },
    });
  }

  label(value: string): string {
    return labelize(value);
  }

  overdue(followUp: FollowUp): boolean {
    return isOverdue(followUp.dueAt, followUp.status);
  }

  timeLabel(value: string): string {
    return new Intl.DateTimeFormat(undefined, {
      hour: 'numeric',
      minute: '2-digit',
    }).format(this.parseUtc(value));
  }

  private localDate(value: string): string {
    const date = this.parseUtc(value);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private dayLabel(key: string): string {
    const date = new Date(`${key}T00:00:00`);
    const today = new Date();
    const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
    const tomorrow = new Date(today.getFullYear(), today.getMonth(), today.getDate() + 1);
    const tomorrowKey = `${tomorrow.getFullYear()}-${String(tomorrow.getMonth() + 1).padStart(2, '0')}-${String(tomorrow.getDate()).padStart(2, '0')}`;

    if (key === todayKey) {
      return 'Today';
    }
    if (key === tomorrowKey) {
      return 'Tomorrow';
    }

    return new Intl.DateTimeFormat(undefined, {
      weekday: 'long',
      month: 'long',
      day: 'numeric',
    }).format(date);
  }

  private parseUtc(value: string): Date {
    return new Date(value.endsWith('Z') ? value : `${value}Z`);
  }

  previousPage(): void {
    if (this.page() > 0) {
      this.page.update((page) => page - 1);
      this.load();
    }
  }

  nextPage(): void {
    if (this.page() + 1 < this.totalPages()) {
      this.page.update((page) => page + 1);
      this.load();
    }
  }

  pageStart(): number {
    return this.totalElements() === 0 ? 0 : this.page() * this.size + 1;
  }

  pageEnd(): number {
    return Math.min((this.page() + 1) * this.size, this.totalElements());
  }
}
