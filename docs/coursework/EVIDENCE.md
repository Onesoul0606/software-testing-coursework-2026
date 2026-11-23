# Evidence index

This index maps each portfolio sub-criterion to the files in this repository that support it. Paths are relative to the repository root. [evidence/README.md](../../evidence/README.md) describes the layout: one folder per learning outcome, one sub-folder per kind of record, each with a README saying what it shows, how and when it was produced and at which commit. Eight folders hold records produced on 22 November 2026; the others hold the October and 1 November records. All folders were moved to this layout on 23 November 2026, and the content of the records has not changed since commit 0dd2288.

Three sub-criteria rest on documents only and have no separate result files: 1.4, 2.2 and 4.4 are analysis written in the LO notes. The original test plan file is not in this repository; [LO2](LO2.md#repository-history) explains why.

## LO1 Requirements

| Sub-criterion | Supporting files |
| --- | --- |
| 1.1 Range of requirements | [LO1.md](LO1.md#requirements) (R1-R7, including the R6 limit and the R7 failure classes) |
| 1.2 Levels | [LO1.md](LO1.md#test-levels); [TRACEABILITY.md](TRACEABILITY.md) (level column) |
| 1.3 Test approach | [LO1.md](LO1.md#choices-and-their-limits); [TRACEABILITY.md](TRACEABILITY.md) (approach and test-method columns) |
| 1.4 Appropriateness | [LO1.md](LO1.md#choices-and-their-limits); [mutation testing](LO3.md#mutation-testing) (the weakness it showed in the polygon partitions) |

## LO2 Plan and instrumentation

| Sub-criterion | Supporting files |
| --- | --- |
| 2.1 Test plan | [LO2.md](LO2.md#plan); [planned and actual](LO2.md#planned-and-actual); [repository history](LO2.md#repository-history) |
| 2.2 Evaluation of the plan | [LO2.md](LO2.md#plan) (weaknesses); [planned and actual](LO2.md#planned-and-actual); [risks and mitigations](LO2.md#risks-and-mitigations); [repository history](LO2.md#repository-history) |
| 2.3 Instrumentation | [CourseworkInstrumentationTests.java](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkInstrumentationTests.java); [lo2/instrumentation-observations/](../../evidence/lo2/instrumentation-observations/) (four observation records); [ilp_fixture.py](../../tests/integration/ilp_fixture.py); [lo3/http-observations/](../../evidence/lo3/http-observations/) (eleven HTTP observation records) |
| 2.4 Evaluation of the instrumentation | [LO2.md](LO2.md#supporting-tools-and-evaluation); the same records as 2.3; [structural coverage](LO3.md#structural-coverage) (what the JaCoCo agent does and does not measure) |

## LO3 Techniques, criteria and results

| Sub-criterion | Supporting files |
| --- | --- |
| 3.1 Range of techniques | [PolygonValidityTests](../../area-editor-service/src/test/java/ilp/ilp_submission_3/PolygonValidityTests.java), [EnclosingZoneTests](../../drone-service/src/test/java/ilp/ilp_submission_2/service/EnclosingZoneTests.java) and [FailedReturnTests](../../drone-service/src/test/java/ilp/ilp_submission_2/service/FailedReturnTests.java); the `mutation` profile in both `pom.xml` files; [V2 technique tests](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java); [V3 technique tests](../../area-editor-service/src/test/java/ilp/ilp_submission_3/CourseworkTechniqueTests.java); [test_coursework_routes.py](../../tests/integration/test_coursework_routes.py); [route_reference.py](../../tests/integration/route_reference.py) and [its calibration tests](../../tests/integration/test_route_reference.py); [ErrorCatalogueTests (V3)](../../area-editor-service/src/test/java/ilp/ilp_submission_3/ErrorCatalogueTests.java) and [(V2)](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/ErrorCatalogueTests.java); [measure_response_time.py](../../tests/performance/measure_response_time.py) |
| 3.2 Adequacy criteria | [LO3.md](LO3.md#criteria-and-results); [lo3/technique-observations/](../../evidence/lo3/technique-observations/) ([area-editor-service/](../../evidence/lo3/technique-observations/area-editor-service/): boundary slots, CRUD trace; [drone-service/](../../evidence/lo3/technique-observations/drone-service/): source frames); [lo3/provider-bytecode/](../../evidence/lo3/provider-bytecode/) ([provider-javap.txt](../../evidence/lo3/provider-bytecode/provider-javap.txt)); [coverage baseline](../../evidence/lo3/coverage/baseline/); [mutation results](../../evidence/lo3/mutation/) |
| 3.3 Results | [lo3/junit-reports/](../../evidence/lo3/junit-reports/) (nine October JUnit reports); [lo3/http-observations/](../../evidence/lo3/http-observations/); [lo5/pipeline-replays/positive/](../../evidence/lo5/pipeline-replays/positive/) (30 October local gate records); [lo3/added-tests/](../../evidence/lo3/added-tests/); [lo3/route-scenarios-and-fault-cells/](../../evidence/lo3/route-scenarios-and-fault-cells/) (five route scenarios and three fault cells) |
| 3.4 Evaluation of results | [LO3.md](LO3.md#failure-interpretation-and-yield); [LO3.md](LO3.md#structural-coverage); [coverage after the first additions](../../evidence/lo3/coverage/after-additions/) and [final coverage](../../evidence/lo3/coverage/final/); [LO3.md](LO3.md#additions-on-22-november-2026); [LO3.md](LO3.md#mutation-testing) with the [mutant lists](../../evidence/lo3/mutation/) |

## LO4 Limitations and targets

| Sub-criterion | Supporting files |
| --- | --- |
| 4.1 Gaps | [LO4.md](LO4.md#gaps-and-target-comparison); [review findings carried into the gaps](LO4.md#review-findings-carried-into-the-gaps); [unexecuted branches and their reasons](LO4.md#unexecuted-branches-in-the-classes-below-the-target); [what mutation testing adds](LO4.md#what-mutation-testing-adds) |
| 4.2 Targets | [LO4.md](LO4.md#gaps-and-target-comparison); [structural coverage target](LO4.md#structural-coverage-target); R6 limit in [LO1.md](LO1.md#requirements) |
| 4.3 Comparison with targets | [LO4.md](LO4.md#structural-coverage-target) (table); [lo4/response-time/](../../evidence/lo4/response-time/) (raw latencies and summary); all three coverage snapshots; [position after the additions](LO4.md#position-after-the-22-november-additions); [TRACEABILITY.md](TRACEABILITY.md) (result and target columns) |
| 4.4 What is needed | [unexecuted branches and their actions](LO4.md#unexecuted-branches-in-the-classes-below-the-target); [LO4.md](LO4.md#how-the-testing-could-improve) |

## LO5 Review and automation

| Sub-criterion | Supporting files |
| --- | --- |
| 5.1 Review | [lo5/review-checklist/](../../evidence/lo5/review-checklist/) ([checklist-before-inspection.json](../../evidence/lo5/review-checklist/checklist-before-inspection.json)); [REVIEW_FINDINGS.md](REVIEW_FINDINGS.md); [lo5/review-f5-fix/](../../evidence/lo5/review-f5-fix/); [ReviewFindingTests.java](../../drone-service/src/test/java/ilp/ilp_submission_2/service/ReviewFindingTests.java) |
| 5.2 CI pipeline | [ci.yml](../../.github/workflows/ci.yml); [lo5/ci-before/](../../evidence/lo5/ci-before/) ([ci-before.yml](../../evidence/lo5/ci-before/ci-before.yml), the inherited pipeline) |
| 5.3 Automation | [run_suite.py](../../tests/ci/run_suite.py); [lo5/failure-propagation/](../../evidence/lo5/failure-propagation/) ([failure-propagation.json](../../evidence/lo5/failure-propagation/failure-propagation.json), [check_failures.py](../../evidence/lo5/failure-propagation/check_failures.py), [probes/collector-error/stderr.log.txt](../../evidence/lo5/failure-propagation/probes/collector-error/stderr.log.txt)) |
| 5.4 Pipeline demonstration | [lo5/hosted-run-41258347505/](../../evidence/lo5/hosted-run-41258347505/) (records copied from the first hosted run); [lo5/pipeline-replays/](../../evidence/lo5/pipeline-replays/) ([positive/](../../evidence/lo5/pipeline-replays/positive/), [oracle-assertion/](../../evidence/lo5/pipeline-replays/oracle-assertion/), [container-cleanup/](../../evidence/lo5/pipeline-replays/container-cleanup/)) |

## Cross-cutting documents

- [README.md](../../README.md): versions, build and test commands, test provenance.
- [TRACEABILITY.md](TRACEABILITY.md): requirement to test to result to target to CI stage.
