# WebDev 2 — Week 16 (F4): Tested Feature-Complete Release Candidate (`week16`)

Feature-complete, multi-layer tested **Veterinary Clinic Registry** (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`, `ClinicAccount`) branched from `week15`, with **50/50 automated tests passing** (`0` failures, `0` errors, `0` skipped), safe `X-Request-Id` request correlation logging, root-cause defect fixes, and disposable MySQL transaction verification.

## How to Run & Verify

```powershell
# 1. Run the full 50-test automated suite (unit + API/security + transaction boundary + regressions)
.\mvnw.cmd clean test

# 2. Run transaction boundary tests against disposable MySQL (webdev2_vetclinic_test)
$env:MYSQL_TEST_PORT = "3307"
$env:MYSQL_TEST_DB = "webdev2_vetclinic_test"
$env:MYSQL_TEST_USER = "vetclinic_app"
$env:MYSQL_TEST_PASSWORD = "<your-vetclinic_app-password>"
.\mvnw.cmd test -Dtest=Week16TransactionBoundaryIntegrationTest -Dspring.profiles.active=mysql-it

# 3. Start locally with env-provisioned accounts (see src/main/resources/application.properties.example)
.\mvnw.cmd spring-boot:run
```

## Week 16 (F4) Deliverables

- **Lecture Analysis:** [docs/week16/lecture.md](docs/week16/lecture.md)
- **Traceable Test Matrix:** [docs/week16/test_matrix.md](docs/week16/test_matrix.md)
- **Test Execution Report (`50/50`):** [docs/week16/test_report.md](docs/week16/test_report.md)
- **Defect Log & Root-Cause Repairs:** [docs/week16/defects.md](docs/week16/defects.md)
- **Checkpoint & Config Guide:** [docs/week16/checkpoint.md](docs/week16/checkpoint.md)
- **Evidence Folder:** [docs/week16/evidence/](docs/week16/evidence/)
- **Submission Summary:** [answers.md](answers.md) · **API Contract:** [API.md](API.md)
