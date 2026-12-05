# WEBDEV2 Week 17 (F5) — Lecture Analysis: Deployment Topology, Schema Strategy & Release Handoff

**Course:** WEBDEV2 (Full-Stack Web Development)  
**Milestone:** F5 — Deployment, Documentation and Release  
**Branch:** `week17` (`v1.0.0-rc1`)

---

## 1. Deployment Topology & Origin / TLS / Cookie Reasoning (25 pts)

```text
  Browser Client (HTTPS / Same Origin)
         │  GET /, /css/*, /js/*, /api/*
         │  Cookie: JSESSIONID (HttpOnly, SameSite=Lax, Secure=true in prod)
         │  Header: X-CSRF-TOKEN (in-memory from GET /api/auth/csrf)
         ▼
  [Optional TLS Reverse Proxy — Nginx / Caddy / Platform Ingress]
         │  Terminates TLS; forwards X-Forwarded-Proto/Host (trusted only if configured)
         ▼
  Packaged Spring Boot Executable (target/webdev2-0.0.1-SNAPSHOT.jar, --spring.profiles.active=prod)
         │  - Serves vanilla HTML/CSS/JS static assets under the SAME origin as /api/**
         │  - CORS disabled by default in prod (app.cors.allowed-origins empty)
         │  - Enforces Spring Security 7 sessions, CSRF, RBAC, and X-Request-Id logging
         ▼  Private localhost / VPC JDBC (never public internet)
  MySQL 8+/9.x (webdev2_vetclinic) — connected as restricted user 'vetclinic_app' (DML only)
```

- **Why same-origin packaging is the strongest release choice for session auth:** Serving `static/` from Spring Boot eliminates cross-origin cookie friction (`SameSite=None` pitfalls), lets `app.cors.allowed-origins` default to empty in `application-prod.properties`, and still keeps frontend rendering and backend persistence cleanly decoupled via JSON DTOs.
- **Reverse-proxy header safety:** `server.forward-headers-strategy` defaults to `none` in `application-prod.properties` so untrusted clients cannot spoof `X-Forwarded-Proto: https` or `X-Forwarded-For`. Maintainers enable `SERVER_FORWARD_HEADERS_STRATEGY=framework` only when running behind a verified TLS reverse proxy.
- **Realistic environment constraint:** No paid cloud hosting or domain was purchased for assessment; per the handbook, we executed a clean local packaged-JAR two-instance rehearsal (including full JVM restart under `ddl-auto=validate`) with all deployment settings ready for TLS hosting.

---

## 2. Configuration & Database Release Strategy (30 pts)

1. **Separating Schema Installation from Runtime:**
   - During development (`application.properties`), Hibernate `ddl-auto=update` speeds iteration.
   - In release (`application-prod.properties`), `spring.jpa.hibernate.ddl-auto=validate` ensures the runtime **never** issues `CREATE`/`ALTER`/`DROP` statements. Instead, a DBA/maintainer runs the reviewed scripts in [`db/`](../../db/README.md) (`01_schema.sql` → `02_seed.sql` → `03_least_privilege_user.sql`) before launching the JAR.
   - Because `'vetclinic_app'@'localhost'` receives strictly `SELECT, INSERT, UPDATE, DELETE`, even a compromised application tier cannot drop tables or alter schema definitions.
2. **Secret & Account Hygiene:**
   - Zero database passwords or staff passwords exist in Git. `application.properties.example` documents every environment variable name with placeholder values.
   - `AccountProvisioningRunner` provisions initial BCrypt-hashed accounts from `APP_*` env vars only when explicitly supplied; operators unset them after initial provisioning.
3. **Minimal Safe Health Endpoint vs. Workflow Proof:**
   - `GET /api/health` executes `SELECT 1` and returns `{ "status": "UP", "database": "UP", "timestamp": "..." }` (`200`) or `503 DEGRADED` without exposing JDBC URLs, credentials, or broad Actuator endpoints.
   - Liveness/readiness confirms the process and DB pool are reachable, whereas full release readiness still requires executing the authenticated CRUD and atomic booking UAT scenarios.

---

## 3. UAT Finding & Recovery Limitations (25 pts)

- **Actual Pre-Release Finding:** Auditing `static/js/api.js` caught a subtle deployment defect where any non-`8080` host/port (including HTTPS `:443`) fell back to `http://localhost:8080`. Fixing `API_BASE` to default to `""` (same origin) except on explicit local split-dev ports (`:3000`, `:5500` on `localhost`/`127.0.0.1`) eliminated this release blocker and was locked in with `Week17ReleaseSmokeTest`.
- **Restart & Recovery Strategy:**
  - Verified full JVM stop + restart (`ddl-auto=validate`) persisted newly created `ReleasePet` (`id=6`, `age=4`), `Dr. Elena Cruz`'s decremented `remainingSlots=2`, and Appointment #2 cleanly ([`release-rehearsal-and-restart.txt`](evidence/release-rehearsal-and-restart.txt)).
  - Logical backups use `mysqldump --single-transaction` into a timestamped SQL dump and restore cleanly into a fresh database (documented in [`db/README.md`](../../db/README.md) and shared with INFOMAN1 `week17/`).
  - **Honest Recovery Limitation:** Single-node local MySQL + `mysqldump` provides point-in-backup recovery (RPO equals time since last dump), not zero-data-loss binary-log point-in-time recovery (PITR) or automated failover. Also, in-memory `HttpSession` state is cleared on JVM restart (expected and safe: users simply sign in again while all MySQL domain rows remain intact).

---

## 4. Handoff & Documentation Reasoning (20 pts)

Reproducible handoff requires three distinct audiences to succeed without guessing undocumented settings:
1. **Maintainer ([`setup.md`](setup.md)):** Prerequisites, exact SQL script order (`db/01`→`03`), env-var reference table, `.\mvnw.cmd clean verify`, `java -jar target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`, health check, and troubleshooting.
2. **Integrator ([`API.md`](../../API.md)):** Exact endpoint paths, DTO payloads, status codes (`200`/`201`/`204`/`400`/`401`/`403`/`404`/`409`/`503`), CSRF header contract, and `X-Request-Id`.
3. **End User ([`user_guide.md`](user_guide.md)):** Role differences (`STAFF_READER` vs. `CLINIC_MANAGER`), login/logout, all three workspace tabs, validation/conflict messages, and keyboard navigation.
