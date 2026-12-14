# Lead Management — Design Specification

- **Date:** 2026-10-27
- **Project:** LeadManagement
- **Status:** Database implemented and verified; backend implementation pending spec review
- **Stack:** Java 17, Spring Boot 4.x, Spring Data JPA/Hibernate, Spring Security, JWT, MySQL 8+ (local: 9.6), Angular current stable

## 1. Purpose

Lead Management is a small lead-management system for a single company. It lets a small sales team capture leads, assign them to sales reps, track pipeline status, log interactions, schedule follow-ups, and view simple performance data. Access is protected by JWT authentication and role-based authorization.

## 2. Goals

- Secure login with access and refresh tokens.
- Role-based access: `ADMIN`, `MANAGER`, `SALES_REP`.
- Create, read, update, delete, assign, search, filter, and paginate leads.
- Activity timeline per lead.
- Follow-up tasks with due dates and statuses.
- Status history for audit and funnel reporting.
- Angular UI with login, dashboard, lead list/detail/form, and follow-up views.
- Small, understandable codebase suitable for learning.

## 3. Non-goals

- Multi-tenancy.
- Email verification and password reset.
- File attachments.
- Companies, contacts, and deals modules.
- Granular permissions.
- Email, SMS, or push notifications.
- Full CRM reporting and exports.
- Soft delete. The MVP uses hard delete; add `leads.deleted_at` later if recovery is needed.

## 4. Assumptions

- One company.
- Internal users only; a public lead-capture form is out of scope.
- One lead is assigned to one sales rep.
- A lead must have at least one contact method: email or phone.
- Times are stored in UTC.
- MySQL 8+ with InnoDB and `utf8mb4` (the local server is MySQL 9.6).
- The API is stateless except for refresh tokens.
- Java 17 is installed. Maven is not installed, so the backend will use the Maven Wrapper.
- Node 22 is installed. The installed Angular CLI 15 is unsupported on Node 22, so the frontend will be generated with the current Angular CLI via `npx`.

## 5. Architecture

- Monorepo:
  - `backend/` — Spring Boot REST API.
  - `frontend/` — Angular single-page application.
  - `database/` — database creation script and Flyway migrations.
  - `docs/` — design and implementation documentation.
- Backend layers: controller → service → repository → MySQL.
- DTOs are used for requests and responses; entities are not exposed directly.
- Spring Security validates JWTs and enforces role-based access.
- Flyway owns all schema changes.
- Hibernate does not create or validate the schema (`ddl-auto=none`); the database migration is the source of truth.
- The backend connects with a dedicated MySQL user limited to the `lead_management` database; credentials come from environment variables.
- CORS is configured for the Angular development origin.

## 6. Data model

Six core tables:

1. `users`
2. `leads`
3. `lead_activities`
4. `follow_ups`
5. `lead_status_history`
6. `refresh_tokens`

### 6.1 Enum values

- **Role:** `ADMIN`, `MANAGER`, `SALES_REP`
- **Lead status:** `NEW`, `CONTACTED`, `QUALIFIED`, `PROPOSAL`, `NEGOTIATION`, `WON`, `LOST`
- **Lead source:** `WEBSITE`, `REFERRAL`, `COLD_CALL`, `SOCIAL_MEDIA`, `EVENT`, `OTHER`
- **Activity type:** `NOTE`, `CALL`, `EMAIL`, `MEETING`
- **Follow-up status:** `PENDING`, `COMPLETED`, `CANCELLED`

### 6.2 Relationships

- `users` 1:N `leads` through `assigned_to` and `created_by`
- `users` 1:N `lead_activities`
- `users` 1:N `follow_ups` through `assigned_to` and `created_by`
- `users` 1:N `lead_status_history`
- `users` 1:N `refresh_tokens`
- `leads` 1:N `lead_activities`
- `leads` 1:N `follow_ups`
- `leads` 1:N `lead_status_history`

### 6.3 Delete rules

- `leads.assigned_to` → `ON DELETE SET NULL`
- `leads.created_by` → `ON DELETE RESTRICT`
- `lead_activities.lead_id`, `follow_ups.lead_id`, `lead_status_history.lead_id` → `ON DELETE CASCADE`
- Other user references (`leads.created_by`, `lead_activities.user_id`, `follow_ups.assigned_to`, `follow_ups.created_by`, `lead_status_history.changed_by`) → `ON DELETE RESTRICT`; deactivate users instead of deleting them.
- `refresh_tokens.user_id` → `ON DELETE CASCADE`

### 6.4 Indexes

- `users`: unique `email`
- `leads`: `(assigned_to, status)`, `status`, `created_at`, `email`
- `lead_activities`: `(lead_id, occurred_at)`, `(user_id, occurred_at)`
- `follow_ups`: `(assigned_to, status, due_at)`, `(lead_id, due_at)`
- `lead_status_history`: `(lead_id, changed_at)`
- `refresh_tokens`: unique `token_hash`, `(user_id, expires_at)`

### 6.5 Database scripts

- `database/00_create_database.sql` — creates the `lead_management` database.
- `database/migrations/V1__create_core_tables.sql` — creates the six tables, constraints, and indexes.
- `database/seed/01_admin.sql` — creates the initial development administrator.

### 6.6 Local database setup

- The backend connects as `lead_app`, which has privileges only on `lead_management`.
- Database credentials and the JWT signing secret live in `.env`, which is excluded by `.gitignore`.
- The development administrator is `admin@leadmanagement.local`. Its password is documented separately and must be changed after the first login.
- The six tables and all 10 foreign keys were verified against the local MySQL server on 2026-10-27.

