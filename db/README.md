# Database Release Scripts (`db/` — Schema Revision `v1.0.0`)

Maintainer/DBA executes these scripts **in order** before starting the packaged Spring Boot release (`--spring.profiles.active=prod`, `ddl-auto=validate`):

1. `01_schema.sql` — Creates `webdev2_vetclinic` tables, foreign keys, unique constraints (`uk_vet_appointment_slot`, `uk_pet_microchip`, `uk_owners_email`, `uk_clinic_accounts_username`), and reporting view `v_clinic_pet_registry`.
2. `02_seed.sql` — Inserts idempotent fictional clinic seed records (owners, pets, veterinarians, initial appointment, treatments).
3. `03_least_privilege_user.sql` — Provisions the restricted `'vetclinic_app'@'localhost'` runtime user with strictly `SELECT, INSERT, UPDATE, DELETE` (no `ALTER`/`DROP`/`CREATE`).

## Backup & Restore Rehearsal Commands (Shared with INFOMAN1 `week17/`)

```powershell
# Logical backup (single transaction for InnoDB consistency)
mysqldump -u root -p -P 3307 --single-transaction --routines --triggers webdev2_vetclinic > webdev2_vetclinic_backup.sql

# Clean restore into a fresh disposable rehearsal database
mysql -u root -p -P 3307 -e "CREATE DATABASE IF NOT EXISTS webdev2_vetclinic_restore;"
mysql -u root -p -P 3307 webdev2_vetclinic_restore < webdev2_vetclinic_backup.sql
```
