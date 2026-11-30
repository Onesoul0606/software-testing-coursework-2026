# Evidence

Recorded results that the documents in `docs/` refer to. A record is filed under the learning outcome it mainly supports. File names are as the tools and tests wrote them, and many are the name of the test method that produced the record.

- `lo2/instrumentation-observations/`: four JSON records of what the interceptor and the spies saw. LO2 (2.3, 2.4). Written by `CourseworkInstrumentationTests` when `st.evidence.dir` is set.
- `lo3/http-observations/`: one JSON record for each of eleven coursework HTTP tests. LO3 (3.3). Written by `tests/integration/test_coursework_routes.py`.
- `lo3/junit-reports/`: Surefire XML reports of the Java regression tests. LO2 (2.3) and LO3 (3.3). Written by `mvnw clean verify`.
- `lo3/technique-observations/`: boundary inputs, the 29 source frames and the first CRUD trace. LO3 (3.3). Written by `CourseworkTechniqueTests` when `st.technique.evidence.dir` is set.
- `lo3/provider-bytecode/`: the `javap` disassembly of `RestrictedAreaProvider` behind the 14 static directions. LO3 (3.2).
- `lo3/added-tests/`: the second CRUD trace, the twelve failure-class responses and the result lines of the Java runs. LO3 (3.3).
- `lo3/route-scenarios-and-fault-cells/`: records of eight coursework HTTP tests and of `FailedReturnTests`. LO3 (3.3).
- `lo3/coverage/final/`: the JaCoCo `jacoco.csv` of both services. LO3 (3.4) and LO4 (4.3). Written by `mvnw clean verify`.
- `lo3/mutation/`: PIT's `mutations.csv` of both services. LO3 (3.4). Written by the `mutation` Maven profile.
- `lo4/response-time/`: every measured latency and the summary of the R6 measurement. LO4 (4.3). Written by `tests/performance/measure_response_time.py`.
- `lo4/response-time-repeat/`: three further runs of the same script, `run-1` to `run-3`, each with its `summary.json` and `raw-latencies.csv`. LO4 (4.3).
- `lo5/review-checklist/`: the eight review criteria. LO5 (5.1). Written by hand.
- `lo5/review-f5-fix/`: Maven output of `ReviewFindingTests` before the fix (commit 6950c16) and after it (commit 8406866). LO5 (5.1).
- `lo5/failure-propagation/`: thirteen controlled failure cases and one passing control of `tests/ci/run_suite.py` with their exit codes, and the script that ran them. LO5 (5.3).
- `lo5/hosted-run-45504897052/`: the passing GitHub Actions run 45504897052 of all 101 test methods, with the `gh run view` output, the run metadata, the complete job log and eight artifact files. LO5 (5.2, 5.4).
- `lo5/hosted-run-45505517018/`: the deliberately failing control run 45505517018, with the `gh run view` output, the run metadata, the complete job log, three artifact files and the message and diff of the control commit. LO5 (5.4).

Sub-criteria 1.4, 2.2 and 4.4 are analysis in the LO documents and have no result files.

Some raw records contain local paths or commit identifiers of the environment where they were produced. The records are kept unchanged.
