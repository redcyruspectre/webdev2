-- WEBDEV2 / INFOMAN1 Week 15 (F3) — Least-Privilege MySQL Application Account & BCrypt Verification
-- Execute as a DBA / admin account during initial server provisioning; NEVER run the web app as root.

CREATE DATABASE IF NOT EXISTS webdev2_vetclinic;

-- 1. Create a restricted application user (replace placeholder password locally; never commit real passwords)
CREATE USER IF NOT EXISTS 'vetclinic_app'@'localhost'
    IDENTIFIED BY 'CHANGE_ME_STRONG_APP_DB_PASSWORD';

-- 2. Grant strictly DML privileges required by the Spring Boot runtime (no DROP, ALTER, GRANT OPTION, SUPER, FILE)
GRANT SELECT, INSERT, UPDATE, DELETE
    ON webdev2_vetclinic.*
    TO 'vetclinic_app'@'localhost';

-- 3. Explicitly verify no elevated privileges exist (revoke if previously granted during setup)
REVOKE CREATE, ALTER, DROP, INDEX, REFERENCES, CREATE VIEW
    ON webdev2_vetclinic.*
    FROM 'vetclinic_app'@'localhost';

FLUSH PRIVILEGES;

-- 4. Inspect effective grants for the application user
SHOW GRANTS FOR 'vetclinic_app'@'localhost';

-- 5. Expected verification when connected as 'vetclinic_app'@'localhost':
--    - SELECT/INSERT/UPDATE/DELETE on webdev2_vetclinic.pet, owners, veterinarians, appointments, clinic_accounts -> SUCCEEDS
--    - DROP TABLE webdev2_vetclinic.pet; -> DENIED (ERROR 1142: DROP command denied to user 'vetclinic_app'@'localhost')

-- 6. Verify ClinicAccount passwords are stored as BCrypt hashes (never plaintext)
USE webdev2_vetclinic;
SELECT
    id,
    username,
    full_name,
    role,
    enabled,
    LEFT(password_hash, 7) AS hash_prefix,
    CHAR_LENGTH(password_hash) AS hash_length
FROM clinic_accounts
ORDER BY id ASC;
