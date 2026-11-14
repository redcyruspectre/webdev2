# WebDev 2 — Week 14 (F2): Full Browser CRUD & Atomic Business Workflow (`week14`)

Continues the **Veterinary Clinic Registry** capstone (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`) from `week13` with full vanilla HTML/CSS/JavaScript CRUD for two principal resources (**Pets** & **Owners**), live relationship selectors, deliberate `409 Conflict` delete policies, and a single-endpoint atomic **Appointment Booking** transaction with post-write rollback verification.

## How to Run & Verify

```powershell
# 1. Run all 32 automated tests (CRUD, validation, delete conflicts, atomic rollback)
.\mvnw.cmd clean test

# 2. Run against local MySQL server (database: webdev2_vetclinic; see application.properties.example)
$env:MYSQL_PORT = "3307"
$env:MYSQL_DB = "webdev2_vetclinic"
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "<your-mysql-password>"
.\mvnw.cmd spring-boot:run

# Optional offline verification using H2 (MySQL compatibility mode)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Open **`http://localhost:8080/`** in your browser to use all three tabs:
1. **Pets CRUD** (`POST`, `PUT`, `PATCH`, `DELETE`, dynamic Owner `<select>`, pagination & filter, Pet Detail Inspector)
2. **Owners CRUD** (`POST`, `PUT`, `PATCH`, `DELETE` with `409 Conflict` protection when pets exist)
3. **Atomic Booking Workflow** (`POST /api/appointments/book` locking veterinarian capacity + creating appointment in one `@Transactional` call)

## Week 14 (F2) Deliverables

- **Lecture Evidence:** [docs/week14/lecture.md](docs/week14/lecture.md)
- **Lab / Checkpoint Evidence:** [docs/week14/checkpoint.md](docs/week14/checkpoint.md)
- **Captured Screenshots, HTTP Traces & SQL Verification:** [docs/week14/evidence/](docs/week14/evidence/)
- **Updated API Contract & Postman Collection:** [API.md](API.md), [api_tests.json](api_tests.json), and [answers.md](answers.md)
