import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
  AssignLeadRequest,
  ChangeLeadStatusRequest,
  CreateLeadRequest,
  Lead,
  LeadSummary,
  PageResponse,
  StatusHistory,
  UpdateLeadRequest,
} from './models';

export interface LeadListFilters {
  page?: number;
  size?: number;
  status?: string;
  source?: string;
  assignedTo?: number | null;
  q?: string;
}

@Injectable({ providedIn: 'root' })
export class LeadService {
  private readonly http = inject(HttpClient);

  list(filters: LeadListFilters = {}): Observable<PageResponse<LeadSummary>> {
    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 20);

    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.source) {
      params = params.set('source', filters.source);
    }
    if (filters.assignedTo != null) {
      params = params.set('assignedTo', filters.assignedTo);
    }
    if (filters.q?.trim()) {
      params = params.set('q', filters.q.trim());
    }

    return this.http.get<PageResponse<LeadSummary>>(`${API_URL}/leads`, { params });
  }

  get(id: number): Observable<Lead> {
    return this.http.get<Lead>(`${API_URL}/leads/${id}`);
  }

  create(request: CreateLeadRequest): Observable<Lead> {
    return this.http.post<Lead>(`${API_URL}/leads`, request);
  }

  update(id: number, request: UpdateLeadRequest): Observable<Lead> {
    return this.http.put<Lead>(`${API_URL}/leads/${id}`, request);
  }

  changeStatus(id: number, request: ChangeLeadStatusRequest): Observable<Lead> {
    return this.http.patch<Lead>(`${API_URL}/leads/${id}/status`, request);
  }

  assign(id: number, assignedToId: number | null): Observable<Lead> {
    const request: AssignLeadRequest = { assignedToId };
    return this.http.patch<Lead>(`${API_URL}/leads/${id}/assign`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/leads/${id}`);
  }

  statusHistory(id: number): Observable<StatusHistory[]> {
    return this.http.get<StatusHistory[]>(`${API_URL}/leads/${id}/status-history`);
  }
}
