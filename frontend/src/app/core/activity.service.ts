import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import { Activity, CreateActivityRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ActivityService {
  private readonly http = inject(HttpClient);

  list(leadId: number): Observable<Activity[]> {
    return this.http.get<Activity[]>(`${API_URL}/leads/${leadId}/activities`);
  }

  create(leadId: number, request: CreateActivityRequest): Observable<Activity> {
    return this.http.post<Activity>(`${API_URL}/leads/${leadId}/activities`, request);
  }
}
