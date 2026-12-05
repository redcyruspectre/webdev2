-- WEBDEV2 / INFOMAN1 Initial Fictional Clinic Seed Data (Revision v1.0.0 — Week 17 F5)
-- Safe to run after db/01_schema.sql on a clean database.

USE webdev2_vetclinic;

INSERT IGNORE INTO owners (id, full_name, phone, email) VALUES
    (1, 'Maria Santos', '0917-555-0101', 'maria.santos@example.com'),
    (2, 'Carlos Mendoza', '0918-555-0102', 'carlos.mendoza@example.com'),
    (3, 'Anna Reyes', '0919-555-0103', 'anna.reyes@example.com');

INSERT IGNORE INTO pet (id, microchip_number, name, species, breed, age, owner_email, owner_id) VALUES
    (1, 'MC-2026-001', 'Bantay', 'Dog', 'Aspin', 4, 'maria.santos@example.com', 1),
    (2, 'MC-2026-002', 'Muning', 'Cat', 'Siamese', 2, 'maria.santos@example.com', 1),
    (3, 'MC-2026-003', 'Bruno', 'Dog', 'Golden Retriever', 5, 'carlos.mendoza@example.com', 2),
    (4, 'MC-2026-004', 'Luna', 'Cat', 'Persian', 3, 'anna.reyes@example.com', 3),
    (5, 'MC-2026-005', 'Kiwi', 'Bird', 'Cockatiel', 1, 'anna.reyes@example.com', 3);

INSERT IGNORE INTO veterinarians (id, full_name, license_number, specialization, remaining_slots, consultation_fee, version) VALUES
    (1, 'Dr. Elena Cruz', 'VET-SEED-101', 'Small Animal Medicine', 3, 650.00, 0),
    (2, 'Dr. Marco Villanueva', 'VET-SEED-102', 'Veterinary Surgery', 2, 900.00, 0);

INSERT IGNORE INTO appointments (id, appointment_date, reason, status, consultation_fee, pet_id, veterinarian_id) VALUES
    (1, '2026-11-18 10:00:00', 'Annual rabies booster and checkup', 'SCHEDULED', 650.00, 3, 1);

INSERT IGNORE INTO treatments (id, name, cost) VALUES
    (1, 'Anti-Rabies Vaccine', 450.00),
    (2, 'Comprehensive Physical Exam', 350.00);
