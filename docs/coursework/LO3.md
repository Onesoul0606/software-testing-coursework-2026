# LO3 Results and evaluation

On 1 November the test catalogue had 79 methods: 31 V2 Java, 18 V3 Java, three Node, nine reference-calibration, seven baseline HTTP and eleven coursework HTTP. Two are context-load tests from the original ILP projects, 48 were added while the system was being prepared and 29 for LO2 and LO3. The additions of 22 November 2026 bring it to 101.

The Java XML reports in `evidence/lo3/junit-reports/` record 47 behavioural passes. Their log timestamps read 27 October, which Git cannot confirm because this repository's history starts on 1 November. The 30 October local workflow in `evidence/lo5/pipeline-replays/positive/` records the Node, calibration and HTTP passes. Separately, the hosted regression of 1 November (GitHub Actions run 41258347505, clean commit 9abc9a4) passed all 79 catalogue methods.

## Criteria and results

The October techniques were boundary values, source combinations, source-directed guards and an independent state model. Each criterion is a small selected set. I counted an obligation as exercised separately from whether its result agreed with the expectation, and duplicate observations add no coverage.

| Criterion | Recorded result (October) | Evidence under `evidence/lo3/` |
| --- | --- | --- |
| Coordinate classes | 8/8 selected classes | `ValidationTests`; report in `junit-reports/area-editor-service/` |
| Coordinate boundaries | 12/12 slots, plus an interior control | `technique-observations/area-editor-service/` |
| Healthy source frames | 29/29, no value mismatch | `technique-observations/drone-service/` |
| CRUD model | 14/18 transitions, 3/3 states, 5/7 rejected mutations | `technique-observations/area-editor-service/` |
| Provider structure | Runtime not measured; 14 static directions | `provider-bytecode/provider-javap.txt` |
| Route scenarios | 7/12 with complete System evidence | `http-observations/` |
| Source faults | 11/14 distinct eligible cells | `http-observations/` |

The boundary slots are the below, exact and above binary64 neighbours at both bounds of both axes. The CRUD model has three states per record (absent, no-fly, bounded) and 18 distinct transitions. They are numbered M01-M18: from absent, create no-fly (M01), create bounded (M02), get (M03), valid update (M04), delete (M05) and invalid create (M06); then, for a no-fly and a bounded record respectively, get (M07, M08), same-type partial update (M09, M10), conversion to the other type (M11, M12), semantic rejection (M13, M14), geometry rejection (M15, M16) and delete (M17, M18). The October trace covered 14 of them and all three states; M10, M12, M13 and M15 were missing. Full state visitation does not cover these action differences, which is why I count transitions. The provider's disassembly has seven conditional instructions, giving 14 static directions.

## Routes and faults

The 12 route scenarios are unobstructed delivery, an editor thin zone, an original thin zone, multiple deliveries, repeated drone entries, distinct drones, a bounded restriction, blocked start, blocked target, enclosed clear start, exact contact and failed return. A scenario counts once when its intended condition is present and the public outcome is fully checked against the independently known restrictions by the route reference. In October seven qualified.

The fault cells cross two origins, ILP and editor, with seven mechanisms: HTTP error, malformed JSON, invalid or missing snapshot, invalid area, mixed list, refused connection and held-body timeout. A cell counts when the earlier endpoints return healthy data, the intended restriction endpoint receives the fault and the public response is 503 without a route. Thirteen observations gave 11 of the 14 cells. The records are in `evidence/lo3/http-observations/`.

## Structural coverage

I first measured structural coverage on 22 November 2026. JaCoCo 0.8.13 is attached to the Maven test JVM and writes its report during `mvn verify`. Only the Java tests are counted. The Python HTTP suites start both services as separate processes without the agent, so a low figure here means "not executed by the Java tests", not "never executed".

At the baseline (`evidence/lo3/coverage/baseline/`) the drone service had 687/1124 lines (61.1%) and 319/777 branches (41.1%), and the editor 261/277 lines (94.2%) and 118/174 branches (67.8%). The drone figure is low because the inherited query and availability classes, which none of R1-R7 concerns, have no Java tests. The provider's 14 branches match the 14 static directions and all were executed. The figures for the eight in-scope classes are in LO4.md. Two later snapshots are in `evidence/lo3/coverage/after-additions/` and `evidence/lo3/coverage/final/`.

## Failure interpretation and yield

The fixed yield campaign is the final October Java run. Of 49 discovered methods I excluded the two original context-load checks, leaving 47 behavioural methods. I found no confirmed product defect that this campaign discovered: D=0, E=47, so yield is 0/47. That means no confirmed discoveries in that campaign, not defect-free software.

## Additions on 22 November 2026

