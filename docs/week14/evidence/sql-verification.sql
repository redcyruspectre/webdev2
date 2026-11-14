-- WEBDEV2 Week 14 (F2) — MySQL CRUD, Referential Integrity & Atomic Transaction Verification
-- Target database: webdev2_vetclinic (default port 3307)

USE webdev2_vetclinic;

-- 1. Inspect core domain tables & constraints (including uk_vet_appointment_slot)
SHOW TABLES;
SHOW CREATE TABLE owners;
SHOW CREATE TABLE pet;
SHOW CREATE TABLE veterinarians;
SHOW CREATE TABLE appointments;

-- 2. Verify Pet <-> Owner foreign key links and pet counts per owner
SELECT
    o.id AS owner_id,
    o.full_name,
    o.phone,
    o.email,
    COUNT(p.id) AS pet_count
FROM owners o
LEFT JOIN pet p ON p.owner_id = o.id
GROUP BY o.id, o.full_name, o.phone, o.email
ORDER BY o.id ASC;

-- 3. Verify Veterinarian capacity BEFORE and AFTER POST /api/appointments/book
SELECT id, full_name, license_number, remaining_slots, consultation_fee, version
FROM veterinarians
ORDER BY id ASC;

-- 4. Verify persisted Appointments joined with Pet, Owner, and Veterinarian
SELECT
    a.id AS appointment_id,
    a.appointment_date,
    a.status,
    a.consultation_fee,
    a.reason,
    p.name AS pet_name,
    o.full_name AS owner_name,
    v.full_name AS veterinarian_name,
    v.remaining_slots AS vet_remaining_slots
FROM appointments a
JOIN pet p ON a.pet_id = p.id
LEFT JOIN owners o ON p.owner_id = o.id
JOIN veterinarians v ON a.veterinarian_id = v.id
ORDER BY a.appointment_date DESC, a.id DESC;

-- 5. Manual SQL Transaction & Savepoint Rollback Rehearsal (mirrors AppointmentWorkflowService.bookAppointment)
START TRANSACTION;

-- Step A: Lock veterinarian row and perform Write #1 (decrement remaining_slots)
SELECT id, full_name, remaining_slots FROM veterinarians WHERE id = 1 FOR UPDATE;
UPDATE veterinarians SET remaining_slots = remaining_slots - 1 WHERE id = 1;
SAVEPOINT after_slot_decrement;

-- Inspect intermediate uncommitted decrement inside the transaction
SELECT id, full_name, remaining_slots FROM veterinarians WHERE id = 1;

-- Step B: Simulate post-write failure (duplicate slot or aborted booking) -> roll back Write #1
ROLLBACK TO SAVEPOINT after_slot_decrement;
ROLLBACK;

-- Step C: Confirm remaining_slots is completely unchanged after rollback
SELECT id, full_name, remaining_slots FROM veterinarians WHERE id = 1;
