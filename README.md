# Hospital Appointment & Patient Management System

A full-stack single-hospital management platform built with **Java 17**, **Spring Boot**, **Spring Security (JWT)**, **MySQL 8.4**, and a **React 18 + Vite** frontend. It handles patient registration, doctor onboarding and schedule management, concurrent-safe appointment booking enforced with database constraints, role-based access control, clinical records, audit logging, and private medical document storage.

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Backend** | Java 17, Spring Boot 4, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation |
| **Security** | Spring Security, OAuth2 Resource Server (HS256 JWT), BCrypt, Rotating Refresh Tokens, Auth Rate Limiting |
| **Database** | MySQL 8.4 (Production & CI), H2 in MySQL compatibility mode (Local tests) |
| **Mapping & Docs** | MapStruct 1.6, Lombok, Springdoc OpenAPI / Swagger UI |
| **Frontend** | React 18, React Router 6, Vite 6, Lucide Icons (`frontend/`) |
| **File Storage** | Supabase Storage (optional private bucket for medical documents) |
| **DevOps & Testing** | Docker, Docker Compose, Maven Wrapper, JUnit 5, MockMvc, GitHub Actions CI, Postman Collections |

---

## Key Features

### Patient Registration & Profile Management
- Self-service patient registration (`POST /api/v1/auth/register`) creating both the user account and patient profile with a unique generated `patientNumber`.
- Profile viewing and updates (`GET/PUT /api/v1/patients/{id}`) with owner/clinical access enforcement.
- Searchable and filterable admin patient directory (`GET /api/v1/admin/patients`).

### Doctor Management & Onboarding
- Public doctor application flow (`POST /api/v1/doctor-applications`) with unique email and medical license constraints.
- Administrator review workflow to inspect, approve, or reject applications (`GET/PATCH /api/v1/doctor-applications/**`).
- Doctor profile management (immutable license number), status suspension/reactivation (`ACTIVE`, `SUSPENDED`), and public/editable credentials (`education`, `experience`, `certifications`).
- Weekly availability windows with overlap rejection and leave management that blocks leave approval when active appointments exist in the requested date range.

### Appointment Booking & Duplicate-Booking Prevention
- Patient self-booking (`POST /api/v1/appointments`) and administrator booking (`POST /api/v1/appointments/admin`).
- Strict slot validation against doctor status, approved leave dates, hospital timezone (`HOSPITAL_ZONE_ID`, default `Asia/Kolkata`), and published availability windows.
- **Multi-layer duplicate booking prevention:**
  1. **Pessimistic database row locking:** Locks the `doctor_profiles` row (`LockModeType.PESSIMISTIC_WRITE` / `SELECT ... FOR UPDATE`) inside `@Transactional` during booking.
  2. **Time-overlap check:** Rejects any active (`BOOKED`, `CONFIRMED`) appointment overlapping `[startTime, endTime)`.
  3. **Database unique constraint (`uk_appointment_active_slot`):** Enforces uniqueness on `(doctor_id, appointment_date, start_time, active_slot)` at the MySQL schema level. The nullable `active_slot` column is automatically synced (`true` for `BOOKED`/`CONFIRMED`, `NULL` for `CANCELLED`/`COMPLETED`/`NO_SHOW`), so duplicate active bookings are rejected by the database even under direct or concurrent writes while cancelled slots remain rebookable. Constraint violations are translated into `409 Conflict` (`SLOT_ALREADY_BOOKED`).
- Cancellation enforces a 2-hour cutoff prior to appointment start; treating doctors (or admins) transition started appointments to `COMPLETED` or `NO_SHOW` with pessimistic row locking on the appointment.

### Role-Based Access Control (RBAC) & Session Security
- Three distinct roles enforced via `@EnableMethodSecurity` (`@PreAuthorize`) and service-level ownership checks:

| Role | Capabilities |
| --- | --- |
| **Public** | Register as patient, submit doctor application, view active doctor directory, availability, and credentials |
| **`PATIENT`** | Manage own profile, book/cancel own appointments, view own clinical records, upload/download own medical documents |
| **`DOCTOR`** | Manage own profile/credentials/availability, request leave, view schedule, complete/no-show own appointments, create consultations, diagnoses, prescriptions, test orders/results, and medical records for treated patients |
| **`HOSPITAL_ADMIN`** | Bootstrap & manage admins, approve/reject doctor applications, suspend/reactivate doctors, approve leaves, manage hospital profile, book/cancel/search appointments, view patient/doctor directories and audit logs *(no automatic access to private clinical records)* |

