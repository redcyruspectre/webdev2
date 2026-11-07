# WEBDEV2 Week 13 (F1) — Submission Summary & Evidence Links

**Course:** Web Development 2 (WEBDEV2)  
**Milestone:** Week 13 — F1: Connect the Vanilla JS Frontend  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week13` (branched from `week11`)

---

## Written Deliverables (`docs/week13/`)

- **Lecture Evidence:** [docs/week13/lecture.md](docs/week13/lecture.md)
  - Baseline audit (`week11` → `week13`), decoupled architecture diagram, full REST endpoint contract table, origins/CORS/DTO boundary notes, live network diagnosis, and Browser ↔ API ↔ SQL cross-check.
- **Lab / Checkpoint Evidence:** [docs/week13/checkpoint.md](docs/week13/checkpoint.md)
  - Requirements traceability matrix (`REQ-1`–`REQ-7`), exact tool versions, MySQL + H2 setup commands, actual vs. expected verification results (`28/28` tests passing), known limitations, and change log.
- **Captured Evidence Folder:** [docs/week13/evidence/](docs/week13/evidence/)
  - [browser-list-and-detail.png](docs/week13/evidence/browser-list-and-detail.png) — Paginated Pets list, Pet Detail Inspector (`id=1`), and Related Owners list.
  - [browser-empty-state.png](docs/week13/evidence/browser-empty-state.png) — Empty filter result (`species=Reptile`, `200 OK`, `content: []`).
  - [browser-not-found-404.png](docs/week13/evidence/browser-not-found-404.png) — Structured `404 Not Found` handling (`id=99999`).
  - [api-network-responses.txt](docs/week13/evidence/api-network-responses.txt) — Raw HTTP status codes, JSON DTO payloads, and CORS `OPTIONS` preflight checks (`localhost:5500` allowed, untrusted origin `403`).
  - [sql-verification.sql](docs/week13/evidence/sql-verification.sql) — MySQL cross-check queries and `v_clinic_pet_registry` join view.

---

## Key Code & Configuration Files

- **Vanilla HTML/CSS/JS Frontend:**
  - [src/main/resources/static/index.html](src/main/resources/static/index.html)
  - [src/main/resources/static/css/app.css](src/main/resources/static/css/app.css)
  - [src/main/resources/static/js/api.js](src/main/resources/static/js/api.js)
  - [src/main/resources/static/js/app.js](src/main/resources/static/js/app.js)
- **Backend REST API, DTOs, CORS & Config:**
  - [src/main/java/com/redcy/webdev2/controller/PetController.java](src/main/java/com/redcy/webdev2/controller/PetController.java)
  - [src/main/java/com/redcy/webdev2/controller/OwnerController.java](src/main/java/com/redcy/webdev2/controller/OwnerController.java)
  - [src/main/java/com/redcy/webdev2/dto/PetDTO.java](src/main/java/com/redcy/webdev2/dto/PetDTO.java) & [OwnerDTO.java](src/main/java/com/redcy/webdev2/dto/OwnerDTO.java)
  - [src/main/java/com/redcy/webdev2/config/WebConfig.java](src/main/java/com/redcy/webdev2/config/WebConfig.java)
  - [src/main/resources/application.properties](src/main/resources/application.properties) & [application.properties.example](src/main/resources/application.properties.example)
- **Automated Integration Test:**
  - [src/test/java/com/redcy/webdev2/Week13FrontendAndApiIntegrationTest.java](src/test/java/com/redcy/webdev2/Week13FrontendAndApiIntegrationTest.java)
- **API Documentation:**
  - [API.md](API.md)
