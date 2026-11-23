# Structural coverage after the 22 November additions

Second JaCoCo measurement of the Java tests, taken after the tests and the fix added on 22 November 2026. Compare it with the [baseline](../baseline/README.md) of the same day.

- **Date:** 22 November 2026 (local run).
- **Commit:** 8406866.
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper, JaCoCo 0.8.13.
- **Commands**, from the repository root:

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true
      .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

- **Result of the runs:** 34 drone-service tests and 21 area-editor-service tests, no failures, errors or skips.
- **Files:** unmodified copies of each service's `target/site/jacoco/jacoco.csv`.

As in the baseline, only code executed inside the Maven test JVM is counted; the HTTP suites are not included.

| Scope | Line | Branch |
| --- | --- | --- |
| drone-service (all classes) | 704/1128 (62.4%) | 336/791 (42.5%) |
| area-editor-service (all classes) | 261/277 (94.2%) | 118/174 (67.8%) |
| `PathPlanningService` | 279/343 (81.3%) | 154/252 (61.1%) |
| `DroneController` | 16/58 (27.6%) | 9/52 (17.3%) |

The new tests moved the figures very little. The CRUD and failure-class tests exercise editor branches that the October tests had already executed, so the editor figures are unchanged.

**Commit identifiers.** The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, so the commits named here have new identifiers with identical content: 7f94c1c is now 8406866. No data file in this folder was changed.

Moved on 23 Nov 2026 from `evidence/coursework/lo34-coverage-2026-11-22-after-additions/`; content unchanged.
