# WebDev 2 — Lab 10: Capstone Milestone 3 — RESTful CRUD API (`week10`)

Extends the `webdev2` Veterinary Clinic Capstone (`week9`) with a clean **DTO-decoupled RESTful CRUD API** (`/api/pets`) covering `GET`, `POST` (`201 Created` + `Location`), `PUT`, selective `PATCH`, idempotent `DELETE`, and `409 Conflict` duplicate-microchip enforcement.

## How to Run & Verify

```powershell
# Run all 19 integration & controller tests (Milestone 3 smoke check + DTO audit)
.\mvnw.cmd test

# Run against local MySQL server on port 3307 (database webdev2_week10)
$env:MYSQL_PORT="3307"
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

## REST API Contract (`/api/pets`)

| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `GET` | `/api/pets` | — | `List<PetDTO>` | `200 OK` (`[]` when empty) |
| `GET` | `/api/pets/{id}` | — | `PetDTO` | `200 OK`, `404 Not Found` |
| `POST` | `/api/pets` | `CreatePetRequest` | `PetDTO` | `201 Created` (+ `Location`), `400`, `409 Conflict` |
| `PUT` | `/api/pets/{id}` | `UpdatePetRequest` | `PetDTO` | `200 OK`, `404 Not Found`, `400`, `409 Conflict` |
| `PATCH` | `/api/pets/{id}` | `UpdatePetRequest` | `PetDTO` | `200 OK`, `404 Not Found`, `400`, `409 Conflict` |
| `DELETE` | `/api/pets/{id}` | — | — | `204 No Content`, `404 Not Found` |

## DTO Layer (`com.redcy.webdev2.dto`)

- `PetDTO` — Safe API response representation (`id`, `microchipNumber`, `name`, `species`, `breed`)
- `CreatePetRequest` — Validated input DTO for `POST /api/pets`
- `UpdatePetRequest` — Input DTO for `PUT` (full replace) and `PATCH` (partial update)

See [answers.md](answers.md) for full code snippets, Milestone 3 smoke-check evidence, `409 Conflict` proof, and reflection answers.
