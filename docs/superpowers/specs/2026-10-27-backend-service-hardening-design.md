# Lead Management Backend Service-Layer and API Hardening Design

- **Date:** 2026-10-27
- **Status:** Approved for implementation
- **Scope:** Backend architecture, controller contracts, authorization safeguards, development seed data, automated verification

## Problem

The backend works, but its business services are concrete classes rather than the conventional interface plus implementation structure used in production Java projects. Several controller and service edge cases are also weak:

- A user can demote or deactivate themselves through the users API.
- The last active administrator can be demoted or deactivated.
- Leads, follow-ups, and assignments can reference inactive users.
- Controller pagination and path parameters are not validated at the HTTP boundary.
- `PATCH /api/leads/{id}/assign` does not validate its request body.
- Duplicate email responses are inconsistent (`400` instead of `409`).
- Some HTTP responses do not use proper status codes or `Location` headers.
- Common framework errors can fall through to the generic `500` handler.
- The development database has no reproducible sales-team seed.

## Architecture

Business services are split into an interface and an implementation:

```text
com.leadmanagement.<domain>.service.<Name>Service
com.leadmanagement.<domain>.service.impl.<Name>ServiceImpl
```

Controllers, other services, and security components depend on the interface. Spring annotations and transactional boundaries live on the implementation.

Converted services:

- `AuthService`
- `JwtService`
- `UserService`
- `LeadService`
- `LeadAccessService`
- `DashboardService`
- `FollowUpService`
- `LeadActivityService`
- `LeadStatusHistoryService`

`CustomUserDetailsService` remains a direct implementation of Spring Security's `UserDetailsService`, because that framework interface is the service contract. Technical components such as the JWT filter, refresh-token cleanup job, repositories, and security handlers remain concrete.

## Controller and HTTP Contract

- Add controller-level method validation for page, size, path IDs, and optional IDs.
- Keep DTO validation and add `@Valid` to the assignment request.
- Return `201 Created` plus a `Location` header for resources with individual GET endpoints.
- Return `204 No Content` for deletes and logout.
- Add a `409 Conflict` exception for duplicate email and map data-integrity races to the same status.
- Extend the global error handler for:
  - constraint violations from method validation
  - missing request parameters
  - unsupported media types
  - unsupported HTTP methods
  - type mismatches
  - unreadable request bodies
- Preserve the existing `ApiErrorResponse` shape so the Angular client does not need a response-contract change.

## Authorization and Business Safeguards

- A user cannot change their own role or deactivate themselves.
- The last active administrator cannot be demoted or deactivated.
- Deactivation revokes all refresh tokens for that user.
- Managers and administrators can only assign leads and follow-ups to active users.
- Sales representatives continue to be restricted to their own leads.
- Backend rules are authoritative even if the frontend shows or hides controls.
- Controllers also declare role access with `@PreAuthorize`; service checks remain as defense in depth.

## Development Sales Team

Add `database/seed/02_sales_team.sql` as an idempotent development seed:

- One manager: Ananya Rao
- Five sales representatives: Kabir Shah, Meera Krishnan, Rohan Patel, Isha Verma, Dev Malhotra
- Shared development password: `Sales@123`
- Unique local emails under `@leadmanagement.local`
- Seed is safe to rerun and does not modify the existing administrator or manager.

The seed file stores only BCrypt hashes, never plaintext passwords in the database.

## Verification

1. Formatting/compile: Maven wrapper.
2. Automated tests: focused service/security tests plus the existing context-load test.
3. Clean build: `./mvnw clean verify`.
4. Runtime: restart the Spring Boot API and run Flyway/startup checks.
5. Database: verify the six seeded users and the original lead baseline.
6. Playwright multi-role workflow:
   - administrator sees the seeded team and management controls
   - manager sees all leads and can assign, but cannot create users
   - sales representative sees only their leads, can update/status/activity/follow-up, and receives `403` for another representative's lead
   - self-demotion/deactivation and last-admin protection return `400`
   - create a temporary user, change role, deactivate, and clean it up through SQL
   - create temporary leads, exercise the workflow, then delete them through the API
7. Confirm no browser console errors, page errors, or failed network responses.
8. Restore the database lead baseline and verify no test users or leads remain.

## Non-goals

- Soft delete or an archive table.
- Splitting controllers into a separate web package.
- Changing the frontend API contract.
- Multi-tenancy, password reset, or email notifications.
- Production deployment configuration.
