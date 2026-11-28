# WEBDEV2 Week 16 (F4) — Release Candidate Checkpoint

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F4 — Tested Feature-Complete Application  
**Repository:** https://github.com/redcyruspectre/webdev2  
**Branch:** `week16` (branched from `week15`)

---

## 1. Feature-Complete Checklist

- [x] **Two-resource persisted CRUD:** Full `GET`/`POST`/`PUT`/`PATCH`/`DELETE` on **Pets** (`/api/pets`) and **Owners** (`/api/owners`) with dynamic API-populated relationship `<select>`s.
- [x] **Referential integrity delete policies:** `409 Conflict` when deleting an `Owner` with registered pets or a `Pet` with scheduled appointments; `<dialog>` confirmation in vanilla JS.
- [x] **Atomic business workflow:** Single-endpoint `POST /api/appointments/book` locking `Veterinarian` (`PESSIMISTIC_WRITE` + `@Version`), decrementing `remainingSlots`, inserting `Appointment` with server-owned `status` & `consultationFee`, and rolling back Write #1 on duplicate-slot `409`.
- [x] **Authentication, CSRF & RBAC:** Spring Security 7.2.0 server-side `HttpSession` (`HttpOnly`, `SameSite=Lax`), `BCryptPasswordEncoder(12)`, env-var account provisioning (zero committed secrets), `X-CSRF-TOKEN` lifecycle, `STAFF_READER` vs. `CLINIC_MANAGER` enforced at filter chain + `@PreAuthorize` service methods.
- [x] **Multi-layer automated tests (`50/50` passing, `0` skipped):**
  - 6 isolated Mockito service unit tests (`AppointmentWorkflowServiceUnitTest`, `ClinicDomainServiceUnitTest`)
  - 6 dedicated API/security matrix tests + 4 end-to-end F3 session tests (`Week16ApiAndSecurityMatrixTest`, `Week15SecurityIntegrationTest`)
  - 2 non-`@Transactional` transaction-boundary commit/rollback tests (`Week16TransactionBoundaryIntegrationTest`)
  - 32 cumulative regression tests (`Lab9`–`Week14`)
- [x] **Safe diagnostics & environment separation:** `RequestCorrelationFilter` (`X-Request-Id`), zero secret/cookie/stack-trace leakage, separate dev (`webdev2_vetclinic`), H2 test, and disposable MySQL IT (`webdev2_vetclinic_test`) configs.
- [x] **Browser UAT & root-cause defect repairs:** All 8 UAT flows executed and evidenced; 3 genuine defects diagnosed, fixed at the responsible layer, and retested.

---

## 2. Safe Configuration & Run Reference

| Profile / File | Target Database | Purpose |
|---|---|---|
| `src/main/resources/application.properties` | MySQL `webdev2_vetclinic` (`vetclinic_app`) | Default local/dev runtime (credentials via env vars) |
| `src/main/resources/application.properties.example` | Placeholder template | Documents required env var names with zero real secrets |
| `src/test/resources/application.properties` | H2 in-memory (`MODE=MySQL`) | Fast default `.\mvnw.cmd test` execution |
| `src/test/resources/application-mysql-it.properties` | Disposable MySQL `webdev2_vetclinic_test` | Real MySQL commit/rollback integration runs (`-Dspring.profiles.active=mysql-it`) |
| `src/main/resources/application-h2.properties` | H2 in-memory (`MODE=MySQL`) | Optional offline demo (`--spring.profiles.active=h2`) |

**Shared INFOMAN1 `week16/` Cross-Reference:** Database-level MySQL transaction, view, and least-privilege evidence uses the same `webdev2_vetclinic` / `webdev2_vetclinic_test` schema and `vetclinic_app` account defined in [`docs/week15/evidence/mysql-least-privilege.sql`](../week15/evidence/mysql-least-privilege.sql) and [`docs/week16/evidence/mysql-transaction-verification.sql`](evidence/mysql-transaction-verification.sql).

---

## 3. Evidence & Deliverable Index

- [`docs/week16/lecture.md`](lecture.md) — Test-layer strategy, rollback/CSRF false-positive prevention, root-cause diagnosis, config/logging rationale.
- [`docs/week16/test_matrix.md`](test_matrix.md) — Traceable matrix covering 6 service, 6 API/security, 2 DB transaction, and 8 UAT cases.
- [`docs/week16/test_report.md`](test_report.md) — Commands, environment, `50/50` counts, pre/post transaction state, and regression summary.
- [`docs/week16/defects.md`](defects.md) — 3 diagnosed root-cause repairs + honest remaining limitations.
- [`docs/week16/evidence/`](evidence/) — `maven-test-summary.txt`, `uat-end-to-end-trace.txt`, `browser-desktop-login.png`, `browser-mobile-390x844.png`, `mysql-transaction-verification.sql`.
