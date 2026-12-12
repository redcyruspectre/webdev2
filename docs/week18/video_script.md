# Week 18 Final Walkthrough Recording Script (~10–12 Minutes)

Follow this step-by-step live demo script while recording your screen for YouTube (**Unlisted**). Never display real passwords or copy raw `JSESSIONID` cookies on camera.

---

## Pre-Recording Setup (Before Pressing Record)

1. Open PowerShell in `c:\Users\redcy\OneDrive\Documents\webdev2` on branch `finals` (`git switch finals`).
2. Start the packaged release (using either your local MySQL `vetclinic_app` or H2 rehearsal; set env vars in a window BEFORE starting recording so passwords never appear on screen):
   ```powershell
   # Set these BEFORE hitting record:
   $env:MYSQL_PORT="3307"; $env:MYSQL_DB="webdev2_vetclinic"; $env:MYSQL_USER="vetclinic_app"; $env:MYSQL_PASSWORD="<your-password>"
   $env:SESSION_COOKIE_SECURE="false"
   $env:APP_MANAGER_USERNAME="clinic_mgr"; $env:APP_MANAGER_PASSWORD="<your-mgr-pass>"
   $env:APP_READER_USERNAME="clinic_reader"; $env:APP_READER_PASSWORD="<your-reader-pass>"
   ```
3. Open `http://localhost:8080/` in a clean browser window with DevTools ready, and open VS Code showing `SecurityConfig.java`, `PetController.java`, `AppointmentWorkflowService.java`, `static/js/api.js`, and `db/01_schema.sql`.

---

## Recording Segments

### 0:00 – 1:15 | 1. Project & Release Identity
- State your name (`Redcy` / `redcyruspectre`), course (`WEBDEV2`), repository URL (`github.com/redcyruspectre/webdev2`), and branch (`finals`).
- Show `git branch` and briefly show `db/01_schema.sql` (`owners`, `pet`, `veterinarians`, `appointments`, `clinic_accounts`, `v_clinic_pet_registry`) and `application-prod.properties` (`ddl-auto=validate`, same-origin CORS default, `vetclinic_app`).

### 1:15 – 2:45 | 2. Full-Stack Architecture Trace
- Open `static/js/api.js`, `PetController.java`, `PetService.java`, `PetDTO.java`, `GlobalExceptionHandler.java`, and `RequestCorrelationFilter.java`.
- Trace one request from browser `fetch` (`credentials: "same-origin"`, `X-CSRF-TOKEN`) → `RequestCorrelationFilter` (`X-Request-Id`) → Spring Security → `@Valid` DTO → `@Transactional` Service (`open-in-view=false`) → Repository → MySQL → JSON DTO → `textContent`-only DOM rendering.

### 2:45 – 5:15 | 3. Authenticated Browser CRUD Workflow
- Show the unauthenticated Sign-In screen at `http://localhost:8080/`.
- Sign in as `CLINIC_MANAGER`.
- **Pets Tab:** Filter by species (`Dog`, then `Reptile` to show empty state, then Reset), click **Inspect** on Pet #1, test `99999` (`404`), create a new Pet linked via the dynamic Owner `<select>`, click **Edit** and demonstrate **Patch Changed Fields (`PATCH`)**, refresh the browser (`F5`) to prove persistence.
- **Owners Tab:** Create a new Owner (`Liza Bautista`), update via `PUT`/`PATCH`, and delete that unreferenced Owner (`204 No Content`).

### 5:15 – 7:15 | 4. Negative & Security Cases (UI + Direct API)
- Submit an invalid Pet form (`400` inline field errors, failed inputs stay editable).
- Attempt to delete Owner #1 (`Maria Santos`) → confirm dialog → `409 Conflict` referential integrity rejection.
- Click **Sign Out** → sign in as `STAFF_READER` → show read-only banner & hidden write forms.
- In terminal, run direct `curl.exe` checks proving:
  1. Anonymous `GET /api/pets` → `401 Unauthorized` JSON
  2. `STAFF_READER` `POST /api/pets` WITH valid `X-CSRF-TOKEN` → `403` (`"Insufficient role permissions"`)
  3. `CLINIC_MANAGER` `POST /api/pets` WITHOUT `X-CSRF-TOKEN` → `403` (`"CSRF token missing or invalid"`)
  4. Logout → subsequent `GET /api/pets` → `401`.

### 7:15 – 9:00 | 5. Atomic Business Workflow & Rollback
- Sign in as `CLINIC_MANAGER` and open Tab 3 (**Atomic Booking Workflow**).
- Point out `Dr. Elena Cruz` (`3 remaining`, `PHP 650.00`) and open `AppointmentWorkflowService.java` (`@Transactional`, `@Lock(PESSIMISTIC_WRITE)`, Write #1 `saveAndFlush(vet)`, Write #2 duplicate-slot check & `Appointment` insert).
- Book Pet #1 with `Dr. Elena Cruz` at `2026-12-10 09:30` → show `201 Created`, slots drop `3 → 2`, server-owned fee `PHP 650.00` and `SCHEDULED`.
- Immediately attempt to double-book Pet #2 with `Dr. Elena Cruz` at `2026-12-10 09:30` → show `409 Conflict` rollback message and verify `Dr. Elena Cruz` STILL has `2 remaining` slots (and query MySQL if running MySQL!).

### 9:00 – 10:30 | 6. Testing & Packaged Release Verification
- Run `.\mvnw.cmd test` (or show `docs/week18/evidence/final-verify-output.txt` showing `52/52`, `0` skipped across Mockito unit, API/security, non-`@Transactional` `REQUIRES_NEW` boundary, and release smoke tests).
- Briefly explain `DEF-01` (`PetService.ALLOWED_SORT_FIELDS` fixing `500` → `400`) and `API_BASE` same-origin release fix.
- Show `GET /api/health` (`200 UP`) and `application.properties.example` env-var names without revealing secret values.

### 10:30 – 11:30 | 7. Individual Defense & Honest Limitations
- Confirm 100% solo development across `week1`–`finals`.
- Explain one key tradeoff: same-origin server-side `HttpSession` + CSRF vs. stateless JWT in `localStorage`.
- State known limitations honestly (local packaged rehearsal vs. paid hosting, JVM restart clears in-memory session while DB rows persist, `mysqldump` vs. binlog PITR).
