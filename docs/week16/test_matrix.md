# WEBDEV2 Week 16 (F4) — Traceable Test Matrix

**Branch:** `week16`  
**Automated Suite Totals:** `50` run · `0` failed · `0` errors · `0` skipped ([`maven-test-summary.txt`](evidence/maven-test-summary.txt))

---

## 1. Service / Business-Rule Unit Tests (6 Isolated Mockito Tests — Minimum Required: 3)

| ID | Requirement | Test Class & Method | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| `SVC-1` | Reject booking when veterinarian has zero remaining slots | `AppointmentWorkflowServiceUnitTest.rejectsBookingWhenVeterinarianHasNoRemainingSlots` | `ConflictException`; zero DB writes invoked | Passed (`saveAndFlush` never called) | `maven-test-summary.txt` |
| `SVC-2` | Reject duplicate `(vet, timestamp)` slot after Write #1 | `AppointmentWorkflowServiceUnitTest.rejectsBookingWhenDuplicateSlotDetectedAfterFirstWrite` | `ConflictException` ("rolled back"); `appointmentRepository.saveAndFlush` never called | Passed | `maven-test-summary.txt` |
| `SVC-3` | Assign server-owned `consultationFee` & `SCHEDULED` status | `AppointmentWorkflowServiceUnitTest.assignsServerOwnedFeeAndScheduledStatusOnSuccessfulBooking` | `status=SCHEDULED`, `fee=900.00`, `remainingSlots=1`, trimmed reason | Passed | `maven-test-summary.txt` |
| `SVC-4` | Reject deleting an Owner who still has registered pets | `ClinicDomainServiceUnitTest.rejectsOwnerDeletionWhenRegisteredPetsExist` | `ConflictException`; `ownerRepository.delete` never called | Passed | `maven-test-summary.txt` |
| `SVC-5` | Reject deleting a Pet with scheduled appointments | `ClinicDomainServiceUnitTest.rejectsPetDeletionWhenScheduledAppointmentsExist` | `ConflictException`; `petRepository.delete` never called | Passed | `maven-test-summary.txt` |
| `SVC-6` | Reject unsupported sort fields without `500` crash | `ClinicDomainServiceUnitTest.rejectsUnsupportedSortFieldWithBadRequestInsteadOfServerCrash` | `ResponseStatusException` (`400 BAD_REQUEST`); repository never queried | Passed | `maven-test-summary.txt` |

---

## 2. API & Security Automated Tests (6 Dedicated Matrix Tests + 4 F3 Tests — Minimum Required: 5)

| ID | Requirement | Test Class & Method | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| `API-1` | Deny anonymous access to protected API | `Week16ApiAndSecurityMatrixTest.anonymousRequestToProtectedEndpointIsDeniedWith401` | `401 Unauthorized` JSON + `X-Request-Id` | Passed (`401`) | `maven-test-summary.txt` |
| `API-2` | Deny `STAFF_READER` mutation with valid CSRF | `Week16ApiAndSecurityMatrixTest.staffReaderWithValidCsrfCannotMutateAndReceives403RoleDenial` | `403` ("Insufficient role permissions"); pet count unchanged | Passed (`403`, unchanged) | `maven-test-summary.txt` |
| `API-3` | Permit `CLINIC_MANAGER` CRUD with valid CSRF | `Week16ApiAndSecurityMatrixTest.clinicManagerWithValidCsrfCanCreateUpdateAndDeleteSuccessfully` | `POST 201` → `PATCH 200` → `DELETE 204` | Passed | `maven-test-summary.txt` |
| `API-4` | Reject invalid create payload with field-level errors | `Week16ApiAndSecurityMatrixTest.clinicManagerSubmittingInvalidPayloadReceives400WithFieldErrors` | `400 Bad Request` with `errors.length >= 4` | Passed (`400`) | `maven-test-summary.txt` |
| `API-5` | Return `404` missing, `409` conflict, `400` bad sort | `Week16ApiAndSecurityMatrixTest.clinicManagerReceives404ForMissingResource409ForConflictAnd400ForInvalidSort` | `404`, `409`, and `400` JSON `ErrorResponse` | Passed | `maven-test-summary.txt` |
| `API-6` | Propagate `X-Request-Id` without leaking stack traces | `Week16ApiAndSecurityMatrixTest.apiResponsesCarryCorrelationIdWithoutLeakingInternalStackTraces` | Echoed `X-Request-Id`; no `Exception`/`java.lang.` in body | Passed | `maven-test-summary.txt` |

