# CRUD Application Specification — Movie Watchlist Manager

## Project Description

**Movie Watchlist Manager** is a single-resource, server-rendered Spring Boot web application for organizing a personal catalog of movies. Built with Thymeleaf, Jakarta Bean Validation, and an in-memory layered architecture (`Controller → Service → Repository`), the application lets users add new movies, browse their watchlist, update movie details or ratings, and remove entries they no longer want to track.

## Functional Requirements

- **REQ-1 (Create):** The system shall allow a user to add a new movie to the watchlist by submitting a title, director, genre, release year, rating (1–10), and optional notes via a web form.
- **REQ-2 (Read):** The system shall display all movies currently stored in the watchlist in a formatted HTML table showing each movie's title, director, genre, release year, rating, notes, and actions to edit or delete the entry, with an empty-state message when no movies exist.
- **REQ-3 (Update):** The system shall allow a user to edit an existing movie's details through a pre-populated form and persist the updated values back to storage.
- **REQ-4 (Delete):** The system shall allow a user to delete a movie from the watchlist, immediately removing it from storage and redirecting to the updated list view.
- **REQ-5 (Validation):** The system shall validate all create and update form submissions using Jakarta Bean Validation annotations and redisplay the form with inline, field-specific error messages whenever invalid input is submitted without saving bad data.

## Domain Entity Model (`Movie`)

| Field | Type | Validation Constraints |
|---|---|---|
| `id` | `Long` | Unique identifier auto-assigned by repository |
| `title` | `String` | `@NotBlank`, `@Size(min = 2, max = 120)` |
| `director` | `String` | `@NotBlank`, `@Size(min = 2, max = 80)` |
| `genre` | `String` | `@NotBlank` |
| `releaseYear` | `Integer` | `@NotNull`, `@Min(1888)`, `@Max(2030)` |
| `rating` | `Integer` | `@NotNull`, `@Min(1)`, `@Max(10)` |
| `notes` | `String` | `@Size(max = 300)` (optional) |

## Layered Architecture

- **Controller (`MovieController`):** Handles HTTP routes under `/movies`, validates form submissions with `@Valid` and `BindingResult`, and renders Thymeleaf views (`movies/list.html`, `movies/form.html`).
- **Service (`MovieService`):** Encapsulates business logic (input normalization and CRUD orchestration) and delegates persistence to `MovieRepository`.
- **Repository (`MovieRepository` / `InMemoryMovieRepository`):** Manages thread-safe in-memory storage (`Map<Long, Movie>`) with `findAll`, `findById`, `save`, `update`, and `deleteById` operations.
