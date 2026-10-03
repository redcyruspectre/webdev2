# Lab 8: Database-Backed CRUD Application — Answers & Evidence

## Task 1 — Create the Repository Interface

### `PetRepository.java`
```java
package com.redcy.webdev2.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.redcy.webdev2.model.Pet;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findBySpeciesIgnoreCase(String species);
    List<Pet> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT DISTINCT p.species FROM Pet p")
    List<String> findAllSpecies();
}
```

### Smoke-Test Evidence (`PetDataSeeder` + `PetControllerIntegrationTest`)
`PetDataSeeder` seeds 5 clinic pets on startup and calls `petRepository.findAll()` with zero custom SQL written:
```text
[TASK1_FIND_ALL] count=5 first=Pet{id=1, microchipNumber='MC-2026-001', name='Bantay', species='Dog', breed='Aspin'}
```

---

## Task 2 — Full CRUD via Service Layer & REST Controller

### Key Service & Controller Snippets
- `PetService` (`@Service`, constructor-injecting `PetRepository`) implements `registerPet(Pet)`, `getAllPets()`, `getPetById(Long)` (throws `ResponseStatusException(HttpStatus.NOT_FOUND)` when absent), `updatePet(Long, Pet)`, and `removePet(Long)`.
- `PetController` (`@RestController`, `@RequestMapping("/api/pets")`) maps `POST`, `GET`, `GET /{id}`, `PUT /{id}`, and `DELETE /{id}` to `PetService`.

### Verified Request / Response Samples (All 5 Operations)

1. **`POST /api/pets` → `201 Created`**
   - Request body:
     ```json
     {"microchipNumber":"MC-2026-CRUD-1","name":"Milo","species":"Dog","breed":"Beagle"}
     ```
   - Response (`201 Created`):
     ```json
     {"id":6,"microchipNumber":"MC-2026-CRUD-1","name":"Milo","species":"Dog","breed":"Beagle"}
     ```

2. **`GET /api/pets` → `200 OK`**
   ```json
   [
     {"id":1,"microchipNumber":"MC-2026-001","name":"Bantay","species":"Dog","breed":"Aspin"},
     {"id":2,"microchipNumber":"MC-2026-002","name":"Muning","species":"Cat","breed":"Siamese"},
     {"id":3,"microchipNumber":"MC-2026-003","name":"Bruno","species":"Dog","breed":"Golden Retriever"},
     {"id":4,"microchipNumber":"MC-2026-004","name":"Luna","species":"Cat","breed":"Persian"},
     {"id":5,"microchipNumber":"MC-2026-005","name":"Kiwi","species":"Bird","breed":"Cockatiel"},
     {"id":6,"microchipNumber":"MC-2026-CRUD-1","name":"Milo","species":"Dog","breed":"Beagle"}
   ]
   ```

3. **`GET /api/pets/6` → `200 OK`**
   ```json
   {"id":6,"microchipNumber":"MC-2026-CRUD-1","name":"Milo","species":"Dog","breed":"Beagle"}
   ```

4. **`PUT /api/pets/6` → `200 OK`**
   - Request body:
     ```json
     {"microchipNumber":"MC-2026-CRUD-1","name":"Milo Jr.","species":"Dog","breed":"Beagle Mix"}
     ```
   - Response (`200 OK`):
     ```json
     {"id":6,"microchipNumber":"MC-2026-CRUD-1","name":"Milo Jr.","species":"Dog","breed":"Beagle Mix"}
     ```

5. **`DELETE /api/pets/6` → `204 No Content`** (followed by **`GET /api/pets/6` → `404 Not Found`**)
   ```text
   [TASK2_DELETE_204_AND_GET_404] deletedId=6
   ```

---

## Task 3 — Derived & Custom Query Methods

### Verified Query Endpoint Responses

1. **`GET /api/pets/species?name=dog` → `200 OK`** (`findBySpeciesIgnoreCase`)
   ```json
   [
     {"id":1,"microchipNumber":"MC-2026-001","name":"Bantay","species":"Dog","breed":"Aspin"},
     {"id":3,"microchipNumber":"MC-2026-003","name":"Bruno","species":"Dog","breed":"Golden Retriever"}
   ]
   ```

2. **`GET /api/pets/search?keyword=un` → `200 OK`** (`findByNameContainingIgnoreCase`)
   ```json
   [
     {"id":2,"microchipNumber":"MC-2026-002","name":"Muning","species":"Cat","breed":"Siamese"},
     {"id":3,"microchipNumber":"MC-2026-003","name":"Bruno","species":"Dog","breed":"Golden Retriever"},
     {"id":4,"microchipNumber":"MC-2026-004","name":"Luna","species":"Cat","breed":"Persian"}
   ]
   ```

3. **`GET /api/pets/species-list` → `200 OK`** (`@Query("SELECT DISTINCT p.species FROM Pet p")`)
   ```json
   ["Bird","Cat","Dog"]
   ```

---

## Task 4 — `@Transactional` and Rollback Observation

### `PetService.batchRegister`
```java
@Transactional
public List<Pet> batchRegister(List<Pet> pets) {
    List<Pet> saved = new ArrayList<>();
    for (Pet p : pets) {
        validatePet(p);
        saved.add(petRepository.saveAndFlush(p));
    }
    return saved;
}
```

