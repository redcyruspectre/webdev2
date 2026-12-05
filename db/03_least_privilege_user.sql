-- WEBDEV2 / INFOMAN1 Least-Privilege MySQL Application User (Revision v1.0.0 — Week 17 F5)
-- Run as DBA after db/01_schema.sql. Replace placeholder password locally; never commit real passwords.

CREATE USER IF NOT EXISTS 'vetclinic_app'@'localhost'
    IDENTIFIED BY 'CHANGE_ME_STRONG_APP_DB_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON webdev2_vetclinic.*
    TO 'vetclinic_app'@'localhost';

REVOKE CREATE, ALTER, DROP, INDEX, REFERENCES, CREATE VIEW
    ON webdev2_vetclinic.*
    FROM 'vetclinic_app'@'localhost';

FLUSH PRIVILEGES;

SHOW GRANTS FOR 'vetclinic_app'@'localhost';
