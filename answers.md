# WEBDEV2 Week 17 (F5) — Release Submission Summary & Evidence Links

**Course:** Web Development 2 (WEBDEV2)  
**Milestone:** Week 17 — F5: Deployment, Documentation and Release (`v1.0.0-rc1`)  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week17` (branched from `week16`)

---

## Release Documentation (`docs/week17/`)

- **Maintainer Setup & Deployment Guide:** [docs/week17/setup.md](docs/week17/setup.md)
  - Prerequisites, exact SQL script order (`db/01`→`03`), env-var reference (zero secrets), `.\mvnw.cmd clean verify`, packaged JAR startup (`target/webdev2-0.0.1-SNAPSHOT.jar`, `--spring.profiles.active=prod`), account provisioning, health check, and troubleshooting.
- **End-User Guide:** [docs/week17/user_guide.md](docs/week17/user_guide.md)
  - Role matrix (`STAFF_READER` vs. `CLINIC_MANAGER`), login/logout, all three workspace tabs, validation/conflict handling, and keyboard accessibility.
- **Release UAT & Restart Persistence Report:** [docs/week17/uat.md](docs/week17/uat.md)
  - Six executed release scenarios against the packaged executable JAR + full JVM stop/restart under `ddl-auto=validate` proving persisted Pet, Veterinarian capacity, and Appointment survived restart.
- **Lecture Analysis:** [docs/week17/lecture.md](docs/week17/lecture.md)
  - Deployment topology, same-origin/TLS/cookie/forwarded-header decisions, DBA-owned schema separation, pre-release `API_BASE` fix, and backup/recovery limitations.
- **Checkpoint, Release Notes & Week 18 Video Outline:** [docs/week17/checkpoint.md](docs/week17/checkpoint.md)
- **Evidence Folder:** [docs/week17/evidence/](docs/week17/evidence/)
  - [build-verify-output.txt](docs/week17/evidence/build-verify-output.txt) (`52/52` tests passing, `BUILD SUCCESS`)
  - [release-rehearsal-and-restart.txt](docs/week17/evidence/release-rehearsal-and-restart.txt) (two-instance packaged JAR + `ddl-auto=validate` restart persistence proof)
  - [release-frontend-running.png](docs/week17/evidence/release-frontend-running.png)

---

## Key Release Engineering Artifacts

- **Database Release Package:** [db/01_schema.sql](db/01_schema.sql), [db/02_seed.sql](db/02_seed.sql), [db/03_least_privilege_user.sql](db/03_least_privilege_user.sql), [db/README.md](db/README.md)
- **Release Config & Endpoints:** [application-prod.properties](src/main/resources/application-prod.properties), [application.properties.example](src/main/resources/application.properties.example), [HealthController.java](src/main/java/com/redcy/webdev2/controller/HealthController.java), [WebConfig.java](src/main/java/com/redcy/webdev2/config/WebConfig.java), [static/js/api.js](src/main/resources/static/js/api.js)
- **Release Smoke Tests:** [Week17ReleaseSmokeTest.java](src/test/java/com/redcy/webdev2/Week17ReleaseSmokeTest.java)
- **Updated API Documentation:** [API.md](API.md)
