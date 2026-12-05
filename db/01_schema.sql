-- WEBDEV2 / INFOMAN1 Release Schema (Revision v1.0.0 — Week 17 F5)
-- Executed by DBA / maintainer BEFORE starting the Spring Boot runtime (ddl-auto=validate).
-- Compatible with MySQL 8.0+ / 9.x (InnoDB, utf8mb4).

CREATE DATABASE IF NOT EXISTS webdev2_vetclinic
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE webdev2_vetclinic;

CREATE TABLE IF NOT EXISTS owners (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NULL,
    email VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_owners_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pet (
    id BIGINT NOT NULL AUTO_INCREMENT,
    microchip_number VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    species VARCHAR(255) NOT NULL,
    breed VARCHAR(255) NULL,
    age INT NULL,
    owner_email VARCHAR(255) NULL,
    owner_id BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_pet_microchip UNIQUE (microchip_number),
    CONSTRAINT fk_pet_owner FOREIGN KEY (owner_id) REFERENCES owners (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS veterinarians (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    license_number VARCHAR(255) NOT NULL,
    specialization VARCHAR(255) NOT NULL,
    remaining_slots INT NOT NULL DEFAULT 5,
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 500.00,
    version BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_veterinarians_license UNIQUE (license_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    appointment_date DATETIME(6) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 500.00,
    pet_id BIGINT NOT NULL,
    veterinarian_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vet_appointment_slot UNIQUE (veterinarian_id, appointment_date),
    CONSTRAINT fk_appointments_pet FOREIGN KEY (pet_id) REFERENCES pet (id),
    CONSTRAINT fk_appointments_vet FOREIGN KEY (veterinarian_id) REFERENCES veterinarians (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS treatments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    cost DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS appointment_treatments (
    appointment_id BIGINT NOT NULL,
    treatment_id BIGINT NOT NULL,
    PRIMARY KEY (appointment_id, treatment_id),
    CONSTRAINT fk_at_appointment FOREIGN KEY (appointment_id) REFERENCES appointments (id),
    CONSTRAINT fk_at_treatment FOREIGN KEY (treatment_id) REFERENCES treatments (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clinic_accounts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(40) NOT NULL,
    enabled BIT(1) NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_clinic_accounts_username UNIQUE (username)
) ENGINE=InnoDB;

-- Join-based reporting view shared with INFOMAN1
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
