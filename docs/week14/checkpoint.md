# WEBDEV2 Week 14 (F2) — Checkpoint & Verification Report

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F2 — Full Browser CRUD and Business Workflow  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week14` (branched from `week13`)

---

## 1. Environment & Stack

| Component | Version / Detail |
|---|---|
| Java Runtime / Target | JDK `25.0.1` compiling with Maven `--release 17` |
| Framework | Spring Boot `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`) |
| ORM | Hibernate ORM `7.4.15.Final` (`spring.jpa.open-in-view=false`) |
| Target Database | MySQL Server `9.7` (`localhost:3307`, schema `webdev2_vetclinic`) |
| Test / Offline Fallback DB | H2 `2.5.252` (`MODE=MySQL` via `--spring.profiles.active=h2` and `src/test/resources/application.properties`) |
| Frontend | Framework-free vanilla HTML5 + CSS3 + ES Modules (`src/main/resources/static/`) |

---

## 2. Executed Verification Matrix (14 Cases Across Both Resources + Workflow)

All cases below were executed in `Week14CrudAndWorkflowIntegrationTest` (`32/32` tests passing) and live against the running Spring Boot server (captured in [`docs/week14/evidence/crud-and-workflow-trace.txt`](evidence/crud-and-workflow-trace.txt)):

| Case | Resource / Flow | Method & Path | Expected Code | Actual Code | UI / Persistence Outcome | Evidence |
|---|---|---|---|---|---|---|
| `TC-01` | Owner Create | `POST /api/owners` | `201` | `201` | Created Owner #4 (`Liza Bautista`, `petCount: 0`) with `Location` header; added to Owners table & Pet Owner `<select>`. | `crud-and-workflow-trace.txt` (#1), `browser-owners-crud.png` |
| `TC-02` | Owner Full Update (`PUT`) | `PUT /api/owners/4` | `200` | `200` | Replaced all fields (`Liza B. Cruz`, `0920-555-0200`, `liza.cruz@example.com`). | `crud-and-workflow-trace.txt` (#2) |
| `TC-03` | Owner Partial Update (`PATCH`) | `PATCH /api/owners/4` | `200` | `200` | Updated only `phone` (`0920-555-9999`); preserved `fullName` & `email`. | `crud-and-workflow-trace.txt` (#3) |
| `TC-04` | Owner Delete Conflict | `DELETE /api/owners/1` | `409` | `409` | Rejected deletion of `Maria Santos` (2 registered pets); banner explains policy and owner remains persisted. | `crud-and-workflow-trace.txt` (#4), `Week14CrudAndWorkflowIntegrationTest` |
| `TC-05` | Owner Clean Delete | `DELETE /api/owners/4` | `204` | `204` | Unreferenced owner deleted; `api.js` returns `null` without JSON parse error; follow-up `GET` returns `404`. | `crud-and-workflow-trace.txt` (#5), `Week14CrudAndWorkflowIntegrationTest` |
| `TC-06` | Pet Validation Error | `POST /api/pets` (invalid) | `400` | `400` | Returned `ErrorResponse` with 6 field-level errors (`microchipNumber`, `name`, `species`, `age`, `ownerEmail`); failed form values retained in UI. | `crud-and-workflow-trace.txt` (#6) |
| `TC-07` | Pet Create + Owner FK | `POST /api/pets` (`ownerId: 2`) | `201` | `201` | Created Pet #6 (`Biscuit`) linked to `Carlos Mendoza` (`ownerId: 2`), auto-populating `ownerEmail`; persisted across reload. | `crud-and-workflow-trace.txt` (#7), `browser-pets-crud.png` |
| `TC-08` | Pet Full Update (`PUT`) | `PUT /api/pets/6` (`ownerId: 3`) | `200` | `200` | Reassigned owner to `Anna Reyes` (`ownerId: 3`) and replaced `name`/`breed`/`age`. | `crud-and-workflow-trace.txt` (#8) |
| `TC-09` | Pet Partial Update (`PATCH`) | `PATCH /api/pets/6` (`age: 4`) | `200` | `200` | Updated only `age` to `4`; preserved `name`, `breed`, and `ownerId`. | `crud-and-workflow-trace.txt` (#9) |
| `TC-10` | Pet Delete Conflict | `DELETE /api/pets/3` | `409` | `409` | Rejected deleting `Bruno` (#3) because it has 1 scheduled appointment. | `crud-and-workflow-trace.txt` (#10) |
| `TC-11` | Pet Clean Delete + Reload Proof | `DELETE /api/pets/6` → `GET /api/pets/6` | `204` → `404` | `204` → `404` | Confirmed deletion persisted in DB (not DOM-only). | `crud-and-workflow-trace.txt` (#11–#12) |
| `TC-12` | Missing Relationship (`404`) | `POST /api/pets` (`ownerId: 99999`) | `404` | `404` | Returned structured `ErrorResponse` (`Owner not found with id: 99999`). | `Week14CrudAndWorkflowIntegrationTest` |
| `TC-13` | Atomic Booking Success | `POST /api/appointments/book` | `201` | `201` | Single transaction decremented `Dr. Elena Cruz` `remainingSlots` `3 → 2` AND inserted Appointment #2 with server fee `PHP 650.00` & `SCHEDULED`. | `crud-and-workflow-trace.txt` (#13–#14), `browser-atomic-workflow.png` |
| `TC-14` | Atomic Post-Write Rollback | `POST /api/appointments/book` (duplicate slot) | `409` | `409` | Flushed Write #1 rolled back on duplicate-slot exception; `GET /api/veterinarians` confirms `remainingSlots` stayed `2` and `GET /api/appointments` stayed at 2 rows. | `crud-and-workflow-trace.txt` (#15–#17), `Week14CrudAndWorkflowIntegrationTest`, `browser-atomic-workflow.png` |

**Network Failure & Recovery Verification:**
- In `js/api.js`, a rejected `fetch` (when Spring Boot is stopped) throws `ApiError` with `status: 0` (`"Cannot reach backend API ... Start Spring Boot and retry — your input has been preserved."`). Because form reset runs only inside the `try` block after a confirmed `2xx` response, failed inputs remain editable for immediate retry once the backend restarts.

---

## 3. Setup & Verification Commands

```powershell
# 1. Run all 32 automated tests (Week 8-14 + atomic rollback assertions)
.\mvnw.cmd clean test

