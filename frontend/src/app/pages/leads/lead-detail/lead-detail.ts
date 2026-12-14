import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ActivityService } from '../../../core/activity.service';
import { AuthService } from '../../../core/auth.service';
import { FollowUpService } from '../../../core/follow-up.service';
import { LeadService } from '../../../core/lead.service';
import {
  ACTIVITY_TYPES,
  Activity,
  ActivityType,
  FollowUp,
  FollowUpStatus,
  Lead,
  LEAD_STATUSES,
  LeadStatus,
  StatusHistory,
  UserResponse,
} from '../../../core/models';
import { UserService } from '../../../core/user.service';
import {
  apiErrorMessage,
  isOverdue,
  labelize,
  localInputToUtc,
} from '../../../shared/format';
import { RevealDirective } from '../../../shared/reveal.directive';
import { UtcDatePipe } from '../../../shared/utc-date.pipe';

type DetailTab = 'overview' | 'activity' | 'follow-ups' | 'history';

function toLocalInput(date: Date): string {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 16);
}

@Component({
  selector: 'app-lead-detail',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    CurrencyPipe,
    UtcDatePipe,
    RevealDirective,
  ],
  templateUrl: './lead-detail.html',
  styleUrl: './lead-detail.scss',
})
export class LeadDetail implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly leadService = inject(LeadService);
  private readonly activityService = inject(ActivityService);
  private readonly followUpService = inject(FollowUpService);
  private readonly userService = inject(UserService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  readonly lead = signal<Lead | null>(null);
  readonly activities = signal<Activity[]>([]);
  readonly followUps = signal<FollowUp[]>([]);
  readonly history = signal<StatusHistory[]>([]);
  readonly users = signal<UserResponse[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly tab = signal<DetailTab>('overview');

  readonly savingStatus = signal(false);
  readonly savingAssign = signal(false);
  readonly savingActivity = signal(false);
  readonly savingFollowUp = signal(false);
  readonly updatingFollowUpId = signal<number | null>(null);

  readonly statuses = LEAD_STATUSES;
  readonly activityTypes = ACTIVITY_TYPES;
  readonly canManage = computed(() => this.auth.isManagerOrAdmin());
  private leadId = 0;

  readonly statusForm = this.fb.nonNullable.group({
    status: ['NEW' as LeadStatus, Validators.required],
    note: [''],
  });

  readonly assignForm = this.fb.group({
    assignedToId: this.fb.control<number | null>(null),
  });

  readonly activityForm = this.fb.nonNullable.group({
    type: ['NOTE' as ActivityType, Validators.required],
    subject: ['', [Validators.required, Validators.maxLength(150)]],
    details: [''],
    occurredAt: [toLocalInput(new Date())],
  });

  readonly followUpForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(150)]],
    notes: [''],
    dueAt: [toLocalInput(new Date(Date.now() + 24 * 60 * 60 * 1000)), Validators.required],
    assignedToId: this.fb.control<number | null>(null),
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (Number.isNaN(id)) {
      this.router.navigate(['/leads']);
      return;
    }

    this.leadId = id;
    this.loadAll();

    if (this.canManage()) {
      this.userService.list().subscribe({
        next: (users) => this.users.set(users.filter((user) => user.active)),
        error: () => undefined,
      });
    }
  }

  loadAll(): void {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      lead: this.leadService.get(this.leadId),
      activities: this.activityService.list(this.leadId),
      followUps: this.followUpService.listForLead(this.leadId),
      history: this.leadService.statusHistory(this.leadId),
    }).subscribe({
      next: ({ lead, activities, followUps, history }) => {
        this.setLead(lead);
        this.activities.set(activities);
        this.followUps.set(followUps);
        this.history.set(history);
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not load this lead'));
        this.loading.set(false);
      },
    });
  }

  changeStatus(): void {
    if (this.statusForm.invalid) {
      return;
    }

    const { status, note } = this.statusForm.getRawValue();
    this.savingStatus.set(true);
    this.error.set('');

    this.leadService
      .changeStatus(this.leadId, { status, note: note.trim() || null })
      .subscribe({
        next: (lead) => {
          this.setLead(lead);
          this.statusForm.controls.note.reset('');
          this.savingStatus.set(false);
          this.loadHistory();
        },
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not change the status'));
          this.savingStatus.set(false);
        },
      });
  }

  changeAssignment(): void {
    if (this.assignForm.invalid) {
      return;
    }

    this.savingAssign.set(true);
    this.error.set('');
    const assignedToId = this.assignForm.controls.assignedToId.value;

    this.leadService.assign(this.leadId, assignedToId).subscribe({
      next: (lead) => {
        this.setLead(lead);
        this.savingAssign.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not reassign this lead'));
        this.savingAssign.set(false);
      },
    });
  }

  addActivity(): void {
    if (this.activityForm.invalid) {
      this.activityForm.markAllAsTouched();
      return;
    }

    const raw = this.activityForm.getRawValue();
    this.savingActivity.set(true);
    this.error.set('');

    this.activityService
      .create(this.leadId, {
        type: raw.type,
        subject: raw.subject.trim(),
        details: raw.details.trim() || null,
        occurredAt: raw.occurredAt ? localInputToUtc(raw.occurredAt) : null,
      })
      .subscribe({
        next: (activity) => {
          this.activities.update((activities) => [activity, ...activities]);
          this.activityForm.reset({
            type: 'NOTE',
            subject: '',
            details: '',
            occurredAt: toLocalInput(new Date()),
          });
          this.savingActivity.set(false);
        },
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not add the activity'));
          this.savingActivity.set(false);
        },
      });
  }

  addFollowUp(): void {
    if (this.followUpForm.invalid) {
      this.followUpForm.markAllAsTouched();
      return;
    }

    const raw = this.followUpForm.getRawValue();
    if (new Date(raw.dueAt).getTime() <= Date.now()) {
      this.error.set('The follow-up due date must be in the future.');
      return;
    }

    this.savingFollowUp.set(true);
    this.error.set('');

    this.followUpService
      .create(this.leadId, {
        title: raw.title.trim(),
        notes: raw.notes.trim() || null,
        dueAt: localInputToUtc(raw.dueAt),
        assignedToId: raw.assignedToId,
      })
      .subscribe({
        next: (followUp) => {
          this.followUps.update((followUps) =>
            [...followUps, followUp].sort((a, b) => a.dueAt.localeCompare(b.dueAt)),
          );
          this.followUpForm.reset({
            title: '',
            notes: '',
            dueAt: toLocalInput(new Date(Date.now() + 24 * 60 * 60 * 1000)),
            assignedToId: this.auth.currentUser()?.id ?? null,
          });
          this.savingFollowUp.set(false);
        },
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not schedule the follow-up'));
          this.savingFollowUp.set(false);
        },
      });
  }

  setFollowUpStatus(followUp: FollowUp, status: FollowUpStatus): void {
    this.updatingFollowUpId.set(followUp.id);
    this.error.set('');

    this.followUpService.update(followUp.id, { status }).subscribe({
      next: (updated) => {
        this.followUps.update((followUps) =>
          followUps.map((item) => (item.id === updated.id ? updated : item)),
        );
        this.updatingFollowUpId.set(null);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not update the follow-up'));
        this.updatingFollowUpId.set(null);
      },
    });
  }

  deleteLead(): void {
    if (!window.confirm('Delete this lead and all of its activity? This cannot be undone.')) {
      return;
    }

    this.leadService.delete(this.leadId).subscribe({
      next: () => this.router.navigate(['/leads']),
      error: (error) => this.error.set(apiErrorMessage(error, 'Could not delete this lead')),
    });
  }

  label(value: string | null | undefined): string {
    return labelize(value);
  }

  overdue(followUp: FollowUp): boolean {
    return isOverdue(followUp.dueAt, followUp.status);
  }

  private setLead(lead: Lead): void {
    this.lead.set(lead);
    this.statusForm.controls.status.setValue(lead.status);
    this.assignForm.controls.assignedToId.setValue(lead.assignedTo?.id ?? null);
    if (this.canManage()) {
      this.followUpForm.controls.assignedToId.setValue(
        lead.assignedTo?.id ?? this.auth.currentUser()?.id ?? null,
      );
    }
  }

  private loadHistory(): void {
    this.leadService.statusHistory(this.leadId).subscribe({
      next: (history) => this.history.set(history),
      error: () => undefined,
    });
  }
}
