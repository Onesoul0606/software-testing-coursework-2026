# Review finding F5: before and after the fix, 22 November 2026

These two files are extracts of Maven output for [ReviewFindingTests](../../../drone-service/src/test/java/ilp/ilp_submission_2/service/ReviewFindingTests.java). The finding itself is entry F5 in the [review findings log](../../../docs/coursework/REVIEW_FINDINGS.md).

- **Date:** 22 November 2026, local runs.
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper.
- `f5-before-fix.txt`: commit 6950c16, which adds the test without the fix.

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Dtest=ReviewFindingTests test

  One of the two methods ends in `IllegalArgumentException: Invalid input`; the control method passes. The extract keeps the result lines, the exception and the application stack frames, with duplicate lines removed.
- `f5-after-fix.txt`: commit 8406866, which contains the fix.

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

  Both methods pass within the full drone-service run of 34 tests.

The full Maven logs are not kept because they contain local paths; the commands above reproduce them at the named commits.

**Commit identifiers.** The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, so the commits named here have new identifiers with identical content: 53092d1 is now 6950c16, 7f94c1c is now 8406866. No data file was changed; the two `.txt` files keep the earlier identifiers in their header lines.

Moved on 23 Nov 2026 from `evidence/coursework/lo51-review-2026-11-22/`; content unchanged.
