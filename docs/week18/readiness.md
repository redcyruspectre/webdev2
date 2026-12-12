# Ongoing Assessment 6 — Release-Readiness Audit (`finals`)

> **Separate Administrative Audit** (Ongoing Assessment 6 — kept independent of the Final Examination rubric per the Final Project Handbook).

**Repository:** https://github.com/redcyruspectre/webdev2  
**Submitted Branch:** `finals` (https://github.com/redcyruspectre/webdev2/tree/finals)  
**Release Tag / Version:** `v1.0.0` (branched cleanly from `week17`; `week1`–`week17` untouched)  
**Assessor Collaborator Access:** `johnverz22` invited on `redcyruspectre/webdev2` (confirm active access prior to deadline)

---

## 1. Requirement-to-Document & Video-Timestamp Traceability Map (Lecture Readiness — 50 pts)

| Req ID | Core System Requirement | Implementing Code | Verification & Documentation | Video Timestamp |
|---|---|---|---|---|
| `REQ-1` | Vanilla HTML/CSS/JS frontend served over HTTP (no framework, `textContent` only, same-origin `API_BASE`) | `src/main/resources/static/{index.html,css/app.css,js/api.js,js/app.js}` | `Week13FrontendAndApiIntegrationTest`, `Week17ReleaseSmokeTest`, [`docs/week13/lecture.md`](../week13/lecture.md) | `1:15 – 2:45` |
| `REQ-2` | Persisted full CRUD on two principal resources (`Pets` + `Owners`) with dynamic relationship selector & `PUT`/`PATCH` | `PetController`, `PetService`, `OwnerController`, `OwnerService`, `PetDTO`, `OwnerDTO` | `Week14CrudAndWorkflowIntegrationTest`, [`API.md`](../../API.md), [`docs/week14/checkpoint.md`](../week14/checkpoint.md) | `2:45 – 5:15` |
| `REQ-3` | Pagination, sorting (with `ALLOWED_SORT_FIELDS` guard), filtering, empty states & joined reporting view (`v_clinic_pet_registry`) | `PetRepository`, `PetService`, `db/01_schema.sql` | `Lab11RestApiHardeningTest`, `ClinicDomainServiceUnitTest`, [`docs/week16/defects.md`](../week16/defects.md) | `2:45 – 4:00` |
| `REQ-4` | Bean Validation (`400` field errors), centralized `GlobalExceptionHandler` (`404`/`409`/`500`), `X-Request-Id` safe logging | `CreatePetRequest`, `CreateOwnerRequest`, `BookAppointmentRequest`, `GlobalExceptionHandler`, `RequestCorrelationFilter` | `Week16ApiAndSecurityMatrixTest`, [`docs/week16/lecture.md`](../week16/lecture.md) | `5:15 – 6:00` |
| `REQ-5` | Referential integrity delete policies (`409 Conflict` for Owner with pets / Pet with appointments) + `<dialog>` confirmation | `OwnerService.delete`, `PetService.delete`, `ConflictException`, `static/js/app.js` | `ClinicDomainServiceUnitTest`, `Week14CrudAndWorkflowIntegrationTest`, [`docs/week14/lecture.md`](../week14/lecture.md) | `5:15 – 6:15` |
| `REQ-6` | Single-endpoint atomic business workflow (`POST /api/appointments/book`) with concurrency lock & post-write rollback | `AppointmentController`, `AppointmentWorkflowService`, `VeterinarianRepository` (`PESSIMISTIC_WRITE`), `Veterinarian` (`@Version`), `Appointment` (`uk_vet_appointment_slot`) | `AppointmentWorkflowServiceUnitTest`, `Week16TransactionBoundaryIntegrationTest`, [`docs/week16/evidence/mysql-transaction-verification.sql`](../week16/evidence/mysql-transaction-verification.sql) | `7:15 – 9:00` |
| `REQ-7` | Session authentication (`HttpOnly`, `SameSite=Lax`, `Secure`), BCrypt hashing, CSRF (`X-CSRF-TOKEN`), 2-role RBAC (`STAFF_READER` vs `CLINIC_MANAGER`), restricted DB user (`vetclinic_app`) | `SecurityConfig`, `AuthController`, `ClinicAccount`, `ClinicUserDetailsService`, `AccountProvisioningRunner`, `db/03_least_privilege_user.sql` | `Week15SecurityIntegrationTest`, [`docs/week15/security_tests.md`](../week15/security_tests.md), [`docs/week15/evidence/security-test-trace.txt`](../week15/evidence/security-test-trace.txt) | `5:15 – 7:15` |
| `REQ-8` | Reproducible packaged release (`target/webdev2-0.0.1-SNAPSHOT.jar`), `ddl-auto=validate`, `/api/health`, restart persistence & complete guides | `application-prod.properties`, `HealthController`, `db/01`–`03`, `docs/week17/setup.md`, `docs/week17/user_guide.md` | `Week17ReleaseSmokeTest`, [`docs/week17/uat.md`](../week17/uat.md), [`docs/week18/test_report.md`](test_report.md) | `9:00 – 10:30` |

---

## 2. Individual Ownership & Known-Limitations Declaration (Lecture Readiness — 50 pts)

- **Individual Ownership:** I, **Redcy (`redcyruspectre`)**, am the sole author of this repository across all branches (`week1` through `finals`). Every Java class, security filter, SQL script, vanilla JS module, JUnit test, and written artifact was produced and verified individually.
- **Known Limitations Declared Honestly:**
  1. Hosted cloud deployment was not purchased; deployment verification uses a documented, reproducible local packaged-JAR two-instance rehearsal with `application-prod.properties` ready for HTTPS reverse-proxy hosting.
  2. Default Maven test runs use H2 `MODE=MySQL` so no MySQL passwords are committed to Git; live MySQL verification runs via `-Dspring.profiles.active=mysql-it` against disposable `webdev2_vetclinic_test` and `db/01`–`03` scripts.
  3. Server-side `HttpSession` state is cleared on JVM restart (users sign in again while all persisted DB records remain intact); backups are logical `mysqldump` snapshots rather than continuous binlog PITR.

---

## 3. Repository, Source Revision & Artifact Audit (Lab Readiness — 50 pts)

| Audit Check | Status | Verified Location / Detail |
|---|---|---|
| Submitted branch `finals` exists on `origin` and builds cleanly | **Verified** | `.\mvnw.cmd clean verify -B` → `52/52` passing, `0` skipped, `BUILD SUCCESS` |
| Historical checkpoint branches preserved unchanged | **Verified** | `week1`–`week5`, `prelim`, `week7`–`week11`, `midterm`, `week13`–`week17` untouched |
| Zero secrets / working passwords / raw session cookies in Git | **Verified** | `application.properties.example` uses placeholders; evidence traces redact `JSESSIONID` & CSRF tokens |
| Required Week 18 docs present | **Verified** | `docs/week18/{submission.md,lecture.md,test_report.md,readiness.md,video_script.md,evidence/}` |
| Required Maintainer, API, User & DB release docs accessible | **Verified** | `docs/week17/setup.md`, `docs/week17/user_guide.md`, `API.md`, `api_tests.json`, `db/01_schema.sql`–`03_least_privilege_user.sql` |
| Assessor repository access | **Confirm on GitHub** | Collaborator `johnverz22` on `https://github.com/redcyruspectre/webdev2` |

---

## 4. Unlisted Video Playback & Quality Pre-Flight Checklist (Lab Readiness — 50 pts)

Complete and check off immediately after uploading your recording using [`docs/week18/video_script.md`](video_script.md):

- [ ] Video uploaded to YouTube as **Unlisted** (NOT Private, NOT Public).
- [ ] Playback tested in a **signed-out / incognito browser window** (loads cleanly with no sign-in prompt).
- [ ] Audio narration is clear, audible, and explains expected vs. actual results and responsible code.
- [ ] Screen resolution (`1080p`) keeps browser UI, terminal output, and IDE code legible.
- [ ] Zero real passwords, database secrets, or raw `JSESSIONID` cookies appear in terminal history, commands, or screen frames.
- [ ] Final unlisted YouTube URL pasted into [`docs/week18/submission.md`](submission.md) and both Moodle Final Exam assignment boxes (Lecture & Lab).
