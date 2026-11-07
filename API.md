# Veterinary Clinic Pet REST API Documentation

**Base URL:** `http://localhost:8080`  
**Content-Type:** `application/json`  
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
  - `ownerEmail` (string, optional, valid email format)
- **Response Codes:**
  - `201 Created` — Pet created; includes `Location: /api/pets/{id}` header and `PetDTO` body.
  - `400 Bad Request` — Validation failed (`ErrorResponse` with `errors` array).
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
- **Description:** Deletes a pet by ID; calling again for the same ID returns `404`.
- **Response Codes:**
  - `204 No Content` — Deleted successfully (empty body).
  - `404 Not Found` — Pet ID does not exist.

### 7. Additional Query & Batch Endpoints
- `GET /api/pets/species?name={species}` — Returns `200 OK` with `List<PetDTO>` matching species (case-insensitive).
- `GET /api/pets/search?keyword={keyword}` — Returns `200 OK` with `List<PetDTO>` whose name contains `keyword`.
- `GET /api/pets/species-list` — Returns `200 OK` with `List<String>` of distinct species in the database.
- `POST /api/pets/batch` — Atomically registers a JSON array of `CreatePetRequest` inside `@Transactional` (`201 Created` or `409 Conflict` with full rollback).

### 8. Related Resource — Registered Owners (Added in Week 13 / F1)
- **List Owners:** `GET /api/owners` — Returns `200 OK` with `List<OwnerDTO>` (`id`, `fullName`, `phone`, `email`, `petCount`). Never exposes nested `Pet` JPA entities.
- **Get Owner by ID:** `GET /api/owners/{id}` — Returns `200 OK` with `OwnerDTO`, or `404 Not Found` (`ErrorResponse`) if the owner does not exist.
- **Example Response (`GET /api/owners`, `200 OK`):**
  ```json
  [
    {
      "id": 1,
      "fullName": "Maria Santos",
      "phone": "0917-555-0101",
      "email": "maria.santos@example.com",
      "petCount": 2
    }
  ]
  ```
