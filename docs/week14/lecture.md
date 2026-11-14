# WEBDEV2 Week 14 (F2) — Lecture Analysis: Forms, CRUD Contracts & Atomic Transactions

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F2 — Full Browser CRUD and Business Workflow  
**Branch:** `week14` (branched from `week13`)  
**Domain:** Veterinary Clinic Management System (`Owner`, `Pet`, `Veterinarian`, `Appointment`)

---

## 1. HTTP, DTO & Stateful Form Reasoning

### Form-to-API Data Flow
Every browser mutation follows a strict stateful lifecycle in [`src/main/resources/static/js/app.js`](../../src/main/resources/static/js/app.js) and [`src/main/resources/static/js/api.js`](../../src/main/resources/static/js/api.js):

1. **Relationship selectors from live backend data:**
   - The Pet form's Owner `<select id="pet-owner-select">` is populated dynamically from `GET /api/owners`. Each `<option>` stores the numeric `owner.id` in `.value` while displaying `${owner.fullName} (${owner.email})` in `.textContent` — never a hard-coded foreign key.
   - Similarly, the Appointment Booking form populates `#booking-pet-select` from `GET /api/pets?page=0&size=100` and `#booking-vet-select` from `GET /api/veterinarians`.
2. **Create vs. Edit state management:**
   - **Create (`POST`)** never sends a generated `id` or server-owned timestamps/fees.
   - **Edit** loads the existing record's values into all inputs, saves a snapshot (`state.editingPetSnapshot` / `state.editingOwnerSnapshot`), and exposes **Clear / Cancel** (`type="button"`) so canceling never submits changes.
3. **Genuine `PUT` vs. `PATCH` semantics:**
   - `PUT /api/owners/{id}` accepts `@Valid CreateOwnerRequest` (requiring all updatable fields: `fullName`, `phone`, `email`) and replaces the complete representation. `PUT /api/pets/{id}` replaces all updatable pet fields including `ownerId` (allowing reassignment or unassigning to `null`).
   - `PATCH /api/owners/{id}` accepts `@Valid UpdateOwnerRequest` and `PATCH /api/pets/{id}` accepts `@Valid UpdatePetRequest`, updating **only** non-null fields provided while preserving all untouched fields.
   - In the browser UI (`app.js`), clicking **Patch Changed Fields (`PATCH`)** diffs current inputs against the edit snapshot and transmits **only** the modified keys (e.g., `{ "age": 4 }` or `{ "phone": "0920-555-9999" }`), rejecting a no-op patch before calling the network.
4. **Generic request helper handling `204` and non-JSON responses (`js/api.js`):**
   - `request(path, options)` checks `response.status === 204` and returns `null` immediately instead of calling `response.json()` (which would throw a `SyntaxError` on a successful `DELETE`).
   - Non-JSON error responses (e.g., proxy or container HTML error pages) are never injected into the DOM; they fall back to a safe status string (`Request failed (HTTP <status>)`).

---

## 2. Authoritative Validation & UI-State Decisions

Validation is intentionally layered across three boundaries:

| Layer | Responsibility | Example in This Application |
|---|---|---|
| **Browser (UX only)** | Prevent malformed numeric casts, block empty no-op PATCHes, prevent accidental double submits (`disabled = true` until `finally`), and preserve failed user input so fields can be corrected without retyping. | `app.js` disables submit/patch buttons while awaiting `fetch`, keeps form values on `ApiError`, and displays inline messages under each field via `textContent`. |
| **Spring Boot Service & Bean Validation (Authoritative)** | Enforce all business and domain rules regardless of client (`@NotBlank`, `@Size`, `@Min`, `@Email`, `@NotNull`, uniqueness checks, referential checks). | `GlobalExceptionHandler` translates `MethodArgumentNotValidException` into `400 Bad Request` with `errors: [{ field, message }]`, `ResourceNotFoundException` into `404`, and `ConflictException` into `409`. |
| **MySQL Schema Constraints (Final Integrity Guard)** | Guarantee data integrity even under concurrent writes or direct SQL access. | `UNIQUE (microchip_number)` on `pet`, `UNIQUE (email)` on `owners`, `UNIQUE (veterinarian_id, appointment_date)` (`uk_vet_appointment_slot`) on `appointments`, and FK constraints `pet.owner_id -> owners.id`, `appointments.pet_id -> pet.id`, `appointments.veterinarian_id -> veterinarians.id`. |

**Pagination & Network Recovery Decisions:**
- Changing filters resets `state.page = 0`.
- Deleting the last record on a non-first page (`rows.length === 0 && state.page > 0`) automatically steps back to `Math.max(0, totalPages - 1)` and reloads instead of leaving an empty page.
- Stopping the backend causes `fetch` to reject with a network error (`status = 0`); `api.js` surfaces a clear recovery banner while retaining the user's unsaved form values so they can click submit again once the server restarts.

---

## 3. Referential Integrity, Server Authority & Atomic Transaction Design

