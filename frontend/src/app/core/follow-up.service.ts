import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
  CreateFollowUpRequest,
  FollowUp,
  FollowUpStatus,
  PageResponse,
  UpdateFollowUpRequest,
} from './models';

@Injectable({ providedIn: 'root' })
export class FollowUpService {
  private readonly http = inject(HttpClient);

  listForLead(leadId: number): Observable<FollowUp[]> {
    return this.http.get<FollowUp[]>(`${API_URL}/leads/${leadId}/follow-ups`);
  }

  create(leadId: number, request: CreateFollowUpRequest): Observable<FollowUp> {
    return this.http.post<FollowUp>(`${API_URL}/leads/${leadId}/follow-ups`, request);
  }

  update(id: number, request: UpdateFollowUpRequest): Observable<FollowUp> {
    return this.http.patch<FollowUp>(`${API_URL}/follow-ups/${id}`, request);
  }

  my(
    status: FollowUpStatus,
    page = 0,
    size = 20,
  ): Observable<PageResponse<FollowUp>> {
    const params = new HttpParams()
      .set('status', status)
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponse<FollowUp>>(`${API_URL}/follow-ups/my`, {
      params,
    });
  }
}
