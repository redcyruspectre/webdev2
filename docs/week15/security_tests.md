# WEBDEV2 Week 15 (F3) — Executed Security Test Matrix

**Branch:** `week15`  
**Automated Suite:** [`Week15SecurityIntegrationTest.java`](../../src/test/java/com/redcy/webdev2/Week15SecurityIntegrationTest.java) (`36/36` total Maven tests passing)  
**Live HTTP Capture (Redacted):** [`docs/week15/evidence/security-test-trace.txt`](evidence/security-test-trace.txt)

All session cookies (`JSESSIONID`) and CSRF tokens were redacted as `<REDACTED_SESSION_COOKIE>` and `<REDACTED_CSRF_TOKEN>` before saving evidence.

---

## Executed 8-Scenario Security Matrix

| # | Scenario | Identity / Role | CSRF Context | HTTP Request | Expected | Actual | UI / Database Verification |
|---|---|---|---|---|---|---|---|
| **S1** | Anonymous protected read denied | Anonymous (none) | N/A (`GET`) | `GET /api/pets`, `GET /api/auth/me` | `401` JSON | `401` (`"Authentication required. Please sign in."`) | Browser redirects to Sign-In card ([`browser-login-screen.png`](evidence/browser-login-screen.png)); zero clinic data returned. |
| **S2** | Valid login succeeds & protects hash | `clinic_mgr_demo` (`CLINIC_MANAGER`) | Valid `X-CSRF-TOKEN` from `GET /api/auth/csrf` | `POST /api/auth/login` → `GET /api/auth/me` | `200` + `HttpOnly` cookie | `200` (`Set-Cookie: JSESSIONID=<REDACTED>; Path=/; HttpOnly; SameSite=Lax`) | Returns `{ id, username, fullName, role }` only; `passwordHash` absent; DB row verified starting with `$2a$12$` BCrypt hash. |
| **S3** | Invalid password denied | `clinic_mgr_demo` (wrong password) | Valid `X-CSRF-TOKEN` | `POST /api/auth/login` | `401` JSON | `401` (`"Invalid username or password."`) | No authenticated session established; login form retains username and displays red error banner. |
| **S4** | Permitted read-only role reads | `clinic_rdr_demo` (`STAFF_READER`) | N/A (`GET`) | `GET /api/pets?page=0&size=5`, `GET /api/owners`, `GET /api/veterinarians`, `GET /api/appointments` | `200` | `200` (`totalElements: 5` pets, 3 owners, 2 vets, 1 appointment) | Reader sees read-only tables and informational role banner; write forms hidden. |
| **S5** | Read-only role cannot mutate (**direct API test with valid CSRF**) | `clinic_rdr_demo` (`STAFF_READER`) | **Valid** session + **Valid** rotated `X-CSRF-TOKEN` | `POST /api/pets`, `DELETE /api/owners/1`, `POST /api/appointments/book` | `403` (Role Denied) | `403` (`"Access denied. Insufficient role permissions for this operation."`) | **DB rows unchanged:** `petRepository.count()` stayed `5`, `ownerRepository.count()` stayed `3`, `appointmentRepository.count()` stayed `1` (verified in both JUnit and Scenario 5c live `GET /api/pets`). |
| **S6** | Authorized manager can mutate | `clinic_mgr_demo` (`CLINIC_MANAGER`) | **Valid** session + **Valid** rotated `X-CSRF-TOKEN` | `POST /api/pets` → `PUT /api/pets/{id}` → `DELETE /api/pets/{id}` | `201` → `200` → `204` | `201` (`id: 6`, `Location` header) → `200` → `204` | Pet created, updated, and deleted cleanly in DB; full CRUD preserved under Spring Security. |
| **S7** | Missing or invalid CSRF denied for authenticated manager | `clinic_mgr_demo` (`CLINIC_MANAGER`) | **Missing** header (and invalid `"invalid-token-value"` in JUnit) | `POST /api/pets` | `403` (CSRF Denied) | `403` (`"CSRF token missing or invalid. Refresh /api/auth/csrf and retry."`) | **DB rows unchanged:** `petRepository.count()` stayed `5`; clearly distinct from Scenario 5 role denial. |
| **S8** | Logout invalidates session | `clinic_mgr_demo` → logged out | **Valid** `X-CSRF-TOKEN` on logout | `POST /api/auth/logout` → `GET /api/pets` & `GET /api/auth/me` (old cookie) | `200` → `401` | `200` (`"Signed out successfully."`) → `401` (`"Authentication required. Please sign in."`) | Server `HttpSession` invalidated; old cookie cannot access protected endpoints; UI resets to Sign-In screen. |

---

## Proof That Authorization (Not CSRF) Blocked `STAFF_READER`

Comparing Scenario 5 and Scenario 7 in [`docs/week15/evidence/security-test-trace.txt`](evidence/security-test-trace.txt):
- **Scenario 5a (`STAFF_READER` WITH valid `X-CSRF-TOKEN`):**
  ```json
  {"status":403,"message":"Access denied. Insufficient role permissions for this operation.","timestamp":"...","errors":null}
  ```
- **Scenario 7a (`CLINIC_MANAGER` WITHOUT `X-CSRF-TOKEN`):**
  ```json
  {"status":403,"message":"CSRF token missing or invalid. Refresh /api/auth/csrf and retry.","timestamp":"...","errors":null}
  ```

Because Scenario 5 supplied a freshly fetched post-login CSRF token and passed `CsrfFilter` cleanly before reaching Spring Security's authorization filter, the `403` is demonstrably role enforcement.
