# WEBDEV2 Week 18 — Final Examination Submission Index (`finals`)

**Course:** Web Development 2 (WEBDEV2)  
**Assessment:** Final Examination — Full-Stack Release and Walkthrough  
**Application:** Veterinary Clinic Registry (`v1.0.0`, Vanilla HTML/CSS/JS → Spring Boot `4.2.0` + Spring Security `7.2.0` → MySQL `8+/9.x`)  
**Repository URL:** https://github.com/redcyruspectre/webdev2  
**Submitted Branch:** `finals` (https://github.com/redcyruspectre/webdev2/tree/finals — created from `week17`; prior branches `week1`–`week17` preserved intact)  
**Application Root Path:** Repository root (`/`, Maven project `pom.xml`, frontend under `src/main/resources/static/`, SQL scripts under `db/`)

---

## 1. Unlisted YouTube Walkthrough Video

- **YouTube URL (Unlisted):** *(Record using [`docs/week18/video_script.md`](video_script.md), upload to YouTube as **Unlisted**, verify playback in a signed-out/incognito window, and paste your final URL here before submitting to Moodle.)*
- **Visibility Verification:** Unlisted (not private, not public) · Signed-out playback verified before final submission.

### Walkthrough Timestamp Index

| Timestamp | Required Segment | Covered Demonstration & Code Files |
|---|---|---|
| `0:00 – 1:15` | **1. Project & Release Identity** | Problem statement, solo contributor (`redcyruspectre`), 8 requirements, repository & `finals` branch, `db/01_schema.sql`–`03_least_privilege_user.sql`, deployment topology. |
| `1:15 – 2:45` | **2. Full-Stack Architecture Trace** | Live request trace through `static/js/api.js` → `PetController` / `OwnerController` → `PetService` / `OwnerService` → JPA Repositories → MySQL (`PetDTO`, `@Valid`, `GlobalExceptionHandler`, `RequestCorrelationFilter`). |
| `2:45 – 5:15` | **3. Authenticated Browser CRUD Workflow** | Login (`CLINIC_MANAGER`), paginated/sorted Pets list + filter + empty state + Pet Detail Inspector, create Pet with dynamic Owner `<select>`, `PUT` vs. `PATCH` update, Owners CRUD, delete confirmation & reload persistence. |
| `5:15 – 7:15` | **4. Negative & Security Cases (Direct API + UI)** | Invalid input (`400` inline errors), missing resource (`404`), referential conflict (`409` delete Owner #1 / Pet #3), anonymous `401`, `STAFF_READER` denied mutation with valid CSRF (`403` role denial), missing CSRF (`403` CSRF denial), logout (`200` → `401`). |
| `7:15 – 9:00` | **5. Atomic Business Workflow & Rollback** | `POST /api/appointments/book` success (`201`, Vet #1 slots `3 → 2`, server fee `650.00`), duplicate-slot post-write failure (`409`, rollback proven — slots remain `2`), `@Lock(PESSIMISTIC_WRITE)` + `@Version` + `@Transactional` explanation. |
| `9:00 – 10:30` | **6. Testing & Packaged Release Verification** | `.\mvnw.cmd clean verify` (`52/52`, `0` skipped), `DEF-01` (`ALLOWED_SORT_FIELDS`) & `API_BASE` fixes, packaged `target/webdev2-0.0.1-SNAPSHOT.jar` startup, `GET /api/health`, restart persistence under `ddl-auto=validate`, env-var names without exposing values. |
| `10:30 – 11:30` | **7. Individual Defense & Limitations** | Solo contribution, architectural tradeoff (same-origin server-side `HttpSession` + CSRF vs. stateless JWT in browser storage), root-cause diagnosis recap, and honest known limitations. |

---

## 2. Contributor Declaration

| Student | GitHub Username | Role & Contribution |
|---|---|---|
| Redcy | `redcyruspectre` | **Solo Developer (100%):** Designed and implemented all backend JPA models, repositories, transactional services, REST controllers, Spring Security 7 session/BCrypt/CSRF/RBAC layer, vanilla HTML/CSS/JS frontend, 52 automated tests, MySQL release scripts, and documentation across `week1`–`finals`. |

---

## 3. Referenced Final Documentation & Artifacts

| Artifact | Exact Repository Path |
|---|---|
| Final Setup & Deployment Guide | [`docs/week17/setup.md`](../week17/setup.md) |
| Final API Contract | [`API.md`](../../API.md) & [`api_tests.json`](../../api_tests.json) |
| Final End-User Guide | [`docs/week17/user_guide.md`](../week17/user_guide.md) |
| Final Lecture Architecture Defense | [`docs/week18/lecture.md`](lecture.md) |
| Final Executed Test Report (`52/52`) | [`docs/week18/test_report.md`](test_report.md) |
| Ongoing Assessment 6 — Release Readiness Audit | [`docs/week18/readiness.md`](readiness.md) |
| Video Recording Script | [`docs/week18/video_script.md`](video_script.md) |
| Database Schema, Seed & Least-Privilege Scripts | [`db/01_schema.sql`](../../db/01_schema.sql), [`db/02_seed.sql`](../../db/02_seed.sql), [`db/03_least_privilege_user.sql`](../../db/03_least_privilege_user.sql), [`db/README.md`](../../db/README.md) |
| Environment Variable Placeholder Template | [`src/main/resources/application.properties.example`](../../src/main/resources/application.properties.example) & [`application-prod.properties`](../../src/main/resources/application-prod.properties) |
| Shared INFOMAN1 Cross-Reference | Same `webdev2_vetclinic` schema, `v_clinic_pet_registry` view, `vetclinic_app` restricted user, and atomic transaction/backup scripts (shared with INFOMAN1 `week18/` if enrolled). |
