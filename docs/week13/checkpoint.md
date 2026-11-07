# WEBDEV2 Week 13 (F1) — Checkpoint & Verification Report

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F1 — Connect the Vanilla JS Frontend  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week13` (created from `week11`)

---

## 1. Environment & Tool Versions

| Component | Version / Detail |
|---|---|
| Operating System | Windows 11 |
| Java Runtime / Compiler | JDK `25.0.1` (Maven compiles with `--release 17`) |
| Build Tool | Maven Wrapper (`./mvnw` / `.\mvnw.cmd`) |
| Framework | Spring Boot `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`) |
| ORM | Hibernate ORM `7.4.15.Final` (`spring.jpa.open-in-view=false`) |
| Target Database | MySQL Server `9.7` (local service `MySQL97` on port `3307`, schema `webdev2_vetclinic`) |
| Test / Offline Fallback DB | H2 `2.5.252` (`MODE=MySQL` via `--spring.profiles.active=h2` and `src/test/resources/application.properties`) |
| Browser Verification | Microsoft Edge (headless Chromium engine) + `curl.exe` |

---

## 2. Requirements Traceability Matrix

| Req ID | Testable Requirement | Implementation Files | Verification / Evidence | Status |
|---|---|---|---|---|
| `REQ-1` | Serve a framework-free vanilla HTML/CSS/JS read interface over HTTP at `http://localhost:8080/` (never `file://`). | `src/main/resources/static/index.html`, `css/app.css`, `js/api.js`, `js/app.js`, `TaskController.java` | `Week13FrontendAndApiIntegrationTest.staticFrontendIsServedAtRootOverHttp`; `browser-list-and-detail.png` | Pass |
| `REQ-2` | Fetch and render paginated pets from `GET /api/pets` by reading `page.content`, displaying page metadata, sorting, and pagination controls. | `PetController.java`, `PetService.java`, `PetDTO.java`, `static/js/app.js` | `Week13FrontendAndApiIntegrationTest.petsListReturnsPagedDtoWithOwnerFieldsAndNoEntityLeak`; `api-network-responses.txt` (#1); `browser-list-and-detail.png` | Pass |
| `REQ-3` | Render all API/user values safely using DOM creation and `textContent` (zero `innerHTML` with API data) and map entities to flat DTOs inside service transactions (`open-in-view=false`). | `static/js/app.js`, `PetService.java`, `OwnerService.java`, `application.properties` | Code inspection (`0` occurrences of `innerHTML` in `static/js/`); `Week13FrontendAndApiIntegrationTest` confirms `owner`/`appointments`/`pets` entity fields absent from JSON | Pass |
| `REQ-4` | Display explicit **loading**, **empty** (`200 OK` with `content: []`), and **error** states when filtering or fetching records. | `static/js/api.js`, `static/js/app.js`, `static/index.html` | `Week13FrontendAndApiIntegrationTest.unmatchedSpeciesFilterReturns200WithEmptyContentArray`; `api-network-responses.txt` (#3); `browser-empty-state.png` | Pass |
| `REQ-5` | Support inspecting a single pet by ID (`GET /api/pets/{id}`) and render a clear `404 Not Found` message from `ErrorResponse` when missing. | `PetController.java`, `GlobalExceptionHandler.java`, `static/js/app.js` | `Lab11RestApiHardeningTest.task2_notFoundReturns404WithErrorResponseShape`; `api-network-responses.txt` (#2, #4); `browser-list-and-detail.png` & `browser-not-found-404.png` | Pass |
| `REQ-6` | Expose and render a second principal/related domain resource (`Owner` via `GET /api/owners` and `GET /api/owners/{id}`) linked to `Pet` records for Week 14 F2 forms. | `OwnerController.java`, `OwnerService.java`, `OwnerDTO.java`, `PetDataSeeder.java`, `static/js/app.js` | `Week13FrontendAndApiIntegrationTest.ownersListAndDetailReturnDtosAnd404WhenMissing`; `api-network-responses.txt` (#5, #6); `browser-list-and-detail.png` | Pass |
| `REQ-7` | Configure explicit CORS allow-list on `/api/**` for local frontend dev origins (`http://localhost:3000`, `http://localhost:5500`, `http://127.0.0.1:5500`) without `no-cors` workarounds or committed secrets. | `WebConfig.java`, `application.properties`, `application.properties.example`, `static/js/api.js` | `Week13FrontendAndApiIntegrationTest.corsAllowsConfiguredLocalDevOriginAndRejectsUntrustedOrigin`; `api-network-responses.txt` (#7, #8) | Pass |

---

## 3. Setup & Run Commands

### Run Automated Test Suite (28 tests)
```powershell
.\mvnw.cmd clean test
```

### Run Against Local MySQL (Default Profile — Recommended)
1. Ensure MySQL is running and create the database (or allow `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE IF NOT EXISTS webdev2_vetclinic;
   ```
2. Set credentials via environment variables (see `src/main/resources/application.properties.example` — never commit real passwords):
   ```powershell
   $env:MYSQL_PORT = "3307"
   $env:MYSQL_DB = "webdev2_vetclinic"
   $env:MYSQL_USER = "root"
   $env:MYSQL_PASSWORD = "<your-local-mysql-password>"
   .\mvnw.cmd spring-boot:run
   ```
3. Open `http://localhost:8080/` in a browser and run `docs/week13/evidence/sql-verification.sql` in the MySQL client to cross-check rows.

### Optional Offline Run (H2 MySQL Compatibility Mode)
```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
# or with packaged JAR:
.\mvnw.cmd clean package
java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

---

## 4. Actual vs. Expected Verification Summary

| Check | Expected | Actual | Result |
|---|---|---|---|
| `.\mvnw.cmd clean package -B` | All unit & integration tests pass and executable JAR builds | `Tests run: 28, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` | Pass |
| `GET /api/pets?page=0&size=5&sort=id&direction=asc` | `200 OK`, `content` array of 5 `PetDTO`s with `ownerId`/`ownerName`, `totalElements: 5` | Matched verbatim (`api-network-responses.txt` #1) | Pass |
| `GET /api/pets/1` & UI `/?petId=1` | `200 OK` + Detail panel displays `Bantay` owned by `Maria Santos (ID #1)` | Rendered cleanly (`browser-list-and-detail.png`) | Pass |
| `GET /api/pets?species=Reptile` & UI `/?species=Reptile` | `200 OK`, `content: []`, amber empty-state message | Rendered cleanly (`browser-empty-state.png`) | Pass |
| `GET /api/pets/99999` & UI `/?petId=99999` | `404 Not Found` `ErrorResponse`, red error banner | Rendered cleanly (`browser-not-found-404.png`) | Pass |
| `GET /api/owners` & `GET /api/owners/1` | `200 OK` with 3 seeded owners and accurate `petCount` (`2`, `1`, `2`) | Matched verbatim (`api-network-responses.txt` #5–#6, `browser-list-and-detail.png`) | Pass |
| `OPTIONS /api/pets` (`Origin: http://localhost:5500`) | `200 OK` with `Access-Control-Allow-Origin: http://localhost:5500` | Matched verbatim (`api-network-responses.txt` #7) | Pass |
| `OPTIONS /api/pets` (`Origin: http://untrusted.example`) | `403 Forbidden` with no `Access-Control-Allow-Origin` header | Matched verbatim (`api-network-responses.txt` #8) | Pass |

---

## 5. Known Defects, Limitations & Next Milestone Scope

1. **Local MySQL Credential Prompting:** Local `MySQL97` on `localhost:3307` requires a password for `root@localhost`, which is intentionally not committed to Git. Default runtime configuration targets MySQL (`webdev2_vetclinic`) via `${MYSQL_PASSWORD}`, while the automated screenshots and HTTP captures in `docs/week13/evidence/` were captured using `--spring.profiles.active=h2` (`MODE=MySQL`). Running against local MySQL requires exporting `MYSQL_PASSWORD` before `.\mvnw.cmd spring-boot:run`.
2. **Read-Only UI in F1 (Intentional Scope):** Per the Week 13 F1 specification, the browser UI currently performs read/filter/paginate/detail actions only. Full browser create/edit/delete forms, relationship selection, and client+server validation UX are scheduled for Week 14 (F2).
3. **Authentication Deferred to F3 (Intentional Scope):** Login/logout, password hashing, and role-based route protection are scheduled for Week 15 (F3).

---

## 6. Change Log (`week11` → `week13`)

1. `F1: add Owner read API, link PetDTO owner fields, configure CORS and MySQL defaults`
   - Added `OwnerDTO`, `OwnerService`, `OwnerController` (`GET /api/owners`, `GET /api/owners/{id}`).
   - Added `ownerId` and `ownerName` fields to `PetDTO` and linked seeded pets to 3 seeded owners in `PetDataSeeder`.
   - Set `spring.jpa.open-in-view=false`, configured `webdev2_vetclinic` MySQL defaults + `application.properties.example` + `application-h2.properties`.
   - Updated `WebConfig` CORS origins (`localhost:3000`, `localhost:5500`, `127.0.0.1:5500`) and freed `/` from `TaskController`.
2. `F1: add vanilla HTML/CSS/JS read interface for Pets and Owners`
   - Created `src/main/resources/static/index.html`, `css/app.css`, `js/api.js`, and `js/app.js`.
3. `F1: add integration tests, browser/network evidence, and Week 13 documentation`
   - Added `Week13FrontendAndApiIntegrationTest`, captured live screenshots and HTTP/CORS logs, wrote `docs/week13/lecture.md`, `docs/week13/checkpoint.md`, `docs/week13/evidence/sql-verification.sql`, and updated `API.md`, `README.md`, and `answers.md`.

---

## 7. Evidence Index

- [`docs/week13/lecture.md`](lecture.md) — Architecture, endpoint contract table, CORS/DTO analysis, diagnosis log, and DB↔API↔UI cross-check.
- [`docs/week13/evidence/browser-list-and-detail.png`](evidence/browser-list-and-detail.png) — Rendered Pets table, Pet Detail Inspector (`id=1`), and Registered Owners table.
- [`docs/week13/evidence/browser-empty-state.png`](evidence/browser-empty-state.png) — Rendered empty state (`species=Reptile` returning `200 OK` with `content: []`).
- [`docs/week13/evidence/browser-not-found-404.png`](evidence/browser-not-found-404.png) — Rendered `404 Not Found` state (`id=99999`) showing structured `ErrorResponse` message.
- [`docs/week13/evidence/api-network-responses.txt`](evidence/api-network-responses.txt) — Raw HTTP status lines, headers, JSON bodies, and CORS `OPTIONS` preflight responses.
- [`docs/week13/evidence/sql-verification.sql`](evidence/sql-verification.sql) — MySQL schema verification queries and `v_clinic_pet_registry` join view.
