export type Role = 'ADMIN' | 'MANAGER' | 'SALES_REP';

export type LeadStatus =
  | 'NEW'
  | 'CONTACTED'
  | 'QUALIFIED'
  | 'PROPOSAL'
  | 'NEGOTIATION'
  | 'WON'
  | 'LOST';

export type LeadSource =
  | 'WEBSITE'
  | 'REFERRAL'
  | 'COLD_CALL'
  | 'SOCIAL_MEDIA'
  | 'EVENT'
  | 'OTHER';

export type ActivityType = 'NOTE' | 'CALL' | 'EMAIL' | 'MEETING';

export type FollowUpStatus = 'PENDING' | 'COMPLETED' | 'CANCELLED';

export const LEAD_STATUSES: LeadStatus[] = [
  'NEW',
  'CONTACTED',
  'QUALIFIED',
  'PROPOSAL',
  'NEGOTIATION',
  'WON',
  'LOST',
];

export const LEAD_SOURCES: LeadSource[] = [
  'WEBSITE',
  'REFERRAL',
  'COLD_CALL',
  'SOCIAL_MEDIA',
  'EVENT',
  'OTHER',
];

export const ACTIVITY_TYPES: ActivityType[] = ['NOTE', 'CALL', 'EMAIL', 'MEETING'];

export const FOLLOW_UP_STATUSES: FollowUpStatus[] = ['PENDING', 'COMPLETED', 'CANCELLED'];

export const ROLES: Role[] = ['ADMIN', 'MANAGER', 'SALES_REP'];

export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
}

export interface UserResponse extends UserSummary {
  role: Role;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserResponse;
}

export interface CreateUserRequest {
  fullName: string;
  email: string;
  password: string;
  role: Role;
}

export interface UpdateRoleRequest {
  role: Role;
}

export interface UpdateStatusRequest {
  active: boolean;
}

export interface LeadSummary {
  id: number;
  firstName: string;
  lastName: string | null;
  email: string | null;
  phone: string | null;
  companyName: string | null;
  status: LeadStatus;
  source: LeadSource;
  estimatedValue: number | null;
  assignedTo: UserSummary | null;
  createdAt: string;
}

export interface Lead extends LeadSummary {
  jobTitle: string | null;
  requirements: string | null;
  createdBy: UserSummary;
  updatedAt: string;
}

export interface CreateLeadRequest {
  firstName: string;
  lastName?: string | null;
  email?: string | null;
  phone?: string | null;
  companyName?: string | null;
  jobTitle?: string | null;
  source?: LeadSource;
  estimatedValue?: number | null;
  requirements?: string | null;
  assignedToId?: number | null;
}

export interface UpdateLeadRequest {
  firstName: string;
  lastName?: string | null;
  email?: string | null;
  phone?: string | null;
  companyName?: string | null;
  jobTitle?: string | null;
  source?: LeadSource;
  estimatedValue?: number | null;
  requirements?: string | null;
}

export interface ChangeLeadStatusRequest {
  status: LeadStatus;
  note?: string | null;
}

export interface AssignLeadRequest {
  assignedToId: number | null;
}

export interface Activity {
  id: number;
  leadId: number;
  type: ActivityType;
  subject: string;
  details: string | null;
  occurredAt: string;
  user: UserSummary;
  createdAt: string;
}

export interface CreateActivityRequest {
  type: ActivityType;
  subject: string;
  details?: string | null;
  occurredAt?: string | null;
}

export interface FollowUp {
  id: number;
  leadId: number;
  title: string;
  notes: string | null;
  dueAt: string;
  status: FollowUpStatus;
  completedAt: string | null;
  assignedTo: UserSummary;
  createdBy: UserSummary;
  createdAt: string;
  updatedAt: string;
}

export interface CreateFollowUpRequest {
  title: string;
  notes?: string | null;
  dueAt: string;
  assignedToId?: number | null;
}

export interface UpdateFollowUpRequest {
  title?: string | null;
  notes?: string | null;
  dueAt?: string | null;
  status?: FollowUpStatus;
}

export interface StatusHistory {
  id: number;
  oldStatus: LeadStatus | null;
  newStatus: LeadStatus;
  note: string | null;
  changedBy: UserSummary;
  changedAt: string;
}

export interface DashboardSummaryResponse {
  leadsByStatus: Record<string, number>;
  openPipelineValue: number;
  overdueFollowUps: number;
  totalLeads: number;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors: Record<string, string> | null;
}
