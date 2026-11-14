# WEBDEV2 Week 14 (F2) — Submission Summary & Evidence Links

**Course:** Web Development 2 (WEBDEV2)  
**Milestone:** Week 14 — F2: Full Browser CRUD and Business Workflow  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week14` (branched from `week13`)

---

## Written Deliverables (`docs/week14/`)

- **Lecture Analysis:** [docs/week14/lecture.md](docs/week14/lecture.md)
  - Stateful form/API data flow, `PUT` vs. `PATCH` semantics, 3-layer validation & UI-state decisions, `409` referential-integrity delete policies, server-owned fields, atomic `@Transactional` booking + rollback design, and repaired integration diagnosis.
- **Checkpoint & Verification Matrix:** [docs/week14/checkpoint.md](docs/week14/checkpoint.md)
  - 14 executed verification cases spanning both `Owner` and `Pet` CRUD, `400`/`404`/`409`/`204` handling, network recovery, and atomic booking success + post-write rollback (`32/32` automated tests passing).
- **Evidence Folder:** [docs/week14/evidence/](docs/week14/evidence/)
  - [browser-pets-crud.png](docs/week14/evidence/browser-pets-crud.png) — Pets CRUD table, Pet Detail Inspector, and Register/Edit Pet form with dynamic Owner selector.
  - [browser-owners-crud.png](docs/week14/evidence/browser-owners-crud.png) — Owners CRUD table and Register/Edit Owner form.
  - [browser-atomic-workflow.png](docs/week14/evidence/browser-atomic-workflow.png) — Live Veterinarian capacity (`Dr. Elena Cruz: 2 remaining`), Scheduled Appointments, and Atomic Booking form.
  - [crud-and-workflow-trace.txt](docs/week14/evidence/crud-and-workflow-trace.txt) — 17-step live HTTP capture proving full CRUD, conflicts, and atomic rollback.
  - [sql-verification.sql](docs/week14/evidence/sql-verification.sql) — MySQL schema, FK, and transaction/savepoint rollback verification queries.

---

## Key Code & Contract Files

- **Vanilla HTML/CSS/JS Frontend:**
  - [src/main/resources/static/index.html](src/main/resources/static/index.html)
  - [src/main/resources/static/css/app.css](src/main/resources/static/css/app.css)
  - [src/main/resources/static/js/api.js](src/main/resources/static/js/api.js)
  - [src/main/resources/static/js/app.js](src/main/resources/static/js/app.js)
- **Backend CRUD, Delete Policies & Atomic Workflow:**
  - [OwnerController.java](src/main/java/com/redcy/webdev2/controller/OwnerController.java) & [OwnerService.java](src/main/java/com/redcy/webdev2/service/OwnerService.java)
  - [PetController.java](src/main/java/com/redcy/webdev2/controller/PetController.java) & [PetService.java](src/main/java/com/redcy/webdev2/service/PetService.java)
  - [AppointmentController.java](src/main/java/com/redcy/webdev2/controller/AppointmentController.java) & [AppointmentWorkflowService.java](src/main/java/com/redcy/webdev2/service/AppointmentWorkflowService.java)
  - [GlobalExceptionHandler.java](src/main/java/com/redcy/webdev2/exception/GlobalExceptionHandler.java) & [ConflictException.java](src/main/java/com/redcy/webdev2/exception/ConflictException.java)
- **Tests & API Contract:**
  - [Week14CrudAndWorkflowIntegrationTest.java](src/test/java/com/redcy/webdev2/Week14CrudAndWorkflowIntegrationTest.java)
  - [API.md](API.md) & [api_tests.json](api_tests.json)
