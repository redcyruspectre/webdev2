# WebDev 2 — Lab 9: Capstone Milestone 2 — JPA Relationships & Entity Model (`week9`)

Extends the `webdev2` Spring Boot + JPA repository from Week 8 with bidirectional JPA entity relationships, fetch strategy experiments, cascade/orphanRemoval verification, and the full **Veterinary Clinic** Capstone Milestone 2 entity model (`Owner`, `Pet`, `Veterinarian`, `Appointment`, `Treatment`).

## How to Run & Verify

```powershell
# Run all 16 integration & controller tests (Tasks 1-5 + prior labs)
.\mvnw.cmd test

# Run against local MySQL server on port 3307 (database webdev2_week9)
$env:MYSQL_PORT="3307"
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

## Summary of Tasks 1–5

- **Task 1 — 1:1 & 1:N Mappings:** Bidirectional `User`–`UserProfile` (`@OneToOne`, `profile_id`) and `Department`–`Employee` (`@OneToMany`/`@ManyToOne`, `department_id`) with bidirectional helpers (`addEmployee`, `removeEmployee`, `setProfile`).
- **Task 2 — N:M & Association Entity:** Implemented direct `@ManyToMany` `@JoinTable(name = "student_course")` first (commit `fe9fffe`), then refactored to `Enrollment` with `enrollmentDate`, `grade`, and composite unique constraint `uk_student_course(student_id, course_id)`.
- **Task 3 — Fetch Strategies:** Reproduced `LazyInitializationException` on detached LAZY `Employee.department`, then compared `@Transactional` (2 queries) vs. `JOIN FETCH` & `@EntityGraph` (1 query) in `EmployeeQueryService` and `EmployeeRepository`.
- **Task 4 — Cascade & `orphanRemoval`:** Proved safe `PERSIST`/`MERGE` + `orphanRemoval = true` on `Department` → `Employee`, and proved shared `Course` survives `Student` deletion when `REMOVE` is not cascaded to `Course`.
- **Task 5 — Capstone Milestone 2:** Translated the Veterinary Clinic ERD into `Owner`, `Pet`, `Veterinarian`, `Appointment`, and `Treatment` entities + repositories, verified with an end-to-end object-graph smoke test in `Lab9RelationshipsIntegrationTest`.

See [answers.md](answers.md) for full code snippets, ERD mapping table, captured SQL/test logs, and reflection answers.
