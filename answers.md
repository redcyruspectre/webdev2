# WEBDEV2 — Week 10 Lab Answers

Name: Redcy (`redcyruspectre`)
Student ID: *(fill in your student ID)*
GitHub repo: https://github.com/redcyruspectre/webdev2
Date submitted: 2026-10-17

---

## Task 1 — URL Design & Controller Skeleton

**URL design table (method, path, expected status codes):**

| HTTP Method | URL Path | Expected Status Codes |
|---|---|---|
| GET | `/api/pets` | `200` |
| GET | `/api/pets/{id}` | `200`, `404` |
| POST | `/api/pets` | `201`, `400`, `409` |
| PUT | `/api/pets/{id}` | `200`, `404`, `400`, `409` |
| PATCH | `/api/pets/{id}` | `200`, `404`, `400`, `409` |
| DELETE | `/api/pets/{id}` | `204`, `404` |

**Controller skeleton code:**
```java
@RestController
@RequestMapping("/api/pets")
public class PetController {

    @GetMapping
    public ResponseEntity<List<PetDTO>> getAll() { return null; }

    @GetMapping("/{id}")
    public ResponseEntity<PetDTO> getById(@PathVariable("id") Long id) { return null; }

    @PostMapping
    public ResponseEntity<PetDTO> create(@Valid @RequestBody CreatePetRequest request) { return null; }

    @PutMapping("/{id}")
    public ResponseEntity<PetDTO> update(@PathVariable("id") Long id, @RequestBody UpdatePetRequest request) { return null; }

    @PatchMapping("/{id}")
    public ResponseEntity<PetDTO> patch(@PathVariable("id") Long id, @RequestBody UpdatePetRequest request) { return null; }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) { return null; }
}
```

**Evidence (screenshot filename or curl output):**
Verified via `Lab10RestApiIntegrationTest` (`GET /api/pets` responding with HTTP `200 OK`):
```http
GET /api/pets
HTTP/1.1 200 OK
Content-Type: application/json

[{"id":1,"microchipNumber":"MC-2026-W9-01","name":"Mochi","species":"Cat","breed":"British Shorthair"}]
```

**Reflection question:**
_Why do REST URLs use plural nouns (`/api/students`) rather than verb phrases (`/api/getStudents`), and what role does the HTTP method play?_

Your answer:
REST is resource-oriented: URLs identify the **resource or collection** being addressed (using consistent plural nouns like `/api/pets` and `/api/pets/{id}`), while the **HTTP method** (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) expresses the **action/verb** performed on that resource. Separating nouns in the URL from verbs in the HTTP method keeps the API uniform, predictable, cache-friendly, and aligned with HTTP semantics (such as idempotency and safety).

---

## Task 2 — GET Endpoints — List & Get by ID

**Approach / explanation:**
`GET /api/pets` calls `petService.findAll()` and returns `ResponseEntity.ok(List<PetDTO>)` (`200 OK`), returning an empty JSON array `[]` when no records exist rather than `404`. `GET /api/pets/{id}` calls `petService.findById(id)` and maps the `Optional<PetDTO>` with `.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build())`. Unlike the `Pet` JPA entity, `PetDTO` exposes only safe flat fields (`id`, `microchipNumber`, `name`, `species`, `breed`) and excludes JPA relationship fields (`owner`, `appointments`).

**`PetDTO` class code:**
```java
package com.redcy.webdev2.dto;

public class PetDTO {

    private Long id;
    private String microchipNumber;
    private String name;
    private String species;
    private String breed;

    public PetDTO() {
    }

    public PetDTO(Long id, String microchipNumber, String name, String species, String breed) {
        this.id = id;
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
    }
    // getters & setters omitted for brevity
}
```

**`toDTO()` mapping method code:**
```java
public PetDTO toDTO(Pet pet) {
    return new PetDTO(
            pet.getId(),
            pet.getMicrochipNumber(),
            pet.getName(),
            pet.getSpecies(),
            pet.getBreed()
    );
}
```

**Evidence (screenshot filename or curl/Postman output):**
Verified in `Lab10RestApiIntegrationTest.task2_getAllAndGetByIdAndNotFound`:
```text
[LAB10_GET_ALL_200] [{"id":1,"microchipNumber":"MC-2026-W9-01","name":"Mochi","species":"Cat","breed":"British Shorthair"}]
[LAB10_GET_ONE_200] {"id":1,"microchipNumber":"MC-2026-W9-01","name":"Mochi","species":"Cat","breed":"British Shorthair"}
[LAB10_GET_MISSING_404] status=404
```
(Confirmed `owner` and `appointments` do not appear in the JSON output.)

