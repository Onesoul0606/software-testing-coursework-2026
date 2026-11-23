# JUnit reports (October)

The nine Surefire XML reports of the final October Java runs, written by `mvnw clean verify`: 47 test cases with no failure, error or skip, four reports for the editor (17 cases) and five for the drone service (30 cases). The reports of the two context-load classes are not included. The 0/47 yield in LO3.md is counted from these reports.

The application log lines inside `system-out` are dated 2026-10-27T17:55. The reports have no suite-level or test-case timestamp attribute, and the commit is not recorded. The files came in with the first commit, 9abc9a4.

The XML still contains local paths of the earlier working copy, for example `...\ilp-software-testing\.build\...\lo23-rerun-observations`. One value, the local library search path, was replaced by an omission notice before the first commit. Test-case names, outcomes, durations and the log timestamps are unchanged.
