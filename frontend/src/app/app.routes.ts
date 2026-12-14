import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth.guard';
import { Shell } from './layout/shell/shell';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/login/login').then((module) => module.Login),
  },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./pages/dashboard/dashboard').then((module) => module.Dashboard),
      },
      {
        path: 'leads',
        loadComponent: () =>
          import('./pages/leads/lead-list/lead-list').then((module) => module.LeadList),
      },
      {
        path: 'leads/new',
        loadComponent: () =>
          import('./pages/leads/lead-form/lead-form').then((module) => module.LeadForm),
      },
      {
        path: 'leads/:id/edit',
        loadComponent: () =>
          import('./pages/leads/lead-form/lead-form').then((module) => module.LeadForm),
      },
      {
        path: 'leads/:id',
        loadComponent: () =>
          import('./pages/leads/lead-detail/lead-detail').then(
            (module) => module.LeadDetail,
          ),
      },
      {
        path: 'follow-ups',
        loadComponent: () =>
          import('./pages/follow-ups/follow-ups').then((module) => module.FollowUps),
      },
      {
        path: 'users',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () => import('./pages/users/users').then((module) => module.Users),
      },
      {
        path: '**',
        loadComponent: () =>
          import('./pages/not-found/not-found').then((module) => module.NotFound),
      },
    ],
  },
];
