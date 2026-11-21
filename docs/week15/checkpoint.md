# WEBDEV2 Week 15 (F3) — Checkpoint & Provisioning Guide

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F3 — Authentication and Authorization  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week15` (branched from `week14`)

---

## 1. Environment & Dependency Versions

| Component | Version |
|---|---|
| Java Runtime / Compiler Target | JDK `25.0.1` (`--release 17`) |
| Spring Boot | `4.2.0` |
| Spring Security | `7.2.0` (`spring-boot-starter-security`, `spring-boot-starter-security-test`) |
| Hibernate ORM | `7.4.15.Final` |
| Target Database | MySQL Server `9.7` (`localhost:3307`, schema `webdev2_vetclinic`, non-root user `vetclinic_app`) |
| Offline / Automated Test DB | H2 `2.5.252` (`MODE=MySQL`) |

---

## 2. Secure Local Setup & Account Provisioning (Zero Committed Secrets)

### Step A — Provision Restricted MySQL Application User (INFOMAN1 Cross-Reference)
Do **not** run the application as MySQL `root`. Run [`docs/week15/evidence/mysql-least-privilege.sql`](evidence/mysql-least-privilege.sql) once as a local MySQL DBA (replacing the placeholder password locally) to create `'vetclinic_app'@'localhost'` with strictly `SELECT, INSERT, UPDATE, DELETE` on `webdev2_vetclinic.*` (no `DROP`, `ALTER`, or `GRANT OPTION`).

### Step B — Provision Local Fictional Clinic Staff Accounts via Environment Variables
No working passwords are committed to this repository (see [`src/main/resources/application.properties.example`](../../src/main/resources/application.properties.example)). Export local test credentials before starting Spring Boot; `AccountProvisioningRunner` hashes them with `BCryptPasswordEncoder(12)` into `clinic_accounts` without logging raw passwords:

```powershell
# Restricted MySQL application user
$env:MYSQL_PORT = "3307"
$env:MYSQL_DB = "webdev2_vetclinic"
$env:MYSQL_USER = "vetclinic_app"
$env:MYSQL_PASSWORD = "<your-vetclinic_app-db-password>"

# Local fictional staff accounts (hashed with BCrypt on startup)
$env:APP_MANAGER_USERNAME = "manager_local"
$env:APP_MANAGER_PASSWORD = "<choose-a-local-manager-password>"
$env:APP_READER_USERNAME = "reader_local"
$env:APP_READER_PASSWORD = "<choose-a-local-reader-password>"

# Start application (or add -Dspring-boot.run.profiles=h2 for offline H2 mode)
.\mvnw.cmd spring-boot:run
```

### Step C — Run All 36 Automated Security & Regression Tests
```powershell
.\mvnw.cmd clean test
```
Expected result: `Tests run: 36, Failures: 0, Errors: 0, Skipped: 0`.

---

## 3. API Contract Changes (`week14` → `week15`)

- **Added Authentication Endpoints (`/api/auth`):**
  - `GET /api/auth/csrf` — Returns `{ headerName, parameterName, token }` for in-memory frontend CSRF handling.
  - `POST /api/auth/login` — Authenticates `LoginRequest` (CSRF required), rotates session ID & CSRF token, sets `HttpOnly; SameSite=Lax` `JSESSIONID` cookie, returns `UserProfileDTO` (`200`) or `401` JSON `ErrorResponse`.
  - `POST /api/auth/logout` — Invalidates server `HttpSession` (CSRF required), returns `200`.
  - `GET /api/auth/me` — Returns current authenticated `UserProfileDTO` (`200`) or `401` JSON `ErrorResponse`.
- **Protected Existing Endpoints (`/api/pets/**`, `/api/owners/**`, `/api/veterinarians`, `/api/appointments/**`):**
  - Anonymous access now returns `401 Unauthorized` JSON `ErrorResponse` (no HTML login redirect).
  - `GET` endpoints require `STAFF_READER` or `CLINIC_MANAGER`.
  - `POST`, `PUT`, `PATCH`, `DELETE` endpoints require `CLINIC_MANAGER` **and** a valid `X-CSRF-TOKEN` header.

---

## 4. Known Defects & Next Milestone Scope

1. **HTTPS `Secure` Cookie Flag in Local Dev:** `server.servlet.session.cookie.secure` defaults to `false` for local `http://localhost:8080` testing and is switched to `true` via `SESSION_COOKIE_SECURE=true` behind TLS/HTTPS in deployment (Week 17 F5).
2. **MySQL Runtime Verification:** Automated CI/local evidence runs used the H2 MySQL-mode profile because local `MySQL97` admin credentials are not stored in the workspace; running [`docs/week15/evidence/mysql-least-privilege.sql`](evidence/mysql-least-privilege.sql) against local MySQL creates `vetclinic_app` and confirms `clinic_accounts` BCrypt hash storage.
3. **End-to-End Automated Test Matrix & Defect Sweep:** Scheduled for Week 16 (F4).

---

## 5. Evidence Index

- [`docs/week15/lecture.md`](lecture.md) — Permission matrix, authn/authz design, BCrypt, CSRF/CORS/cookie analysis, annotated `SecurityConfig`.
- [`docs/week15/security_tests.md`](security_tests.md) — Complete 8-scenario security matrix with CSRF context & unchanged DB row proof.
- [`docs/week15/evidence/README.md`](evidence/README.md)
- [`docs/week15/evidence/browser-login-screen.png`](evidence/browser-login-screen.png)
- [`docs/week15/evidence/security-test-trace.txt`](evidence/security-test-trace.txt)
- [`docs/week15/evidence/mysql-least-privilege.sql`](evidence/mysql-least-privilege.sql)
