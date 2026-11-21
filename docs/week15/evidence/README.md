# Week 15 (F3) Security Evidence Folder

All session cookies (`JSESSIONID`) and CSRF token values have been safely redacted before committing (`<REDACTED_SESSION_COOKIE>`, `<REDACTED_CSRF_TOKEN>`).

| File | Description |
|---|---|
| `browser-login-screen.png` | Unauthenticated vanilla JS UI displaying the Sign-In card after `GET /api/auth/me` returned `401 Unauthorized` (tabs, user chip, and protected data hidden). |
| `security-test-trace.txt` | Live 8-scenario HTTP/session/CSRF trace executed against Spring Boot + Spring Security 7.2.0 (`401` anonymous, `401` invalid password, `200` valid login + `HttpOnly; SameSite=Lax`, `200` reader GET, `403` reader mutation with valid CSRF + unchanged DB count, `403` missing CSRF, `201`/`204` manager CRUD with valid CSRF, `200` logout + `401` post-logout denial). |
| `mysql-least-privilege.sql` | Restricted `vetclinic_app` MySQL account setup (`GRANT SELECT, INSERT, UPDATE, DELETE` + `REVOKE` DDL + `SHOW GRANTS`) and `clinic_accounts` BCrypt hash prefix/length inspection query. |
