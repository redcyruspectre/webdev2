# WEBDEV2 — Week 9 Lab Answers

Name: Redcy (`redcyruspectre`)
Student ID: *(fill in your student ID)*
GitHub repo: https://github.com/redcyruspectre/webdev2
Date submitted: 2026-10-10

---

## Task 1 — One-to-One + One-to-Many Mappings

**Approach / explanation:**
For the 1:1 relationship, `User` (`app_users`) is the owning side holding `@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)` with `@JoinColumn(name = "profile_id")`, while `UserProfile` (`user_profiles`) is the inverse side with `@OneToOne(mappedBy = "profile")`. For the 1:N relationship, `Employee` (`employees`) is the owning side holding the foreign key via `@ManyToOne(fetch = FetchType.LAZY)` and `@JoinColumn(name = "department_id", nullable = false)`, while `Department` (`departments`) is the inverse side with `@OneToMany(mappedBy = "department", ...)`. Helper methods `User.setProfile(...)`, `Department.addEmployee(...)`, and `Department.removeEmployee(...)` update both sides in memory so JPA's persistence context always sees a consistent object graph.

**Code / endpoint(s) used (if applicable):**
```java
// User.java (owning side of 1:1)
@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
@JoinColumn(name = "profile_id")
private UserProfile profile;

// UserProfile.java (inverse side of 1:1)
@OneToOne(mappedBy = "profile", fetch = FetchType.LAZY)
private User user;

// Department.java (inverse side of 1:N with bidirectional helpers)
@OneToMany(mappedBy = "department", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
private List<Employee> employees = new ArrayList<>();

public void addEmployee(Employee employee) {
    employees.add(employee);
    employee.setDepartment(this);
}

public void removeEmployee(Employee employee) {
    employees.remove(employee);
    employee.setDepartment(null);
}

// Employee.java (owning side of 1:N)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "department_id", nullable = false)
private Department department;
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified in `src/test/java/com/redcy/webdev2/Lab9RelationshipsIntegrationTest.java` (`task1_oneToOneAndOneToManySaveAndReadBack`):
```text
[LAB9_TASK1] Saved User id=2 profileId=1 | Saved Department id=2 employeesInDb=3
```
Saving `Department("Engineering")` with two added `Employee`s (`Alice Reyes`, `Marco Santos`) cascaded the inserts into `employees` with `department_id` populated, and `employeeRepository.findAll()` returned the persisted linked records.

**Reflection question:**
_Which entity owns the `Department`–`Employee` relationship and why, and what value must `mappedBy` contain?_

Your answer:
`Employee` owns the `Department`–`Employee` relationship because in a relational database, the foreign key column (`department_id`) always lives on the "many" side table (`employees`). JPA treats whichever entity holds the `@JoinColumn` (foreign key) as the owning side. On the inverse side (`Department`), `mappedBy` must contain `"department"` — the exact **Java field name** in `Employee`, not the SQL column name `department_id`.

---

## Task 2 — Many-to-Many Join Table + Association Entity

**Approach / explanation:**
I first implemented a direct `@ManyToMany` between `Student` (owning side with `@JoinTable(name = "student_course", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))`) and `Course` (`@ManyToMany(mappedBy = "courses")`) in commit `fe9fffe`. I then refactored it in commit `13d76ee` into an explicit `Enrollment` association entity holding `id`, `enrollmentDate`, `grade`, `@ManyToOne Student student`, and `@ManyToOne Course course`, with a composite unique constraint `uk_student_course(student_id, course_id)` so a student cannot enroll in the same course twice.

**Code / endpoint(s) used (if applicable):**
```java
// Step 1 (commit fe9fffe): Direct @ManyToMany on Student
@ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
@JoinTable(
        name = "student_course",
        joinColumns = @JoinColumn(name = "student_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id")
)
private Set<Course> courses = new HashSet<>();

// Step 2 (commit 13d76ee): Enrollment association entity
@Entity
@Table(
        name = "enrollments",
        uniqueConstraints = @UniqueConstraint(name = "uk_student_course", columnNames = {"student_id", "course_id"})
)
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @Column(length = 10)
    private String grade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified in `Lab9RelationshipsIntegrationTest.task2_enrollmentAssociationEntityAndDuplicateRejection`:
