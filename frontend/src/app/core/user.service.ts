import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
  CreateUserRequest,
  Role,
  UpdateRoleRequest,
  UpdateStatusRequest,
  UserResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);

  list(): Observable<UserResponse[]> {
    return this.http.get<UserResponse[]>(`${API_URL}/users`);
  }

  create(request: CreateUserRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(`${API_URL}/users`, request);
  }

  updateRole(id: number, role: Role): Observable<UserResponse> {
    const request: UpdateRoleRequest = { role };
    return this.http.patch<UserResponse>(`${API_URL}/users/${id}/role`, request);
  }

  updateStatus(id: number, active: boolean): Observable<UserResponse> {
    const request: UpdateStatusRequest = { active };
    return this.http.patch<UserResponse>(`${API_URL}/users/${id}/status`, request);
  }
}
