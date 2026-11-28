# WEBDEV2 Week 16 (F4) — Defect Log & Root-Cause Repairs

**Branch:** `week16`

Each defect below records genuine reproduction steps, root cause at the responsible layer, applied fix, and automated/manual retest evidence.

---

## DEF-01 — Unsupported `sort` Query Parameter Caused `500 Internal Server Error`

- **Severity:** High (API stability & internal schema-field probing)
- **Reproduction:** Authenticate as any clinic user and request `GET /api/pets?sort=nonExistentField`.
- **Expected Result:** `400 Bad Request` JSON `ErrorResponse` indicating the sort field is unsupported.
- **Actual Result (Before Fix):** Spring Data JPA threw `PropertyReferenceException`, which fell into `GlobalExceptionHandler.handleGenericException` and returned `500 Internal Server Error`.
- **Root Cause & Responsible Layer:** `PetService.findAll(...)` passed the raw `sort` query string directly to `Sort.by(dir, sortField)` without validating it against an explicit allow-list. Fixing this in the backend service (rather than hiding `500` in frontend JavaScript) protects both browser users and direct API clients.
- **Changed Files:** [`src/main/java/com/redcy/webdev2/service/PetService.java`](../../src/main/java/com/redcy/webdev2/service/PetService.java) (added `ALLOWED_SORT_FIELDS` allow-list throwing `400 BAD_REQUEST`).
- **Retest Evidence:**
  - Unit test: `ClinicDomainServiceUnitTest.rejectsUnsupportedSortFieldWithBadRequestInsteadOfServerCrash` (Pass)
  - API integration test: `Week16ApiAndSecurityMatrixTest.clinicManagerReceives404ForMissingResource409ForConflictAnd400ForInvalidSort` (Pass)
  - Live UAT: `UAT-2c` in [`uat-end-to-end-trace.txt`](evidence/uat-end-to-end-trace.txt) returned `HTTP/1.1 400` with `"Unsupported sort field 'nonExistentField'. Allowed fields: [breed, microchipNumber, id, age, species, name]"`.

---

## DEF-02 — Missing ARIA Tablist Keyboard Navigation, Focus Rings & Small-Viewport Adjustments

- **Severity:** Medium (Accessibility & small-viewport usability)
- **Reproduction:** Navigate the workspace using keyboard `Tab` / `ArrowLeft` / `ArrowRight` or inspect on a narrow mobile viewport (`<= 480px`).
- **Expected Result:** Tab buttons expose `role="tablist"` / `role="tab"` / `aria-selected`, support `ArrowLeft` / `ArrowRight` keyboard switching with clearly visible focus indicators, and stack narrow forms/detail rows cleanly without overflow.
- **Actual Result (Before Fix):** Tab buttons lacked ARIA tab roles and arrow-key navigation; focus outlines on buttons relied only on browser defaults; `.detail-list` and `.lookup-form` remained multi-column below `480px`.
- **Root Cause & Responsible Layer:** Frontend HTML/CSS/JS (`index.html`, `css/app.css`, `js/app.js`).
- **Changed Files:**
  - [`src/main/resources/static/index.html`](../../src/main/resources/static/index.html) (`role="tablist"`, `role="tab"`, `aria-selected`, `aria-controls`)
  - [`src/main/resources/static/js/app.js`](../../src/main/resources/static/js/app.js) (`aria-selected`, `tabIndex`, `ArrowLeft`/`ArrowRight` handler)
  - [`src/main/resources/static/css/app.css`](../../src/main/resources/static/css/app.css) (`:focus-visible` outlines and `@media (max-width: 480px)` layout stacking)
- **Retest Evidence:** Verified across desktop (`1280×900`) and mobile viewport checks (`browser-desktop-login.png`, `browser-mobile-390x844.png`) and full regression test pass (`50/50`).

---

## DEF-03 — Unhandled Server Errors Lacked Safe Request Correlation IDs

- **Severity:** Low–Medium (Operational diagnosability)
- **Reproduction:** Inspect server logs and HTTP responses during `400`/`401`/`403`/`404`/`500` API responses.
- **Expected Result:** Every API response carries an `X-Request-Id` correlation header matching structured server logs (`requestId`, `method`, `path`, `status`, `durationMs`, exception category) without logging cookies, CSRF tokens, passwords, or returning stack traces.
- **Actual Result (Before Fix):** No correlation header was emitted and `GlobalExceptionHandler.handleGenericException` did not log the exception category with a request ID.
- **Root Cause & Responsible Layer:** Backend web filter & global exception handler.
- **Changed Files:** [`RequestCorrelationFilter.java`](../../src/main/java/com/redcy/webdev2/config/RequestCorrelationFilter.java) and [`GlobalExceptionHandler.java`](../../src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java).
- **Retest Evidence:** `Week16ApiAndSecurityMatrixTest.apiResponsesCarryCorrelationIdWithoutLeakingInternalStackTraces` (Pass) and `X-Request-Id` header verified on every live UAT response in [`uat-end-to-end-trace.txt`](evidence/uat-end-to-end-trace.txt).

---

## Tested Risks & Honest Remaining Limitations

1. **MySQL Live Integration Credential Boundary:** Automated Maven tests run against H2 (`MODE=MySQL`) by default because local `MySQL97` (`localhost:3307`) credentials are intentionally excluded from Git. Real MySQL verification against disposable `webdev2_vetclinic_test` is isolated in [`src/test/resources/application-mysql-it.properties`](../../src/test/resources/application-mysql-it.properties) and [`docs/week16/evidence/mysql-transaction-verification.sql`](evidence/mysql-transaction-verification.sql) (shared with INFOMAN1 `week16/`).
2. **HTTPS `Secure` Cookie Enforcement:** `SESSION_COOKIE_SECURE` defaults to `false` for local HTTP development and must be set to `true` behind TLS in release configuration (Week 17 F5).
