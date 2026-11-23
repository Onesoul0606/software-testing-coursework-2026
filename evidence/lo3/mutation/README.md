# Mutation results

PIT's `mutations.csv` for each service, before (commit 8683727) and after (commit 450d9f8) six test methods were written in response to surviving mutants. Each row is one mutant: source file, class, mutator, method, line, status and the killing test. "Detected" in LO3.md counts killed and timed-out mutants. The mutation score is detected divided by all mutants, and test strength is detected divided by the mutants that some test executes.

Produced locally on 22 November 2026 with the `mutation` Maven profile (pitest-maven 1.30.2, pitest-junit5-plugin 1.2.3, default mutators) on the eight in-scope classes, using only the JUnit tests of each service (Windows 11, 16 logical CPUs, OpenJDK 21.0.4, Maven 3.9.11):

    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage
    .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage

PIT generated 183 editor mutants in the first run and 175 in the second although the production code was the same. I did not establish why, so the two editor scores are not computed over an identical set. The scores and the survivors I read are in LO3.md (Mutation testing). The HTML report is not kept.
