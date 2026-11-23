# Structural coverage baseline, 22 November 2026

This folder holds the first JaCoCo measurement of the Java tests. It is the initial measurement that the branch-coverage target in [LO4](../../../../docs/coursework/LO4.md#structural-coverage-target) was set against.

- **Date:** 22 November 2026 (local run, Europe/London).
- **Commit:** fc6eb6d (JaCoCo added to both `pom.xml` files; no test or production code changed since 0dd2288).
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper, JaCoCo 0.8.13.
- **Commands**, from the repository root:

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true
      .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

- **Result of the runs:** 31 drone-service tests and 18 area-editor-service tests, no failures, errors or skips.
- **Files:** `drone-service-jacoco.csv` and `area-editor-service-jacoco.csv` are unmodified copies of `target/site/jacoco/jacoco.csv`. Each row is one class with missed and covered instruction, branch, line, complexity and method counts. The generated HTML report is not kept; the commands above recreate it.

## Scope of the figures

Only code executed inside the Maven test JVM is counted. The Python HTTP suites start the two services as separate processes without the JaCoCo agent, so nothing they execute appears here. A class with low coverage in these files may still be exercised by those suites.

| Scope | Line | Branch |
| --- | --- | --- |
| drone-service (all classes) | 687/1124 (61.1%) | 319/777 (41.1%) |
| area-editor-service (all classes) | 261/277 (94.2%) | 118/174 (67.8%) |

**Commit identifiers.** The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, so the commits named here have new identifiers with identical content: 286817d is now fc6eb6d. No data file in this folder was changed.

Moved on 23 Nov 2026 from `evidence/coursework/lo34-coverage-2026-11-22-baseline/`; content unchanged.
