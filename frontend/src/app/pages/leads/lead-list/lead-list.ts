import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';
import { LeadService } from '../../../core/lead.service';
import {
  LEAD_SOURCES,
  LEAD_STATUSES,
  LeadSource,
  LeadStatus,
  LeadSummary,
  UserResponse,
} from '../../../core/models';
import { UserService } from '../../../core/user.service';
import { apiErrorMessage, labelize } from '../../../shared/format';
import { RevealDirective } from '../../../shared/reveal.directive';
import { UtcDatePipe } from '../../../shared/utc-date.pipe';

@Component({
  selector: 'app-lead-list',
  imports: [FormsModule, RouterLink, CurrencyPipe, UtcDatePipe, RevealDirective],
  templateUrl: './lead-list.html',
  styleUrl: './lead-list.scss',
})
export class LeadList implements OnInit {
  private readonly leadService = inject(LeadService);
  private readonly userService = inject(UserService);
  readonly auth = inject(AuthService);

  readonly leads = signal<LeadSummary[]>([]);
  readonly users = signal<UserResponse[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly page = signal(0);
  readonly size = 20;
  readonly totalElements = signal(0);
  readonly totalPages = signal(0);

  readonly statuses = LEAD_STATUSES;
  readonly sources = LEAD_SOURCES;

  statusFilter: LeadStatus | '' = '';
  sourceFilter: LeadSource | '' = '';
  assignedToFilter: number | null = null;
  search = '';

  ngOnInit(): void {
    if (this.auth.isManagerOrAdmin()) {
      this.userService.list().subscribe({
        next: (users) => this.users.set(users),
        error: () => undefined,
      });
    }

    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    this.leadService
      .list({
        page: this.page(),
        size: this.size,
        status: this.statusFilter || undefined,
        source: this.sourceFilter || undefined,
        assignedTo: this.assignedToFilter,
        q: this.search,
      })
      .subscribe({
        next: (response) => {
          this.leads.set(response.content);
          this.totalElements.set(response.totalElements);
          this.totalPages.set(response.totalPages);
          this.loading.set(false);
        },
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not load leads'));
          this.loading.set(false);
        },
      });
  }

  applyFilters(): void {
    this.page.set(0);
    this.load();
  }

  clearFilters(): void {
    this.statusFilter = '';
    this.sourceFilter = '';
    this.assignedToFilter = null;
    this.search = '';
    this.applyFilters();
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

  label(value: string): string {
    return labelize(value);
  }

  pageStart(): number {
    return this.totalElements() === 0 ? 0 : this.page() * this.size + 1;
  }

  pageEnd(): number {
    return Math.min((this.page() + 1) * this.size, this.totalElements());
  }

  initials(lead: LeadSummary): string {
    return `${lead.firstName.charAt(0)}${lead.lastName?.charAt(0) ?? ''}`.toUpperCase();
  }
}
