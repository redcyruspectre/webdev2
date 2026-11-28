# WEBDEV2 Week 16 (F4) — Submission Summary & Evidence Links

**Course:** Web Development 2 (WEBDEV2)  
**Milestone:** Week 16 — F4: Tested Feature-Complete Application  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week16` (branched from `week15`)

---

## Written Deliverables (`docs/week16/`)

- **Lecture Analysis:** [docs/week16/lecture.md](docs/week16/lecture.md)
  - Test-layer strategy & mock/H2 limitations, non-`@Transactional` rollback false-positive prevention, CSRF vs. role test validity, root-cause diagnosis (`DEF-01`), and safe `X-Request-Id` logging/config separation.
- **Traceable Test Matrix:** [docs/week16/test_matrix.md](docs/week16/test_matrix.md)
  - Maps requirements to **6 isolated service unit tests**, **6 API/security matrix tests**, **2 transaction boundary integration cases**, and **8 live UAT flows**.
- **Test Execution Report:** [docs/week16/test_report.md](docs/week16/test_report.md)
  - Exact command (`.\mvnw.cmd clean package -B`), environment, **`50` run / `0` failures / `0` errors / `0` skipped**, pre/post transaction state table, and disposable MySQL (`mysql-it`) instructions.
- **Defect Log:** [docs/week16/defects.md](docs/week16/defects.md)
  - Documents `DEF-01` (unsupported sort field `500` → `400`), `DEF-02` (ARIA tablist keyboard nav & mobile layout), and `DEF-03` (`X-Request-Id` safe diagnostics) with fixes and retests.
- **Checkpoint:** [docs/week16/checkpoint.md](docs/week16/checkpoint.md)
- **Evidence Folder:** [docs/week16/evidence/](docs/week16/evidence/)
  - [maven-test-summary.txt](docs/week16/evidence/maven-test-summary.txt)
  - [uat-end-to-end-trace.txt](docs/week16/evidence/uat-end-to-end-trace.txt)
  - [browser-desktop-login.png](docs/week16/evidence/browser-desktop-login.png)
  - [browser-mobile-390x844.png](docs/week16/evidence/browser-mobile-390x844.png)
  - [mysql-transaction-verification.sql](docs/week16/evidence/mysql-transaction-verification.sql)

---

## Key Week 16 Source & Test Files

- **New Automated Test Suites:**
  - [AppointmentWorkflowServiceUnitTest.java](src/test/java/com/redcy/webdev2/service/AppointmentWorkflowServiceUnitTest.java) (3 isolated Mockito tests)
  - [ClinicDomainServiceUnitTest.java](src/test/java/com/redcy/webdev2/service/ClinicDomainServiceUnitTest.java) (3 isolated Mockito tests)
  - [Week16ApiAndSecurityMatrixTest.java](src/test/java/com/redcy/webdev2/Week16ApiAndSecurityMatrixTest.java) (6 API/security matrix tests)
  - [Week16TransactionBoundaryIntegrationTest.java](src/test/java/com/redcy/webdev2/Week16TransactionBoundaryIntegrationTest.java) (2 non-`@Transactional` commit/rollback tests)
- **Root-Cause Repairs & Safe Config:**
  - [RequestCorrelationFilter.java](src/main/java/com/redcy/webdev2/config/RequestCorrelationFilter.java)
  - [PetService.java](src/main/java/com/redcy/webdev2/service/PetService.java) & [GlobalExceptionHandler.java](src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java)
  - [src/test/resources/application-mysql-it.properties](src/test/resources/application-mysql-it.properties)
  - [src/main/resources/static/index.html](src/main/resources/static/index.html), [app.css](src/main/resources/static/css/app.css), [app.js](src/main/resources/static/js/app.js)
