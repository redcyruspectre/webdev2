# WEBDEV2 Week 16 (F4) — Lecture Analysis: Test Layers, Transaction Validity, Root-Cause Fixes & Diagnostics

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F4 — Tested Feature-Complete Application  
**Branch:** `week16` (branched from `week15`)

---

## 1. Test Strategy & Layer Reasoning (30 pts)

No single test layer can prove every quality property of a full-stack Spring Boot + MySQL application. Our `week16` test suite (`50` automated tests + live UAT) deliberately assigns each verification goal to the layer that can genuinely prove it:

| Test Layer | Classes in This Project | What It Proves | Known Limitations (Why Other Layers Are Still Needed) |
|---|---|---|---|
| **Service Unit Tests (Mockito, zero Spring context)** | `AppointmentWorkflowServiceUnitTest` (3), `ClinicDomainServiceUnitTest` (3) | Fast, isolated verification of business rules (`remainingSlots == 0`, server-owned fee/status assignment, delete conflict rules, unsupported sort-field rejection). | Mocked repositories cannot prove JPA mappings, SQL queries, foreign-key constraints, Spring Security filters, or real database rollback. |
| **API & Security Tests (`@SpringBootTest` + `MockMvc` with real security filter chain)** | `Week16ApiAndSecurityMatrixTest` (6), `Week15SecurityIntegrationTest` (4), `Week14CrudAndWorkflowIntegrationTest` (4), `Week13FrontendAndApiIntegrationTest` (5), `Lab10`/`Lab11`/`PetController`/`TaskController` | Real HTTP routing, Jakarta Bean Validation (`400` field errors), JSON DTO contracts, `X-Request-Id` headers, `401` anonymous denial, `403` role vs. `403` CSRF distinction. | Runs against H2 in default Maven profile unless `-Dspring.profiles.active=mysql-it` is supplied; does not validate browser DOM rendering or responsive CSS. |
| **Transaction Boundary Integration Tests (non-`@Transactional`)** | `Week16TransactionBoundaryIntegrationTest` (2) + [`mysql-transaction-verification.sql`](evidence/mysql-transaction-verification.sql) | Real Spring AOP `@Transactional` proxy commits both related writes (`veterinarians` + `appointments`) and rolls back Write #1 (`saveAndFlush(vet)`) when Write #2 fails. | H2 MySQL-mode does not verify MySQL-specific InnoDB row locks or `vetclinic_app` `GRANT`/`REVOKE` permissions; those require real MySQL execution (`mysql-it` / INFOMAN1 `week16/`). |
| **Browser & End-to-End UAT** | Live 8-scenario UAT ([`uat-end-to-end-trace.txt`](evidence/uat-end-to-end-trace.txt)) + Desktop/Mobile screenshots (`1280×900`, `390×844`) | Real cookie handling, CSRF bootstrap/rotation, UI state recovery, responsive layout, and keyboard navigation (`ArrowLeft`/`ArrowRight` + `:focus-visible`). | Slower than unit tests; complements rather than replaces automated backend assertions. |

---

## 2. Transaction & Security Test Validity (25 pts)

### Avoiding the `@Transactional` Rollback-Test False Positive
A common testing bug is annotating a rollback integration test method with `@Transactional`. When a JUnit test method itself is `@Transactional`:
1. The test opens an outer transaction before calling `workflowService.bookAppointment(...)`.
2. Because `bookAppointment` uses default `Propagation.REQUIRED`, it joins the test's outer transaction instead of starting and committing/rolling back its own production transaction boundary.
3. Furthermore, Spring Test automatically rolls back `@Transactional` test methods at the end anyway — masking whether the production service would have actually rolled back Write #1!

**How `Week16TransactionBoundaryIntegrationTest` prevents this false positive:**
- Neither test method is annotated with `@Transactional`.
- `workflowService.bookAppointment(...)` executes through the real Spring AOP proxy, opening and closing its own transaction.
- Both pre-state and post-state assertions execute inside `readInIndependentTransaction(...)` using `TransactionTemplate` with `TransactionDefinition.PROPAGATION_REQUIRES_NEW` — guaranteeing that assertions observe only **committed** database state from a separate transaction!

