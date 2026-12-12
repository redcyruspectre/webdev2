# WebDev 2 — Final Examination Release (`finals`, `v1.0.0`)

Complete cumulative full-stack **Veterinary Clinic Registry** (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`, `ClinicAccount`) built with **Vanilla HTML/CSS/JavaScript → Spring Boot `4.2.0` + Spring Security `7.2.0` → MySQL `8+/9.x`**.

## Quick Build, Test & Run

```powershell
# 1. Clean build, execute all 52 automated tests, and package target/webdev2-0.0.1-SNAPSHOT.jar
.\mvnw.cmd clean verify

# 2. Install MySQL schema, seed data, and restricted 'vetclinic_app' user (see docs/week17/setup.md)
# 3. Export environment variables (see src/main/resources/application.properties.example) and run:
java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Final Examination & Release Documentation (`finals`)

- **Final Submission & Video Index:** [docs/week18/submission.md](docs/week18/submission.md)
- **Final Architecture & Security Defense:** [docs/week18/lecture.md](docs/week18/lecture.md)
- **Final Test Execution Report (`52/52`):** [docs/week18/test_report.md](docs/week18/test_report.md)
- **Ongoing Assessment 6 — Release-Readiness Audit:** [docs/week18/readiness.md](docs/week18/readiness.md)
- **Walkthrough Recording Script:** [docs/week18/video_script.md](docs/week18/video_script.md)
- **Maintainer Setup Guide:** [docs/week17/setup.md](docs/week17/setup.md) · **User Guide:** [docs/week17/user_guide.md](docs/week17/user_guide.md)
- **API Contract:** [API.md](API.md) · **Postman Collection:** [api_tests.json](api_tests.json) · **DB Scripts:** [db/README.md](db/README.md)
- **Root Submission Summary:** [answers.md](answers.md)
