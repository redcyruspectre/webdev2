# WEBDEV2 Week 18 — Final Examination Lecture Defense (`finals`)

**Student:** Redcy (`redcyruspectre`) — Solo Developer  
**Application:** Veterinary Clinic Registry (`v1.0.0`, branch `finals`)

---

## 1. Full-Stack Architecture & Contract Defense (25 pts)

### End-to-End Request Trace
Consider a clinic manager creating a pet linked to an existing owner from Tab 1 (`1. Pets CRUD`):

1. **Browser (`static/js/app.js` → `static/js/api.js`):**
   - `submitPetForm()` calls `event.preventDefault()`, disables submit buttons to prevent duplicate posts, builds a clean JSON payload `{ microchipNumber, name, species, breed, age, ownerId, ownerEmail }` (no generated `id`), and calls `postJson("/api/pets", payload)`.
   - `api.js` attaches `credentials: "same-origin"` (sending the `HttpOnly` `JSESSIONID` cookie) and the in-memory `X-CSRF-TOKEN` header obtained from `GET /api/auth/csrf`, targeting same-origin `API_BASE = ""`.
2. **Servlet & Security Filters (`RequestCorrelationFilter` → `SecurityConfig`):**
   - `RequestCorrelationFilter` assigns `X-Request-Id` into SLF4J `MDC` and logs safe request metadata (`requestId`, `method`, `path`, `status`, `durationMs`) without logging cookies, CSRF headers, or passwords.
   - Spring Security verifies the server-side `HttpSession`, validates `X-CSRF-TOKEN`, and verifies `ROLE_CLINIC_MANAGER`.
3. **Controller & Validation (`PetController.create`):**
   - `@Valid @RequestBody CreatePetRequest` triggers Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Min`, `@Email`). Any failure routes to `GlobalExceptionHandler.handleValidationErrors`, returning `400 Bad Request` with structured `ErrorResponse { status, message, timestamp, errors: [{ field, message }] }`.
4. **Service & Persistence (`PetService.create` → `PetRepository` / `OwnerRepository` → MySQL):**
   - `@Transactional` + `@PreAuthorize("hasRole('CLINIC_MANAGER')")` checks microchip uniqueness (`409` on conflict), resolves `ownerId` (`404` if absent), persists `Pet`, and projects the entity into a flat `PetDTO` inside the service transaction (`spring.jpa.open-in-view=false`) so lazy relations never leak into JSON.
5. **HTTP Response & Safe DOM Rendering:**
   - Controller returns `201 Created` with `Location: /api/pets/{id}` and `PetDTO`.
   - `app.js` reloads the paginated list (`Page<PetDTO>.content`), owner counts, and renders every cell via `document.createElement` + `.textContent` (zero `innerHTML` interpolation), restoring button state in `finally`.

**HTTP Semantics:** `POST` creates (`201` + `Location`), `PUT` replaces all updatable fields (`200`), `PATCH` updates only supplied non-null fields (`200`), `DELETE` returns `204 No Content` (handled cleanly without `response.json()` in `api.js`), and empty filtered `GET` lists return `200 OK` with `content: []`.

---

## 2. Authentication, Authorization & Security Reasoning (25 pts)

- **Roles & Boundaries:** Two domain roles — `STAFF_READER` (Clinic Assistant: read-only on pets, owners, vets, appointments, and own `/api/auth/me`) and `CLINIC_MANAGER` (full CRUD + atomic appointment booking). UI hiding in `app.js` is purely UX; enforcement is duplicated across `SecurityConfig` HTTP matchers and `@PreAuthorize` service annotations.
- **Password & Provisioning Safety:** Passwords are stored exclusively as adaptive `BCryptPasswordEncoder(12)` hashes in `clinic_accounts.password_hash` and never included in `UserProfileDTO` or logs. `AccountProvisioningRunner` provisions local accounts strictly from environment variables (`APP_*`), leaving zero working credentials in Git.
- **Session vs. Token & Cookie Hardening:** Server-side `HttpSession` with `HttpOnly`, `SameSite=Lax`, `Secure` (enabled by default in `application-prod.properties`), `request.changeSessionId()` session-fixation protection, and immediate `SecurityContextLogoutHandler` invalidation on `POST /api/auth/logout`.
- **CSRF vs. CORS vs. Database Identity:**
  - **CSRF** protects session cookies from cross-site forged mutations (`X-CSRF-TOKEN` kept in memory and rotated on login/logout). `SecurityConfig` separates `CsrfException` (`403 CSRF token missing or invalid`) from role denial (`403 Insufficient role permissions`).
  - **CORS** is a browser read policy (disabled by default in `application-prod.properties` under same-origin delivery), never authentication.
  - **MySQL Runtime Identity (`vetclinic_app`)** holds strictly `SELECT, INSERT, UPDATE, DELETE` (`db/03_least_privilege_user.sql`), preventing schema destruction even if the app layer were compromised — distinct from application-level user roles.

---

## 3. Business Rules & Atomic Transaction Explanation (20 pts)

- **Referential Integrity Delete Policy:** Deleting an `Owner` with pets or a `Pet` with appointments is rejected with `409 Conflict` rather than silently cascade-deleting clinic history (`Owner.pets` uses `PERSIST`/`MERGE` only).
- **Server-Authoritative Workflow (`AppointmentWorkflowService.bookAppointment`):**
  - Client sends `{ petId, veterinarianId, appointmentDate, reason }` — never `status` or `consultationFee` (server assigns `"SCHEDULED"` and `vet.getConsultationFee()`).
  - Inside a single `@Transactional` boundary:
    1. Acquires `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) on `Veterinarian` (backed by `@Version` optimistic locking) to prevent concurrent overbooking.
    2. Verifies Pet existence (`404`) and `remainingSlots > 0` (`409`).
    3. **Write #1:** Decrements `remainingSlots` and calls `veterinarianRepository.saveAndFlush(vet)`.
    4. **Write #2 + Post-Write Invariant:** Checks `(veterinarian_id, appointment_date)` uniqueness (also enforced by DB constraint `uk_vet_appointment_slot`); on duplicate slot, throws unchecked `ConflictException` (`409`), triggering Spring's `@Transactional` rollback so Write #1 is completely reverted.

