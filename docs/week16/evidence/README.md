# Week 16 (F4) Evidence Folder

All session cookies (`JSESSIONID`) and CSRF tokens have been redacted (`<REDACTED_SESSION_COOKIE>`, `<REDACTED_CSRF_TOKEN>`).

| File | Description |
|---|---|
| `maven-test-summary.txt` | Exact Surefire execution output of `.\mvnw.cmd clean package -B` (`Tests run: 50, Failures: 0, Errors: 0, Skipped: 0`). |
| `uat-end-to-end-trace.txt` | Live redacted UAT capture covering all 8 acceptance flows (`UAT-1` through `UAT-8`), `X-Request-Id` header propagation, and Defect #1 invalid-sort `400` retest. |
| `browser-desktop-login.png` | Desktop (`1280×900`) rendered verification of the authenticated-gated Sign-In UI. |
| `browser-mobile-390x844.png` | Small mobile viewport (`390×844` at 1× scale) responsive layout verification with zero horizontal overflow. |
| `mysql-transaction-verification.sql` | Dedicated disposable MySQL (`webdev2_vetclinic_test`) commit and post-write rollback verification script with target database safety check. |
