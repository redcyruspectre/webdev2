# WebDev 2 — Lab 11: Capstone Milestone 3 — Complete Core REST API (`week11`)

Hardens the Veterinary Clinic **Pet REST API** (`/api/pets`) with Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Min`, `@Email`), centralized `@RestControllerAdvice` error handling (`GlobalExceptionHandler` + `ErrorResponse`), CORS configuration (`WebConfig` for `http://localhost:3000`), paginated & species-filtered listing (`Page<PetDTO>`, max size `100`), full [API.md](API.md) documentation, and a runnable Postman collection ([api_tests.json](api_tests.json)).

## How to Run & Verify

```powershell
# Run all 23 integration & unit tests (Tasks 1-5 + prior labs)
.\mvnw.cmd test

# Run against local MySQL server on port 3307 (database webdev2_week11)
$env:MYSQL_PORT="3307"
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

## Key Deliverables

- **Validation (Task 1):** `@NotBlank`, `@Size`, `@Min`, `@Email` in `CreatePetRequest` / `UpdatePetRequest`, `@Valid` on all `@RequestBody` handlers in `PetController`.
- **Error Handling (Task 2):** `GlobalExceptionHandler`, `ErrorResponse`, and `ResourceNotFoundException` producing uniform `{ status, message, timestamp, errors }` responses for `400`, `404`, `409`, and `500`.
- **CORS (Task 3):** `WebConfig` allowing `http://localhost:3000` on `/api/**` with credentials and `OPTIONS` preflight support.
- **Pagination & Filtering (Task 4):** `GET /api/pets?page=0&size=20&sort=id&direction=asc&species=...` returning `Page<PetDTO>` with size capped at `100`.
- **Documentation & Tests (Task 5):** [API.md](API.md), [api_tests.json](api_tests.json) (`Week11 - Redcy API`), and [answers.md](answers.md).
