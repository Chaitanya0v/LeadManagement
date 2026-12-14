# Lead Management

A lead management system for a real-estate sales team: capture leads, assign them to sales reps, track pipeline status, log activities (calls, emails, meetings, notes), schedule follow-ups, and view a sales dashboard.

## Tech stack

- **Frontend:** Angular 22, TypeScript, RxJS (port 4200)
- **Backend:** Java 17, Spring Boot 4.1.2, Spring Data JPA/Hibernate, Spring Security + JWT (port 8080)
- **Database:** MySQL 8+ (`lead_management`), schema managed with Flyway migrations

## Project structure

- `backend/` — Spring Boot REST API (`/api/...`: auth, leads, activities, follow-ups, users, dashboard, status history)
- `frontend/` — Angular single-page app (login, dashboard, leads, follow-ups, users)
- `database/` — database creation script, Flyway migrations, and seed data
- `docs/` — design specifications

## Running locally

1. Create the database and user (edit `database/00_create_database.sql` credentials to match your `.env`):

   ```bash
   mysql -u root -p < database/00_create_database.sql
   ```

2. Copy `.env.example` to `.env` and fill in your database credentials and a JWT secret:

   ```bash
   cp .env.example .env
   ```

3. Start the backend (Flyway applies migrations automatically):

   ```bash
   cd backend && ./mvnw spring-boot:run
   ```

4. Start the frontend:

   ```bash
   cd frontend && npm install && npm start
   ```

5. Open http://localhost:4200

## Notes

- The real `.env` file is git-ignored and must never be committed.
- Roles: `ADMIN`, `MANAGER`, `SALES_REP` with JWT access/refresh tokens.
