# Week 17 (F5) Release Evidence Folder

All session cookies (`JSESSIONID`) and CSRF tokens have been redacted (`<REDACTED_SESSION_COOKIE>`, `<REDACTED_CSRF_TOKEN>`).

| File | Description |
|---|---|
| `build-verify-output.txt` | Recorded output of `.\mvnw.cmd clean verify -B` showing `52/52` passing tests (`0` failures, `0` errors, `0` skipped) and repackaged artifact `target/webdev2-0.0.1-SNAPSHOT.jar`. |
| `release-rehearsal-and-restart.txt` | Two-instance packaged-JAR rehearsal executing all 6 release UAT scenarios, full JVM stop, restart under `--spring.jpa.hibernate.ddl-auto=validate`, and post-restart verification of `ReleasePet` (`id=6`), `Dr. Elena Cruz` (`remainingSlots=2`), and Appointment #2. |
| `release-frontend-running.png` | Desktop (`1280×900`) screenshot of the running packaged release UI (`http://localhost:8080/`). |