- Short-lived JWT access tokens (15 min) and one-use rotating refresh tokens (7 days, stored as SHA-256 hashes with pessimistic lock on rotation).
- `tokenVersion` check on every JWT decode so logout, password change, or account suspension immediately invalidates existing access and refresh tokens.
- Per-IP and per-email rate limiting on registration, login, and doctor applications.

### Clinical Records, Audit Logging & Document Storage
- Consultations (1-to-1 unique constraint per appointment, draft creation with start-time enforcement), diagnoses, prescriptions with line items, lab test orders and results, conditions, allergies, medical history, and vaccination records.
- Clinical access requires patient ownership or an active/completed treating doctor relationship and writes entries to the audit log (`GET /api/v1/admin/audit-logs`).
- Optional private document uploads (PDF, JPEG, PNG up to 10 MB) backed by Supabase Storage (`POST /api/v1/patients/{patientId}/documents`).

---

## Project Structure

Feature-sliced modular backend layout (each domain owns its `controller`, `dto`, `entity`, `enums`, `mapper`, `repository`, and `service` packages):

```text
hospital-management-system/
├── .github/workflows/ci.yml        # GitHub Actions CI running Maven verify against MySQL 8.4
├── compose.yaml                    # Docker Compose stack (MySQL 8.4 + Spring Boot API)
├── Dockerfile                      # Multi-stage Maven + Temurin 21 JRE image
├── pom.xml                         # Maven dependencies & build config
├── postman/                        # Onboarding, Full Regression, and Document Storage collections
├── frontend/                       # React 18 + Vite web UI (Patient, Doctor, Admin, Public portals)
└── src/
    ├── main/java/com/omvir/hospital/
    │   ├── admin/                  # Hospital admin management
    │   ├── appointment/            # Booking, schedule, cancellation, DB unique constraint
    │   ├── audit/                  # Security & clinical access audit trail
    │   ├── auth/                   # Registration, login, JWT, refresh tokens, rate limiter
    │   ├── common/                 # Global ApiExceptionHandler & CurrentUser helper
    │   ├── config/                 # SecurityConfig, AdminBootstrap, HospitalTimeConfig
    │   ├── consultation/           # Visit consultations
    │   ├── diagnosis/              # Patient diagnoses
    │   ├── doctor/                 # Applications, profiles, availability, leaves, credentials
    │   ├── document/               # Private medical document uploads (Supabase Storage)
    │   ├── hospital/               # Hospital profile settings
    │   ├── medicalrecord/          # Conditions, allergies, history, vaccinations, ClinicalAccess
    │   ├── patient/                # Patient profiles & admin directory
    │   ├── prescription/           # Prescriptions & prescription items
    │   └── test/                   # Lab test orders & results
    └── test/java/com/omvir/hospital/
        ├── AdminConsoleTests.java
        ├── AppointmentConstraintTests.java
        ├── HospitalFlowTests.java
        ├── HospitalManagementSystemApplicationTests.java
        ├── ProfileAndCredentialsTests.java
        └── SessionSecurityTests.java
```

---

## API Overview

Interactive Swagger UI is available when the backend is running at:
`http://localhost:8080/swagger-ui/index.html`

Use `Authorization: Bearer <accessToken>` for protected endpoints.

