# Structural coverage after all 22 November additions

Third JaCoCo measurement of the Java tests, taken after the scenario tests and the tests written from surviving mutants. The earlier snapshots of the same day are the [baseline](../baseline/) and the [first set of additions](../after-additions/).

- **Date:** 22 November 2026 (local run).
- **Commit:** 450d9f8.
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper, JaCoCo 0.8.13.
- **Commands**, from the repository root:

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true
      .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

- **Result of the runs:** 37 drone-service tests and 26 area-editor-service tests, no failures, errors or skips.
- **Files:** unmodified copies of each service's `target/site/jacoco/jacoco.csv`.

Only code executed inside the Maven test JVM is counted; the HTTP suites are not included.

| Scope | Line | Branch |
| --- | --- | --- |
| drone-service (all classes) | 706/1128 (62.6%) | 340/791 (43.0%) |
| area-editor-service (all classes) | 264/277 (95.3%) | 145/174 (83.3%) |
| `PathPlanningService` | 281/343 (81.9%) | 157/252 (62.3%) |
| `GeometryService` | 57/64 (89.1%) | 56/80 (70.0%) |
| `AreaNormalizer` | 51/51 (100.0%) | 79/102 (77.5%) |
| `EditorAreaAdapter` | 12/12 (100.0%) | 15/22 (68.2%) |
| `RestrictedAreaProvider` | 18/18 (100.0%) | 14/14 (100.0%) |
| `ValidationService` | 56/57 (98.2%) | 103/126 (81.7%) |
| `AreaService` | 53/53 (100.0%) | 26/30 (86.7%) |
| `AreaController` | 34/35 (97.1%) | 12/14 (85.7%) |

Moved on 23 Nov 2026 from `evidence/coursework/lo34-coverage-2026-11-22-final/`; content unchanged.