---

## 4. Testing, Debugging & Release Rationale (20 pts)

- **Layered Test Suite (`52/52` Passing, `0` Skipped):**
  - **6 Isolated Mockito Unit Tests** (`AppointmentWorkflowServiceUnitTest`, `ClinicDomainServiceUnitTest`) verify pure business rules fast, acknowledging mocks cannot prove SQL/FK/rollback.
  - **10 Dedicated API/Security Tests** (`Week16ApiAndSecurityMatrixTest`, `Week15SecurityIntegrationTest`) run through the full Spring Security filter chain with real `HttpSession` + real `/api/auth/csrf` tokens.
  - **2 Non-`@Transactional` Transaction Boundary Tests** (`Week16TransactionBoundaryIntegrationTest`) avoid the test-transaction false positive by invoking the real AOP proxy and verifying pre/post state in independent `PROPAGATION_REQUIRES_NEW` transactions.
  - **2 Release Smoke Tests** (`Week17ReleaseSmokeTest`) verify `GET /api/health` and same-origin `API_BASE`.
- **Root-Cause Repairs Completed:**
  1. `DEF-01` (`PetService.ALLOWED_SORT_FIELDS`): Replaced `500 PropertyReferenceException` on unknown `sort` parameters with `400 Bad Request`.
  2. `DEF-02` (Accessibility/Mobile): Added ARIA `role="tablist"`/`ArrowLeft`/`ArrowRight`, `:focus-visible`, and `< 480px` layout stacking.
  3. `DEF-03` (`RequestCorrelationFilter`): Added safe `X-Request-Id` correlation headers and structured logs without secret/stack-trace leakage.
  4. `F5 UAT Fix` (`static/js/api.js`): Fixed `API_BASE` so deployed non-`8080` origins default to same-origin `""` instead of `http://localhost:8080`.
- **Release Separation:** Maintainer runs `db/01_schema.sql` → `02_seed.sql` → `03_least_privilege_user.sql`, then starts packaged `target/webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod` (`ddl-auto=validate`).

---

## 5. Individual Technical Communication & Design Tradeoff (10 pts)

- **Solo Contribution:** Every backend class, security rule, frontend module, SQL script, and test suite in this repository was designed, implemented, debugged, and verified individually.
- **Key Architectural Tradeoff:** Choosing **same-origin server-side `HttpSession` + CSRF** over **stateless JWT in `localStorage`** sacrifices horizontal statelessness across multiple app nodes without a shared session store (such as Redis), but eliminates XSS token theft from `localStorage`, provides immediate server-side logout revocation, and keeps the browser client simple and auditable for a single-clinic deployment.
- **Honest Known Limitations:** Local packaged rehearsal was used in place of paid cloud hosting; local MySQL automated execution requires exporting `MYSQL_TEST_PASSWORD` (`-Dspring.profiles.active=mysql-it`) because credentials are never committed; JVM restarts clear in-memory sessions (forcing clean re-login while preserving all DB records); backups use logical `mysqldump` rather than continuous binlog PITR.
