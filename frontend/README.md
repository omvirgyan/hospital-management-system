# AsterCare React frontend

React 18 + Vite frontend for the Spring Boot hospital API.

## Run locally

1. Start the Spring Boot API on `http://localhost:8080` using the project’s existing database configuration.
2. In this directory, run `npm install` once.
3. Run `npm run dev` and open `http://localhost:5173`.

Vite proxies `/api`, `/v3/api-docs`, and `/swagger-ui` to the backend on port 8080. The frontend reads authentication from the existing auth API and does not use demo accounts or seeded UI data.

Run `npm run build` to verify and create the production bundle in `frontend/dist`. Dark/light mode is available in the public header and authenticated workspace header.

## Implemented areas

- Public hospital home, active doctor directory and profiles, doctor application, patient registration, sign-in, help, privacy, and terms.
- Patient overview, appointment requests and cancellation, profile, conditions/allergies/history/vaccinations/test results, prescriptions, document upload/download, care updates, and privacy settings.
- Doctor daily appointments, weekly schedule, consultations, patient charts, diagnosis, prescriptions, test orders/results, clinical record entry, editable/removable weekly availability, leave requests, professional profile, credentials, and workspace settings.
- Hospital administrator overview, application review, searchable doctor and patient directories, doctor suspension and reactivation, appointment operations and booking, hospital profile, staff access, audit log, notifications, and settings.

Some dashboard counts are computed from the API pages currently exposed by the backend. Operational notifications are derived from applications and audit events; read state is kept in the current browser. Two-step verification requires a separate authentication setup and is shown as unavailable. Hospital preferences that have no stored backend fields, such as time zone and new-patient acceptance, are not presented as saved settings.