### Observed SQL Log & Rollback Output
Sending two pets sharing `microchipNumber = "MC-2026-BATCH-DUP"` (`GhostDog` followed by `DuplicateDog`):
```text
WARN org.hibernate.orm.jdbc.error : HHH000247: ErrorCode: 23505, SQLState: 23505
WARN org.hibernate.orm.jdbc.error : Unique index or primary key violation: "PUBLIC.CONSTRAINT_1 INDEX PUBLIC.CONSTRAINT_INDEX_1 ON PUBLIC.PET(MICROCHIP_NUMBER NULLS FIRST) VALUES ( /* 7 */ 'MC-2026-BATCH-DUP' )"; SQL statement:
insert into pet (breed,microchip_number,name,species,id) values (?,?,?,?,default) [23505-252]

[TASK4_ROLLBACK] countBefore=5 countAfter=5 firstPetSaved=false
```

### Explanation of What Happened
1. Because `batchRegister` is annotated with `@Transactional`, Spring opens a single database transaction before the loop begins.
2. On the first iteration, `saveAndFlush(firstPet)` executes an `INSERT INTO pet` for `GhostDog` (`MC-2026-BATCH-DUP`) inside that uncommitted transaction.
3. On the second iteration, `saveAndFlush(secondPet)` attempts to insert the duplicate `MC-2026-BATCH-DUP`, violating the `UNIQUE` constraint on `microchip_number` and throwing `DataIntegrityViolationException` (an unchecked `RuntimeException`).
4. Spring's transaction interceptor catches the unchecked exception and rolls back the entire transaction — undoing the first `INSERT` as well.
5. After the failure, querying `pet` confirms `countAfter = 5` (identical to `countBefore = 5`) and `GhostDog` is **not** in the table — proving full atomicity (no partial save).

---

## Task 5 — Debugging a Persistence Error

### Defects Identified in the Broken Code
1. **Missing `@GeneratedValue` on `@Id private Long id;`** — `id` is `null` on a new `Pet`, and without `@GeneratedValue(strategy = GenerationType.IDENTITY)`, JPA refuses to assign a primary key.
2. **Null value for `nullable = false` column (`p.setMicrochipNumber(null);`)** — Violates `@Column(unique = true, nullable = false)` on `microchipNumber` (and `name`/`species` were also never populated).
3. **Missing `species` (and `breed`) fields** — The `species` field was omitted completely from `Pet`, which breaks derived queries (`findBySpeciesIgnoreCase`) and JPQL queries (`SELECT DISTINCT p.species FROM Pet p`).
4. **Missing boilerplate accessors/constructors** — Getters/setters (and explicit no-arg constructor once parameterized constructors are added) are required for JPA hydration and JSON serialization.

### Three-Step Debugging Process

1. **Stack Trace Analysis:**
   - First, with `species` missing from `Pet`, Spring Data JPA fails at startup with `PropertyReferenceException: No property 'species' found for type 'Pet'` (or JPQL `SemanticException: Could not interpret path expression 'p.species'`).
   - Next, calling `petRepository.save(p)` without `@GeneratedValue` throws `org.springframework.orm.jpa.JpaSystemException` wrapping `org.hibernate.id.IdentifierGenerationException: Identifier of entity 'com.redcy.webdev2.model.Pet' must be manually assigned before calling 'persist()'`.
   - Once `@GeneratedValue` is added, saving with `p.setMicrochipNumber(null)` throws `org.springframework.dao.DataIntegrityViolationException` wrapping `org.hibernate.PropertyValueException: not-null property references a null or transient value: com.redcy.webdev2.model.Pet.microchipNumber` (or MySQL `SQLIntegrityConstraintViolationException: Column 'microchip_number' cannot be null`).

2. **SQL Log Correlation (`spring.jpa.show-sql=true`, `logging.level.org.hibernate.SQL=DEBUG`):**
   - For the missing `@GeneratedValue` and Hibernate's pre-insert `PropertyValueException` on `nullable = false`, **no `INSERT INTO pet` statement appears in the SQL log at all** — Hibernate aborted in memory before sending SQL to MySQL.
   - If the null check is bypassed at the entity level and reaches the database, the SQL log shows `insert into pet (breed, microchip_number, name, species) values (?, ?, ?, ?)` immediately followed by the database `NOT NULL` constraint error (`ErrorCode: 1048` in MySQL).

3. **Targeted Fixes Applied:**
   - Added `@GeneratedValue(strategy = GenerationType.IDENTITY)` to `id` in `Pet.java`.
   - Restored `species` (`@Column(nullable = false)`), `name` (`@Column(nullable = false)`), and `breed` fields with a no-arg constructor and full getters/setters in `Pet.java`.
   - Validated required fields (`microchipNumber`, `name`, `species`) in `PetService.registerPet(Pet)` before calling `petRepository.save(pet)`, ensuring valid non-null values are supplied instead of `null`.

### Fixed `Pet` Entity & Service Call
```java
@Entity
@Table(name = "pet")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "microchip_number", unique = true, nullable = false)
    private String microchipNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String species;

    private String breed;
    // no-arg constructor, parameterized constructor, getters & setters
}
```
```java
Pet p = new Pet("MC-2026-099", "Milo", "Dog", "Beagle");
Pet saved = petService.registerPet(p);
```