# 2. Run against local MySQL (default profile; webdev2_vetclinic on port 3307)
$env:MYSQL_PORT = "3307"
$env:MYSQL_DB = "webdev2_vetclinic"
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "<your-local-mysql-password>"
.\mvnw.cmd spring-boot:run

# 3. Verify database rows and transaction rollback behavior in MySQL
mysql -u root -p -P 3307 < docs\week14\evidence\sql-verification.sql

# Optional offline run (H2 MySQL compatibility mode)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Open **`http://localhost:8080/`** to test all three workspace tabs (`1. Pets CRUD`, `2. Owners CRUD`, `3. Atomic Booking Workflow`).

---

## 4. Known Defects & Scope Notes

1. **MySQL Password Externalization:** Local `MySQL97` on port `3307` requires a password for `root@localhost` that is intentionally not committed to Git. Default runtime properties target MySQL via `${MYSQL_PASSWORD}`, while automated test runs and captured evidence in `docs/week14/evidence/` executed against H2 `MODE=MySQL` (`--spring.profiles.active=h2`). Running `docs/week14/evidence/sql-verification.sql` against local MySQL confirms identical schema and rollback behavior.
2. **Authentication & Authorization (Scheduled for Week 15 / F3):** Endpoints are currently unauthenticated per F2 scope; session/JWT login, password hashing, and role enforcement will be layered on in Week 15 (`week15`).

---

## 5. Change Log (`week13` → `week14`)

1. `F2: implement full Owner CRUD, Pet owner relationship, delete policies, and atomic appointment booking workflow`
   - Added `CreateOwnerRequest`, `UpdateOwnerRequest`, `ConflictException`, `VeterinarianDTO`, `BookAppointmentRequest`, `AppointmentDTO`, `AppointmentWorkflowService`, `AppointmentController`.
   - Upgraded `OwnerController`/`OwnerService` to full `GET/POST/PUT/PATCH/DELETE` with `409` delete protection.
   - Added `ownerId` relationship support and appointment-aware `409` delete protection to `PetService` / `CreatePetRequest` / `UpdatePetRequest`.
   - Added `remainingSlots`, `consultationFee`, `@Version` to `Veterinarian`, `uk_vet_appointment_slot` unique constraint + server-owned `consultationFee` to `Appointment`, and `PESSIMISTIC_WRITE` locking in `VeterinarianRepository`.
   - Extended `PetDataSeeder` with 2 clinic veterinarians and 1 initial appointment.
2. `F2: build vanilla JS full CRUD UI for Pets and Owners plus atomic booking workflow`
   - Extended `static/js/api.js` with generic `request()` (`204`-safe, structured `ErrorResponse`, network recovery).
   - Built tabbed vanilla UI in `index.html`, `css/app.css`, and `js/app.js` with Pets CRUD, Owners CRUD, dynamic relationship `<select>`s, `PUT` vs `PATCH` buttons, confirmation `<dialog>`, and Atomic Booking tab.
3. `F2: add Week 14 integration tests, live evidence, docs, and updated API contract`
   - Added `Week14CrudAndWorkflowIntegrationTest`, captured 3 live screenshots + 17-step HTTP trace + SQL verification script, wrote `docs/week14/lecture.md` & `checkpoint.md`, and updated `API.md`, `api_tests.json`, `README.md`, and `answers.md`.

---

## 6. Evidence Links

- [`docs/week14/lecture.md`](lecture.md)
- [`docs/week14/evidence/README.md`](evidence/README.md)
- [`docs/week14/evidence/browser-pets-crud.png`](evidence/browser-pets-crud.png)
- [`docs/week14/evidence/browser-owners-crud.png`](evidence/browser-owners-crud.png)
- [`docs/week14/evidence/browser-atomic-workflow.png`](evidence/browser-atomic-workflow.png)
- [`docs/week14/evidence/crud-and-workflow-trace.txt`](evidence/crud-and-workflow-trace.txt)
- [`docs/week14/evidence/sql-verification.sql`](evidence/sql-verification.sql)
