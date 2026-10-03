# WebDev 2 — Lab 8: Database-Backed CRUD Application (`week8`)

Extends the `week7` Spring Boot + MySQL project with a full JPA-backed **Veterinary Clinic Pet Catalog** REST API (`/api/pets`), demonstrating Spring Data `JpaRepository` CRUD, derived and `@Query` JPQL methods, `@Transactional` batch rollback atomicity, and JPA persistence debugging.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web (`spring-boot-starter-webmvc`)
- Spring Data JPA (`spring-boot-starter-data-jpa`)
- MySQL Connector/J (`mysql-connector-j`) — configured for `localhost:3307/webdev2_week8`
- H2 (`test` scope, MySQL compatibility mode) for automated integration tests

## How to Run & Test

```powershell
# Run full integration & unit test suite (11 tests including CRUD, queries, and rollback)
.\mvnw.cmd test

# Run against local MySQL server on port 3307 (database webdev2_week8)
$env:MYSQL_PORT="3307"
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

## REST API Endpoints (`/api/pets`)

| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/pets` | Register a new pet | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/pets` | List all pets | `200 OK` |
| `GET` | `/api/pets/{id}` | Get pet by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/pets/{id}` | Update pet by ID | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/pets/{id}` | Remove pet by ID | `204 No Content`, `404 Not Found` |
| `GET` | `/api/pets/species?name=` | Filter pets by species (case-insensitive) | `200 OK` |
| `GET` | `/api/pets/search?keyword=` | Search pets by name substring | `200 OK` |
| `GET` | `/api/pets/species-list` | Distinct list of species (`@Query` JPQL) | `200 OK` |
| `POST` | `/api/pets/batch` | Atomic batch register (`@Transactional`) | `201 Created`, `409 Conflict` (rolled back) |

See [answers.md](answers.md) for complete Task 1–5 evidence, sample JSON responses, SQL rollback logs, and the Task 5 debugging write-up.
