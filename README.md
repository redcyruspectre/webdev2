# WebDev 2 — Week 17 (F5): Reproducible Release & Handoff (`week17`, `v1.0.0-rc1`)

Reproducible packaged release of the **Veterinary Clinic Registry** (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`, `ClinicAccount`) featuring vanilla HTML/CSS/JavaScript frontend, Spring Boot `4.2.0` + Spring Security `7.2.0` REST API, reviewed MySQL DDL (`db/01_schema.sql`–`03_least_privilege_user.sql`), `ddl-auto=validate` release profile, minimal `/api/health` readiness endpoint, and **`52/52` passing automated tests**.

## Quick Release Build & Run

```powershell
# 1. Build, run all 52 tests, and package target/webdev2-0.0.1-SNAPSHOT.jar
.\mvnw.cmd clean verify

# 2. Install MySQL schema, seed data, and restricted 'vetclinic_app' user (see docs/week17/setup.md)
# 3. Export environment variables (see src/main/resources/application.properties.example) and run:
java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Week 17 (F5) Release Documentation

- **Maintainer Setup & Deployment Guide:** [docs/week17/setup.md](docs/week17/setup.md)
- **End-User Guide:** [docs/week17/user_guide.md](docs/week17/user_guide.md)
- **API Contract:** [API.md](API.md) · **Postman Collection:** [api_tests.json](api_tests.json)
- **Release UAT & Restart Persistence Report:** [docs/week17/uat.md](docs/week17/uat.md)
- **Deployment & Recovery Lecture Analysis:** [docs/week17/lecture.md](docs/week17/lecture.md)
- **Release Notes & Week 18 Video Outline:** [docs/week17/checkpoint.md](docs/week17/checkpoint.md)
- **Database Release Scripts:** [db/README.md](db/README.md) · **Evidence:** [docs/week17/evidence/](docs/week17/evidence/)
- **Submission Summary:** [answers.md](answers.md)
