-- WEBDEV2 Week 13 (F1) — Database & API Cross-Check Queries (MySQL 8+/9.x)
-- Target schema: webdev2_vetclinic (default port 3307; override via MYSQL_PORT / MYSQL_DB)

CREATE DATABASE IF NOT EXISTS webdev2_vetclinic;
USE webdev2_vetclinic;

-- 1. Confirm capstone domain tables exist after Spring Boot startup
SHOW TABLES;

-- 2. Verify Pet table rows joined with Owner (matches GET /api/pets?page=0&size=5&sort=id&direction=asc)
SELECT
    p.id,
    p.microchip_number,
    p.name,
    p.species,
    p.breed,
    p.age,
    p.owner_id,
    o.full_name AS owner_name,
    p.owner_email
FROM pet p
LEFT JOIN owners o ON p.owner_id = o.id
ORDER BY p.id ASC;

-- 3. Verify Owner summary counts (matches GET /api/owners)
SELECT
    o.id,
    o.full_name,
    o.phone,
    o.email,
    COUNT(p.id) AS pet_count
FROM owners o
LEFT JOIN pet p ON p.owner_id = o.id
GROUP BY o.id, o.full_name, o.phone, o.email
ORDER BY o.id ASC;

-- 4. Verify unmatched species filter returns 0 rows (matches GET /api/pets?species=Reptile -> content: [])
SELECT COUNT(*) AS reptile_count
FROM pet
WHERE LOWER(species) = LOWER('Reptile');

-- 5. Verify non-existent ID returns 0 rows (matches GET /api/pets/99999 -> HTTP 404 ErrorResponse)
SELECT *
FROM pet
WHERE id = 99999;

-- 6. Useful join-based clinic overview view (supports INFOMAN1 / WEBDEV2 shared schema reporting)
CREATE OR REPLACE VIEW v_clinic_pet_registry AS
SELECT
    p.id AS pet_id,
    p.microchip_number,
    p.name AS pet_name,
    p.species,
    p.breed,
    p.age,
    o.id AS owner_id,
    o.full_name AS owner_name,
    o.phone AS owner_phone,
    o.email AS owner_email
FROM pet p
LEFT JOIN owners o ON p.owner_id = o.id;

SELECT * FROM v_clinic_pet_registry ORDER BY pet_id ASC;