```text
[LAB9_TASK2_OK] Enrolled id=1 student=Liam Cruz course=WEBDEV2 grade=1.25 date=2026-08-20
WARN org.hibernate.orm.jdbc.error : HHH000247: ErrorCode: 23505, SQLState: 23505
[LAB9_TASK2_DUP] Rejected duplicate: Unique index or primary key violation: "PUBLIC.UK_STUDENT_COURSE INDEX PUBLIC.UK_STUDENT_COURSE_INDEX_5 ON PUBLIC.ENROLLMENTS(STUDENT_ID NULLS FIRST, COURSE_ID NULLS FIRST) VALUES ( /* key:1 */ CAST(1 AS BIGINT), CAST(1 AS BIGINT))"
```

**Reflection question:**
_When must a many-to-many relationship be modeled as an association entity instead of a direct `@ManyToMany`, and what did the unique constraint protect in your test?_

Your answer:
A many-to-many relationship must be modeled as an association entity whenever the relationship itself carries extra attributes (such as `enrollmentDate` and `grade`), has its own lifecycle, or needs to be queried/updated independently. In the test, the composite unique constraint `uk_student_course(student_id, course_id)` prevented inserting a second `Enrollment` row for the same student (`Liam Cruz`) and course (`WEBDEV2`), causing the database to reject the duplicate with `DataIntegrityViolationException`.

---

## Task 3 — Fetch Strategies Experiment — LAZY vs EAGER

**Approach / explanation:**
With `@ManyToOne(fetch = FetchType.LAZY)` on `Employee.department`, calling `employeeQueryService.findEmployeeDetached(empId)` outside a transaction closes the persistence context before returning; calling `detached.getDepartment().getName()` immediately throws `LazyInitializationException`. I fixed it in two ways: (a) keeping the session open using `@Transactional(readOnly = true)` in `EmployeeQueryService.getDepartmentNameTransactional(id)`, and (b) fetching both entities in a single join using JPQL `JOIN FETCH` (`findByIdWithDepartment`) and `@EntityGraph(attributePaths = "department")` (`findWithGraphById`), then compared Hibernate's prepared-statement counts.

