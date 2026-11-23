# JUnit reports of the October Java campaign

- **Shows:** the nine Surefire XML reports of the final October Java runs, 47 test cases with no failure, error or skip: four reports in `area-editor-service/` (17 cases) and five in `drone-service/` (30 cases). The yield of 0/47 is counted from these.
- **Cited by:** sub-criterion 3.3 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md)). The yield in [LO3](../../../docs/coursework/LO3.md#failure-interpretation-and-yield) counts its 47 methods from these reports.
- **Produced by:** Maven Surefire during `mvnw clean verify` of each service. The reports of the two context-load classes are not included.
- **Date:** 27 October 2026 according to the application log timestamps inside the reports' `system-out` (2026-10-27T17:55). The reports have no suite-level or test-case timestamp attribute.
- **Commit:** not recorded; the runs predate this repository's history. The files entered it with the first commit, 9abc9a4.
- **Old paths in the data:** the reports still contain local paths of the earlier working copy (for example `...\ilp-software-testing\.build\...\lo23-rerun-observations`). They were not edited. The only edit ever made to these copies, before the first commit, replaced the local library-search-path value by an omission notice ([README](../../../README.md#recorded-results)).

Moved on 23 Nov 2026 from `evidence/coursework/lo31/final-surefire/`; content unchanged.
