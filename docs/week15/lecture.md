# WEBDEV2 Week 15 (F3) — Lecture Analysis: Authentication, Authorization & Session Security

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F3 — Authentication and Authorization  
**Branch:** `week15` (branched from `week14`)  
**Stack:** Spring Boot `4.2.0` · Spring Security `7.2.0` · Vanilla HTML/CSS/JS · MySQL `9.7`

---

## 1. Identity, Roles, and Authorization Boundaries

### Authentication vs. Authorization
- **Authentication** establishes *who* the caller is by verifying credentials (`username` + `password` via `DaoAuthenticationProvider` / `ClinicUserDetailsService` + `BCryptPasswordEncoder`) and binding the authenticated `SecurityContext` to an `HttpSession`.
- **Authorization** determines *what* that authenticated identity is permitted to do on a given endpoint or service method.
- **Why frontend hiding is never sufficient:** Hiding the Edit/Delete/Book forms for `STAFF_READER` in `app.js` improves usability, but an attacker can call `POST /api/pets` or `DELETE /api/owners/1` directly using `curl` or DevTools. Therefore, every rule is enforced independently by Spring Security at BOTH the HTTP filter chain (`SecurityConfig`) AND the service boundary (`@PreAuthorize("hasRole('CLINIC_MANAGER')")` on `PetService`, `OwnerService`, and `AppointmentWorkflowService`).
- **Why MySQL grants do not replace application roles:** The backend connects to MySQL as one restricted runtime account (`vetclinic_app` with `SELECT, INSERT, UPDATE, DELETE` only — never `root`). MySQL restricts what the *server process* can do to the schema (preventing `DROP`/`ALTER` damage); Spring Security restricts what each *signed-in person* can do to clinic records.

### Application Permission Matrix

| Resource / Action | Endpoint | Anonymous | `STAFF_READER` (Clinic Assistant) | `CLINIC_MANAGER` (Clinic Manager) |
|---|---|---|---|---|
| Static frontend assets | `GET /`, `/index.html`, `/css/**`, `/js/**` | Permit | Permit | Permit |
| CSRF bootstrap | `GET /api/auth/csrf` | Permit | Permit | Permit |
| Session login / logout | `POST /api/auth/login`, `POST /api/auth/logout` | Permit (CSRF required) | Permit (CSRF required) | Permit (CSRF required) |
| Current user profile | `GET /api/auth/me` | `401` | `200` (own profile only) | `200` (own profile only) |
| Read pets / detail / search | `GET /api/pets/**` | `401` | `200` | `200` |
| Read owners / detail | `GET /api/owners/**` | `401` | `200` | `200` |
| Read veterinarians & appointments | `GET /api/veterinarians`, `GET /api/appointments` | `401` | `200` | `200` |
| Create / Update / Patch / Delete pets | `POST`/`PUT`/`PATCH`/`DELETE /api/pets/**` | `401` | `403` (Role Denied) | `201`/`200`/`204` (CSRF required) |
| Create / Update / Patch / Delete owners | `POST`/`PUT`/`PATCH`/`DELETE /api/owners/**` | `401` | `403` (Role Denied) | `201`/`200`/`204` (CSRF required) |
| Atomic appointment booking | `POST /api/appointments/book` | `401` | `403` (Role Denied) | `201` (CSRF required) |

---

## 2. Authentication, Password Hashing & Provisioning Design

1. **Why Server-Side Sessions (`HttpSession` + `HttpOnly` Cookie):**
   - Serving the vanilla JS frontend and REST API under the same origin (`http://localhost:8080`) lets the browser automatically attach the `HttpOnly` `JSESSIONID` cookie (`credentials: "same-origin"`) while keeping session identifiers completely inaccessible to JavaScript (`document.cookie` cannot read `HttpOnly` cookies, eliminating token theft via XSS from `localStorage`).
   - Logout (`POST /api/auth/logout`) immediately invalidates the session on the server via `SecurityContextLogoutHandler` — no stateless token revocation gap.
   - Session fixation is mitigated by calling `request.changeSessionId()` on login and configuring `.sessionManagement(sm -> sm.sessionFixation().migrateSession())`.
2. **Adaptive Password Hashing (`BCryptPasswordEncoder`):**
   - `SecurityConfig` registers `new BCryptPasswordEncoder(12)` (cost factor `12` with random per-user salt).
   - `ClinicAccount.passwordHash` stores only the `$2a$12$...` BCrypt hash. `UserProfileDTO` exposes only `{ id, username, fullName, role }` — hashes are never serialized in JSON or logged.
3. **Safe Account Provisioning (Zero Committed Working Credentials):**
   - No public self-registration endpoint accepts arbitrary roles.
   - `AccountProvisioningRunner` reads optional local environment variables (`APP_MANAGER_USERNAME`, `APP_MANAGER_PASSWORD`, `APP_READER_USERNAME`, `APP_READER_PASSWORD`) and hashes passwords with `BCryptPasswordEncoder` on startup. When omitted, no default hardcoded credentials are created.

