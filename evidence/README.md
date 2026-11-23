# Evidence

This folder holds the recorded results that the coursework documents cite. [docs/coursework/EVIDENCE.md](../docs/coursework/EVIDENCE.md) is the index from each portfolio sub-criterion to the files here.

## Layout

    evidence/
      lo2/
        instrumentation-observations/     records written by the instrumentation tests
      lo3/
        http-observations/                records of the October coursework HTTP methods
        junit-reports/                    Surefire reports of the October Java campaign
        technique-observations/           inputs and results of the technique tests, per service
        provider-bytecode/                disassembly used for the static structural criterion
        added-tests/                      records of the first tests added on 22 November
        route-scenarios-and-fault-cells/  records of the scenarios and fault cells added on 22 November
        coverage/
          baseline/                       JaCoCo figures before any test was added
          after-additions/                JaCoCo figures after the first additions
          final/                          JaCoCo figures after all additions
        mutation/                         PIT mutant lists before and after the added tests
      lo4/
        response-time/                    R6 latencies and summary
      lo5/
        review-checklist/                 criteria used for the code inspection
        review-f5-fix/                    output before and after the fix of finding F5
        ci-before/                        the pipeline as inherited
        failure-propagation/              controlled failures of the test runner
        pipeline-replays/                 local replays of the pipeline
        hosted-run-41258347505/           records copied from the first hosted run

## Naming

- The first level is the learning outcome whose sub-criterion a record primarily supports. A record that supports others as well is listed under each of them in EVIDENCE.md, not copied.
- Folder names are lower case, joined by hyphens, and say what the folder contains. Dates are given in each folder's README, not in its name.
- File names are kept as the tools and tests wrote them; many are the name of the test method that produced the record.
- Every folder listed above has a README that says what it shows, which sub-criteria cite it, how and when it was produced and at which commit. Sub-folders inside one of them are described in that README.

## Folders

| Folder | Date of the records | Sub-criteria (as indexed in EVIDENCE.md) |
| --- | --- | --- |
| [lo2/instrumentation-observations](lo2/instrumentation-observations/) | Not recorded | 2.3, 2.4 |
| [lo3/http-observations](lo3/http-observations/) | 27 October 2026 (timestamps in the data) | 2.3, 2.4, 3.3 |
| [lo3/junit-reports](lo3/junit-reports/) | 27 October 2026 (log timestamps in the reports) | 3.3 |
| [lo3/technique-observations](lo3/technique-observations/) | 27 October 2026 for the editor files; not recorded for the drone-service file | 3.2 |
| [lo3/provider-bytecode](lo3/provider-bytecode/) | Not recorded | 3.2 |
| [lo3/added-tests](lo3/added-tests/) | 22 November 2026 | 3.3 |
| [lo3/route-scenarios-and-fault-cells](lo3/route-scenarios-and-fault-cells/) | 22 November 2026 | 3.3 |
| [lo3/coverage/baseline](lo3/coverage/baseline/) | 22 November 2026 | 3.2, 4.3 |
| [lo3/coverage/after-additions](lo3/coverage/after-additions/) | 22 November 2026 | 3.4, 4.3 |
| [lo3/coverage/final](lo3/coverage/final/) | 22 November 2026 | 3.4, 4.3 |
| [lo3/mutation](lo3/mutation/) | 22 November 2026 | 3.2, 3.4 |
| [lo4/response-time](lo4/response-time/) | 22 November 2026 | 4.3 |
| [lo5/review-checklist](lo5/review-checklist/) | 30 October 2026 (field in the file) | 5.1 |
| [lo5/review-f5-fix](lo5/review-f5-fix/) | 22 November 2026 | 5.1 |
| [lo5/ci-before](lo5/ci-before/) | Not recorded | 5.2 |
| [lo5/failure-propagation](lo5/failure-propagation/) | 30 October 2026 (run folder name in the data) | 5.3 |
| [lo5/pipeline-replays](lo5/pipeline-replays/) | 30 October 2026 | 3.3, 5.4 |
| [lo5/hosted-run-41258347505](lo5/hosted-run-41258347505/) | 1 November 2026 | 5.4 |

## Integrity

The folders were moved to this layout on 23 November 2026 from `evidence/coursework/`. The move changed no file content, which `git diff --find-renames=100% --name-status 5d3720c 5727313 -- evidence/` shows as 87 renames with 100% similarity. Each README records the folder's earlier path.

Some raw records contain local paths of the machine and working copy they were produced on, including earlier folder names such as `.build\lo53`. Those files are records and were not edited; the README of each affected folder says so.
