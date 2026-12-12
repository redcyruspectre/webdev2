# Week 18 (`finals`) Evidence Folder

All session cookies (`JSESSIONID`) are redacted (`<REDACTED_SESSION_COOKIE>`).

| File | Description |
|---|---|
| `final-verify-output.txt` | Full Surefire & Maven repackage output of `.\mvnw.cmd clean verify -B` on `finals` (`Tests run: 52, Failures: 0, Errors: 0, Skipped: 0`). |
| `final-release-smoke.txt` | Live packaged-JAR smoke check (`GET /api/health` → `200 UP`, anonymous `GET /api/pets` → `401 Unauthorized` + `X-Request-Id`). |
| `final-frontend-login.png` | Desktop (`1280×900`) screenshot of the running `finals` release frontend (`v1.0.0`). |

Cumulative milestone evidence remains intact in `docs/week13/` through `docs/week17/`.
