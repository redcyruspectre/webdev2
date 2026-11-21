# WEBDEV2 Week 15 (F3) — Submission Summary & Evidence Links

**Course:** Web Development 2 (WEBDEV2)  
**Milestone:** Week 15 — F3: Authentication and Authorization  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week15` (branched from `week14`)

---

## Written Deliverables (`docs/week15/`)

- **Lecture Analysis:** [docs/week15/lecture.md](docs/week15/lecture.md)
  - Permission matrix (`Anonymous`, `STAFF_READER`, `CLINIC_MANAGER`), authentication vs. authorization, session-based design & cookie policy (`HttpOnly`, `SameSite=Lax`, `Secure`), BCrypt password hashing & env-var provisioning, CSRF vs. CORS, annotated `SecurityConfig` walkthrough, and repaired integration diagnoses.
- **Security Test Matrix (8 Scenarios):** [docs/week15/security_tests.md](docs/week15/security_tests.md)
  - All 8 required scenarios with identity/role, valid CSRF context where applicable, actual HTTP status codes (`401`/`200`/`403` role/`403` CSRF/`201`/`204`), and unchanged DB row verification on denial.
- **Checkpoint & Provisioning Guide:** [docs/week15/checkpoint.md](docs/week15/checkpoint.md)
  - Non-root MySQL user (`vetclinic_app`) setup, env-var local account provisioning (zero committed working credentials), API contract changes, and known defects.
- **Redacted Evidence Folder:** [docs/week15/evidence/](docs/week15/evidence/)
  - [browser-login-screen.png](docs/week15/evidence/browser-login-screen.png)
  - [security-test-trace.txt](docs/week15/evidence/security-test-trace.txt) (cookies & CSRF tokens redacted)
  - [mysql-least-privilege.sql](docs/week15/evidence/mysql-least-privilege.sql)

---

## Key Security & Frontend Files

- **Backend Security:**
  - [SecurityConfig.java](src/main/java/com/redcy/webdev2/config/SecurityConfig.java)
  - [AuthController.java](src/main/java/com/redcy/webdev2/controller/AuthController.java)
  - [ClinicAccount.java](src/main/java/com/redcy/webdev2/model/ClinicAccount.java) & [ClinicAccountRepository.java](src/main/java/com/redcy/webdev2/repository/ClinicAccountRepository.java)
  - [ClinicUserDetailsService.java](src/main/java/com/redcy/webdev2/service/ClinicUserDetailsService.java) & [AccountProvisioningRunner.java](src/main/java/com/redcy/webdev2/runner/AccountProvisioningRunner.java)
  - [application.properties](src/main/resources/application.properties) & [application.properties.example](src/main/resources/application.properties.example)
- **Vanilla JS Auth, CSRF & Role-Aware UI:**
  - [src/main/resources/static/index.html](src/main/resources/static/index.html)
  - [src/main/resources/static/css/app.css](src/main/resources/static/css/app.css)
  - [src/main/resources/static/js/api.js](src/main/resources/static/js/api.js)
  - [src/main/resources/static/js/app.js](src/main/resources/static/js/app.js)
- **Automated Tests (`36/36` Passing):**
  - [Week15SecurityIntegrationTest.java](src/test/java/com/redcy/webdev2/Week15SecurityIntegrationTest.java)
- **API Contract:** [API.md](API.md)
