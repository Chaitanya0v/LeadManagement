import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { Role, ROLES, UserResponse } from '../../core/models';
import { UserService } from '../../core/user.service';
import { apiErrorMessage, labelize } from '../../shared/format';
import { RevealDirective } from '../../shared/reveal.directive';
import { UtcDatePipe } from '../../shared/utc-date.pipe';

@Component({
  selector: 'app-users',
  imports: [FormsModule, ReactiveFormsModule, UtcDatePipe, RevealDirective],
  templateUrl: './users.html',
  styleUrl: './users.scss',
})
export class Users implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly userService = inject(UserService);
  readonly auth = inject(AuthService);

  readonly users = signal<UserResponse[]>([]);
  readonly roles = ROLES;
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly updatingId = signal<number | null>(null);
  readonly error = signal('');
  readonly success = signal('');
  readonly activeCount = computed(() => this.users().filter((user) => user.active).length);

  readonly form = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    role: ['SALES_REP' as Role, Validators.required],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    this.userService.list().subscribe({
      next: (users) => {
        this.users.set(users);
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not load users'));
        this.loading.set(false);
      },
    });
  }

  create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.error.set('');
    this.success.set('');

    this.userService.create(this.form.getRawValue()).subscribe({
      next: (user) => {
        this.users.update((users) => [...users, user]);
        this.form.reset({
          fullName: '',
          email: '',
          password: '',
          role: 'SALES_REP',
        });
        this.success.set(`${user.fullName} was added.`);
        this.saving.set(false);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not create the user'));
        this.saving.set(false);
      },
    });
  }

  changeRole(user: UserResponse, role: string): void {
    if (!ROLES.includes(role as Role) || role === user.role) {
      return;
    }

    this.updatingId.set(user.id);
    this.error.set('');
    this.success.set('');

    this.userService.updateRole(user.id, role as Role).subscribe({
      next: (updated) => {
        this.replaceUser(updated);
        this.updatingId.set(null);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not update the role'));
        this.updatingId.set(null);
        this.load();
      },
    });
  }

  toggleStatus(user: UserResponse): void {
    this.updatingId.set(user.id);
    this.error.set('');
    this.success.set('');

    this.userService.updateStatus(user.id, !user.active).subscribe({
      next: (updated) => {
        this.replaceUser(updated);
        this.success.set(
          `${updated.fullName} is now ${updated.active ? 'active' : 'inactive'}.`,
        );
        this.updatingId.set(null);
      },
      error: (error) => {
        this.error.set(apiErrorMessage(error, 'Could not update the user'));
        this.updatingId.set(null);
      },
    });
  }

  label(value: string): string {
    return labelize(value);
  }

  isSelf(user: UserResponse): boolean {
    return user.id === this.auth.currentUser()?.id;
  }

  initials(name: string): string {
    return name
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part.charAt(0))
      .join('')
      .toUpperCase();
  }

  private replaceUser(updated: UserResponse): void {
    this.users.update((users) =>
      users.map((user) => (user.id === updated.id ? updated : user)),
    );
  }
}
