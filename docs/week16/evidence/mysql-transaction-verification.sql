-- WEBDEV2 / INFOMAN1 Week 16 (F4) — Disposable MySQL Transaction Commit & Rollback Verification
-- SAFETY CHECK: Runs ONLY against the dedicated disposable test schema `webdev2_vetclinic_test`.
-- Never point test scripts at a personal/dev/production database!

CREATE DATABASE IF NOT EXISTS webdev2_vetclinic_test;
USE webdev2_vetclinic_test;

-- Verify active target database before executing any DML
SELECT DATABASE() AS active_test_database;

-- =====================================================================
-- CASE M1: Successful Multi-Record Atomic Commit (Vet slot + Appointment)
-- =====================================================================
-- Pre-state inspection
SELECT id, full_name, remaining_slots, consultation_fee, version
FROM veterinarians WHERE id = 1;
SELECT COUNT(*) AS appointments_before FROM appointments;

START TRANSACTION;
SELECT id, remaining_slots FROM veterinarians WHERE id = 1 FOR UPDATE;
UPDATE veterinarians SET remaining_slots = remaining_slots - 1 WHERE id = 1;
INSERT INTO appointments (appointment_date, reason, status, consultation_fee, pet_id, veterinarian_id)
VALUES ('2026-12-05 10:30:00', 'MySQL F4 atomic commit verification', 'SCHEDULED', 650.00, 1, 1);
COMMIT;

-- Post-commit independent verification
SELECT id, full_name, remaining_slots FROM veterinarians WHERE id = 1;
SELECT id, appointment_date, status, consultation_fee, reason FROM appointments ORDER BY id DESC LIMIT 3;

-- =====================================================================
-- CASE M2: Controlled Post-Write Failure -> Full Rollback of First Write
-- =====================================================================
-- Pre-rollback inspection
SELECT id, full_name, remaining_slots FROM veterinarians WHERE id = 1;
SELECT COUNT(*) AS appointments_before_rollback FROM appointments;

START TRANSACTION;
-- Write #1: decrement remaining_slots inside open transaction
SELECT id, remaining_slots FROM veterinarians WHERE id = 1 FOR UPDATE;
UPDATE veterinarians SET remaining_slots = remaining_slots - 1 WHERE id = 1;
-- Verify Write #1 took effect inside the uncommitted transaction
SELECT id, remaining_slots AS uncommitted_slots_after_write1 FROM veterinarians WHERE id = 1;

-- Write #2 fails due to UNIQUE constraint uk_vet_appointment_slot (veterinarian_id=1, appointment_date='2026-12-05 10:30:00')
-- In Spring Boot, AppointmentWorkflowService throws ConflictException (or DataIntegrityViolationException) -> ROLLBACK
ROLLBACK;

-- Post-rollback independent verification: BOTH tables match exact pre-rollback state!
SELECT id, full_name, remaining_slots AS slots_after_rollback FROM veterinarians WHERE id = 1;
SELECT COUNT(*) AS appointments_after_rollback FROM appointments;
