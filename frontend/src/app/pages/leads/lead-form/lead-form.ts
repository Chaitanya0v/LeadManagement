import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';
import { LeadService } from '../../../core/lead.service';
import {
  LEAD_SOURCES,
  LeadSource,
  UserResponse,
} from '../../../core/models';
import { UserService } from '../../../core/user.service';
import { apiErrorMessage, labelize } from '../../../shared/format';
import { RevealDirective } from '../../../shared/reveal.directive';

@Component({
  selector: 'app-lead-form',
  imports: [ReactiveFormsModule, RouterLink, RevealDirective],
  templateUrl: './lead-form.html',
  styleUrl: './lead-form.scss',
})
export class LeadForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly leadService = inject(LeadService);
  private readonly userService = inject(UserService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  readonly sources = LEAD_SOURCES;
  readonly users = signal<UserResponse[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly leadId = signal<number | null>(null);
  private originalAssignedToId: number | null = null;

  readonly form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: [''],
    email: ['', [Validators.email, Validators.maxLength(150)]],
    phone: ['', [Validators.maxLength(30)]],
    companyName: ['', [Validators.maxLength(150)]],
    jobTitle: ['', [Validators.maxLength(100)]],
    source: ['OTHER' as LeadSource],
    estimatedValue: this.fb.control<number | null>(null, [Validators.min(0)]),
    requirements: [''],
    assignedToId: this.fb.control<number | null>(null),
  });

  get isEdit(): boolean {
    return this.leadId() !== null;
  }

  ngOnInit(): void {
    if (this.auth.isManagerOrAdmin()) {
      this.userService.list().subscribe({
        next: (users) => this.users.set(users.filter((user) => user.active)),
        error: () => undefined,
      });
    }

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      if (Number.isNaN(id)) {
        this.router.navigate(['/leads']);
        return;
      }

      this.leadId.set(id);
      this.loadLead(id);
    }
  }

  loadLead(id: number): void {
    this.loading.set(true);
    this.error.set('');

    this.leadService.get(id).subscribe({
      next: (lead) => {
        this.originalAssignedToId = lead.assignedTo?.id ?? null;
        this.form.patchValue({
          firstName: lead.firstName,
          lastName: lead.lastName ?? '',
          email: lead.email ?? '',
          phone: lead.phone ?? '',
          companyName: lead.companyName ?? '',
          jobTitle: lead.jobTitle ?? '',
          source: lead.source,
          estimatedValue: lead.estimatedValue,
          requirements: lead.requirements ?? '',
          assignedToId: this.originalAssignedToId,
        });
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not load this lead'));
        this.loading.set(false);
      },
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    if (!raw.email.trim() && !raw.phone.trim()) {
      this.error.set('Enter an email address or a phone number.');
      return;
    }

    this.saving.set(true);
    this.error.set('');

    const payload = {
      firstName: raw.firstName.trim(),
      lastName: raw.lastName.trim() || null,
      email: raw.email.trim() || null,
      phone: raw.phone.trim() || null,
      companyName: raw.companyName.trim() || null,
      jobTitle: raw.jobTitle.trim() || null,
      source: raw.source,
      estimatedValue: raw.estimatedValue,
      requirements: raw.requirements.trim() || null,
    };

    if (this.isEdit) {
      const id = this.leadId()!;
      this.leadService.update(id, payload).subscribe({
        next: () => this.finishEdit(id, raw.assignedToId),
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not save this lead'));
          this.saving.set(false);
        },
      });
      return;
    }

    this.leadService
      .create({
        ...payload,
        assignedToId: raw.assignedToId,
      })
      .subscribe({
        next: (lead) => this.router.navigate(['/leads', lead.id]),
        error: (error) => {
          this.error.set(apiErrorMessage(error, 'Could not create this lead'));
          this.saving.set(false);
        },
      });
  }

  private finishEdit(id: number, assignedToId: number | null): void {
    if (!this.auth.isManagerOrAdmin() || assignedToId === this.originalAssignedToId) {
      this.router.navigate(['/leads', id]);
      return;
    }

    this.leadService.assign(id, assignedToId).subscribe({
      next: () => this.router.navigate(['/leads', id]),
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Lead saved, but assignment failed'));
        this.saving.set(false);
      },
    });
  }

  label(value: string): string {
    return labelize(value);
  }
}
