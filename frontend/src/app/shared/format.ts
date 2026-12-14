import { HttpErrorResponse } from '@angular/common/http';

export function labelize(value: string | null | undefined): string {
  if (!value) {
    return '';
  }

  return value
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, (character) => character.toUpperCase());
}

export function personName(
  person: { firstName?: string | null; lastName?: string | null } | null | undefined,
): string {
  if (!person) {
    return '';
  }

  return [person.firstName, person.lastName].filter(Boolean).join(' ');
}

export function isOverdue(dueAt: string | null | undefined, status: string | null | undefined): boolean {
  if (!dueAt || status !== 'PENDING') {
    return false;
  }

  const due = new Date(dueAt.endsWith('Z') ? dueAt : `${dueAt}Z`);
  return due.getTime() < Date.now();
}

export function apiErrorMessage(error: unknown, fallback = 'Something went wrong'): string {
  if (error instanceof HttpErrorResponse) {
    const message = error.error?.message;
    if (typeof message === 'string' && message.trim()) {
      return message;
    }
    if (error.status === 0) {
      return 'Cannot reach the API. Is the backend running?';
    }
    return error.statusText || fallback;
  }

  if (error instanceof Error && error.message) {
    return error.message;
  }

  return fallback;
}

export function localInputToUtc(value: string): string {
  return new Date(value).toISOString().slice(0, 19);
}
