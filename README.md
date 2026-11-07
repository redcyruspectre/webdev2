# WebDev 2 — Week 13 (F1): Connected Vanilla JS Frontend (`week13`)

Continues the **Veterinary Clinic Registry** capstone (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`) from `week11` by connecting a framework-free **vanilla HTML/CSS/JavaScript** read frontend to the hardened Spring Boot REST API and MySQL database.

## How to Run & Verify

```powershell
# 1. Run all 28 automated tests (unit, JPA, REST API, CORS, static frontend)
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

Open **`http://localhost:8080/`** in your browser to use the connected vanilla JS read interface.

## Week 13 (F1) Deliverables

- **Vanilla JS Read Frontend:** `src/main/resources/static/` (`index.html`, `css/app.css`, `js/api.js`, `js/app.js`) — paginated/filtered Pets table (`Page.content`), Pet Detail Inspector with `404` error handling, explicit loading/empty/error states, Related Owners table, and safe `textContent`-only DOM rendering.
- **Backend & Database Alignment:** `OwnerController` (`GET /api/owners`, `GET /api/owners/{id}`), `PetDTO` with `ownerId`/`ownerName`, `spring.jpa.open-in-view=false`, `@Transactional(readOnly = true)` reads, and CORS allow-list (`http://localhost:3000`, `http://localhost:5500`, `http://127.0.0.1:5500`).
- **Weekly Written Evidence:**
  - [docs/week13/lecture.md](docs/week13/lecture.md) — Baseline audit, architecture diagram, endpoint contract, CORS/DTO analysis, diagnosis log, and UI/API/SQL cross-check.
  - [docs/week13/checkpoint.md](docs/week13/checkpoint.md) — Requirements traceability matrix (`REQ-1`–`REQ-7`), environment versions, run commands, verification summary, and known limitations.
  - [docs/week13/evidence/](docs/week13/evidence/) — Rendered browser screenshots, raw HTTP/CORS responses, and SQL verification script.
- **API Reference & Config Template:** [API.md](API.md), [src/main/resources/application.properties.example](src/main/resources/application.properties.example), and [answers.md](answers.md).
