# Lab 11 — Answer Template

**Course:** Web Development 2 &nbsp;|&nbsp; **Week:** 11 &nbsp;|&nbsp; **Lab:** Capstone Milestone 3

> **Instructions:** Fill in each section with links to your code and screenshots/recordings. Do not paste full file contents here — link to the file in your repository instead. Submit your GitHub repository URL to Moodle.

---

## Student Information

| Field | Value |
|---|---|
| Name | Redcy (`redcyruspectre`) |
| Student ID | *(fill in your student ID)* |
| GitHub Repository URL | https://github.com/redcyruspectre/webdev2 |
| Branch (if not `main`) | `week11` |

---

## Task 1 — Input Validation on DTOs

**DTO files with annotations** *(link to files in your repo)*:

- `CreatePetRequest.java`: [src/main/java/com/redcy/webdev2/dto/CreatePetRequest.java](src/main/java/com/redcy/webdev2/dto/CreatePetRequest.java) (`@NotBlank`, `@Size`, `@Min`, `@Email`)
- `UpdatePetRequest.java`: [src/main/java/com/redcy/webdev2/dto/UpdatePetRequest.java](src/main/java/com/redcy/webdev2/dto/UpdatePetRequest.java) (`@Size`, `@Min`, `@Email`)
- `PetController.java` (`@Valid` active on `POST`, `PUT`, `PATCH`, `POST /batch`): [src/main/java/com/redcy/webdev2/controller/PetController.java](src/main/java/com/redcy/webdev2/controller/PetController.java)

**Evidence of 400 response for missing field:**

> Paste the JSON response body you received when you sent a POST with a missing required field:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-10-24T12:00:00",
  "errors": [
    { "field": "microchipNumber", "message": "Microchip number is required." },
    { "field": "microchipNumber", "message": "Microchip number must be between 3 and 50 characters." },
    { "field": "name", "message": "Pet name must be between 2 and 100 characters." },
    { "field": "species", "message": "Pet species is required." },
    { "field": "age", "message": "Age must be 0 or greater." },
    { "field": "ownerEmail", "message": "Owner email must be a valid email address." }
  ]
}
```

---

## Task 2 — Global Exception Handler

**Files created:**

- `GlobalExceptionHandler.java`: [src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java](src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java)
- `ErrorResponse.java`: [src/main/java/com/redcy/webdev2/dto/ErrorResponse.java](src/main/java/com/redcy/webdev2/dto/ErrorResponse.java)
- `ResourceNotFoundException.java`: [src/main/java/com/redcy/webdev2/exception/ResourceNotFoundException.java](src/main/java/com/redcy/webdev2/exception/ResourceNotFoundException.java)

**Evidence — 404 response:**

> Paste the response body for a GET request to a non-existent ID (`GET /api/pets/99999`):

```json
{
  "status": 404,
  "message": "Pet not found with id: 99999",
  "timestamp": "2026-10-24T12:00:00",
  "errors": null
}
```

**Evidence — 400 response with field errors:**

> Paste the response body for a POST with an invalid body, showing the `errors` array:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-10-24T12:00:00",
  "errors": [
    { "field": "age", "message": "Age must be 0 or greater." },
    { "field": "microchipNumber", "message": "Microchip number is required." },
    { "field": "species", "message": "Pet species is required." },
    { "field": "microchipNumber", "message": "Microchip number must be between 3 and 50 characters." },
    { "field": "name", "message": "Pet name must be between 2 and 100 characters." },
    { "field": "ownerEmail", "message": "Owner email must be a valid email address." }
  ]
}
```

---

## Task 3 — CORS Configuration

**File created:**

- `WebConfig.java`: [src/main/java/com/redcy/webdev2/config/WebConfig.java](src/main/java/com/redcy/webdev2/config/WebConfig.java)

**Evidence — CORS headers present:**

> Verified in `Lab11RestApiHardeningTest.task3_corsPreflightReturnsAllowOriginHeader` (`OPTIONS /api/pets` with `Origin: http://localhost:3000` and `Access-Control-Request-Method: POST`):

```text
HTTP/1.1 200 OK
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS
Access-Control-Allow-Credentials: true
```

---

## Task 4 — Pagination and Filtering

**Files updated:**

- Repository method added: `Page<Pet> findBySpeciesIgnoreCase(String species, Pageable pageable)` in [src/main/java/com/redcy/webdev2/repository/PetRepository.java](src/main/java/com/redcy/webdev2/repository/PetRepository.java)
- Service method updated: `Page<PetDTO> findAll(int page, int size, String sort, String direction, String species)` (with `MAX_PAGE_SIZE = 100`) in [src/main/java/com/redcy/webdev2/service/PetService.java](src/main/java/com/redcy/webdev2/service/PetService.java)
- Controller method updated: `GET /api/pets` returning `ResponseEntity<Page<PetDTO>>` in [src/main/java/com/redcy/webdev2/controller/PetController.java](src/main/java/com/redcy/webdev2/controller/PetController.java)

