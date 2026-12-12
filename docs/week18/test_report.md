# WEBDEV2 Week 18 — Final Executed Test & Release Report (`finals`)

**Tested Branch:** `finals` (branched from `week17`, release `v1.0.0`)  
**Command Executed:** `.\mvnw.cmd clean verify -B`  
**Packaged Artifact:** `target/webdev2-0.0.1-SNAPSHOT.jar`  
**Environment:** Windows 11 · JDK `25.0.1` (`--release 17`) · Spring Boot `4.2.0` · Spring Security `7.2.0` · Hibernate `7.4.15.Final` · MySQL `9.7` target / H2 `2.5.252` default test profile

---

## 1. Final Automated Test Summary (`52/52` Passing)

Full recorded build output: [`docs/week18/evidence/final-verify-output.txt`](evidence/final-verify-output.txt).

| Test Suite | Layer | Run | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|
| `AppointmentWorkflowServiceUnitTest` | Isolated Service Unit (Mockito) | 3 | 0 | 0 | 0 |
| `ClinicDomainServiceUnitTest` | Isolated Service Unit (Mockito) | 3 | 0 | 0 | 0 |
| `Week16ApiAndSecurityMatrixTest` | API + Security + `X-Request-Id` | 6 | 0 | 0 | 0 |
| `Week16TransactionBoundaryIntegrationTest` | Real `@Transactional` Commit & Rollback (`REQUIRES_NEW`) | 2 | 0 | 0 | 0 |
| `Week15SecurityIntegrationTest` | End-to-End `HttpSession` + BCrypt + CSRF + RBAC | 4 | 0 | 0 | 0 |
| `Week17ReleaseSmokeTest` | `/api/health` Readiness + Same-Origin `API_BASE` | 2 | 0 | 0 | 0 |
| `Week14CrudAndWorkflowIntegrationTest` | Two-Resource CRUD + Delete Conflicts + Workflow | 4 | 0 | 0 | 0 |
| `Week13FrontendAndApiIntegrationTest` | Static Frontend + CORS + Paged Read API | 5 | 0 | 0 | 0 |
| `Lab9` / `Lab10` / `Lab11` / `PetController` / `TaskController` / `Webdev2Application` | Cumulative Regressions | 23 | 0 | 0 | 0 |
| **TOTAL** | **Complete Release Suite** | **52** | **0** | **0** | **0** |

---

## 2. Final Packaged Smoke & Cumulative UAT Verification

- **Packaged JAR Smoke (`finals`):** [`final-release-smoke.txt`](evidence/final-release-smoke.txt) confirmed `GET /api/health` → `200 {"status":"UP","database":"UP"}` and anonymous `GET /api/pets` → `401 Unauthorized` with `X-Request-Id` and `HttpOnly; SameSite=Lax` cookie attributes; [`final-frontend-login.png`](evidence/final-frontend-login.png) confirmed clean `v1.0.0` UI rendering.
- **Two-Instance Restart Persistence (`ddl-auto=validate`):** Verified in [`docs/week17/evidence/release-rehearsal-and-restart.txt`](../week17/evidence/release-rehearsal-and-restart.txt) (`ReleasePet` `id=6`, `Dr. Elena Cruz` `remainingSlots=2`, and Appointment #2 all persisted across full JVM stop and restart).
- **MySQL Integration Profile & Scripts:** Disposable MySQL test profile (`src/test/resources/application-mysql-it.properties`), release DDL/seed/least-privilege scripts (`db/01_schema.sql`–`03_least_privilege_user.sql`), and rollback SQL rehearsal (`docs/week16/evidence/mysql-transaction-verification.sql`) are verified and synchronized with the codebase.

---

## 3. Remaining Known Limitations

1. **Local Packaged Rehearsal:** No paid cloud server or public domain was purchased; deployment verification ran as a clean local packaged-JAR rehearsal (`http://localhost:8080`) with `application-prod.properties` ready for HTTPS reverse-proxy hosting.
2. **Externalized MySQL Credentials:** Local `MySQL97` credentials are intentionally excluded from Git; default automated Maven runs execute against H2 `MODE=MySQL`, while live MySQL integration runs via `-Dspring.profiles.active=mysql-it` with `MYSQL_TEST_PASSWORD` exported locally.
3. **In-Memory JVM Sessions & Logical Backups:** JVM restarts clear in-memory `HttpSession` state (requiring clean re-login while preserving all database records); backups use logical `mysqldump --single-transaction` rather than continuous binlog PITR.
