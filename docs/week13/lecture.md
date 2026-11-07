# WEBDEV2 Week 13 (F1) — Lecture Notes & Architecture Evidence

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F1 — Connect the Vanilla JS Frontend  
**Branch:** `week13` (branched directly from `week11`)  
**Domain:** Veterinary Clinic Management System (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`)

---

## 1. Baseline Audit (From `week11` → `week13`)

Before building the vanilla JS interface, the existing `week11` branch was audited to identify what already worked and what needed to be repaired or extended for F1:

| Area | Status on `week11` | Action Taken on `week13` |
|---|---|---|
| Core Pet REST API (`/api/pets`) | Working (`GET` paged/filtered, `GET /{id}`, `POST`, `PUT`, `PATCH`, `DELETE`, `GET /species-list`) with Bean Validation & `GlobalExceptionHandler` | Preserved all Week 11 endpoints and behavior; added `ownerId` and `ownerName` scalar fields to `PetDTO`. |
| Second Principal Resource (`Owner`) | JPA entity (`Owner`), `OwnerRepository`, and relational tables (`owners`, `pet`, `veterinarians`, `appointments`, `treatments`) existed from Week 9, but no REST controller exposed owners | Added `OwnerDTO`, `OwnerService` (`@Transactional(readOnly = true)`), and `OwnerController` (`GET /api/owners`, `GET /api/owners/{id}`) to support F1 related-resource reads and Week 14 F2 forms. |
| Root Route (`/`) | `TaskController` had `@GetMapping("/")` redirecting to `/tasks`, blocking Spring Boot from serving static `index.html` | Removed `@GetMapping("/")` from `TaskController` (preserving `/tasks` routes) so `http://localhost:8080/` serves `src/main/resources/static/index.html`. |
| Lazy Loading / OSIV Boundary | `spring.jpa.open-in-view` was default (`true`) | Set `spring.jpa.open-in-view=false` and annotated `PetService` & `OwnerService` read methods with `@Transactional(readOnly = true)` so all entity-to-DTO mapping completes cleanly inside the service transaction. |
| CORS Policy | Allowed only `http://localhost:3000` | Added `http://localhost:5500` and `http://127.0.0.1:5500` alongside `http://localhost:3000` on `/api/**` in `WebConfig.java` for local static-server development. |
| Database Configuration | Defaulted to `webdev2_week11` with empty password fallback | Pointed default MySQL config to `webdev2_vetclinic` (`localhost:3307`, env-driven credentials, zero hardcoded secrets), added `application.properties.example`, and added optional `application-h2.properties` (`--spring.profiles.active=h2`) for offline testing. |
| Vanilla JS Frontend | Not present | Built framework-free HTML/CSS/ES-module JS read interface under `src/main/resources/static/`. |

---

## 2. Decoupled Architecture & Data Flow

```text
+----------------------------------+        HTTP / JSON (fetch)        +------------------------------------------+
|  Browser (Vanilla HTML/CSS/JS)   | --------------------------------> |   Spring Boot REST API (Port 8080)       |
|  - static/index.html             |                                   |   - PetController   (/api/pets/**)       |
|  - static/css/app.css            | <-------------------------------- |   - OwnerController (/api/owners/**)     |
|  - static/js/api.js  (getJson)   |   200 Page<PetDTO> / OwnerDTO /   |   - GlobalExceptionHandler (ErrorResponse|
|  - static/js/app.js  (DOM only)  |   404 ErrorResponse / CORS hdrs   |   - WebConfig (CORS policy)              |
|  * Zero DB credentials           |                                   +--------------------+---------------------+
|  * textContent only (no innerHTML|                                                        |
+----------------------------------+                                                        v
                                                                       +------------------------------------------+
                                                                       |   Service Layer (@Service)               |
                                                                       |   - PetService, OwnerService             |
                                                                       |   - @Transactional(readOnly = true)      |
                                                                       |   - Entity -> Flat DTO projection        |
                                                                       +--------------------+---------------------+
                                                                                            |
                                                                                            v
                                                                       +------------------------------------------+
                                                                       |   Repository Layer (Spring Data JPA)     |
                                                                       |   - PetRepository, OwnerRepository, ...  |
                                                                       +--------------------+---------------------+
                                                                                            | JDBC (server-side only)
                                                                                            v
                                                                       +------------------------------------------+
                                                                       |   MySQL Database (webdev2_vetclinic)     |
                                                                       |   Tables: owners, pet, veterinarians,    |
                                                                       |           appointments, treatments       |
                                                                       +------------------------------------------+
```

**Separation of Responsibilities:**
- **Browser:** Owns rendering, filter/pagination UI controls, and user feedback (loading, empty, and error states). Never connects directly to MySQL and never holds database credentials.
- **Spring Boot Backend:** Owns HTTP routing, validation, transactional boundaries, DTO mapping, and structured error handling.
- **MySQL:** Owns durable storage, primary/foreign keys (`pet.owner_id -> owners.id`), and uniqueness constraints (`pet.microchip_number`).

---

## 3. REST Endpoint Contract Table

All error responses follow `ErrorResponse`: `{ "status": number, "message": string, "timestamp": ISO-8601, "errors": FieldError[] | null }`.

| Method & Path | Parameters / Body | Success Response Shape | Error Response Shape |
|---|---|---|---|
| `GET /api/pets` | Query: `page` (0), `size` (20, max 100), `sort` (`id`), `direction` (`asc`/`desc`), `species` (optional) | `200 OK` — Spring `Page<PetDTO>`: `{ "content": [PetDTO...], "totalElements": n, "totalPages": p, "number": page, "size": size, "empty": bool }`. Empty filter returns `200 OK` with `"content": []`. | `500` `ErrorResponse` on unexpected server failure |
| `GET /api/pets/{id}` | Path: `id` (Long) | `200 OK` — `PetDTO`: `{ id, microchipNumber, name, species, breed, age, ownerEmail, ownerId, ownerName }` | `404 Not Found` — `{ status: 404, message: "Pet not found with id: {id}", timestamp, errors: null }` |
| `GET /api/pets/species-list` | None | `200 OK` — `string[]` (e.g., `["Bird", "Cat", "Dog"]`) | `500` `ErrorResponse` |
| `GET /api/pets/search` | Query: `keyword` (String) | `200 OK` — `PetDTO[]` | `500` `ErrorResponse` |
| `POST /api/pets` | Body: `CreatePetRequest` (`@Valid`) | `201 Created` + `Location` header + `PetDTO` | `400 Bad Request` (`errors[]`) or `409 Conflict` (duplicate microchip) |
| `PUT /api/pets/{id}` | Path: `id`; Body: `UpdatePetRequest` (`@Valid`) | `200 OK` — updated `PetDTO` | `400`, `404`, or `409` `ErrorResponse` |
| `PATCH /api/pets/{id}` | Path: `id`; Body: partial `UpdatePetRequest` | `200 OK` — updated `PetDTO` | `400`, `404`, or `409` `ErrorResponse` |
| `DELETE /api/pets/{id}` | Path: `id` | `204 No Content` | `404 Not Found` `ErrorResponse` |
| `GET /api/owners` | None | `200 OK` — `OwnerDTO[]`: `[{ id, fullName, phone, email, petCount }, ...]` | `500` `ErrorResponse` |
| `GET /api/owners/{id}` | Path: `id` (Long) | `200 OK` — `OwnerDTO` | `404 Not Found` — `{ status: 404, message: "Owner not found with id: {id}", timestamp, errors: null }` |

---

## 4. Origins, CORS, and DTO Boundaries

1. **What constitutes an origin:** An origin is the tuple `(scheme, host, port)`. Therefore `http://localhost:5500` (VS Code Live Server) and `http://localhost:8080` (Spring Boot) are **different origins** even on the same machine, and `file://` pages have a `null` opaque origin that breaks ES modules and CORS checks. For that reason, the frontend is served strictly over HTTP (`http://localhost:8080/` or a local dev HTTP server).
2. **Explicit CORS allow-list (never wildcard with credentials, never `no-cors`):**
   - `WebConfig.java` explicitly permits `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` on `/api/**`.
   - Using `fetch(..., { mode: "no-cors" })` does **not** solve CORS: it forces an opaque response whose status (`0`) and JSON body cannot be read by JavaScript.
   - CORS is a **browser access control policy**, not backend authentication or authorization. Non-browser clients like `curl` ignore CORS headers completely; server-side auth and role enforcement arrive in Week 15 (F3).
3. **DTO projection & safe DOM rendering:**
   - With `spring.jpa.open-in-view=false`, JPA entities are never returned from controllers. `PetService` maps `Pet` + `pet.getOwner().getId()`/`getFullName()` into flat `PetDTO` scalars inside `@Transactional(readOnly = true)`, preventing `LazyInitializationException` and circular JSON serialization (`Owner -> pets -> Owner`).
   - On the browser side, `static/js/app.js` constructs every row and detail item with `document.createElement(...)` and `.textContent` (zero `innerHTML` interpolation), neutralizing reflected/stored XSS from API strings.

---

## 5. Real Diagnosis Log (Network & Integration Verification)

### Diagnosis 1 — Root Static Route Conflict (`GET /`)
- **Symptom:** Opening `http://localhost:8080/` redirected (`302 Found`) to `/tasks` (from Week 5's legacy Thymeleaf `TaskController`) instead of serving the Week 13 vanilla HTML frontend.
- **Root Cause:** `TaskController.java` declared `@GetMapping("/") public String home() { return "redirect:/tasks"; }`, which took precedence over Spring Boot's static welcome page `src/main/resources/static/index.html`.
- **Fix:** Removed `@GetMapping("/")` from `TaskController.java` while leaving `/tasks` routes intact. Confirmed `GET /` forwards to `index.html` (`200 OK`) in `Week13FrontendAndApiIntegrationTest` and live Edge rendering.

### Diagnosis 2 — Cross-Origin Preflight Inspection (`OPTIONS /api/pets`)
Captured live in [`docs/week13/evidence/api-network-responses.txt`](evidence/api-network-responses.txt):
- **Allowed dev origin (`Origin: http://localhost:5500`):** Returned `HTTP/1.1 200` with `Access-Control-Allow-Origin: http://localhost:5500`, `Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS`, and `Access-Control-Allow-Credentials: true`.
- **Untrusted origin (`Origin: http://untrusted.example`):** Returned `HTTP/1.1 403` (`Invalid CORS request`) with no `Access-Control-Allow-Origin` header, proving that only configured local frontend origins are allowed.

---

## 6. Browser ↔ API ↔ Database Cross-Check

Comparing [`browser-list-and-detail.png`](evidence/browser-list-and-detail.png), [`api-network-responses.txt`](evidence/api-network-responses.txt), and [`sql-verification.sql`](evidence/sql-verification.sql):

| Record ID | Database Row (`pet` JOIN `owners`) | API JSON (`GET /api/pets?page=0&size=5`) | Rendered Browser UI (`index.html`) |
|---|---|---|---|
| `1` | `MC-2026-001`, `Bantay`, `Dog`, `Aspin`, `age=4`, `owner_id=1` (`Maria Santos`) | `content[0]`: `microchipNumber="MC-2026-001"`, `name="Bantay"`, `ownerId=1`, `ownerName="Maria Santos"` | Row 1 + highlighted Pet Detail Inspector: `Bantay`, `Maria Santos (ID #1)`, `maria.santos@example.com` |
| `2` | `MC-2026-002`, `Muning`, `Cat`, `Siamese`, `age=2`, `owner_id=1` (`Maria Santos`) | `content[1]`: `name="Muning"`, `species="Cat"`, `ownerName="Maria Santos"` | Row 2 in Clinic Pets table |
| `3` | `MC-2026-003`, `Bruno`, `Dog`, `Golden Retriever`, `age=5`, `owner_id=2` (`Carlos Mendoza`) | `content[2]`: `name="Bruno"`, `ownerName="Carlos Mendoza"` | Row 3 in Clinic Pets table |
| `4` | `MC-2026-004`, `Luna`, `Cat`, `Persian`, `age=3`, `owner_id=3` (`Anna Reyes`) | `content[3]`: `name="Luna"`, `ownerName="Anna Reyes"` | Row 4 in Clinic Pets table |
| `5` | `MC-2026-005`, `Kiwi`, `Bird`, `Cockatiel`, `age=1`, `owner_id=3` (`Anna Reyes`) | `content[4]`: `name="Kiwi"`, `ownerName="Anna Reyes"` | Row 5 in Clinic Pets table |
| Filter `species=Reptile` | `0` matching rows | `200 OK`, `content: []`, `totalElements: 0` | Amber empty banner: `No pets found matching species "Reptile".` |
| Lookup `id=99999` | `0` matching rows | `404 Not Found`, `message: "Pet not found with id: 99999"` | Red error banner: `404 Not Found — Pet not found with id: 99999` |
