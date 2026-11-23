# Evidence

Recorded results that the notes in `docs/coursework/` refer to. A record is filed under the learning outcome it mainly supports. Each folder has a short README saying what it holds, how it was produced and when.

- `lo2/instrumentation-observations/`: what the interceptor and the spies recorded. Supports LO2 (2.3, 2.4).
- `lo3/http-observations/`: records of the eleven October coursework HTTP tests. LO2 (2.3, 2.4) and LO3 (3.3).
- `lo3/junit-reports/`: Surefire reports of the October Java campaign, 47 test cases. LO3 (3.3).
- `lo3/technique-observations/`: boundary inputs, source frames and the first CRUD trace. LO3 (3.2).
- `lo3/provider-bytecode/`: the disassembly behind the 14 static directions. LO3 (3.2).
- `lo3/added-tests/`: the second CRUD trace and the twelve failure-class responses of 22 November. LO3 (3.3).
- `lo3/route-scenarios-and-fault-cells/`: records of the five route scenarios and three fault cells added on 22 November. LO3 (3.3).
- `lo3/coverage/baseline/`, `lo3/coverage/after-additions/`, `lo3/coverage/final/`: the three JaCoCo snapshots of 22 November. LO3 (3.2, 3.4) and LO4 (4.3).
- `lo3/mutation/`: PIT mutant lists before and after the added tests. LO3 (3.2, 3.4).
- `lo4/response-time/`: the latencies and summary of the R6 measurement. LO4 (4.3).
- `lo5/review-checklist/`: the eight review criteria. LO5 (5.1).
- `lo5/review-f5-fix/`: test output before and after the fix of finding F5. LO5 (5.1).
- `lo5/ci-before/`: the workflow as I inherited it. LO5 (5.2).
- `lo5/failure-propagation/`: fourteen controlled failures of the test runner. LO5 (5.3).
- `lo5/pipeline-replays/`: local replays of the pipeline from 30 October. LO3 (3.3) and LO5 (5.4).
- `lo5/hosted-run-41258347505/`: records copied from the hosted run of 1 November. LO5 (5.4).

Sub-criteria 1.4, 2.2 and 4.4 are analysis in the LO notes and have no result files.

File names are as the tools and tests wrote them. Many are the name of the test method that produced the record.

The October and 1 November records have the same content as at commit 0dd2288, and no earlier record was changed when the 22 November records were added. The folders were renamed on 23 November 2026 without changing any file. Some records contain local paths of the machine and working copy they were produced on, including earlier folder names such as `.build\lo53`. They were left as they are.
