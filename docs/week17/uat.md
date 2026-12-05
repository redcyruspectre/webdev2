# WEBDEV2 Week 17 (F5) — Release UAT & Restart Persistence Report

**Release Artifact Tested:** `target/webdev2-0.0.1-SNAPSHOT.jar` (built via `.\mvnw.cmd clean verify -B`, `52/52` tests passing)  
**Rehearsal Mode:** Clean local packaged-JAR two-instance rehearsal (Instance #1 initial run → full JVM stop → Instance #2 restart with `--spring.jpa.hibernate.ddl-auto=validate`).  
**Evidence:** [`build-verify-output.txt`](evidence/build-verify-output.txt), [`release-rehearsal-and-restart.txt`](evidence/release-rehearsal-and-restart.txt), [`release-frontend-running.png`](evidence/release-frontend-running.png).

---

## 1. Executed 6 Release UAT Scenarios

| Scenario | Scope | Steps Executed Against Packaged JAR | Expected Result | Actual Result | Pass/Fail |
|---|---|---|---|---|---|
| **UAT-R1** | Health, Anonymous Protection & Login | `GET /api/health`; anonymous `GET /api/pets`; `POST /api/auth/login` (Manager with CSRF) | `200 UP`, `401`, `200` + `HttpOnly; SameSite=Lax` cookie | `200 {"status":"UP","database":"UP"}`, `401`, `200` + `Set-Cookie` (redacted) | **PASS** |
| **UAT-R2** | Authorized CRUD (`CLINIC_MANAGER`) | `POST /api/pets` (`ReleasePet`, `MC-REL-2026-01`, `ownerId: 1`) → `PATCH /api/pets/6` (`age: 4`) | `201 Created` (`id: 6`), `200 OK` (`age: 4`) | `201` (`Location: /api/pets/6`), `200` (`age: 4`, `name: "ReleasePet"`, `ownerName: "Maria Santos"`) | **PASS** |
| **UAT-R3** | Read-Only Role Denial (`STAFF_READER`) | Reader login (`200`) → `POST /api/pets` with **valid CSRF** | `403` role denial (not CSRF) | `403` (`"Access denied. Insufficient role permissions for this operation."`) | **PASS** |
| **UAT-R4** | Pagination, Sorting & Empty Filter | `GET /api/pets?page=0&size=5&sort=name&direction=asc`; `GET /api/pets?species=Reptile` | `200` sorted page (`totalElements: 6`); `200` empty `content: []` | Matched verbatim | **PASS** |
| **UAT-R5** | Atomic Booking & Post-Write Rollback | `POST /api/appointments/book` (`2026-12-10T09:30:00`) → duplicate booking at same slot | `201` (Vet #1 slots `3→2`), then `409` rollback (slots stay `2`) | `201` (`id: 2`, fee `650.00`, `remainingSlotsAfterBooking: 2`); `409` (`"Capacity decrement was rolled back."`) | **PASS** |
| **UAT-R6** | Logout, Full JVM Stop, Restart (`ddl-auto=validate`) & Persistence | `POST /api/auth/logout` (`200`) → `GET /api/pets` (`401`) → kill Instance #1 → launch Instance #2 with `ddl-auto=validate` → `GET /api/health`, fresh login, `GET /api/pets/6`, `GET /api/veterinarians`, `GET /api/appointments` | Instance #2 validates schema cleanly (`200 UP`); `ReleasePet` (`age=4`), `Dr. Elena Cruz` (`remainingSlots=2`), and Appointment #2 all persisted | **All three persisted states verified verbatim after restart!** | **PASS** |

---

## 2. Pre-Release UAT Finding Caught & Resolved

- **Finding:** Reviewing `src/main/resources/static/js/api.js` during release readiness revealed `API_BASE = window.location.port === "8080" ? "" : "http://localhost:8080"`. When deployed on any non-8080 port (such as standard HTTPS `:443`, HTTP `:80`, or a cloud reverse proxy), `window.location.port` is `""`, which would have caused the browser to attempt cross-origin calls to the visitor's own `http://localhost:8080`!
- **Fix Applied:** Restricted `http://localhost:8080` fallback strictly to split local dev ports (`:3000` / `:5500` on `localhost`/`127.0.0.1`), defaulting to same-origin `""` everywhere else, and verified via `Week17ReleaseSmokeTest.packagedFrontendDefaultsToSameOriginForNonSplitDeployments`.
