# Veterinary Clinic Pet REST API Documentation

**Base URL:** `http://localhost:8080`  
**Content-Type:** `application/json`  
**Authentication & CSRF (Added in Week 15 / F3):** Server-side `HttpSession` (`JSESSIONID` cookie: `HttpOnly`, `SameSite=Lax`) + `X-CSRF-TOKEN` header required on all `POST`, `PUT`, `PATCH`, `DELETE` requests (fetch token from `GET /api/auth/csrf`).  
**CORS:** Allowed origins `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` on `/api/**` (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`, credentials enabled).

---

## Standard Error Response Format

All error responses (`400`, `404`, `409`, `500`) are produced by `GlobalExceptionHandler` using a consistent `ErrorResponse` JSON structure:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-10-24T12:00:00",
  "errors": [
    { "field": "name", "message": "Pet name is required." }
  ]
}
```

---

## Endpoints

### 1. List Pets (Paginated & Filtered)
- **Method & Path:** `GET /api/pets`
- **Description:** Returns a paginated, sorted list of clinic pets with optional species filtering.
- **Query Parameters:**
  - `page` (integer, optional, default `0`) — Zero-based page index.
  - `size` (integer, optional, default `20`, max `100`) — Page size; requests above `100` are capped at `100`.
  - `sort` (string, optional, default `id`) — Field name to sort by (supports `name` or `name,asc`).
  - `direction` (string, optional, default `asc`) — Sort direction (`asc` or `desc`).
  - `species` (string, optional) — Case-insensitive species filter (e.g., `Dog`, `Cat`).
- **Response Codes:**
  - `200 OK` — Paginated `Page<PetDTO>` JSON (`content`, `totalElements`, `totalPages`, `size`, `number`).
- **Example Response (`200 OK`):**
  ```json
  {
    "content": [
      {
        "id": 1,
        "microchipNumber": "MC-2026-001",
        "name": "Bantay",
        "species": "Dog",
        "breed": "Aspin",
        "age": 4,
        "ownerEmail": "maria.santos@example.com",
        "ownerId": 1,
        "ownerName": "Maria Santos"
      }
    ],
    "totalElements": 5,
    "totalPages": 1,
    "size": 5,
    "number": 0
  }
  ```

### 2. Get Pet by ID
- **Method & Path:** `GET /api/pets/{id}`
- **Description:** Retrieves a single pet by its numeric identifier.
- **Response Codes:**
  - `200 OK` — Returns the `PetDTO`.
  - `404 Not Found` — Pet with the given ID does not exist (`ErrorResponse`).
- **Example Response (`404 Not Found`):**
  ```json
  {
    "status": 404,
    "message": "Pet not found with id: 99999",
    "timestamp": "2026-10-24T12:00:00",
    "errors": null
  }
  ```

### 3. Register a New Pet
- **Method & Path:** `POST /api/pets`
- **Description:** Validates and registers a new pet, returning its canonical `Location` header.
- **Request Body (`CreatePetRequest`):**
  - `microchipNumber` (string, **required**, 3–50 chars, unique)
  - `name` (string, **required**, 2–100 chars)
  - `species` (string, **required**, max 50 chars)
  - `breed` (string, optional, max 100 chars)
  - `age` (integer, optional, min `0`)
  - `ownerId` (integer, optional — existing Owner ID; server resolves `Owner` and returns `404` if absent)
  - `ownerEmail` (string, optional, valid email format — defaults to linked owner's email when omitted)
- **Response Codes:**
  - `201 Created` — Pet created; includes `Location: /api/pets/{id}` header and `PetDTO` body (`ownerId` & `ownerName` populated when linked).
  - `400 Bad Request` — Validation failed (`ErrorResponse` with `errors` array).
  - `404 Not Found` — Supplied `ownerId` does not exist.
  - `409 Conflict` — `microchipNumber` already exists (`ErrorResponse`).
- **Example Request:**
  ```json
  {
    "microchipNumber": "MC-2026-101",
    "name": "Biscuit",
    "species": "Dog",
    "breed": "Corgi",
    "age": 3,
    "ownerEmail": "owner@example.com"
  }
  ```
- **Example Response (`201 Created`):**
  ```json
  {
    "id": 6,
    "microchipNumber": "MC-2026-101",
    "name": "Biscuit",
    "species": "Dog",
    "breed": "Corgi",
    "age": 3,
    "ownerEmail": "owner@example.com"
  }
  ```

### 4. Replace Pet (Full Update)
- **Method & Path:** `PUT /api/pets/{id}`
- **Description:** Replaces all updatable fields of an existing pet record.
- **Request Body (`UpdatePetRequest`):**
  - `microchipNumber` (string, **required**, 3–50 chars)
  - `name` (string, **required**, 2–100 chars)
  - `species` (string, **required**, max 50 chars)
  - `breed` (string, optional, max 100 chars)
  - `age` (integer, optional, min `0`)
  - `ownerEmail` (string, optional, valid email)
- **Response Codes:**
  - `200 OK` — Updated `PetDTO`.
  - `400 Bad Request` — Missing required fields or validation error.
  - `404 Not Found` — Pet ID not found.
  - `409 Conflict` — Duplicate `microchipNumber` owned by another pet.

### 5. Partially Update Pet
- **Method & Path:** `PATCH /api/pets/{id}`
- **Description:** Updates only the non-null fields provided in the request body while preserving all other fields.
- **Request Body (`UpdatePetRequest`):** Any subset of `microchipNumber`, `name`, `species`, `breed`, `age`, `ownerEmail`.
- **Response Codes:**
  - `200 OK` — Updated `PetDTO`.
  - `400 Bad Request` — Constraint violation on a supplied field.
  - `404 Not Found` — Pet ID not found.
  - `409 Conflict` — Duplicate `microchipNumber`.
- **Example Request:**
  ```json
  { "breed": "Cardigan Welsh Corgi", "age": 4 }
  ```

### 6. Delete Pet
- **Method & Path:** `DELETE /api/pets/{id}`
- **Description:** Deletes a pet by ID if it has no scheduled appointments; calling again returns `404`.
- **Response Codes:**
  - `204 No Content` — Deleted successfully (empty body).
  - `404 Not Found` — Pet ID does not exist.
  - `409 Conflict` — Pet still has one or more scheduled appointments (clinic history preserved).

### 7. Additional Query & Batch Endpoints
- `GET /api/pets/species?name={species}` — Returns `200 OK` with `List<PetDTO>` matching species (case-insensitive).
- `GET /api/pets/search?keyword={keyword}` — Returns `200 OK` with `List<PetDTO>` whose name contains `keyword`.
- `GET /api/pets/species-list` — Returns `200 OK` with `List<String>` of distinct species in the database.
- `POST /api/pets/batch` — Atomically registers a JSON array of `CreatePetRequest` inside `@Transactional` (`201 Created` or `409 Conflict` with full rollback).

### 8. Registered Owners — Full CRUD (Upgraded in Week 14 / F2)
- `GET /api/owners` — Returns `200 OK` with `List<OwnerDTO>` (`id`, `fullName`, `phone`, `email`, `petCount`). Never exposes nested `Pet` JPA entities.
- `GET /api/owners/{id}` — Returns `200 OK` (`OwnerDTO`) or `404 Not Found` (`ErrorResponse`).
- `POST /api/owners` (`@Valid CreateOwnerRequest`: `fullName`, `phone`, `email`) — Returns `201 Created` + `Location` header + `OwnerDTO`, `400` on validation failure, or `409` on duplicate email.
- `PUT /api/owners/{id}` (`@Valid CreateOwnerRequest`) — Full replacement of `fullName`, `phone`, `email`; returns `200 OK`, `400`, `404`, or `409`.
- `PATCH /api/owners/{id}` (`@Valid UpdateOwnerRequest`) — Partial update of non-null fields only; returns `200 OK`, `400`, `404`, or `409`.
- `DELETE /api/owners/{id}` — Deletes owner if `petCount == 0` (`204 No Content`); returns `409 Conflict` if the owner still has registered pets, or `404` if missing.

### 9. Veterinarians & Atomic Appointment Booking Workflow (Added in Week 14 / F2)
- `GET /api/veterinarians` — Returns `200 OK` with `List<VeterinarianDTO>` (`id`, `fullName`, `licenseNumber`, `specialization`, `remainingSlots`, `consultationFee`).
- `GET /api/appointments` — Returns `200 OK` with `List<AppointmentDTO>` ordered by date descending.
- `POST /api/appointments/book` — **Single atomic `@Transactional` workflow:** locks the veterinarian row (`PESSIMISTIC_WRITE`), validates capacity, decrements `remainingSlots` (Write #1), validates unique `(veterinarian_id, appointment_date)` slot, and inserts `Appointment` with server-owned `status = "SCHEDULED"` and `consultationFee` (Write #2).
  - **Request Body (`BookAppointmentRequest`):** `{ "petId": 1, "veterinarianId": 1, "appointmentDate": "2026-11-22T14:30:00", "reason": "Dental cleaning and wellness check" }` (no `status` or `consultationFee` accepted from client).
  - **Response Codes:**
    - `201 Created` — `AppointmentDTO` including `consultationFee` and `remainingSlotsAfterBooking`.
    - `400 Bad Request` — Validation errors or malformed date format.
    - `404 Not Found` — Pet or Veterinarian ID not found.
    - `409 Conflict` — Zero remaining slots or duplicate `(veterinarian, appointmentDate)` slot (triggers full `@Transactional` rollback of Write #1).

### 10. Authentication, Session & CSRF Endpoints (Added in Week 15 / F3)
- `GET /api/auth/csrf` *(Public)* — Returns `200 OK` `{ "headerName": "X-CSRF-TOKEN", "parameterName": "_csrf", "token": "..." }`. Store only in memory and send in `X-CSRF-TOKEN` on state-changing requests.
- `POST /api/auth/login` *(Public, CSRF required)* — Request `{ "username": "...", "password": "..." }`. Authenticates against BCrypt-hashed `clinic_accounts`, rotates session ID & CSRF token, sets `HttpOnly; SameSite=Lax` cookie, returns `200 OK` `UserProfileDTO` (`id`, `username`, `fullName`, `role` — no password hash) or `401 Unauthorized` JSON `ErrorResponse`.
- `GET /api/auth/me` *(Authenticated)* — Returns `200 OK` `UserProfileDTO` for the signed-in session, or `401 Unauthorized` JSON when anonymous/expired.
- `POST /api/auth/logout` *(CSRF required)* — Invalidates server `HttpSession` and clears security context; returns `200 OK` `{ "message": "Signed out successfully." }`.
- **Role Enforcement Summary:**
  - `GET /api/pets/**`, `GET /api/owners/**`, `GET /api/veterinarians`, `GET /api/appointments` → `STAFF_READER` or `CLINIC_MANAGER` (`401` if anonymous).
  - `POST`, `PUT`, `PATCH`, `DELETE` on `/api/pets/**`, `/api/owners/**`, `/api/appointments/**` → `CLINIC_MANAGER` only + valid `X-CSRF-TOKEN` (`401` if anonymous, `403` if `STAFF_READER` or missing/invalid CSRF).

### 11. Minimal Health / Readiness Check & Correlation Header (Added in Week 16–17)
- `GET /api/health` *(Public, read-only)* — Executes `SELECT 1` against the configured database without exposing JDBC URLs, credentials, or internal actuator details.
  - `200 OK`: `{ "status": "UP", "database": "UP", "timestamp": "..." }`
  - `503 Service Unavailable`: `{ "status": "DEGRADED", "database": "DOWN", "timestamp": "..." }`
- **Request Correlation (`X-Request-Id`):** Every `/api/**` response includes an `X-Request-Id` header matching structured server logs (`requestId`, `method`, `path`, `status`, `durationMs`).
