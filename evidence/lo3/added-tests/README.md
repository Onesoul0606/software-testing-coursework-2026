# Observations from the tests added on 22 November 2026

- **Date:** 22 November 2026, local runs at commit 8406866.
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper.
- **Files:**
  - `independentCrudModelCoversRemainingNoFlyAndBoundedTransitions.json`: every command, the model before and after, the response and the whole-state check for the second CRUD trace (transitions M10, M12, M13 and M15).
  - `editor-everyEditorFailureClassHasItsStatusEnvelopeAndNoRawExceptionDetail.json`: status and body for failure classes E1-E9 of R7.
  - `planner-everyPlannerFailureClassHasItsStatusFormatAndNoRawExceptionDetail.json`: status and body for failure classes E10-E12 of R7.
  - `java-test-results.txt`: the result lines of the full `clean verify` runs of both services (34 and 21 tests, no failures, errors or skips).
- **Commands** for the three JSON files, from the repository root, where `<dir>` is an empty folder:

      .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode "-Dtest=CourseworkTechniqueTests,ErrorCatalogueTests" "-Dst.technique.evidence.dir=<dir>" test
      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode "-Dtest=ErrorCatalogueTests" "-Dst.technique.evidence.dir=<dir>" test

  The tests write these files themselves when the property is set. The same editor run also rewrites the two October observation files; those copies were not kept, and the originals under [technique-observations](../technique-observations/area-editor-service/) are unchanged.
- **Command** for `java-test-results.txt`: `mvnw.cmd -f <service>/pom.xml --batch-mode clean verify -DfailIfNoTests=true` for each service; the file keeps only the `Tests run` and `BUILD` lines.

**Commit identifiers.** The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, so the commits named here have new identifiers with identical content: 7f94c1c is now 8406866. No data file was changed; `java-test-results.txt` keeps the earlier identifier in its header lines.

Moved on 23 Nov 2026 from `evidence/coursework/lo3-additions-2026-11-22/`; content unchanged.