### Avoiding the CSRF-Masks-Authorization False Positive
In session-based Spring Security apps, omitting `X-CSRF-TOKEN` produces `403 Forbidden` even for an authorized manager. To prove role enforcement genuinely works:
- `Week16ApiAndSecurityMatrixTest.staffReaderWithValidCsrfCannotMutateAndReceives403RoleDenial` authenticates a real `STAFF_READER` session, fetches a fresh `X-CSRF-TOKEN` from `GET /api/auth/csrf`, and sends `POST /api/pets` with BOTH the session cookie and valid CSRF header.
- `SecurityConfig`'s `accessDeniedHandler` explicitly inspects `accessDeniedException instanceof CsrfException`, returning `"Access denied. Insufficient role permissions for this operation."` for role denials vs. `"CSRF token missing or invalid..."` for CSRF denials.

---

## 3. Root-Cause Diagnosis Example (25 pts)

### Defect #1 — Unsupported `sort` Query Parameter Triggered `500 Internal Server Error`
- **Reproduction:** Authenticated user calls `GET /api/pets?sort=nonExistentField`.
- **Expected vs. Actual:** Expected `400 Bad Request` with a clear `ErrorResponse`; actual behavior before Week 16 threw Spring Data's `PropertyReferenceException`, which fell into `GlobalExceptionHandler.handleGenericException` and returned `500 Internal Server Error` (and allowed callers to probe internal JPA entity field names).
- **Responsible Layer:** Backend service boundary (`PetService.findAll`). Masking `500` in frontend JS would hide real server crashes and leave direct API callers broken.
- **Root-Cause Fix:** Added an explicit `ALLOWED_SORT_FIELDS` allow-list (`id`, `name`, `species`, `breed`, `age`, `microchipNumber`) in [`PetService.java`](../../src/main/java/com/redcy/webdev2/service/PetService.java), rejecting unknown sort fields with `ResponseStatusException(HttpStatus.BAD_REQUEST, ...)`.
- **Regression Verification:** Verified in `ClinicDomainServiceUnitTest.rejectsUnsupportedSortFieldWithBadRequestInsteadOfServerCrash`, `Week16ApiAndSecurityMatrixTest`, and live UAT (`UAT-2c` returning `400 Bad Request` + `X-Request-Id`).

---

## 4. Configuration Isolation & Safe Diagnostic Logging (20 pts)

1. **Environment Separation:**
   - **Development / Local Runtime (`application.properties`):** Uses env-driven restricted MySQL user `vetclinic_app` on `webdev2_vetclinic` (`ddl-auto=update`, `SESSION_COOKIE_SECURE=false` for local HTTP).
   - **Fast Automated Unit/Integration Tests (`src/test/resources/application.properties`):** Isolated in-memory H2 (`MODE=MySQL`).
   - **Disposable MySQL Integration Profile (`src/test/resources/application-mysql-it.properties`):** Explicitly targets disposable schema `webdev2_vetclinic_test` (never `webdev2_vetclinic` or production) via `MYSQL_TEST_DB` / `MYSQL_TEST_PASSWORD`.
   - **Example Template (`application.properties.example`):** Lists every environment variable name with placeholder values and zero committed secrets.
2. **Safe Structured Logging (`RequestCorrelationFilter.java` + `GlobalExceptionHandler.java`):**
   - Every `/api/**` request receives a correlation header `X-Request-Id` bound into SLF4J `MDC` and cleaned up in `finally`.
   - Developer logs record strictly safe metadata: `requestId`, HTTP `method`, `path`, `status`, `durationMs`, and `unhandledExceptionCategory`.
   - **Never logged:** passwords, `Cookie`/`JSESSIONID`, `Authorization` headers, `X-CSRF-TOKEN`, or raw request bodies.
   - **Never exposed to clients:** Java stack traces or internal exception class names; clients receive only structured `ErrorResponse` JSON + `X-Request-Id` for support correlation.