| Module | Key Endpoints |
| --- | --- |
| **Auth** | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET /api/v1/auth/me`, `POST /api/v1/auth/logout`, `POST /api/v1/auth/change-password` |
| **Admins & Hospital** | `GET/POST /api/v1/admins`, `PATCH /api/v1/admins/{id}/status`, `GET/PUT /api/v1/hospital`, `GET /api/v1/admin/audit-logs` |
| **Doctors** | `POST /api/v1/doctor-applications`, `GET/PATCH /api/v1/doctor-applications/{id}/{approve\|reject}`, `GET/PUT /api/v1/doctors/{id}`, `GET /api/v1/doctors/me`, `PATCH /api/v1/doctors/{id}/status`, `GET/POST/PUT/DELETE /api/v1/doctors/{id}/availability`, `POST /api/v1/doctors/{id}/leaves`, `PATCH /api/v1/doctors/leaves/{id}/approve`, `GET/POST/PUT/DELETE /api/v1/doctors/{id}/{education\|experience\|certifications}` |
| **Patients** | `GET/PUT /api/v1/patients/{id}`, `GET /api/v1/admin/patients`, `GET /api/v1/admin/patients/{id}` |
| **Appointments** | `POST /api/v1/appointments`, `POST/GET /api/v1/appointments/admin`, `GET /api/v1/appointments`, `GET /api/v1/appointments/{id}`, `GET /api/v1/appointments/schedule`, `PATCH /api/v1/appointments/{id}/{cancel\|complete\|no-show}` |
| **Clinical & Documents** | `POST/GET /api/v1/consultations`, `POST /api/v1/consultations/{id}/start`, `POST /api/v1/diagnoses`, `POST /api/v1/prescriptions`, `POST /api/v1/test-orders`, `POST /api/v1/test-results`, `GET/POST /api/v1/patients/{patientId}/{conditions\|allergies\|medical-history\|vaccinations\|documents}` |

---

## Getting Started

### Prerequisites
- **Docker & Docker Compose** (recommended for fastest setup), **or**
- **Java 17+** and **MySQL 8.4** (for local backend runs)
- **Node.js 18+** (optional, for the React frontend)

### 1. Configure Environment Variables

Copy `.env.example` to `.env` and fill in strong values (never commit `.env`):

```bash
cp .env.example .env
```

| Variable | Required | Description |
| --- | --- | --- |
| `DB_URL` | Local run | JDBC URL (defaults to `jdbc:mysql://localhost:3306/hospital_management`) |
| `DB_USERNAME` | Local run | MySQL username (defaults to `hospital`) |
| `DB_PASSWORD` | Yes | MySQL password |
| `MYSQL_ROOT_PASSWORD` | Docker | MySQL root password for Compose |
| `JWT_SECRET` | Yes | Signing secret (minimum 32 UTF-8 bytes) |
| `BOOTSTRAP_ADMIN_EMAIL` | First run | Initial `HOSPITAL_ADMIN` email (used only if no admin exists) |
| `BOOTSTRAP_ADMIN_PASSWORD` | First run | Initial `HOSPITAL_ADMIN` password (minimum 12 characters) |
| `HOSPITAL_ZONE_ID` | No | Timezone for booking/cutoff rules (default: `Asia/Kolkata`) |
| `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET` | Optional | Enables private medical document storage |

### 2. Run Backend with Docker Compose

```bash
docker compose up --build
```

MySQL 8.4 starts first, waits for readiness, and Hibernate automatically creates/updates the schema. The API runs at `http://localhost:8080`.

### 3. Or Run Backend Locally (Maven)

Create a MySQL database named `hospital_management`, export the environment variables above, and run:

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

### 4. Run the Frontend (Optional)

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api`, `/v3/api-docs`, and `/swagger-ui` to `http://localhost:8080`. See [`frontend/README.md`](frontend/README.md) for frontend details.

---

## Testing & CI

Run the full automated verification suite locally (uses an isolated H2 database in MySQL mode):

```bash
# macOS / Linux
./mvnw verify

# Windows
.\mvnw.cmd verify
```

The test suite verifies:
- Database-level active-slot unique constraint enforcement (`uk_appointment_active_slot`), multi-cancellation rebooking, and `409 SLOT_ALREADY_BOOKED` translation (`AppointmentConstraintTests`)
- End-to-end onboarding, concurrent slot booking, concurrent status transitions, leave conflict blocking, and clinical RBAC (`HospitalFlowTests`)
- Admin console workflows, doctor suspension/reactivation, audit logging, and password change session revocation (`AdminConsoleTests`)
- Concurrent refresh token reuse protection, logout revocation, input validation, and auth rate limiting (`SessionSecurityTests`)
- Patient/doctor profile and credential ownership checks (`ProfileAndCredentialsTests`)

**GitHub Actions CI** (`.github/workflows/ci.yml`) runs `./mvnw -B verify` automatically on every push and pull request against a live **MySQL 8.4** container.

### Postman Collections

Import the collections in `postman/` (see [`postman/README.md`](postman/README.md)) to test end-to-end flows interactively:
- `Hospital-Onboarding.postman_collection.json`
- `Hospital-Full-Regression.postman_collection.json`
- `Hospital-Document-Storage.postman_collection.json`