**Reflection question:**
_What would go wrong if you returned the JPA entity directly from `@GetMapping("/{id}")` instead of a DTO?_

Your answer:
Returning a JPA entity directly tightly couples your public API JSON contract to your database schema, risks leaking internal or sensitive fields, and can trigger `LazyInitializationException` or infinite JSON recursion (`StackOverflowError`) when Jackson serializes bidirectional lazy associations like `Pet.owner` ↔ `Owner.pets` or `Pet.appointments` ↔ `Appointment.pet`. Using a DTO keeps the API contract explicit, stable, and decoupled from Hibernate proxies.

---

## Task 3 — POST Endpoint — Create with 201 + Location

**Approach / explanation:**
I created `CreatePetRequest` containing only client-supplied fields (`microchipNumber`, `name`, `species`, `breed`) with `@NotBlank` validation and no `id` field. In `PetController.create()`, I accept `@Valid @RequestBody CreatePetRequest`, call `petService.create(request)` (which checks uniqueness, maps DTO → `Pet` entity, persists via `PetRepository`, and maps back via `toDTO()`), build the new resource URI using `ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri()`, and return `ResponseEntity.created(location).body(created)` (`201 Created`).

**`CreatePetRequest` class code:**
```java
package com.redcy.webdev2.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatePetRequest {

    @NotBlank(message = "Microchip number is required.")
    private String microchipNumber;

    @NotBlank(message = "Pet name is required.")
    private String name;

    @NotBlank(message = "Pet species is required.")
    private String species;

    private String breed;
    // constructors, getters & setters
}
```

**Controller `create()` method code:**
```java
@PostMapping
public ResponseEntity<PetDTO> create(@Valid @RequestBody CreatePetRequest request) {
    PetDTO created = petService.create(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
    return ResponseEntity.created(location).body(created);
}
```

**Evidence (screenshot filename or curl/Postman output):**
Verified in `Lab10RestApiIntegrationTest`:
```text
[LAB10_POST_201] Location=http://localhost/api/pets/2 body={"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit","species":"Dog","breed":"Corgi"}
```

**Reflection question:**
_Why does the REST contract specify `201 Created` for a successful POST rather than `200 OK`, and why is the `Location` header useful to include?_

Your answer:
`201 Created` explicitly tells the client that a **new server-side resource was created** as a result of the request (whereas `200 OK` only indicates generic success). Including the `Location` header gives the client the canonical URL of the newly created resource (e.g., `/api/pets/2`) immediately, so it can fetch, update, or link to the resource without hardcoding or guessing URL structure.

---

## Task 4 — PUT, PATCH & DELETE

**Approach / explanation:**
In `PetService.update()` (`PUT`), all required fields (`microchipNumber`, `name`, `species`) are validated and every updatable field on the existing `Pet` is overwritten (full replacement), returning `Optional.empty()` → `404` when absent. In `PetService.patch()` (`PATCH`), each field in `UpdatePetRequest` is checked for `!= null` so only supplied fields are overwritten while omitted fields stay intact. `DELETE /api/pets/{id}` checks `existsById(id)` and returns `204 No Content` on the first call, then cleanly returns `404 Not Found` (not a 500 exception) on a second `DELETE` for the same ID.

**`UpdatePetRequest` class code:**
```java
package com.redcy.webdev2.dto;

public class UpdatePetRequest {

    private String microchipNumber;
    private String name;
    private String species;
    private String breed;
    // constructors, getters & setters
}
```

**Controller code for PUT, PATCH, DELETE:**
```java
@PutMapping("/{id}")
public ResponseEntity<PetDTO> update(@PathVariable("id") Long id, @RequestBody UpdatePetRequest request) {
    return petService.update(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

@PatchMapping("/{id}")
public ResponseEntity<PetDTO> patch(@PathVariable("id") Long id, @RequestBody UpdatePetRequest request) {
    return petService.patch(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    if (!petService.delete(id)) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.noContent().build();
}
```

