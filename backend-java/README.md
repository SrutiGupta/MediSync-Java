# MediSync Backend (Java / Spring Boot)

Production-ready Java 21 + Spring Boot 3.4.5 port of the MediSync Hospital Management System Node.js backend (`../backend`).

## Feature Parity

- **Authentication & RBAC (`/api/auth`)**:
  - `POST /api/auth/signup` — BCrypt (cost 10) password hashing, JWT (12-day expiry) in `httpOnly`, `secure`, `SameSite=None` `token` cookie, `201 Created`.
  - `GET /api/auth/login` — `405 Method Not Allowed` guard.
  - `POST /api/auth/login` — Credential verification, `token` cookie + `{ message, token, user }` response.
  - `POST /api/auth/logout` — Clears `token` cookie.
- **Patients (`/api/patients`)**:
  - Protected by `AuthInterceptor` (Bearer header or `token` cookie) and `@RequireRoles`.
  - `POST /api/patients` (`receptionist`, `admin`) — Creates patient and emits `patientCreated`, `queueUpdated`, `dashboardUpdated`.
  - `GET /api/patients` (`doctor`, `admin`, `receptionist`) — Returns all patients with populated `doctorAssigned` and `bedAssigned`.
  - `GET /api/patients/{id}` (authenticated) — Returns single patient.
  - `PUT /api/patients/{id}` (`doctor`, `admin`) — Partial update and emits `queueUpdated`, `dashboardUpdated`.
  - `DELETE /api/patients/{id}` (`admin`) — Deletes patient.
- **Beds (`/api/beds`)**:
  - `POST /api/beds` — Creates bed and emits `bedCreated`, `dashboardUpdated`.
  - `GET /api/beds` — Returns all beds with populated `assignedPatient`.
  - `POST /api/beds/assign` — Atomic conditional `findAndModify` (`status == "available"`) + patient admission + `bedAssigned` & `dashboardUpdated`.
  - `POST /api/beds/release` — Discharges patient, releases bed, emits `patientDischarged`, `bedReleased`, `dashboardUpdated`.
  - `PUT /api/beds/{id}` — Updates bed status.
  - `DELETE /api/beds/{id}` — Deletes bed and emits `bedDeleted`, `dashboardUpdated`.
- **Dashboard (`/api/dashboard/stats`)**:
  - MongoDB aggregation pipelines for patient and bed counts by status.
- **Queue (`/api/queue`)**:
  - MongoDB aggregation pipeline filtering `status == "waiting"`, mapping `emergency -> 1`, `serious -> 2`, `normal -> 3`, sorting by priority and `arrivalTime`.
- **Real-Time Socket.IO (`/socket.io/`)**:
  - Embedded Socket.IO v4 / Engine.IO v6 server supporting HTTP polling and WebSocket transport with `joinDashboard` -> `dashboardRoom`.

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `PORT` | `5000` | HTTP & Socket.IO server port |
| `MONGO_URL` / `MONGO_URI` | `mongodb://localhost:27017/medisync` | MongoDB connection string |
| `JWT_SECRET` | `medisync_dev_secret` | HMAC-SHA256 signing secret |

## Running Locally

```bash
./mvnw spring-boot:run
```

## Running Tests

```bash
./mvnw test
```
