# Review finding F5: before and after the fix, 22 November 2026

These two files are extracts of Maven output for [ReviewFindingTests](../../../drone-service/src/test/java/ilp/ilp_submission_2/service/ReviewFindingTests.java). The finding itself is entry F5 in the [review findings log](../../../docs/coursework/REVIEW_FINDINGS.md).

- **Date:** 22 November 2026, local runs.
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper.
- `f5-before-fix.txt`: commit 53092d1, which adds the test without the fix.

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Dtest=ReviewFindingTests test

  One of the two methods ends in `IllegalArgumentException: Invalid input`; the control method passes. The extract keeps the result lines, the exception and the application stack frames, with duplicate lines removed.
- `f5-after-fix.txt`: commit 7f94c1c, which contains the fix.

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

  Both methods pass within the full drone-service run of 34 tests.

The full Maven logs are not kept because they contain local paths; the commands above reproduce them at the named commits.
