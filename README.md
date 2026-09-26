# WebDev 2 — Lab 7: Spring Boot + Database Connection (`week7`)

Extends the existing `webdev2` Spring Boot application with **Spring Data JPA** and **MySQL**, mapping a `User` entity to `app_users` and demonstrating the JPA entity lifecycle (**Transient → Managed → Detached**) using `EntityManager`.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web (`spring-boot-starter-webmvc`)
- Spring Data JPA (`spring-boot-starter-data-jpa`)
- MySQL Connector/J (`mysql-connector-j`)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Database Setup (Task 1)

Create the database in your local MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS webdev2_lab7;
```

Configure connection values via environment variables (defaults: `localhost:3306`, user `root`, blank password) or update `src/main/resources/application.properties`:

```powershell
# Example if MySQL runs on port 3307 with a root password
$env:MYSQL_PORT="3307"
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

The application starts on port **`8080`** with `spring.jpa.hibernate.ddl-auto=create-drop`.

## Verification Queries (While Application Is Running)

```sql
USE webdev2_lab7;
SHOW TABLES;
DESCRIBE app_users;
SELECT * FROM app_users;
```

- `DESCRIBE app_users;` confirms `id` (auto-increment PK), `username` (`VARCHAR(50)`, `NOT NULL`, `UNIQUE`), `email` (`VARCHAR(255)`, `NOT NULL`), and `created_at` (`DATETIME`).
- `SELECT * FROM app_users;` confirms the user's email remains `original@example.com` (the detached modification to `modified-while-detached@example.com` was **not** merged or saved).

## Summary of Tasks 1–3

- **Task 1 — MySQL Configuration:** Added `spring-boot-starter-data-jpa` and `mysql-connector-j` in `pom.xml` and configured `webdev2_lab7` with `ddl-auto=create-drop` on port `8080` in `application.properties`.
- **Task 2 — `User` JPA Entity:** Created `com.redcy.webdev2.model.User` annotated with `@Entity`, `@Table(name = "app_users")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, and `@Column` constraints, plus no-arg constructor and getters/setters.
- **Task 3 — Entity Lifecycle Runner:** Created `com.redcy.webdev2.runner.EntityLifecycleRunner` (`@Component`, `CommandLineRunner`, `@PersistenceContext EntityManager`, `@Transactional`) demonstrating **Transient → Managed → Detached**, modifying `email` while detached without calling `merge()`, and verifying the database retains the original value.