---

## 3. CSRF, CORS, and Cookie Security

| Mechanism | Threat Addressed | How Implemented in `week15` |
|---|---|---|
| **CSRF Protection** | Prevents a malicious third-party website from abusing a user's active browser session cookie to forge state-changing requests (`POST`/`PUT`/`PATCH`/`DELETE`). | `HttpSessionCsrfTokenRepository` (header `X-CSRF-TOKEN`) + `CsrfTokenRequestAttributeHandler`. `js/api.js` fetches `GET /api/auth/csrf`, caches the token **only in memory**, attaches `X-CSRF-TOKEN` on every mutation, and rotates it immediately after login and logout. |
| **CORS Policy** | Browser-enforced cross-origin read policy — **not** authentication or backend access control. | `WebConfig.java` explicitly allows `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` with `allowCredentials(true)` (never `*` with credentials). |
| **Cookie Flags** | Limits cookie exposure to XSS and cross-site request forgery. | `application.properties`: `http-only=true`, `same-site=lax`, `timeout=30m`, and `secure=${SESSION_COOKIE_SECURE:false}` (set `true` behind HTTPS in production). |

---

## 4. Annotated Walkthrough of `SecurityConfig.java`

- **Lines 35–55 (`PasswordEncoder`, `AuthenticationManager`, `SecurityContextRepository`, `CsrfTokenRepository`):**
  - Registers `BCryptPasswordEncoder(12)`, delegates session storage to `DelegatingSecurityContextRepository(RequestAttributeSecurityContextRepository, HttpSessionSecurityContextRepository)` (persisting real `HttpSession` state in production while remaining compatible with Spring Security 7 `MockMvc` test execution), and configures `HttpSessionCsrfTokenRepository` with header `X-CSRF-TOKEN`.
- **Lines 65–88 (Filter Chain Hardening & JSON Exception Handlers):**
  - Keeps CSRF enabled; disables HTML `formLogin()` and `httpBasic()` so `fetch()` calls never receive a `302` redirect to an HTML login page (`"Unexpected token <"`).
  - `authenticationEntryPoint` writes JSON `401` (`"Authentication required. Please sign in."`).
  - `accessDeniedHandler` inspects `accessDeniedException instanceof CsrfException` to clearly separate `403` CSRF failures (`"CSRF token missing or invalid..."`) from `403` role authorization denials (`"Access denied. Insufficient role permissions..."`).
- **Lines 89–114 (`authorizeHttpRequests`):**
  - Strictly permits static frontend assets and `/api/auth/{csrf,login,logout}`, requires authentication on `/api/auth/me`, allows `hasAnyRole("STAFF_READER", "CLINIC_MANAGER")` on `GET` endpoints, and restricts all `POST`/`PUT`/`PATCH`/`DELETE` clinic mutations to `hasRole("CLINIC_MANAGER")`.

---

## 5. Test Diagnosis & Repaired Integration Issues

1. **Distinguishing `401` vs. `403` Role vs. `403` CSRF:**
   - In [`docs/week15/security_tests.md`](security_tests.md) and [`docs/week15/evidence/security-test-trace.txt`](evidence/security-test-trace.txt), Scenario 5 explicitly attaches a **valid session cookie AND a fresh valid `X-CSRF-TOKEN`** for `STAFF_READER` before sending `POST /api/pets` and `DELETE /api/owners/1`. The response message (`"Access denied. Insufficient role permissions for this operation."`) proves authorization — not CSRF — rejected the request, while Scenario 7 omits `X-CSRF-TOKEN` as `CLINIC_MANAGER` and receives `"CSRF token missing or invalid..."`.
2. **Repaired Issue #1 — Spring Boot 4.2 Modular Test Starter (`@WithMockUser` returning `401`):**
   - Initially adding raw `spring-security-test` caused existing regression tests annotated with `@WithMockUser` to return `401` because Spring Boot 4.2 moved `MockMvc` security auto-configuration into `spring-boot-starter-security-test`. Switching to `spring-boot-starter-security-test` + `DelegatingSecurityContextRepository` resolved all 14 regression failures immediately while keeping the real filter chain active (`36/36` passing).
3. **Repaired Issue #2 — CSS `[hidden]` Override on Unauthenticated Login Shell:**
   - Visual inspection of `browser-login-screen.png` revealed that `.tab-bar { display: flex; }` and `.user-chip { display: inline-flex; }` overrode the HTML `hidden` attribute before login. Adding `[hidden] { display: none !important; }` to `css/app.css` cleanly hid authenticated navigation elements on the Sign-In view.