---

## 3. Database Transaction Integration Cases (2 Cases — Minimum Required: 2)

| ID | Requirement | Test / Verification Artifact | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| `DB-1` | Multi-record atomic commit across real `@Transactional` boundary | `Week16TransactionBoundaryIntegrationTest.commitsVeterinarianSlotDecrementAndAppointmentAtomicallyAcrossServiceBoundary` + `mysql-transaction-verification.sql` (`CASE M1`) | Vet `remainingSlots` decremented by 1 AND `appointments` count +1 observed in independent `REQUIRES_NEW` transaction | Passed (verified in H2 MySQL-mode automated test; MySQL script ready for disposable `webdev2_vetclinic_test`) | `maven-test-summary.txt`, `mysql-transaction-verification.sql` |
| `DB-2` | Post-write failure rolls back Write #1 across real `@Transactional` boundary | `Week16TransactionBoundaryIntegrationTest.rollsBackFirstWriteVeterinarianSlotDecrementWhenPostWriteDuplicateSlotFails` + `mysql-transaction-verification.sql` (`CASE M2`) | `ConflictException` after `saveAndFlush(vet)`; independent `REQUIRES_NEW` transaction confirms BOTH `veterinarians.remaining_slots` and `appointments` count unchanged | Passed | `maven-test-summary.txt`, `mysql-transaction-verification.sql` |

---

## 4. Browser & End-to-End User Acceptance Tests (8 Cases — Minimum Required: 8)

| ID | UAT Flow | Executed Scenario | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| `UAT-1` | Login (negative + positive) | Bad password → `401`; valid manager login with CSRF → `200` + `HttpOnly; SameSite=Lax` cookie | `401` then `200` + workspace unlocked | Passed (`401` → `200`) | `uat-end-to-end-trace.txt` (`UAT-1a/1b`), `browser-desktop-login.png` |
| `UAT-2` | List, filter, empty state & bad-sort fix | `GET /api/pets`, `?species=Reptile` (`content: []`), `?sort=nonExistentField` (`400`) | `200`, `200 []`, `400` | Passed | `uat-end-to-end-trace.txt` (`UAT-2a/2b/2c`) |
| `UAT-3` | Create Pet with Owner FK selector | `POST /api/pets` with `ownerId: 2` (`Carlos Mendoza`) + valid CSRF | `201 Created` (`id: 6`, `ownerName: "Carlos Mendoza"`) | Passed (`201`) | `uat-end-to-end-trace.txt` (`UAT-3`) |
| `UAT-4` | Update Pet (`PATCH`) | `PATCH /api/pets/6` `{ "age": 3 }` | `200 OK` (`age: 3`, other fields preserved) | Passed (`200`) | `uat-end-to-end-trace.txt` (`UAT-4`) |
| `UAT-5` | Delete policy + reload proof | `DELETE /api/owners/1` → `409`; `DELETE /api/pets/6` → `204`; reload `GET /api/pets/6` → `404` | `409`, `204`, `404` | Passed | `uat-end-to-end-trace.txt` (`UAT-5a/5b/5c`) |
| `UAT-6` | Invalid form submission | `POST /api/pets` with blank required fields, negative age, bad email | `400` with 6 field-level errors; form preserves values | Passed (`400`) | `uat-end-to-end-trace.txt` (`UAT-6`) |
| `UAT-7` | Forbidden role (`403`) & session logout (`401`) | `STAFF_READER` `POST /api/pets` with valid CSRF → `403`; Manager `POST /api/auth/logout` → `200` → `GET /api/pets` → `401` | `403` role denial; `401` post-logout | Passed | `uat-end-to-end-trace.txt` (`UAT-7a/7b`, `UAT-8d/8e`) |
| `UAT-8` | Atomic booking workflow + rollback + mobile/keyboard | `POST /api/appointments/book` → `201` (`slots 3→2`); duplicate slot → `409` (`slots` still `2`); `390×844` mobile & ARIA tab keyboard nav verified | `201`, `409` rollback verified, zero mobile overflow | Passed | `uat-end-to-end-trace.txt` (`UAT-8a/8b/8c`), `browser-mobile-390x844.png` |
