# Week 14 (F2) Evidence Folder

Captured verification artifacts for **WEBDEV2 Week 14 — F2: Full Browser CRUD and Business Workflow** (`week14` branch):

| File | What It Verifies |
|---|---|
| `browser-pets-crud.png` | Tab 1 (`1. Pets CRUD`): paginated Pets table with Inspect/Edit/Delete actions, Pet Detail Inspector, and Register/Edit Pet form with dynamic `GET /api/owners` relationship selector. |
| `browser-owners-crud.png` | Tab 2 (`2. Owners CRUD`): Registered Owners table with pet counts, Edit/Delete actions, referential-integrity note (`409`), and Register/Edit Owner form. |
| `browser-atomic-workflow.png` | Tab 3 (`3. Atomic Booking Workflow`): live Veterinarians capacity table (`Dr. Elena Cruz` updated to `2 remaining` after booking and preserved after rollback), Scheduled Appointments table (`#1 Bruno` and `#2 Bantay`), and single-call Booking form. |
| `crud-and-workflow-trace.txt` | Full 17-step live HTTP capture (`POST`, `PUT`, `PATCH`, `DELETE 204`, `400` field errors, `404`, `409` delete conflicts, atomic booking `201`, and duplicate-slot `409` post-write rollback verification). |
| `sql-verification.sql` | MySQL inspection queries (`SHOW CREATE TABLE`, owner/pet joins, veterinarian capacity checks, appointment joins) and manual `START TRANSACTION / SAVEPOINT / ROLLBACK` rehearsal. |