**Evidence — paginated response:**

> JSON response for `GET /api/pets?page=0&size=5&sort=name,asc`:

```json
{
  "content": [
    { "id": 1, "microchipNumber": "MC-2026-001", "name": "Bantay", "species": "Dog", "breed": "Aspin", "age": null, "ownerEmail": null },
    { "id": 3, "microchipNumber": "MC-2026-003", "name": "Bruno", "species": "Dog", "breed": "Golden Retriever", "age": null, "ownerEmail": null },
    { "id": 5, "microchipNumber": "MC-2026-005", "name": "Kiwi", "species": "Bird", "breed": "Cockatiel", "age": null, "ownerEmail": null },
    { "id": 4, "microchipNumber": "MC-2026-004", "name": "Luna", "species": "Cat", "breed": "Persian", "age": null, "ownerEmail": null },
    { "id": 6, "microchipNumber": "MC-2026-W9-01", "name": "Mochi", "species": "Cat", "breed": "British Shorthair", "age": null, "ownerEmail": null }
  ],
  "totalElements": 6,
  "totalPages": 2,
  "size": 5,
  "number": 0,
  "numberOfElements": 5,
  "first": true,
  "last": false
}
```

**Evidence — filtered response:**

> JSON response for `GET /api/pets?species=Dog`:

```json
{
  "content": [
    { "id": 1, "microchipNumber": "MC-2026-001", "name": "Bantay", "species": "Dog", "breed": "Aspin", "age": null, "ownerEmail": null },
    { "id": 3, "microchipNumber": "MC-2026-003", "name": "Bruno", "species": "Dog", "breed": "Golden Retriever", "age": null, "ownerEmail": null }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

**Evidence — max size cap:**

> Requesting `GET /api/pets?size=999` returned `200 OK` with `"size": 100` (`pageable.pageSize: 100`) instead of `999`, confirming `MAX_PAGE_SIZE = 100` is enforced:

```text
GET /api/pets?size=999 -> HTTP 200 OK | pageable.pageSize = 100 | size = 100 | totalElements = 6 | totalPages = 1
```

---

## Task 5 — Documentation and Test Collection

**Files committed:**

- `API.md` location in repo: [API.md](API.md)
- `api_tests.json` location in repo: [api_tests.json](api_tests.json)

**Test collection run evidence:**

> All scenarios in `api_tests.json` are also verified automatically via `mvnw test` (`Lab10RestApiIntegrationTest` + `Lab11RestApiHardeningTest` + `PetControllerIntegrationTest` + `Lab9RelationshipsIntegrationTest` + `TaskControllerTest`):

```text
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**List the requests in your collection (`Week11 - Redcy API` in `api_tests.json`):**

| Request name | Method | Path | Expected status |
|---|---|---|---|
| 1. List Pets (Paginated & Sorted) | GET | `/api/pets?page=0&size=5&sort=name,asc` | `200` |
| 2. Filter Pets by Species | GET | `/api/pets?species=Dog` | `200` |
| 3. Pagination Max Size Cap | GET | `/api/pets?size=999` | `200` (`size=100`) |
| 4. Create Pet (Happy Path) | POST | `/api/pets` | `201` (+ `Location`) |
| 5. Get Pet by ID | GET | `/api/pets/{{petId}}` | `200` |
| 6. Update Pet via PUT | PUT | `/api/pets/{{petId}}` | `200` |
| 7. Partial Update via PATCH | PATCH | `/api/pets/{{petId}}` | `200` |
| 8. Validation Error on POST | POST | `/api/pets` | `400` (`errors` array) |
| 9. Duplicate Microchip Conflict | POST | `/api/pets` | `409` |
| 10. Not Found Pet | GET | `/api/pets/99999` | `404` |
| 11. CORS Preflight Check | OPTIONS | `/api/pets` | `200` (`Access-Control-Allow-Origin`) |
| 12. Delete Pet | DELETE | `/api/pets/{{petId}}` | `204` |

---

## Reflection

> In 2–3 sentences: which of the five topics from Week 11 had the biggest impact on your capstone API? What surprised you most when implementing it?

Centralizing error handling with `@RestControllerAdvice` (`GlobalExceptionHandler`) and a uniform `ErrorResponse` DTO had the biggest impact on my capstone API because every validation failure, missing resource, conflict, and unexpected exception now returns a clean, predictable JSON contract instead of inconsistent controller-level handlers or raw Spring stack traces. What surprised me most was how smoothly Spring Data's `Pageable` and `Page<PetDTO>` integrate with both sorting formats (`sort=name&direction=asc` and `sort=name,asc`) while a single `Math.min(size, 100)` guard protects the database from unbounded queries like `?size=999`.
