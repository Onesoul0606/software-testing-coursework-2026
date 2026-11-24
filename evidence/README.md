# Evidence

Recorded results that the documents in `docs/` refer to. A record is filed under the learning outcome it mainly supports. File names are as the tools and tests wrote them, and many are the name of the test method that produced the record.

- `lo2/instrumentation-observations/`: four JSON records of what the interceptor and the spies saw. LO2 (2.3, 2.4). Written by `CourseworkInstrumentationTests` when `st.evidence.dir` is set. Date not recorded.
- `lo3/http-observations/`: one JSON record for each of the eleven October coursework HTTP tests. LO2 (2.3, 2.4) and LO3 (3.3). Written by `tests/integration/test_coursework_routes.py`. 27 October 2026 according to a `createdAt` value in the data; no run timestamp was recorded.
- `lo3/junit-reports/`: nine Surefire XML reports with 47 test cases. LO3 (3.3). Written by `mvnw clean verify`. 27 October 2026 according to the log timestamps inside the reports.
- `lo3/technique-observations/`: boundary inputs, the 29 source frames and the first CRUD trace. LO3 (3.2). Written by `CourseworkTechniqueTests` when `st.technique.evidence.dir` is set. 27 October 2026 for the editor files; not recorded for the drone-service file.
- `lo3/provider-bytecode/`: the `javap` disassembly of `RestrictedAreaProvider` behind the 14 static directions. LO3 (3.2). Date and command line not recorded.
- `lo3/added-tests/`: the second CRUD trace, the twelve failure-class responses and the result lines of the Java runs. LO3 (3.3). Written by the tests at commit 8406866. 22 November 2026.
- `lo3/route-scenarios-and-fault-cells/`: records of the eight new coursework HTTP tests and of `FailedReturnTests`. LO3 (3.3). Run at commit 6a215f6. 22 November 2026.
- `lo3/coverage/baseline/`, `lo3/coverage/after-additions/`, `lo3/coverage/final/`: the JaCoCo `jacoco.csv` of both services at commits fc6eb6d, 8406866 and 450d9f8. LO3 (3.2, 3.4) and LO4 (4.3). Written by `mvnw clean verify`. 22 November 2026.
- `lo3/mutation/`: PIT's `mutations.csv` of both services before (commit 8683727) and after (commit 450d9f8) six added test methods. LO3 (3.2, 3.4). Written by the `mutation` Maven profile. 22 November 2026. A fifth file, `area-editor-service-mutations-before-clean-rerun.csv`, is the first editor run repeated at commit 8683727 from a clean build on 23 November 2026 (175 mutants). The 22 November file of that run (183 mutants) is kept unchanged, and the Software Testing LO3 document (3.4) explains why its figures are no longer used.
- `lo4/response-time/`: every measured latency and the summary of the R6 measurement. LO4 (4.3). Written by `tests/performance/measure_response_time.py` at commit 523868b. 22 November 2026.
- `lo4/response-time-repeat/`: three further runs of the same script, `run-1` to `run-3`, each with its `summary.json` and `raw-latencies.csv`. LO4 (4.3). Run one after another with the default settings at commit 901f994; the client used Python 3.11.9, where the 22 November run used 3.13.5. 23 November 2026.
- `lo5/review-checklist/`: the eight review criteria. LO5 (5.1). Written by hand; its `defined_utc` field reads 30 October 2026.
- `lo5/review-f5-fix/`: Maven output of `ReviewFindingTests` before the fix (commit 6950c16) and after it (commit 8406866). LO5 (5.1). 22 November 2026.
- `lo5/ci-before/`: the GitHub Actions workflow as I inherited it. LO5 (5.2). A copy of the file; date not recorded.
- `lo5/failure-propagation/`: thirteen controlled failure cases and one passing control of `tests/ci/run_suite.py` with their exit codes, and the script that ran them. LO5 (5.3). 30 October 2026 according to the run folder name in the data.
- `lo5/pipeline-replays/`: three local replays of the workflow's shell blocks. LO3 (3.3) and LO5 (5.4). Run through Git Bash on Windows. 30 October 2026.
- `lo5/hosted-run-41258347505/`: eight files copied unchanged from the artifact of GitHub Actions run 41258347505, which checked out commit 9abc9a4. LO5 (5.4). 1 November 2026.
- `lo5/hosted-run-45504897052/`: the passing GitHub Actions run 45504897052 of all 101 test methods at commit 0dc36d2, with the `gh run view` output, the run metadata, the complete job log and the same eight artifact files, all unchanged. LO5 (5.4). 24 November 2026.
- `lo5/hosted-run-45505517018/`: the deliberately failing control run 45505517018 at commit 06f018f, with the `gh run view` output, the run metadata, the complete job log, three artifact files and the message and diff of the control commit, which was on a branch that was deleted after the run and never merged. LO5 (5.4). 24 November 2026.

Sub-criteria 1.4, 2.2 and 4.4 are analysis in the LO notes and have no result files.

Some raw records contain old paths or old commit identifiers. They were left as they are.

- `lo3/junit-reports/`: the XML contains local paths of the earlier working copy, for example `...\ilp-software-testing\.build\...\lo23-rerun-observations`. One value, the local library search path, was replaced by an omission notice before the first commit.
- `lo5/failure-propagation/` and `lo5/pipeline-replays/`: the JSON contains local paths of that working copy, including `.build\lo53\` and `.build\lo54\`. The gate summaries record HEAD 8f10455 of that working copy, a commit that is not in this repository.
- `lo3/added-tests/java-test-results.txt`, `lo5/review-f5-fix/` and `lo4/response-time/summary.json`: the files show commit identifiers from before the commit messages of this branch were rewritten on 22 November 2026. 7f94c1c is now 8406866, 53092d1 is now 6950c16 and 4e06602 is now 523868b. No file changed in that rewrite.

The October and 1 November records have the same content as at commit 0dd2288. The folders were renamed on 23 November 2026 without changing any file. The two records added on 23 November are new files; no earlier file was changed.