On 22 November I added tests in three steps and made one fix. No hosted run covers these commits yet, so the results from here on are local. The first step was six Java methods: a second CRUD trace, the R7 failure classes of the editor (E1-E9, 9/9) and of the planner (E10-E12, 3/3) with one method that calibrates the checker, and two methods for review finding F5. With the second trace the CRUD model covers 18/18 transitions and 7/7 rejected mutations. R7 is met by 12/12 failure classes, which shows the status, the format and the absence of raw exception detail only.

The F5 test exposed a product defect: a valid dispatch from a depot within one move of longitude 180 was refused when any no-fly zone existed. The test failed before the fix and passes after it. This defect was predicted by the 30 October inspection, so it credits the review more than any test-selection technique. The records are in `evidence/lo3/added-tests/` and `evidence/lo5/review-f5-fix/`.

## Route scenarios and fault cells

The second step added eight coursework HTTP tests for the five route scenarios and three fault cells that were still open, and `FailedReturnTests` at Integration level. All 12 route scenarios and all 14 fault cells now have a passing System test: 12/12 and 14/14 on 22 November, against 7/12 and 11/14 before.

Two qualifications apply. A System JVM carries no spies, so the claim that the return search actually ran in the failed-return case rests on the Integration test. And a refused connection cannot be journalled by the server that refuses it, so for those two cells the evidence is that the listener was closed and that a direct connection attempt failed.

The failed return is triggered by a delivery point inside a cup of thin walls whose only opening lies between two legal move directions. The planner withheld the whole trip, as R3 requires. The two 50,000-step search limits are still unobserved. The records are in `evidence/lo3/route-scenarios-and-fault-cells/`.

## Mutation testing

The third step measured how well the Java tests detect small seeded faults. PIT 1.30.2 mutated the eight in-scope classes with its default mutators. The HTTP suites take no part, so the scores describe the Java tests only. The mutant lists are in `evidence/lo3/mutation/`.

| Service | Mutants | Detected | Survived | Not executed by any test | Mutation score | Test strength |
| --- | --- | --- | --- | --- | --- | --- |
| drone-service, first run | 468 | 276 | 141 | 51 | 59.0% | 66.2% |
| area-editor-service, first run (clean re-run of 23 November) | 175 | 112 | 33 | 30 | 64.0% | 77.2% |
| drone-service, after six added methods | 468 | 278 | 139 | 51 | 59.4% | 66.7% |
| area-editor-service, after six added methods | 175 | 135 | 36 | 4 | 77.1% | 78.9% |

`RestrictedAreaProvider` scored 8/8. `PathPlanningService` scored 117/217 (53.9%) in the first run, far below what its line coverage of 81% suggests. Executing a line and checking what it computes are different things, and mutation testing shows the difference where coverage cannot.

I read thirteen survivors against the source. Two are equivalent, two differ only for an input that hits a tolerance or a coordinate limit exactly, and nine are real gaps. Three of the gaps were weak tests for a stated requirement, and I closed them with six methods in `PolygonValidityTests` and `EnclosingZoneTests`. One was that every valid polygon in the earlier tests was a triangle, so the comparison of non-adjacent edges was never needed. The second run is higher partly because those six methods were aimed at survivors, so I use the first-run scores when interpreting the result. The editor's first-run row is from a re-run on 23 November 2026. The run recorded on 22 November gave 183 mutants with 118 detected (64.5%), but those figures did not reproduce: the same commit (8683727) built from clean gives 175 mutants with 112 detected (64.0%). The 22 November command had no `clean`, and both later runs produce 175 mutants for the same source, so I use the clean figures. Both files are in `evidence/lo3/mutation/` and the 22 November file is unchanged.

As an estimate of residual faults the scores are weak. One defect found at 59% detection would suggest about 0.7 remaining, but that rests on a single defect which inspection found. What the survivors show reliably is where the tests are thin: the point-on-segment and segment-intersection arithmetic in `GeometryService` and `AreaNormalizer` keeps 44 survivors and carries R3. I set no mutation target.

## Totals at the end of 22 November

| Suite | 1 November | End of 22 November |
| --- | --- | --- |
| Java, drone-service | 31 | 37 |
| Java, area-editor-service | 18 | 26 |
| Node | 3 | 3 |
| Reference calibration | 9 | 9 |
| Baseline HTTP | 7 | 7 |
| Coursework HTTP | 11 | 19 |
| Catalogue | 79 | 101 |

All 101 passed locally on 22 November; no hosted run covers the additions yet. Of the 22 added methods, 21 test the application and one calibrates a checker. They exposed one product defect, F5, so the yield for the additions is 1/21, reported apart from the October 0/47.
