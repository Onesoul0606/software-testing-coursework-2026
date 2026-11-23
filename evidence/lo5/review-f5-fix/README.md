# Review finding F5: output before and after the fix

Two extracts of Maven output for `ReviewFindingTests` in the drone service, from local runs on 22 November 2026 (Windows 11, OpenJDK 21.0.4, Maven 3.9.11). `f5-before-fix.txt` is from commit 6950c16, which adds the test without the fix: one of the two methods ends in `IllegalArgumentException: Invalid input` and the control method passes. `f5-after-fix.txt` is from commit 8406866, which contains the fix: both methods pass within the full drone-service run of 34 tests.

    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Dtest=ReviewFindingTests test
    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true

The extracts keep the result lines, the exception and the application stack frames, with duplicate lines removed. The full Maven logs are not kept because they contain local paths.

The header lines of the two files show commit identifiers from before the commit messages of this branch were rewritten on 22 November 2026: 53092d1 is now 6950c16 and 7f94c1c is now 8406866. No file changed in that rewrite.
