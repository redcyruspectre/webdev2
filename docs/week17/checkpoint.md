# WEBDEV2 Week 17 (F5) — Release Notes, Handoff & Week 18 Video Outline

**Release Version:** `v1.0.0-rc1` (Week 17 F5 Release Candidate)  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week17` (branched from `week16`; all prior checkpoint branches `week1`–`week16` preserved unchanged)  
**Packaged Artifact:** `target/webdev2-0.0.1-SNAPSHOT.jar` (built via `.\mvnw.cmd clean verify -B`)  
**Schema Revision:** `v1.0.0` ([`db/01_schema.sql`](../../db/01_schema.sql), [`db/02_seed.sql`](../../db/02_seed.sql), [`db/03_least_privilege_user.sql`](../../db/03_least_privilege_user.sql))  
**Deployment / Rehearsal Environment:** Documented local packaged-JAR two-instance rehearsal (no paid remote hosting available; fully reproducible on clean checkout + MySQL 8+/9.x).

---

## 1. Changes Since Week 16 (`week16` → `week17`)

1. Added release profile [`src/main/resources/application-prod.properties`](../../src/main/resources/application-prod.properties) (`ddl-auto=validate`, `show-sql=false`, `SESSION_COOKIE_SECURE=true`, `forward-headers-strategy=none`, same-origin CORS default).
2. Added minimal DB-checked health endpoint `GET /api/health` ([`HealthController.java`](../../src/main/java/com/redcy/webdev2/controller/HealthController.java)) permitted publicly in `SecurityConfig` without leaking internals.
3. Made `WebConfig.java` CORS origins environment-configurable (`app.cors.allowed-origins`) so dev CORS rules never leak into production.
4. Fixed release UAT finding in [`static/js/api.js`](../../src/main/resources/static/js/api.js) so `API_BASE` defaults to same-origin `""` on any deployed host/port (only falling back to `http://localhost:8080` on local split-dev `:3000`/`:5500`).
5. Added maintainer SQL installation package [`db/`](../../db/README.md) (`01_schema.sql`, `02_seed.sql`, `03_least_privilege_user.sql`) and `Week17ReleaseSmokeTest` (`52/52` total tests passing).
6. Executed two-instance packaged-JAR rehearsal proving all 6 release UAT scenarios + full JVM restart persistence under `ddl-auto=validate`.

---

## 2. Known Limitations

1. **Local Packaged Rehearsal vs. Public Cloud URL:** No paid hosting or public domain was provisioned; institutional network constraints keep rehearsal local on `http://localhost:8080`, while `application-prod.properties` and `setup.md` support immediate HTTPS reverse-proxy deployment.
2. **Local MySQL Credential Boundary:** Local `MySQL97` admin credentials are intentionally excluded from Git; the two-instance restart rehearsal verified `ddl-auto=validate` and disk persistence against a file-backed H2 `MODE=MySQL` database, while [`db/01_schema.sql`](../../db/01_schema.sql)–`03_least_privilege_user.sql` and [`setup.md`](setup.md) provide exact MySQL execution steps (shared with INFOMAN1 `week17/`).
3. **Single-Node Sessions & Logical Backups:** Sessions reside in JVM memory (re-login required after server restart, while all database rows persist); backups rely on `mysqldump --single-transaction` rather than continuous binlog PITR.

---

## 3. Week 18 Final Examination Video Walkthrough Outline (~10–12 Minutes)

Prepared outline for the Week 18 unlisted YouTube walkthrough (live running software — no slideshow substitution):

| Timestamp | Segment | Live Demo & Code Points to Show | Test Data to Use |
|---|---|---|---|
| `0:00 – 1:15` | **1. Project Overview & Architecture** | Show GitHub `finals` branch layout, `db/01_schema.sql` ERD tables (`owners`, `pet`, `veterinarians`, `appointments`, `clinic_accounts`), Controller–Service–Repository + DTO layering. | Schema `webdev2_vetclinic` |
| `1:15 – 2:30` | **2. Clean Build, Health & Least-Privilege DB** | Run `.\mvnw.cmd clean verify` (`52/52`), start packaged JAR (`java -jar target\webdev2-0.0.1-SNAPSHOT.jar`), hit `GET /api/health` (`200 UP`), show `SHOW GRANTS FOR 'vetclinic_app'@'localhost'`. | `vetclinic_app` (DML only) |
| `2:30 – 4:15` | **3. Authentication, BCrypt, CSRF & Role Denial** | Open `http://localhost:8080/` (unauthenticated Sign-In screen), test invalid password (`401`), sign in as `STAFF_READER` (show read-only UI + direct `curl` `POST /api/pets` with valid CSRF returning `403` role denial vs. missing CSRF `403`). | `clinic_reader` (`STAFF_READER`) |
| `4:15 – 6:45` | **4. Full Two-Resource CRUD (`CLINIC_MANAGER`)** | Sign in as `CLINIC_MANAGER`; filter/sort/paginate Pets + inspect detail + `404`; submit invalid form (`400` inline field errors); create Pet linked to dynamic Owner `<select>` (`201`); `PUT` vs. `PATCH` update (`200`); attempt delete on Owner #1 (`409` conflict); create & delete unreferenced Owner (`204`). | `Biscuit` (`MC-DEMO-01`), Owner `Liza Bautista` |
| `6:45 – 8:45` | **5. Atomic Business Workflow & Rollback** | Open Tab 3; show `Dr. Elena Cruz` (`3 remaining`, `PHP 650.00`); book appointment (`201`, slots `3 → 2`, server fee assigned); attempt duplicate booking at same timestamp (`409`, rollback message, reload confirms slots STILL `2` and MySQL `SELECT` matches). | Pet #1 `Bantay`, Vet #1, `2026-12-10T09:30` |
| `8:45 – 10:30` | **6. Restart Persistence, Tests & Handoff** | Sign out (`401` confirmed), restart packaged JAR under `ddl-auto=validate`, sign back in to confirm persisted Pet & Appointment survived restart, briefly show `Week16TransactionBoundaryIntegrationTest` & `docs/week17/setup.md`. | Persisted records survive restart |

---

## 4. Handoff Document Links

- [`docs/week17/setup.md`](setup.md) — Maintainer build, DB install, env vars, and deployment runbook.
- [`docs/week17/user_guide.md`](user_guide.md) — Role-based end-user guide.
- [`docs/week17/uat.md`](uat.md) — Six release UAT scenarios + restart persistence results + pre-release fix.
- [`docs/week17/lecture.md`](lecture.md) — Topology, schema release, cookie/CORS/proxy decisions, and recovery analysis.
- [`docs/week17/evidence/`](evidence/) — `build-verify-output.txt`, `release-rehearsal-and-restart.txt`, `release-frontend-running.png`.
- [`API.md`](../../API.md) — Complete REST API contract including `/api/health`, `/api/auth/**`, and `X-Request-Id`.