**Evidence (screenshot filename or curl/Postman output):**
Verified in `Lab10RestApiIntegrationTest`:
```text
[LAB10_PUT_200] {"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit Prime","species":"Dog","breed":"Pembroke Welsh Corgi"}
[LAB10_PATCH_200] {"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit Prime","species":"Dog","breed":"Cardigan Welsh Corgi"}
[LAB10_DELETE_1_204] deletedId=2
[LAB10_DELETE_2_404] secondDeleteId=2
```
Notice on `PATCH` (`{"breed": "Cardigan Welsh Corgi"}`), only `breed` changed while `name` (`"Biscuit Prime"`), `species` (`"Dog"`), and `microchipNumber` (`"MC-2026-M3-100"`) remained unchanged.

**Reflection question:**
_What is the difference between `PUT` and `PATCH` in terms of what the client sends, and what must the service-layer `patch()` method do differently from `update()`?_

Your answer:
`PUT` performs a **full replacement** of the resource, so the client must send all updatable fields and the service's `update()` method overwrites every field on the entity. `PATCH` performs a **partial update**, so the client sends only the subset of fields it wants to change, and the service's `patch()` method must check each incoming DTO field for `null` before applying it so unspecified fields keep their existing database values instead of being wiped to `null`.

---

## Task 5 — Full DTO Layer Audit + Capstone Milestone 3

**DTO class list (names only — confirm no entity class names appear):**
- `CreatePetRequest`
- `UpdatePetRequest`
- `PetDTO`

*(Confirmed via automated reflection audit in `Lab10RestApiIntegrationTest.task5_controllerSignaturesContainZeroJpaEntities`: zero `com.redcy.webdev2.model.*` entity types appear anywhere in `PetController` method parameters or return types.)*

**409 Conflict scenario:**
Registering a pet with a `microchipNumber` that already exists in the `pet` table triggers `DuplicateMicrochipException` in `PetService.create()`, which `PetController`'s `@ExceptionHandler` maps to `409 Conflict`.

Request:
```http
POST /api/pets
Content-Type: application/json

{
  "microchipNumber": "MC-2026-M3-100",
  "name": "Biscuit",
  "species": "Dog",
  "breed": "Corgi"
}
```

Response:
```http
HTTP/1.1 409 Conflict
Content-Type: application/json

{"message":"A pet with microchip number 'MC-2026-M3-100' already exists."}
```

**Capstone Milestone 3 smoke-check evidence:**
Verified via `Lab10RestApiIntegrationTest` (`mvnw test` → **19/19 tests passing**, `BUILD SUCCESS`):
```text
[LAB10_POST_201] Location=http://localhost/api/pets/2 body={"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit","species":"Dog","breed":"Corgi"}
[LAB10_CONFLICT_409] {"message":"A pet with microchip number 'MC-2026-M3-100' already exists."}
[LAB10_SMOKE_GET_200] {"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit","species":"Dog","breed":"Corgi"}
[LAB10_PUT_200] {"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit Prime","species":"Dog","breed":"Pembroke Welsh Corgi"}
[LAB10_PATCH_200] {"id":2,"microchipNumber":"MC-2026-M3-100","name":"Biscuit Prime","species":"Dog","breed":"Cardigan Welsh Corgi"}
[LAB10_DELETE_1_204] deletedId=2
[LAB10_DELETE_2_404] secondDeleteId=2
[LAB10_SMOKE_GET_DELETED_404] deletedId=2
[LAB10_DTO_AUDIT] Zero JPA entity types in PetController signatures!
```

- [x] `POST` → `201`
- [x] `GET /{new-id}` → `200`
- [x] `PUT /{id}` → `200`
- [x] `PATCH /{id}` → `200` (other fields unchanged)
- [x] `DELETE /{id}` → `204`
- [x] `GET /{deleted-id}` → `404`

**Reflection question:**
_For one endpoint in your capstone API, state: the method, the URL, what status code it returns on success, what status code it returns when the resource is not found, and why there is no JPA entity in the controller method signature._

Your answer:
For **`PATCH /api/pets/{id}`**, the endpoint returns **`200 OK`** with the updated `PetDTO` JSON on success, and **`404 Not Found`** when no pet exists for the given `id`. There is no JPA `Pet` entity in the controller method signature because the controller accepts `UpdatePetRequest` and returns `ResponseEntity<PetDTO>` — keeping the HTTP contract independent of Hibernate's entity model, preventing accidental mass-assignment of fields like `id` or `owner`, and avoiding lazy-loading serialization failures.

---

## Self-Check

- [x] All Week 10 work on the `week10` branch (project at branch root, no `week10/` folder)
- [x] This file completed and renamed `answers.md`
- [x] No JPA entity class appears in any controller method signature
- [x] Repository link pasted into Moodle (no files uploaded)
