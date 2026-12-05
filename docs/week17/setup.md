# WEBDEV2 Week 17 (F5) — Maintainer Setup & Deployment Guide

**Application:** Veterinary Clinic Registry (`com.redcy:webdev2`)  
**Release Branch:** `week17` (`v1.0.0-rc1`)  
**Packaged Executable Artifact:** `target/webdev2-0.0.1-SNAPSHOT.jar`

---

## 1. Prerequisites

| Requirement | Minimum Version | Verification Command |
|---|---|---|
| Java JDK | JDK 17+ (verified on JDK `25.0.1` targeting `--release 17`) | `java -version` |
| Maven Wrapper | Included in repository (`./mvnw` / `.\mvnw.cmd`) | `.\mvnw.cmd -v` |
| MySQL Server | MySQL 8.0+ / 9.x (InnoDB) | `mysql --version` |
| Git | Any modern Git client | `git --version` |

---

## 2. Schema Ownership & Database Installation Order (DBA / Maintainer Step)

**Important:** The runtime application user (`vetclinic_app`) has **no** `CREATE`, `ALTER`, or `DROP` privileges. The maintainer installs database objects **before** launching the release profile (`ddl-auto=validate`).

Execute the scripts in [`db/`](../../db/README.md) in exact numeric order as a MySQL DBA/admin user:

```powershell
# 1. Create schema, tables, foreign keys, unique constraints, and v_clinic_pet_registry view
mysql -u root -p -P 3307 < db\01_schema.sql

# 2. Load idempotent fictional clinic seed records (owners, pets, veterinarians, treatments)
mysql -u root -p -P 3307 < db\02_seed.sql

# 3. Edit the placeholder password in a local copy or SQL session, then create restricted app user:
#    CREATE USER 'vetclinic_app'@'localhost' IDENTIFIED BY '<strong-password>';
#    GRANT SELECT, INSERT, UPDATE, DELETE ON webdev2_vetclinic.* TO 'vetclinic_app'@'localhost';
mysql -u root -p -P 3307 < db\03_least_privilege_user.sql
```

Confirm grants: `SHOW GRANTS FOR 'vetclinic_app'@'localhost';` must list only `SELECT, INSERT, UPDATE, DELETE` on `webdev2_vetclinic.*`.

---

## 3. Environment Configuration (Zero Committed Secrets)

See [`src/main/resources/application.properties.example`](../../src/main/resources/application.properties.example) and [`src/main/resources/application-prod.properties`](../../src/main/resources/application-prod.properties). Set all secrets via environment variables or your host secret manager:

| Variable | Required in Release (`prod`) | Default | Purpose |
|---|---|---|---|
| `SERVER_PORT` | No | `8080` | HTTP listen port |
| `MYSQL_HOST` | No | `localhost` | MySQL hostname (keep private — never expose MySQL publicly) |
| `MYSQL_PORT` | No | `3307` | MySQL port |
| `MYSQL_DB` | No | `webdev2_vetclinic` | Target database schema |
| `MYSQL_USER` | Yes | `vetclinic_app` | Restricted non-root MySQL runtime user |
| `MYSQL_PASSWORD` | **Yes** | *(empty)* | Password for `vetclinic_app` |
| `MYSQL_USE_SSL` | Recommended (`true` on remote DB) | `false` | TLS for JDBC connection |
| `SESSION_COOKIE_SECURE` | Yes (`true` behind HTTPS) | `true` (`prod`) / `false` (dev) | Sets `Secure` flag on `JSESSIONID` cookie |
| `SERVER_FORWARD_HEADERS_STRATEGY` | Only behind trusted TLS proxy | `none` | Set `framework` only when a trusted reverse proxy terminates HTTPS |
| `APP_CORS_ALLOWED_ORIGINS` | Only if split-origin | *(empty in `prod`)* | Leave empty for same-origin release; set exact `https://...` origin if split |
| `APP_MANAGER_USERNAME` / `APP_MANAGER_PASSWORD` | Initial provisioning only | *(empty)* | Provisions/updates BCrypt-hashed `CLINIC_MANAGER` account on startup |
| `APP_READER_USERNAME` / `APP_READER_PASSWORD` | Initial provisioning only | *(empty)* | Provisions/updates BCrypt-hashed `STAFF_READER` account on startup |

---

## 4. Clean Build & Packaged Release Startup

```powershell
# 1. Clean clone / checkout of release branch
git clone https://github.com/redcyruspectre/webdev2.git
cd webdev2
git switch week17

# 2. Clean build + run all 52 automated tests + package executable JAR
.\mvnw.cmd clean verify
# Artifact generated: target\webdev2-0.0.1-SNAPSHOT.jar

# 3. Export runtime & initial provisioning environment variables (PowerShell)
$env:MYSQL_HOST = "localhost"
$env:MYSQL_PORT = "3307"
$env:MYSQL_DB = "webdev2_vetclinic"
$env:MYSQL_USER = "vetclinic_app"
$env:MYSQL_PASSWORD = "<strong-vetclinic_app-password>"
$env:SESSION_COOKIE_SECURE = "false"   # Set "true" when deployed behind HTTPS/TLS
$env:APP_MANAGER_USERNAME = "clinic_mgr"
$env:APP_MANAGER_PASSWORD = "<strong-manager-password>"
$env:APP_READER_USERNAME = "clinic_reader"
$env:APP_READER_PASSWORD = "<strong-reader-password>"

# 4. Run the packaged executable with the release profile (ddl-auto=validate)
java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

*(Once initial accounts are provisioned in `clinic_accounts`, unset `APP_*_PASSWORD` on subsequent restarts so no plaintext passwords remain in shell history or process environments.)*

### Optional Offline Local Rehearsal (File-Backed H2 MySQL Mode)
```powershell
java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2 --spring.datasource.url="jdbc:h2:file:./local_rehearsal_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE" --spring.jpa.hibernate.ddl-auto=update
```

---

## 5. Smoke Verification & Troubleshooting

1. **Liveness + DB Readiness Check:**
   ```powershell
   curl.exe -s http://localhost:8080/api/health
   # Expected 200 OK: {"database":"UP","status":"UP","timestamp":"..."}
   ```
   *(Note: `/api/health` proves startup + `SELECT 1`, NOT workflow correctness — always run login, CRUD, and booking checks per [`docs/week17/uat.md`](uat.md).)*
2. **Troubleshooting:**
   - **`SchemaManagementException` on startup in `prod`:** Run `db/01_schema.sql` first; `prod` uses `ddl-auto=validate` intentionally.
   - **`Access denied for user 'vetclinic_app'`:** Confirm `MYSQL_PASSWORD` matches the password created in `db/03_least_privilege_user.sql`.
   - **Login works via `curl` but browser stays logged out on local HTTP:** Verify `SESSION_COOKIE_SECURE=false` when testing on `http://localhost:8080` (browsers refuse to send `Secure` cookies over plain HTTP).
   - **`403 CSRF token missing or invalid`:** Fetch a fresh token from `GET /api/auth/csrf` and send it in the `X-CSRF-TOKEN` header after login/logout.
