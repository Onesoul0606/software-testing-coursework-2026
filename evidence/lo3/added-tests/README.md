# Records of the first tests added on 22 November 2026

Three JSON records and one text file from local runs at commit 8406866 (Windows 11, OpenJDK 21.0.4, Maven 3.9.11):

- `independentCrudModelCoversRemainingNoFlyAndBoundedTransitions.json`: every command, the model before and after, the response and the whole-state check of the second CRUD trace (transitions M10, M12, M13 and M15).
- `editor-everyEditorFailureClassHasItsStatusEnvelopeAndNoRawExceptionDetail.json` and `planner-everyPlannerFailureClassHasItsStatusFormatAndNoRawExceptionDetail.json`: status and body for failure classes E1-E9 and E10-E12 of R7.
- `java-test-results.txt`: the `Tests run` and `BUILD` lines of the full `clean verify` runs of both services (34 and 21 tests, no failures, errors or skips).

The tests write the JSON files themselves when the property is set, where `<dir>` is an empty folder:

    .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode "-Dtest=CourseworkTechniqueTests,ErrorCatalogueTests" "-Dst.technique.evidence.dir=<dir>" test
    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode "-Dtest=ErrorCatalogueTests" "-Dst.technique.evidence.dir=<dir>" test

The same editor run also rewrites the two October observation files. Those copies were not kept, and the originals in `../technique-observations/area-editor-service/` are unchanged.

`java-test-results.txt` shows an older commit identifier, 7f94c1c, in its header lines. The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, and that commit is now 8406866.
