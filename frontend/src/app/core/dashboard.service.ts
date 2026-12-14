import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import { DashboardSummaryResponse } from './models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);

  summary(): Observable<DashboardSummaryResponse> {
    return this.http.get<DashboardSummaryResponse>(`${API_URL}/dashboard/summary`);
  }
}
