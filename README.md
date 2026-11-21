# WebDev 2 — Week 15 (F3): Authentication & Authorization (`week15`)

Continues the **Veterinary Clinic Registry** capstone (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`, `ClinicAccount`) from `week14` by adding **Spring Security 7.2.0** server-side session authentication (`HttpOnly`, `SameSite=Lax`), **BCrypt** adaptive password hashing (`BCryptPasswordEncoder(12)`), **CSRF protection** (`X-CSRF-TOKEN` via `GET /api/auth/csrf`), and **two-role authorization** (`STAFF_READER` vs. `CLINIC_MANAGER`) enforced at both the HTTP filter chain and `@PreAuthorize` service boundary.

## How to Run & Verify

```powershell
# 1. Run all 36 automated tests (incl. 8 end-to-end real-session/BCrypt/CSRF security scenarios)
.\mvnw.cmd clean test

# 2. Provision restricted MySQL user once (see docs/week15/evidence/mysql-least-privilege.sql)
# 3. Export local env vars (zero working credentials committed to Git) and start the app:
$env:MYSQL_PORT = "3307"
$env:MYSQL_DB = "webdev2_vetclinic"
$env:MYSQL_USER = "vetclinic_app"
$env:MYSQL_PASSWORD = "<your-vetclinic_app-password>"
$env:APP_MANAGER_USERNAME = "manager_local"
$env:APP_MANAGER_PASSWORD = "<choose-a-local-manager-password>"
$env:APP_READER_USERNAME = "reader_local"
$env:APP_READER_PASSWORD = "<choose-a-local-reader-password>"
.\mvnw.cmd spring-boot:run

# Optional offline H2 run (with env-var accounts above)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Open **`http://localhost:8080/`** to sign in and test role-aware CRUD (`STAFF_READER` read-only vs. `CLINIC_MANAGER` full CRUD + atomic booking).

## Week 15 (F3) Deliverables

- **Lecture Analysis:** [docs/week15/lecture.md](docs/week15/lecture.md)
- **8-Scenario Security Matrix:** [docs/week15/security_tests.md](docs/week15/security_tests.md)
- **Checkpoint & Provisioning Guide:** [docs/week15/checkpoint.md](docs/week15/checkpoint.md)
- **Redacted Evidence & Least-Privilege SQL:** [docs/week15/evidence/](docs/week15/evidence/)
- **Updated API Contract & Config Template:** [API.md](API.md), [src/main/resources/application.properties.example](src/main/resources/application.properties.example), and [answers.md](answers.md)
