# WebDev 2 — Lab 5: Movie Watchlist Manager (`week5`)

A server-rendered Spring Boot CRUD application for managing a personal **Movie Watchlist**, built with a clean **Controller → Service → Repository** layered architecture, **Jakarta Bean Validation**, and **Thymeleaf** templates.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web (`spring-boot-starter-webmvc`)
- Thymeleaf (`spring-boot-starter-thymeleaf`)
- Jakarta Bean Validation (`spring-boot-starter-validation`)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Port

The application runs on port **`8082`** (`server.port=8082` in `src/main/resources/application.properties`).

## How to Build & Run

```powershell
# Build & run tests
.\mvnw.cmd clean package

# Start the application
.\mvnw.cmd spring-boot:run
```

Open http://localhost:8082/movies in your browser.

## CRUD Endpoints

| Method | Path | Operation | Description |
|---|---|---|---|
| `GET` | `/movies` | **Read** | Displays all movies in the watchlist table (`templates/movies/list.html`) |
| `GET` | `/movies/new` | **Create (Form)** | Displays the add-movie form (`templates/movies/form.html`) |
| `POST` | `/movies` | **Create (Submit)** | Validates input via `@Valid` + `BindingResult`; saves and redirects to `/movies` |
| `GET` | `/movies/{id}/edit` | **Update (Form)** | Displays a pre-populated edit form (`templates/movies/form.html`) |
| `POST` | `/movies/{id}` | **Update (Submit)** | Validates updated values via `@Valid` + `BindingResult`; updates and redirects to `/movies` |
| `POST` | `/movies/{id}/delete` | **Delete** | Removes the movie by ID and redirects to `/movies` |

## Layered Architecture Summary

- **Specification:** [crud-app-spec.md](crud-app-spec.md) defines the domain description, functional requirements (`REQ-1`–`REQ-5`), and entity constraints.
- **Model:** `com.redcy.webdev2.model.Movie` (7 fields with `@NotBlank`, `@Size`, `@NotNull`, `@Min`, `@Max` validation constraints).
- **Repository:** `com.redcy.webdev2.repository.MovieRepository` & `InMemoryMovieRepository` (`@Repository`) managing thread-safe in-memory storage (`Map<Long, Movie>`).
- **Service:** `com.redcy.webdev2.service.MovieService` (`@Service`) encapsulating business logic and delegating persistence to `MovieRepository`.
- **Controller & Views:** `com.redcy.webdev2.controller.MovieController` (`@Controller`) wired to Thymeleaf templates (`templates/movies/list.html`, `templates/movies/form.html`, `templates/fragments/navbar.html`).