## 7. Authentication and authorization

### 7.1 Login

- Login uses email and password.
- Passwords are verified with BCrypt.
- Inactive users are rejected.

### 7.2 Access token

- JWT signed with an HMAC secret.
- Expires after 15 minutes.
- Claims: `sub` (user id), `email`, `role`, `iat`, `exp`.
- Sent by the client as `Authorization: Bearer <token>`.
- Not stored in the database.
- The signing secret is loaded from an environment variable and is never committed.

### 7.3 Refresh token

- A cryptographically random 256-bit token.
- Only the SHA-256 hash is stored in `refresh_tokens`.
- Expires after 7 days.
- On refresh: validate the hash, revocation status, and expiry; rotate the token; revoke the old one.
- On logout: set `revoked_at`.
- Expired and revoked tokens are cleaned up periodically.

### 7.4 Authorization matrix

| Action | ADMIN | MANAGER | SALES_REP |
|---|---|---|---|
| Manage users | Yes | No | No |
| View all leads | Yes | Yes | No |
| View own assigned leads | Yes | Yes | Yes |
| Create a lead | Yes | Yes | Yes |
| Edit any lead | Yes | Yes | No |
| Edit own assigned lead | Yes | Yes | Yes |
| Assign or reassign a lead | Yes | Yes | No |
| Delete a lead | Yes | Yes | No |
| Log an activity | Yes | Yes | Own leads |
| Manage follow-ups | Yes | Yes | Own assigned leads |
| View dashboard | Yes | Yes | Own statistics |

"Own assigned" is enforced in the service layer using the authenticated principal's user id. The client never supplies the owner id for authorization decisions. When a `SALES_REP` creates a lead, it is assigned to that rep by default. An `ADMIN` or `MANAGER` may create a lead unassigned or assign it to any rep.

## 8. API outline

### Authentication

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/me`

### Users (ADMIN only)

- `GET /api/users`
- `POST /api/users`
- `PATCH /api/users/{id}/role`
- `PATCH /api/users/{id}/status`

### Leads

- `GET /api/leads?page=&size=&status=&assignedTo=&source=&q=`
- `POST /api/leads`
- `GET /api/leads/{id}`
- `PUT /api/leads/{id}`
- `PATCH /api/leads/{id}/status`
- `PATCH /api/leads/{id}/assign`
- `DELETE /api/leads/{id}`

### Activities

- `GET /api/leads/{id}/activities`
- `POST /api/leads/{id}/activities`

### Follow-ups

- `GET /api/leads/{id}/follow-ups`
- `POST /api/leads/{id}/follow-ups`
- `PATCH /api/follow-ups/{id}`
- `GET /api/follow-ups/my?status=PENDING`

### Status history

- `GET /api/leads/{id}/status-history`

### Dashboard

- `GET /api/dashboard/summary`

### Error format

```json
{
  "timestamp": "2026-10-27T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/leads",
  "fieldErrors": {
    "email": "must be a valid email"
  }
}
```

### Pagination format

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

## 9. Validation rules

- `full_name` is required and at most 100 characters.
- User `email` is required, valid, and unique.
- Password must be at least 8 characters and contain at least one letter and one digit.
- Lead `first_name` is required.
- A lead must have an email or a phone number.
- `estimated_value` must be zero or greater when present.
- Status, source, activity type, and follow-up status must be allowed values.
- `due_at` is required; new follow-ups must be in the future.
- `completed_at` is set when a follow-up becomes `COMPLETED` and cleared otherwise.
- Any status transition is allowed in the MVP, and every change is recorded in `lead_status_history`.
- Only `ADMIN` and `MANAGER` can delete leads.

## 10. Angular screens

- Login
- Dashboard: counts by status, overdue follow-ups, pipeline value
- Leads list: filters, pagination, assignment
- Lead detail: profile, status, assignment, activity timeline, follow-ups, status history
- Lead create/edit form
- My follow-ups
- User administration: list, create, change role, activate/deactivate
- Route guards, HTTP interceptor, and role-based menu

## 11. Testing strategy

- Unit tests for services: status changes, authorization rules, follow-up completion.
- Repository tests against MySQL using Testcontainers when the backend is ready.
- Integration tests for login, refresh, lead CRUD, and ownership checks.
- Frontend build verification and manual end-to-end checks.
- Security checks:
  - Request without a token returns `401`.
  - Wrong role returns `403`.
  - A sales rep cannot read another rep's lead.

## 12. Build phases

1. Database: create the database, run `V1`, verify the tables.
2. Backend foundation: Spring Boot, configuration, entities, repositories.
3. Authentication: users, BCrypt, JWT access and refresh tokens, security configuration.
4. Leads: CRUD, assignment, filters, pagination.
5. Activities, follow-ups, and status history.
6. Dashboard.
7. Angular: authentication, layout, leads, follow-ups, users.
8. Tests, development seed data, and local run instructions.
9. Optional deployment.

## 13. Decisions

- Six tables; lookup tables for enums are deferred.
- A `role` column is used instead of RBAC tables.
- The access token is a JWT; the refresh token is opaque and stored hashed.
- Hard delete is used for the MVP.
- Timestamps are stored in UTC.
- Flyway manages schema changes.
- DTOs are used at the API boundary.
- Lombok is optional; DTOs may use Java records.

## 14. Approval

The six-table schema was approved by the user on 2026-10-27. The database, seed administrator, dedicated application user, and local environment file were created and verified on 2026-10-27. The next review gate is this written specification before backend implementation planning begins.
