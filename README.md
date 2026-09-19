# WebDev 2 — Prelim Lab Exam: Task Tracker (`prelim`)

A server-rendered Spring Boot MVC application for tracking personal tasks, demonstrating layered architecture (`Controller → Service → Repository`), constructor-based dependency injection, Thymeleaf templates, Jakarta Bean Validation, Post/Redirect/Get, and custom exception handling.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web (`spring-boot-starter-webmvc`)
- Thymeleaf (`spring-boot-starter-thymeleaf`)
- Jakarta Bean Validation (`spring-boot-starter-validation`)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## How to Build & Run

```powershell
# Build and run tests
.\mvnw.cmd clean package

# Start the application (runs on port 8082)
.\mvnw.cmd spring-boot:run
```

Open http://localhost:8082/tasks in your browser.

## Endpoints

| Method | Path | View / Action |
|---|---|---|
| `GET` | `/tasks` | Lists all tasks (`templates/task-list.html`), with empty-state fallback |
| `GET` | `/tasks/{id}` | Displays all fields of a single task (`templates/task-detail.html`), or throws `TaskNotFoundException` |
| `GET` | `/tasks/new` | Displays the new-task form bound to an empty `Task` (`templates/task-form.html`) |
| `POST` | `/tasks` | Validates with `@Valid` + `BindingResult`; redisplays form on errors, or saves and redirects to `/tasks` |
| `POST` | `/tasks/{id}/toggle` | Toggles a task's completion status and redirects to `/tasks` |
| `GET` | `/tasks/999` | Handled by `@ExceptionHandler(TaskNotFoundException.class)` returning `404` + `templates/error/not-found.html` |

## Package Structure

- `com.redcy.webdev2.model.Task` — Encapsulated entity (`id`, `title`, `description`, `completed`) with `@NotBlank` and `@Size` constraints
- `com.redcy.webdev2.repository.TaskRepository` — `@Repository` in-memory `List<Task>` storage (`findAll`, `findById`, `save`)
- `com.redcy.webdev2.service.TaskService` — `@Service` delegating to `TaskRepository` via constructor injection
- `com.redcy.webdev2.controller.TaskController` — `@Controller` routing, validation, PRG redirect, and `@ExceptionHandler`
- `com.redcy.webdev2.exception.TaskNotFoundException` — Custom `RuntimeException` for missing task IDs
