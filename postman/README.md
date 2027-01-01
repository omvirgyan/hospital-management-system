# Hospital API regression collections

These are local Postman Collection Runner tests. The main collection covers authentication, admin and hospital management, doctor onboarding/availability/leave, appointments, patient access, consultations, diagnoses, prescriptions, test orders/results, medical records, profile IDs, doctor education/experience/certifications, and document authorization. It checks success responses plus validation, duplicate, ownership, missing-resource, booking-conflict, and invalid-state cases.

## Run the full backend suite manually

1. Start the Spring Boot API and MySQL. Use a **disposable local/dev database**: this suite creates patients, doctors, an admin, appointments and clinical records, and updates the singleton hospital profile. It does not delete the created records.
2. In Postman, **Import** `Hospital-Full-Regression.postman_collection.json`.
3. Select a private Postman environment and set `baseUrl` to your API URL (normally `http://localhost:8080`), `adminEmail` to the existing hospital admin's email, and `adminPassword` to that admin's actual password. The collection's blank admin values are placeholders; do not save real credentials in the collection JSON.
4. Open the collection, choose **Run**, keep all ten folders in their listed order, set **Iterations = 1**, and run. Do not use parallel execution or shuffle request order. The first request creates a unique run ID and email addresses; later tests capture IDs and tokens automatically. Re-import this file if your imported copy lacks the session-revocation folder.
5. Open **Run results** and inspect failures. Each request asserts an HTTP status. Business-error cases also assert the backend error code, while selected success cases assert returned IDs, roles, state or list content. On an unexpected status, the runner stops so dependent requests do not generate misleading failures.

The collection's `testPassword` value is for newly created disposable test users only. You can change it in collection variables if your password policy changes. The seeded admin's credentials belong in the selected private environment. Access tokens are saved as collection variables during the run; treat the run output as sensitive and do not publish it.

## Binary document storage

`Hospital-Document-Storage.postman_collection.json` is separate because upload/download needs working Supabase storage and a local test PDF. To run it, first run the full suite, then copy `patient1Id`, `patient1Token`, and `patient2Token` from the full collection's **Variables** tab into the document collection's variables. In **Upload PDF**, use **Body → form-data → file** to select a PDF from your computer. Then run the document collection in order. It checks upload, list, download, and access denial to another patient. Run it soon after the full suite, before the 15-minute access tokens expire; if they expire, log in those test patients again and replace the tokens.

## Scope and verification

The main collection deliberately does not call Supabase, so it can run against an ordinary local API. A sequential Postman runner cannot prove simultaneous booking races; the Java `HospitalFlowTests` covers concurrent booking separately. Time-based appointment completion/no-show is tested as `TOO_EARLY` for a future slot, not as a successful past appointment transition. These are explicit limits rather than passing claims for untested scenarios.

The collection files were checked for valid JSON, JavaScript test-script syntax, and request-body JSON syntax. The repository's `mvnw.cmd -q test` passed. A live Postman run still requires your local API, database, and private admin credentials; no live Postman run was performed while preparing these files.
