# WEBDEV2 Week 16 (F4) — Test Execution Report

**Branch:** `week16`  
**Execution Date:** `2026-12-14` (release candidate prepared for Week 16 F4)  
**Command Executed:** `.\mvnw.cmd clean package -B`  
**Environment:** Windows 11 · JDK `25.0.1` (`--release 17`) · Spring Boot `4.2.0` · Spring Security `7.2.0` · Hibernate `7.4.15.Final` · Maven Surefire `3.6.1`

---

## 1. Automated Test Summary

Full recorded Surefire output: [`docs/week16/evidence/maven-test-summary.txt`](evidence/maven-test-summary.txt).

| Test Class | Layer | Run | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|
| `service.AppointmentWorkflowServiceUnitTest` | Service Unit (Mockito) | 3 | 0 | 0 | 0 |
| `service.ClinicDomainServiceUnitTest` | Service Unit (Mockito) | 3 | 0 | 0 | 0 |
| `Week16ApiAndSecurityMatrixTest` | API + Security (MockMvc) | 6 | 0 | 0 | 0 |
| `Week16TransactionBoundaryIntegrationTest` | Transaction Boundary (`REQUIRES_NEW`) | 2 | 0 | 0 | 0 |
| `Week15SecurityIntegrationTest` | End-to-End Session + BCrypt + CSRF | 4 | 0 | 0 | 0 |
| `Week14CrudAndWorkflowIntegrationTest` | Two-Resource CRUD + Atomic Workflow | 4 | 0 | 0 | 0 |
| `Week13FrontendAndApiIntegrationTest` | Static Frontend + CORS + Read API | 5 | 0 | 0 | 0 |
| `Lab11RestApiHardeningTest` | Validation + Pagination + Error Contract | 4 | 0 | 0 | 0 |
| `Lab10RestApiIntegrationTest` | REST DTO Audit + Full CRUD | 3 | 0 | 0 | 0 |
| `Lab9RelationshipsIntegrationTest` | JPA Entity Relationships + Cascades | 5 | 0 | 0 | 0 |
| `PetControllerIntegrationTest` | Repository Queries + Batch Rollback | 4 | 0 | 0 | 0 |
| `TaskControllerTest` | Legacy Thymeleaf MVC Regression | 6 | 0 | 0 | 0 |
| `Webdev2ApplicationTests` | Spring Context Boot Smoke Test | 1 | 0 | 0 | 0 |
| **TOTAL** | **All Layers** | **50** | **0** | **0** | **0** |

**Build Result:** `BUILD SUCCESS` (zero skipped or filtered tests).

---

## 2. Transaction Pre/Post State Evidence

From `Week16TransactionBoundaryIntegrationTest` and live UAT (`UAT-8a`–`UAT-8c` in [`uat-end-to-end-trace.txt`](evidence/uat-end-to-end-trace.txt)):

| Case | Table / Metric | Pre-State | Operation | Post-State (Independent Read) | Verified |
|---|---|---|---|---|---|
| **Commit (`DB-1` / `UAT-8a`)** | `veterinarians(id=1).remaining_slots` | `3` | `POST /api/appointments/book` (`2026-12-05T10:30:00`) → `201` | `2` | Pass |
| **Commit (`DB-1` / `UAT-8a`)** | `appointments` row count | `1` | Same single `@Transactional` call | `2` (new row `id=2`, `status=SCHEDULED`, `fee=650.00`) | Pass |
| **Rollback (`DB-2` / `UAT-8b`)** | `veterinarians(id=1).remaining_slots` | `2` | Duplicate-slot `POST /api/appointments/book` (`2026-12-05T10:30:00`) → `409` after Write #1 flushed | `2` (Write #1 rolled back!) | Pass |
| **Rollback (`DB-2` / `UAT-8b`)** | `appointments` row count | `2` | Same failed transaction | `2` (no partial row persisted) | Pass |

---

## 3. Running Against Disposable MySQL (`mysql-it`)

The local workspace's `MySQL97` server on port `3307` requires an admin/app password that is intentionally not committed to Git. Therefore, automated CI/local runs execute against H2 (`MODE=MySQL`) by default, while disposable MySQL verification is run via:

```powershell
# Run automated transaction boundary tests directly against disposable MySQL webdev2_vetclinic_test
$env:MYSQL_TEST_PORT = "3307"
$env:MYSQL_TEST_DB = "webdev2_vetclinic_test"
$env:MYSQL_TEST_USER = "vetclinic_app"
$env:MYSQL_TEST_PASSWORD = "<your-vetclinic_app-password>"
.\mvnw.cmd test -Dtest=Week16TransactionBoundaryIntegrationTest -Dspring.profiles.active=mysql-it

# Or run the SQL verification rehearsal directly in MySQL CLI (shared with INFOMAN1 week16/)
mysql -u vetclinic_app -p -P 3307 < docs\week16\evidence\mysql-transaction-verification.sql
```

---

## 4. Regression Summary

All prior weekly tests (`Lab9` through `Week15`) continued to pass without regression (`50/50`) after adding `RequestCorrelationFilter`, `PetService.ALLOWED_SORT_FIELDS`, and the ARIA/mobile frontend fixes.