**Code / endpoint(s) used (if applicable):**
```java
// EmployeeRepository.java
@Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.id = :id")
Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

@EntityGraph(attributePaths = "department")
Optional<Employee> findWithGraphById(Long id);

// EmployeeQueryService.java
public Employee findEmployeeDetached(Long id) { // reproduces LazyInitializationException
    return employeeRepository.findById(id).orElseThrow();
}

@Transactional(readOnly = true) // Fix A: 2 SQL queries
public String getDepartmentNameTransactional(Long id) {
    Employee employee = employeeRepository.findById(id).orElseThrow();
    return employee.getDepartment().getName();
}

public Employee findEmployeeWithDepartmentJoinFetch(Long id) { // Fix B: 1 SQL query
    return employeeRepository.findByIdWithDepartment(id).orElseThrow();
}
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified in `Lab9RelationshipsIntegrationTest.task3_fetchStrategiesLazyExceptionVsTransactionalVsJoinFetch` using Hibernate `Statistics`:
```text
[LAB9_TASK3_LAZY_EX] queries=1 exception=org.hibernate.LazyInitializationException: Could not initialize proxy [com.redcy.webdev2.model.Department#3] - no session
[LAB9_TASK3_TX] dept=Platform queries=2
[LAB9_TASK3_JOIN_FETCH] dept=Platform queries=1
[LAB9_TASK3_ENTITY_GRAPH] dept=Platform queries=1
```
**Observation:** The non-transactional lazy load issued 1 `SELECT` on `employees` and failed when touching `department`. Wrapping in `@Transactional` succeeded but issued **2 separate SQL queries** (`employees`, then `departments`), which scales into the **N+1 query problem** on lists. Both `JOIN FETCH` and `@EntityGraph` loaded `Employee` and `Department` in **1 single SQL `JOIN` query**, avoiding both `LazyInitializationException` and N+1 queries without forcing blanket `EAGER` loading everywhere.

**Reflection question:**
_What causes `LazyInitializationException`, and why is prefer-LAZY plus explicit fetch join/`@EntityGraph` preferable to marking everything EAGER?_

Your answer:
`LazyInitializationException` occurs when application code accesses an uninitialized `LAZY` association proxy after the Hibernate `Session` / JPA `EntityManager` that loaded the parent entity has already closed (for example, outside a `@Transactional` boundary). Preferring `FetchType.LAZY` by default and adding `JOIN FETCH` or `@EntityGraph` only on queries that actually need the association avoids loading huge unnecessary object graphs, prevents Cartesian product explosions on multiple collections, and eliminates N+1 queries on a per-use-case basis.

---

## Task 4 — Cascade + orphanRemoval — Safe vs. Dangerous

**Approach / explanation:**
For the composition relationship `Department` → `Employee`, I configured `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` with `orphanRemoval = true` so saving a department persists its new employees and calling `dept.removeEmployee(emp)` automatically deletes the orphaned employee row. By contrast, for the shared-reference `Student`–`Enrollment`–`Course` graph, `Student` cascades removal only to its own `Enrollment` rows while `Enrollment.course` and `Course.enrollments` never use `CascadeType.REMOVE` or `CascadeType.ALL`, ensuring deleting a student never deletes a shared `Course`.

**Code / endpoint(s) used (if applicable):**
```java
// Safe composition (Department.java)
@OneToMany(
        mappedBy = "department",
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        orphanRemoval = true,
        fetch = FetchType.LAZY
)
private List<Employee> employees = new ArrayList<>();

// Safe shared reference (Enrollment.java & Course.java — NO CascadeType.REMOVE toward Course)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "course_id", nullable = false)
private Course course;

// Course.java
@OneToMany(mappedBy = "course", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
private List<Enrollment> enrollments = new ArrayList<>();
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified in `Lab9RelationshipsIntegrationTest.task4_safeOrphanRemovalAndSharedCourseSurvival`:
```text
[LAB9_TASK4_ORPHAN] opsEmployeesBefore=2 opsEmployeesAfter=1 (Danilo Lim deleted via orphanRemoval)
[LAB9_TASK4_SHARED] student1Exists=false sharedCourseSurvives=true student2Exists=true
```
Removing `Danilo Lim` from `Operations.employees` and saving deleted that row from `employees` (`2 → 1`). Deleting `Student` `Owen Rivera` removed his enrollment while the shared `Course("CS301")` and `Wendy Cruz` survived intact.

**Reflection question:**
_What is the difference between `CascadeType.REMOVE` and `orphanRemoval = true`, and in which situation is each appropriate or dangerous?_

Your answer:
`CascadeType.REMOVE` deletes child rows only when the **parent entity itself is deleted** (`entityManager.remove(parent)`). `orphanRemoval = true` deletes a child row whenever it is **disconnected from its parent's collection or reference** (e.g., `dept.removeEmployee(e)` or `user.setProfile(null)`), even while the parent still exists. Both are appropriate only for true parent-owned compositions (like `User`→`UserProfile` or `Student`→`Enrollment`), and both are dangerous on shared or independent entities (like `Course`, `Owner`, or `Treatment`) because deleting or unlinking one parent would accidentally wipe out records still referenced by other entities.

---

## Task 5 — Capstone Milestone 2 — ERD to JPA Entity Model

**Approach / explanation:**
I translated our **Veterinary Clinic** capstone ERD (continuing from Lab 8's `Pet` entity) into five relational JPA entities: `Owner`, `Pet`, `Veterinarian`, `Appointment`, and `Treatment`, plus corresponding `JpaRepository` interfaces (`OwnerRepository`, `PetRepository`, `VeterinarianRepository`, `AppointmentRepository`, `TreatmentRepository`). Every relationship uses `FetchType.LAZY` by default, explicit owning sides (`@JoinColumn` or `@JoinTable`), and conservative cascade rules (`PERSIST`/`MERGE` for parent-child creation, `MERGE`-only for shared `Treatment` catalog items, and no `CascadeType.REMOVE` on shared records).

### Capstone ERD Diagram
```text
+---------------+ 1       * +---------------+ 1       * +-------------------+ *       * +---------------+
|    owners     |---------->|      pet      |---------->|   appointments    |---------->|  treatments   |
| (Owner)       |  owner_id | (Pet)         |   pet_id  | (Appointment)     | join tbl: | (Treatment)   |
+---------------+           +---------------+           +-------------------+ appt_trts +---------------+
                                                                  ^
                                                                  | * (veterinarian_id)
                                                                  | 1
                                                        +-------------------+
                                                        |   veterinarians   |
                                                        | (Veterinarian)    |
                                                        +-------------------+
```

### ERD → JPA Entity Mapping Table

| ERD Table | JPA Entity Class | Key Fields | Relationship & Cardinality | Owning Side & FK / Join Table | Fetch & Cascade Justification |
|---|---|---|---|---|---|
| `owners` | `Owner` | `id`, `fullName`, `phone`, `email` | `Owner` 1:N `Pet` | `Pet.owner` (`pet.owner_id`) | `LAZY`; `PERSIST, MERGE` (never delete pets when owner changes) |
| `pet` | `Pet` | `id`, `microchipNumber`, `name`, `species`, `breed` | `Pet` N:1 `Owner`; `Pet` 1:N `Appointment` | Owns `owner_id`; `Appointment` owns `pet_id` | `LAZY` by default; `PERSIST, MERGE` on appointments |
| `veterinarians` | `Veterinarian` | `id`, `fullName`, `licenseNumber`, `specialization` | `Veterinarian` 1:N `Appointment` | `Appointment.veterinarian` (`appointments.veterinarian_id`) | `LAZY`; no cascade remove so appointment history stays intact |
| `appointments` | `Appointment` | `id`, `appointmentDate`, `reason`, `status` | N:1 `Pet`, N:1 `Veterinarian`, N:M `Treatment` | Owns `pet_id`, `veterinarian_id`, and join table `appointment_treatments(appointment_id, treatment_id)` | `LAZY`; `MERGE` only on `treatments` (shared catalog) |
| `treatments` | `Treatment` | `id`, `code`, `name`, `fee` | N:M `Appointment` (inverse `mappedBy = "treatments"`) | `Appointment.treatments` (`appointment_treatments`) | `LAZY`; no cascade remove (shared clinic service catalog) |

**Code / endpoint(s) used (if applicable):**
```java
// Appointment.java (owning side of N:1 Pet, N:1 Veterinarian, and N:M Treatment)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "pet_id", nullable = false)
private Pet pet;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "veterinarian_id", nullable = false)
private Veterinarian veterinarian;

@ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
@JoinTable(
        name = "appointment_treatments",
        joinColumns = @JoinColumn(name = "appointment_id"),
        inverseJoinColumns = @JoinColumn(name = "treatment_id")
)
private Set<Treatment> treatments = new HashSet<>();
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified in `Lab9RelationshipsIntegrationTest.task5_capstoneMilestone2SmokeTest` (`mvnw test` → 16/16 passing):
```text
[LAB9_TASK5_CAPSTONE] Appointment id=1 owner=Sofia Navarro pet=Kobe vet=Dr. Miguel Bautista treatments=[CHK-GEN, VAC-RAB]
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Reflection question:**
_For one relationship in your capstone model, state the cardinality, the owning side, where the FK/join table lives, and why you chose that fetch and cascade setting._

Your answer:
For `Appointment`–`Treatment`, the cardinality is **Many-to-Many (N:M)** because one appointment can include multiple treatments (e.g., rabies vaccine + wellness checkup) and each treatment is applied across many appointments. `Appointment` is the **owning side**, and the join table `appointment_treatments` (columns `appointment_id`, `treatment_id`) is defined via `@JoinTable` on `Appointment.treatments` (with `Treatment.appointments` using `mappedBy = "treatments"`). I chose `FetchType.LAZY` so listing appointments doesn't pull every treatment unnecessarily (using `JOIN FETCH` in `AppointmentRepository.findByIdWithDetails` when full details are needed), and `CascadeType.MERGE` only — deliberately excluding `CascadeType.REMOVE` and `CascadeType.PERSIST` because `Treatment` rows belong to a shared clinic service catalog that must survive if an appointment is canceled or deleted.

---

## Self-Check

- [x] All Week 9 work on the `week9` branch (project at branch root, no `week9/` folder)
- [x] This file completed and renamed `answers.md`
- [x] Repository link pasted into Moodle (no files uploaded)
