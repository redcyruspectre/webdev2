# Week 13 (F1) Evidence Folder

Captured verification artifacts for **WEBDEV2 Week 13 — F1: Connect the Vanilla JS Frontend** (`week13` branch):

| File | What It Verifies |
|---|---|
| `browser-list-and-detail.png` | Live vanilla HTML/CSS/JS UI rendering paginated `GET /api/pets`, selected `GET /api/pets/1` detail (`Bantay`), and `GET /api/owners` table. |
| `browser-empty-state.png` | Explicit empty-state banner when filtering `GET /api/pets?species=Reptile` returns `200 OK` with `content: []`. |
| `browser-not-found-404.png` | Explicit `404 Not Found` error state when requesting `GET /api/pets/99999` returns structured `ErrorResponse`. |
| `api-network-responses.txt` | Raw HTTP status lines, headers, JSON DTO bodies (`GET /api/pets`, `GET /api/pets/1`, empty filter, `404`, `GET /api/owners`, `GET /api/owners/1`), and CORS `OPTIONS` preflight checks (`http://localhost:5500` allowed vs. untrusted origin `403`). |
| `sql-verification.sql` | MySQL verification queries (`SHOW TABLES`, `pet` + `owners` join, owner pet counts, and `v_clinic_pet_registry` view) matching the API and UI records. |