### Deliberate Deletion Policy (No Blind Cascade Destruction)
- **Deleting an `Owner` (`DELETE /api/owners/{id}`):** `Owner.pets` uses `cascade = {PERSIST, MERGE}` (never `REMOVE`). `OwnerService.delete()` checks `petRepository.countByOwnerId(id)`; if `> 0`, it throws `ConflictException` (`409 Conflict`) instructing the user to reassign or remove registered pets first.
- **Deleting a `Pet` (`DELETE /api/pets/{id}`):** `PetService.delete()` checks `appointmentRepository.countByPetId(id)`; if `> 0`, it throws `ConflictException` (`409 Conflict`) so historical clinic appointments are not silently destroyed.
- **Frontend Safeguard:** Clicking Delete opens a native `<dialog id="confirm-dialog">` naming the exact record and ID before issuing `DELETE`.

### Server Authority & Atomic Business Workflow (`POST /api/appointments/book`)
The browser calls **one** business endpoint (`POST /api/appointments/book`) with `{ petId, veterinarianId, appointmentDate, reason }`. The client **never** supplies `status` or `consultationFee` — both are owned and assigned by the server (`"SCHEDULED"` and `veterinarian.getConsultationFee()`).

Inside a single `@Transactional` method in [`AppointmentWorkflowService.java`](../../src/main/java/com/redcy/webdev2/service/AppointmentWorkflowService.java):

```text
POST /api/appointments/book  (single HTTP request)
  │
  ▼  @Transactional begins
  1. SELECT ... FROM veterinarians WHERE id = ? FOR UPDATE   (@Lock(PESSIMISTIC_WRITE) + @Version)
  2. Verify Pet exists (404 if missing) and vet.remainingSlots > 0 (409 if full)
  3. WRITE #1: vet.remainingSlots = vet.remainingSlots - 1  ──► veterinarianRepository.saveAndFlush(vet)
  4. Post-write invariant check: existsByVeterinarianIdAndAppointmentDate(vetId, date)?
       ├── YES ──► throw ConflictException (409) ──► @Transactional ROLLBACK reverts Write #1!
       └── NO  ──► WRITE #2: INSERT INTO appointments (status='SCHEDULED', consultation_fee=vet.fee)
                   ──► COMMIT both updates atomically ──► 201 Created
```

**Why this boundary is safe:**
- `@Lock(LockModeType.PESSIMISTIC_WRITE)` serializes concurrent bookings against the same veterinarian row so two simultaneous requests cannot both read `remainingSlots = 1` and overbook.
- `@Version` on `Veterinarian` adds optimistic concurrency protection for non-locking updates.
- Flushing Write #1 (`saveAndFlush(vet)`) before validating/inserting Write #2 proves that an exception after the first SQL `UPDATE` rolls back the entire transaction cleanly — never leaving `remainingSlots` decremented without a matching appointment row.

---

## 4. Test Interpretation & Repaired Integration Diagnosis

### Positive & Negative Test Results
All 32 JUnit/MockMvc tests (`Week14CrudAndWorkflowIntegrationTest` + all Week 8–13 regression tests) and all 17 live HTTP steps in [`docs/week14/evidence/crud-and-workflow-trace.txt`](evidence/crud-and-workflow-trace.txt) succeeded:
- **Positive CRUD:** Owner `POST 201 -> PUT 200 -> PATCH 200 -> DELETE 204 -> GET 404` and Pet `POST 201 (ownerId=2) -> PUT 200 (ownerId=3) -> PATCH 200 (age=4) -> DELETE 204 -> GET 404`.
- **Negative paths:** Invalid pet payload returned `400` with 6 field-level errors; duplicate owner email returned `409`; deleting Owner #1 (2 pets) and Pet #3 (1 appointment) both returned `409 Conflict` with persisted records intact; non-existent `ownerId=99999` returned `404`.
- **Atomic workflow:** Booking Pet #1 with Vet #1 (`201`) decremented `remainingSlots` `3 -> 2` and persisted Appointment #2 with server fee `650.00`. Re-submitting Vet #1 at the same timestamp (`2026-11-22T14:30:00`) triggered `409 Conflict` and rolled back Write #1 — verified by re-querying `GET /api/veterinarians` (`remainingSlots` stayed `2`) and `GET /api/appointments` (still 2 rows).

### Repaired Integration Issue
- **Observed Issue:** During initial live CLI verification on Windows PowerShell 5.1, inline `curl.exe -d '{"fullName":...}'` requests arrived at Spring Boot with stripped JSON quotes (`{fullName:...}`), which originally would have fallen into the generic `500` exception handler if `HttpMessageNotReadableException` were unhandled.
- **Root Cause & Fix:** Added a dedicated `@ExceptionHandler(HttpMessageNotReadableException.class)` in [`GlobalExceptionHandler.java`](../../src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java) returning a clean `400 Bad Request` `ErrorResponse` (`"Invalid JSON payload or malformed date/number format."`) instead of `500`, and updated our verification harness to send UTF-8 JSON payloads via `--data-binary @file` so all 17 live CRUD and rollback steps execute cleanly without shell quote mangling.
