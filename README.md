# WebDev 2 — Lab 3: Spring MVC Controller Application (`week3`)

A Spring MVC controller application built with Spring Boot, demonstrating HTTP request mapping (`@Controller`, `@RequestMapping`, `@GetMapping`, `@PostMapping`), path variables (`@PathVariable`), optional query parameter filtering (`@RequestParam(required = false)`), `Model`-driven views, Post/Redirect/Get, and explicit HTTP status codes (`ResponseEntity` and `@ResponseStatus`).

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- Spring Web (`spring-boot-starter-webmvc`)

## Port

The application runs on port **`8082`** (`server.port=8082` in `src/main/resources/application.properties`).

## How to Build & Run

```powershell
# Build & run tests
.\mvnw.cmd clean package

# Start the application
.\mvnw.cmd spring-boot:run
```

## Endpoints (`/books`)

| Method | Path | Description | Status Code |
|---|---|---|---|
| `GET` | `/books` | Returns all books in the in-memory list | `200 OK` |
| `GET` | `/books?author=<name>` | Filters books by author (optional query param) | `200 OK` |
| `GET` | `/books/{id}` | Returns a single book by ID via `ResponseEntity<Book>` | `200 OK` / `404 Not Found` |
| `GET` | `/books/{id}/view` | Populates `Model` with `"book"` and returns view `"book-detail"` | MVC view |
| `POST` | `/books` | Adds a new book and redirects to `/books` (PRG pattern) | `201 Created` (`Location: /books`) |

## Summary of Tasks 1–5

- **Task 1 — List & Detail Endpoints:** Created `Book` model (`id`, `title`, `author`) and `BookController` (`@Controller`, `@RequestMapping("/books")`) with `GET /books` and `GET /books/{id}` (`screenshot/task1.png`).
- **Task 2 — Request Parameter Filtering:** Added `@RequestParam(name = "author", required = false)` to `GET /books` to filter by author when supplied and return all books when omitted (`screenshot/task2-1.png`, `screenshot/task2-2.png`).
- **Task 3 — Model-Driven Detail View:** Populated `model.addAttribute("book", found)` and returned `"book-detail"` in `getBookDetailView` (`screenshot/task3.png`).
- **Task 4 — Create Endpoint with Post/Redirect/Get:** Added `POST /books` saving the new `Book` to the in-memory `List<Book>` and returning `"redirect:/books"` (`screenshot/task4.png`).
- **Task 5 — Meaningful Status Codes:** Refactored `GET /books/{id}` to return `ResponseEntity<Book>` (`200 OK` / `404 Not Found`) and added `@ResponseStatus(HttpStatus.CREATED)` (`201 Created`) to `POST /books` (`screenshot/task5-200.png`, `screenshot/task5-404.png`, `screenshot/task5-201.png`).
