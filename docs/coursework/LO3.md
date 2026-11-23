# LO3 Results and evaluation

On 1 November the catalogue contained 31 V2 Java, 18 V3 Java, three Node, nine reference-calibration, seven preparation-stage HTTP and eleven coursework HTTP methods: 79 identities. Assertions, frames, fault variants and repeated runs are not extra methods. The additions of 22 November 2026, described further down, bring it to 101.

Of the 79, two context-load tests came from the original ILP projects. Forty-eight were added while the system was being prepared and integrated: 38 Java, three Node and seven HTTP methods. Twenty-nine were added for LO2 and LO3: nine Java, nine independent-reference calibration and eleven coursework HTTP methods. The preparation tests support the coursework but are neither original ILP tests nor later LO additions. Calibration tests check the reference, not the application. The LO2 and LO3 additions are in `CourseworkInstrumentationTests` and `CourseworkTechniqueTests` (drone service), `CourseworkTechniqueTests` (editor), `tests/integration/test_coursework_routes.py` and `tests/integration/test_route_reference.py`.

The retained Java XML reports in `evidence/lo3/junit-reports/` record 47 behavioural passes from the final 27 October campaign. That date is taken from the application log timestamps inside the reports' `system-out` (2026-10-27T17:55); the reports carry no suite-level timestamp attribute, and this repository's Git history starts on 1 November, so the date cannot be confirmed from Git. The two original context-load methods are excluded from this count; their XML is not included. The 30 October local workflow, kept in `evidence/lo5/pipeline-replays/positive/`, records three Node passes (`step-09.stdout`), nine calibration passes (`gates/oracle/summary.json`), seven baseline HTTP passes (`step-10.stderr`) and eleven coursework HTTP passes (`gates/coursework-http/summary.json`). Detailed HTTP observations below come from the earlier LO2 run. These are historical executions.

Separately, the 1 November hosted regression (GitHub Actions run 41258347505) passed all 79 catalogue methods: 49 Java, three Node, nine calibration, seven baseline HTTP and eleven coursework HTTP. The calibration and coursework HTTP records in `evidence/lo5/hosted-run-41258347505/` identify clean commit 9abc9a4. This later execution does not change the fixed yield below.

The four LO3 additions used boundary values, source combinations, source-directed guards and an independent state model. Their Java code in the drone service's `CourseworkTechniqueTests` and MVC/validation code in the editor's `CourseworkTechniqueTests` show the assertions.

## Criteria and results

These counts are a retrospective calculation over the saved observations. The route and fault totals were checked on 1 November without rerunning the earlier experiments. I counted distinct eligible obligations separately from agreement. Wrong output can still exercise an obligation; missing or unresolved evidence cannot count as a pass. Duplicate observations add no coverage, and different denominators cannot be averaged.

| Criterion | Recorded result | Direct evidence (under `evidence/lo3/` unless a full path is given) |
| --- | --- | --- |
| Coordinate classes | 8/8 selected classes | Assertions in `ValidationTests` and recorded pass in `junit-reports/area-editor-service/` |
| Coordinate boundaries | 12/12 slots, plus an interior control | `technique-observations/area-editor-service/coordinateRangeNeighboursFollowTheInclusiveContract.json` |
| Healthy source frames | 29/29, no value mismatch | `technique-observations/drone-service/constrainedSourceFramesPreserveTheExpectedUnionAndAltitudeMeaning.json` |
| CRUD model | 14/18 transitions, 3/3 states, 5/7 rejected mutations | `technique-observations/area-editor-service/independentCrudModelChecksAcceptedTransitionsAndRejectedSelfLoops.json` |
| Provider structure | Runtime not measured; 14 static directions | `provider-bytecode/provider-javap.txt` |
| Route scenarios | 7/12 with complete System evidence | `tests/integration/test_coursework_routes.py` |
| Source faults | 11/14 distinct eligible cells | `http-observations/test_cw_targeted_ilp_faults_reach_restrictions_after_healthy_prerequisites.json` and `http-observations/test_cw_editor_fault_boundary_is_explicitly_substituted.json` |

The eight selected coordinate classes are a null coordinate object, missing coordinate values, nonfinite values, longitude below/above its bounds, latitude below/above its bounds and valid input. Null/missing/nonfinite evidence comes from fixed assertions and passing XML, without per-assertion JSON. Boundary slots use below/exact/above binary64 neighbours at both bounds of both axes, with the other axis zero. The separate (0,0) control makes 13 inputs but is outside the 12-slot denominator.

The 29 frames contain 24 both-source combinations, two original-only, two editor-only and one both-empty. The 24 combine two original meanings (0/-1 no-fly or 20/-1 unbounded but not no-fly), two editor meanings (0/-1 no-fly or 20/40 bounded), three ring relations (same, overlapping-distinct or disjoint), and IDs/names that both collide or both differ: 2 x 2 x 3 x 2. Ring relation and identity apply only when both sources are present. Expected closed coordinates, limits and flags are prepared independently. This exhausts the selected healthy domain, not arbitrary source data or general pairwise coverage.

The CRUD model uses per-record states A (absent), N (no-fly) and B (bounded). Its 18 distinct edges are:

- From A: create no-fly to N (M01, 201), create bounded to B (M02, 201), get (M03, 404), valid update (M04, 404), delete (M05, 404), and invalid create (M06, 400). Refused operations remain in A.
- From N: get (M07, 200), same-type partial update (M09, 200), convert to B (M11, 200), semantic rejection (M13, 400), geometry rejection (M15, 400), and delete to A (M17, 200).
- From B: get (M08, 200), same-type partial update (M10, 200), convert to N (M12, 200), semantic rejection (M14, 400), geometry rejection (M16, 400), and delete to A (M18, 200).

Retrieval, same-type updates and rejections preserve N or B. The 18-command trace covers 14 distinct edges and all three states. Missing edges are M10, M12, M13 and M15: bounded partial update, reverse conversion and two no-fly rejection edges. The rejected-mutation denominator is M04, M05, M06, M13, M14, M15 and M16; five are observed, with M13/M15 missing. Full state visitation does not cover these action differences.

Six envelope inputs in the V2 technique tests (`CourseworkTechniqueTests` in the drone service) target short-circuit positions and a healthy control. The passing method (report in `evidence/lo3/junit-reports/drone-service/`) supports these input distinctions. The provider disassembly has seven conditional instructions, giving 14 static directions. They check the original snapshot, iteration of each source list, and the editor envelope, success flag, data and areas list. Each decision has two directions. No runtime edge count or coverage percentage was measured in October; the first runtime measurement was made on 22 November and is reported under Structural coverage below.

## Routes and faults

The 12 route distinctions are unobstructed delivery, editor/original thin zones, multiple deliveries, repeated drone entries, distinct drones, bounded restrictions, blocked start/target, enclosed clear start, exact contact and failed return. The October records named in this section are in `evidence/lo3/http-observations/`, one file per test method.

A scenario counts once when its intended condition is present and the public outcome is fully checked. A positive route needs expected nonempty deliveries, all response entries, target visits, joins, segments and depot return checked against the independently known restrictions. Refusal needs healthy prerequisites and an assigned but withheld path for the intended geometric condition. Repeated controls add no scenarios.

The first six and enclosed-start cases qualify: 7/12. Unobstructed delivery is witnessed by the valid-empty-source case; the dynamic-zone case supplies the editor thin zone. The multiple-delivery, original-zone, repeated-entry, distinct-drone and enclosed-start records supply the other five. Bounded equality and flattened target refusal are partial; blocked-start evidence is Integration; exact contact is calibration; failed return has no confirmed trigger. Fourteen route reports contain 667 SAFE checks, which are correlated checks rather than independent flights.

The dynamic-zone observations (`test_cw_single_route_dynamic_thin_area_and_rejected_update.json`) record route changes after accepted edits. Rejected-update state preservation is checked in the HTTP method and covered by its 30 October pass. The original-zone result (`test_cw_original_thin_zone_is_retained_with_colliding_editor_id.json`) checks that an ID collision does not erase the original restriction.

Fault cells cross two origins with seven mechanisms: HTTP error, malformed JSON, invalid/missing snapshot, invalid area, mixed list, refused connection and held-body timeout. A cell qualifies when a nonempty healthy route provides a control, earlier endpoints return healthy data, the intended restriction endpoint receives the fault, and the public response is 503 without a route or private source marker.

The ILP record covers the first five mechanisms; the editor record covers the same five. Its unsuccessful, missing and null envelopes are three observations of one invalid-snapshot cell. The held-body record adds ILP timeout: 13 observations give 11/14 distinct cells. Both System refused-connection witnesses and editor held-body timeout remain unobserved. The count concerns controlled fault exposure and public refusal, not proof of every internal parsing step.

The held-body case (`test_cw_actual_read_timeout_refuses_before_fixture_body_is_released.json`) returned 503 before release, after 10.0166864 seconds with 2000/5000 ms connect/read settings. This is transport evidence, not an end-to-end SLA or proof of retry.

Two valid empty sources (`test_cw_two_valid_empty_sources_still_return_a_complete_nonempty_route.json`) produce a meaningful route. MVC no-planner interaction and empty-dispatch zero received traffic (`test_cw_empty_dispatch_separates_received_requests_from_unavailable_sources.json`) establish different boundaries, not strict System absence of client attempts.

## Structural coverage

Structural coverage was first measured on 22 November 2026, after the October campaign and the 1 November hosted runs. JaCoCo 0.8.13 is attached to the Maven test JVM by both `pom.xml` files and writes its report during `mvn verify`. The baseline record (`evidence/lo3/coverage/baseline/`) gives the commands, environment and commit; the per-class figures are in its two CSV files.

| Scope | Line coverage | Branch coverage |
| --- | --- | --- |
| drone-service, all classes | 687/1124 (61.1%) | 319/777 (41.1%) |
| `PathPlanningService` | 275/339 (81.1%) | 145/238 (60.9%) |
| `GeometryService` | 57/64 (89.1%) | 56/80 (70.0%) |
| `AreaNormalizer` | 51/51 (100.0%) | 78/102 (76.5%) |
| `EditorAreaAdapter` | 12/12 (100.0%) | 15/22 (68.2%) |
| `RestrictedAreaProvider` | 18/18 (100.0%) | 14/14 (100.0%) |
| `DroneController` | 8/58 (13.8%) | 2/52 (3.8%) |
| `DroneQueryService` | 3/105 (2.9%) | 0/97 (0.0%) |
| `DroneAvailabilityService` | 4/123 (3.3%) | 0/128 (0.0%) |
| area-editor-service, all classes | 261/277 (94.2%) | 118/174 (67.8%) |
| `ValidationService` | 53/57 (93.0%) | 76/126 (60.3%) |
| `AreaService` | 53/53 (100.0%) | 26/30 (86.7%) |
| `AreaController` | 34/35 (97.1%) | 12/14 (85.7%) |

These figures count only code executed inside the Maven test JVM: 31 drone-service and 18 area-editor-service methods at the baseline. The Python HTTP suites start both services as separate processes without the agent, so the 18 HTTP methods contribute nothing to the table. A low figure here therefore means "not executed by the Java tests", not "never executed".

The provider's 14 branches match the 14 static directions counted from the disassembly, and all 14 were executed. This replaces the static count with a runtime measurement for that class. Executing a branch does not show that its outcome was checked; the frame and envelope assertions in the V2 technique tests do that.

`DroneQueryService`, `DroneAvailabilityService` and six of the seven `DroneController` endpoints implement the drone query, availability and GeoJSON features of the original ILP service. None of R1-R7 concerns them and the planner does not call them, so I left them out of scope for the Java tests rather than writing tests without a requirement. The two services alone account for 221 of the 437 uncovered drone-service lines, and `DroneController` and `GeoJsonService` add another 67, which is why the service-wide figure is low. The seventh endpoint, `calcDeliveryPath`, is in scope: the Java tests reach it only through the empty-dispatch MVC test, and its other paths are exercised by the HTTP suites, where coverage is not measured. The out-of-scope endpoints are touched only by the baseline HTTP suite and the container smoke check.

For the in-scope classes, the unexecuted branches are the informative part. In `PathPlanningService` (60.9%) the baseline run did not execute the failed-return rejection, the greedy fallback's progress steps, the maximum-cost and maximum-moves rejections, the multi-dispatch trip building or the defensive re-check of a finished path. LO4.md (Unexecuted branches) lists them line by line for the final snapshot. The first three match gaps already listed in LO4.md; the Java tests never combine several dispatches in one trip, which only the HTTP suites do. `ValidationService` at 60.3% and `GeometryService` at 70.0% show that the boundary and partition sets cover the selected coordinate classes but not every combination inside the compound polygon conditions. Branch coverage is used here to find untested logic; it cannot show missing logic, and I did not use it to select the October test inputs.

## Failure interpretation and yield

Earlier build setup failures stopped before test discovery. I did not count them as failed SUT assertions. The retained final behavioural Java reports contain no failures, errors or skips.

The fixed yield campaign consists of the two final Java component verification runs on 27 October. Of 49 discovered methods, I excluded the two original context-load checks by role, leaving 47 behavioural specifications. E is the number of distinct fully qualified behavioural JUnit methods in the nine retained reports. Internal frames, assertions and repeated runs do not add to E.

D counts distinct confirmed product-defect discoveries attributable to that campaign. I found none: D=0, E=47, so yield is 0/47. Deliberate 500/503 responses and connection refusals matched negative-test expectations. JVM warnings and build failures before discovery were not product discoveries. Existing cost/move/scheduling limitations were already known.

That means no confirmed discoveries in that campaign, not defect-free software or reliability. Later runs and diagnostics are not added retrospectively. At the end of that campaign the main remaining limits were the narrow reference, missing return/cap and transport cases, unmeasured runtime structure, undefined L95 and absent human interpretation. The additions of 22 November 2026 address the return, transport, runtime-structure and L95 items; the narrow reference, the caps and human interpretation remain.

## Additions on 22 November 2026

On 22 November I added tests in three steps and made one fix. They are reported separately from the October campaign and change none of the October counts or the 1 November catalogue figures above. No hosted run covers these commits yet, so all results from here on are local. The first step was six Java methods.

| Method | Purpose | Result |
| --- | --- | --- |
| `independentCrudModelCoversRemainingNoFlyAndBoundedTransitions` | R2: transitions M10, M12, M13 and M15 in the same independent model | Pass |
| `everyEditorFailureClassHasItsStatusEnvelopeAndNoRawExceptionDetail` | R7: failure classes E1-E9 | Pass, 9/9 |
| `leakPatternRecognisesRawExceptionDetail` | Calibrates the R7 checker; not a test of the application | Pass |
| `everyPlannerFailureClassHasItsStatusFormatAndNoRawExceptionDetail` | R7: failure classes E10-E12 | Pass, 3/3 |
| `validRouteBesideTheAntimeridianIsPlannedWithoutLeavingTheCoordinateRange` | R3 and review finding F5 | Failed before the fix, passes after it |
| `sameRouteAwayFromTheAntimeridianIsPlanned` | Control for F5 | Pass |

The retained observations (`evidence/lo3/added-tests/`) hold the second CRUD trace, the twelve failure-class responses and the result lines of the full Java runs.

With the second trace, the CRUD model covers 18/18 transitions and 7/7 rejected mutations across two traces, compared with 14/18 and 5/7 in October. The R7 criterion defined in LO1.md is met by 12/12 failure classes. This shows the status, format and absence of raw exception detail for those twelve classes only; it says nothing about whether a person finds the messages useful.

After this first step the Java suites contained 34 drone-service and 21 area-editor-service methods, 55 in place of 49, and the catalogue had 85 identities in place of 79. All 85 passed locally.

The antimeridian test exposed a product defect: a valid dispatch from a depot within one move of longitude 180 was refused with an exception when any no-fly zone existed. The review findings log (`REVIEW_FINDINGS.md`) records it as F5, and the before and after output (`evidence/lo5/review-f5-fix/`) is retained. For this first step I count five behavioural methods and one confirmed defect, a yield of 1/5. The calibration method is excluded because it does not test the application. I do not combine this with the October 0/47: the denominators differ, and this defect was predicted by the 30 October inspection and then confirmed by a test written for it, so it credits the review more than any test-selection technique.

## Route scenarios and fault cells

The second step added tests for the five route scenarios and three fault cells that the retrospective count under Routes and faults had left open. The counting rules are the same. The October and 1 November figures of 7/12 and 11/14 stay as they are; the figures below are the combined position on 22 November.

| Scenario or cell | New test | What makes it count |
| --- | --- | --- |
| Bounded restriction | `test_cw_bounded_zone_across_the_direct_route_does_not_block` | A bounded zone accepted through the editor lies across the route; the complete route is judged SAFE, equals the unobstructed route and is shown by the reference to cross the zone's rectangle |
| Blocked start | `test_cw_blocked_start_withholds_the_assigned_path` | The reference places the depot inside an accepted no-fly zone; all sources answer; the delivery is assigned and its path withheld |
| Blocked target | `test_cw_blocked_target_withholds_the_assigned_path` | The same with the delivery point inside the zone |
| Exact contact | `test_cw_zone_edge_on_the_direct_line_forces_a_detour` | The outward leg of the unobstructed route lies exactly on the zone's bottom edge; with the zone present the route detours and the reference, which treats contact as unsafe, judges it SAFE |
| Failed return | `test_cw_safe_outward_leg_with_blocked_return_withholds_the_whole_trip`, with `FailedReturnTests` at Integration level | The delivery point sits in a cup of thin walls with one slit. The reference shows that a reachable waypoint sees the delivery point and that all sixteen first moves of the return leg are blocked; the whole trip is withheld. A control cup whose slit admits one legal move gives a complete SAFE round trip |
| ILP, refused connection | `test_cw_refused_ilp_restriction_connection_after_healthy_prerequisites` | The fixture answers `drones` and `service-points`, closing its listener before the second answer, so the restriction call has nothing to connect to; public 503 |
| Editor, refused connection | `test_cw_refused_editor_connection_after_healthy_ilp_sources` | The editor-side listener is closed after the three ILP calls can still be answered; public 503 |
| Editor, held-body timeout | `test_cw_editor_read_timeout_refuses_before_fixture_body_is_released` | The editor-side fixture sends headers and holds the body; the public 503 arrives before release, 10.0 seconds after the stall began |

With these, all 12 route scenarios and all 14 fault cells have a passing System test: 12/12 and 14/14 on 22 November, against 7/12 and 11/14 before. Two qualifications apply. A System JVM carries no spies, so the claim that the return search actually ran in the failed-return case rests on the Integration test, which observes the sixteen membership queries around the delivery point. And a refused connection cannot be journalled by the server that refuses it, so for those two cells the eligibility rule's "the intended endpoint receives the fault" is replaced by evidence that the listener was closed and that a direct connection attempt failed. The retained records (`evidence/lo3/route-scenarios-and-fault-cells/`) hold the eight System observations and the two Integration records.

The failed-return construction corrects an earlier statement. LO4.md (How the testing could improve) said that a natural failed-return trigger was uncertain because a route could usually be retraced. It can be retraced only if the first move back is one of the sixteen legal directions; the cup blocks exactly those while leaving a line of sight for the final connection of the outward leg. The planner behaved as R3 requires: it withheld the trip. No defect was found in this step. The two 50,000-step search limits are still unobserved.

## Mutation testing

The third step measured how well the Java tests detect small seeded faults. PIT 1.30.2 mutated the eight in-scope classes with its default mutators and ran the JUnit tests of each service against every mutant. The HTTP suites take no part, so the scores describe the Java tests only. The mutation record (`evidence/lo3/mutation/`) holds the command and the complete mutant lists.

| Service | Mutants | Detected | Survived | Not executed by any test | Mutation score | Test strength |
| --- | --- | --- | --- | --- | --- | --- |
| drone-service, first run | 468 | 276 | 141 | 51 | 59.0% | 66.2% |
| area-editor-service, first run | 183 | 118 | 33 | 32 | 64.5% | 78.1% |
| drone-service, after six added methods | 468 | 278 | 139 | 51 | 59.4% | 66.7% |
| area-editor-service, after six added methods | 175 | 135 | 36 | 4 | 77.1% | 78.9% |

The first run is the fair description of the suite. `RestrictedAreaProvider` scored 8/8, which agrees with its 14/14 branches. `PathPlanningService` scored 117/217 (53.9%) and `ValidationService` 75/134 (56.0%), far below what their line coverage of 81% and 93% suggests. Executing a line and checking what it computes are different things, and mutation testing shows the difference where coverage cannot.

I read thirteen survivors against the source. Two are equivalent: for example, filtering the area list with an empty search term gives the same result as not filtering. Two differ only for an input that hits a tolerance or a coordinate limit exactly. Nine are real gaps. Three of those pointed at weak tests for a stated requirement, and I closed them: every valid polygon in the earlier tests was a triangle, so the comparison of non-adjacent edges was never needed (R1); the only collinear polygon started at the origin, where a wrong area formula still gives zero (R1); and no test had a route lying wholly inside one no-fly zone, where no edge is crossed and only the point-in-zone check protects the route (R3). `PolygonValidityTests` and `EnclosingZoneTests` add six methods for these; all pass, so the application was right and the tests had been weak. I did not write tests for survivors in cost accounting, drone eligibility or identifier order, because none of R1-R7 covers them.

The thirteen survivors, with line numbers at commit 450d9f8:

- `AreaService:41` negated `!searchTerm.isEmpty()`: Equivalent. An empty search term matches every name, so filtering with it returns the same list.
- `AreaController:61` removed call that closes the ring: Equivalent. `AreaService:69` closes the ring again before storing it.
- `AreaController:74` negated validity check on update: Test gap. No Java test makes an accepted update that changes vertices; only the HTTP suite does.
- `AreaService:64` `nextId++` changed: Test gap, out of scope. Tests require identifiers to be unique, not increasing; R2 treats them as opaque.
- `AreaService:93` removed `setUpdatedAt`: Test gap. No test checks that an accepted update refreshes the timestamp.
- `ValidationService:46` `>` changed to `>=`: Not equivalent, no practical test. Only a ring whose doubled area is exactly 1e-18 distinguishes it.
- `ValidationService:43` negated intersection check: Test gap, now closed. Every valid polygon in the tests was a triangle. Killed by `PolygonValidityTests`.
- `ValidationService:39` arithmetic in the area sum: Test gap, now closed. The only collinear case started at the origin. Killed by `PolygonValidityTests`.
- `PathPlanningService:502` point-in-zone result forced to false: Test gap, now closed. Edge crossing alone blocked every earlier case. Killed by `EnclosingZoneTests`.
- `PathPlanningService:79` arithmetic in the cost: Test gap, out of scope. Every fixture that checks cost uses a cost per move of 1.0. Cost accounting is not in R1-R7.
- `PathPlanningService:430` loop bound and increment: Test gap, no known input. No test reaches the 50,000-iteration limit.
- `PathPlanningService:483` `>=` changed to `>`: Not equivalent, no practical test. It needs a candidate position exactly on longitude -180.
- `GeometryService:119-126` and `AreaNormalizer:62-67` (44 survivors): Test gap. Point-on-segment and segment-intersection arithmetic has few direct tests; it carries R3.

The second run is higher partly because those six methods were aimed at survivors, so it overstates the suite as an independent measure. The editor's mutant count also differs between the runs (183 and 175) for unchanged code, which I could not explain. I therefore use the first-run scores when interpreting the result.

Read as an estimate in the way the fault-based testing lecture describes, the first-run scores say that the Java tests would detect roughly six in ten faults of the kind PIT seeds in these classes. One real defect (F5) was found in the drone service on 22 November. If seeded and real faults were detected at the same rate, one found at 59% detection would suggest about 1.7 present and about 0.7 remaining. That figure is not reliable: it rests on a single defect, the defect was found by inspection rather than by the tests being scored, and seeded syntactic changes need not resemble real faults. What the survivors do show reliably is where the tests are thin: the point-on-segment and segment-intersection arithmetic in `GeometryService` and `AreaNormalizer` keeps 44 survivors and carries R3. I set no mutation target; any figure chosen now would be fitted to the measurement.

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

All 101 passed locally on 22 November; no hosted run covers the additions yet. Of the 22 added methods, fourteen are Java methods (one CRUD trace, three for the R7 failure classes, two from a review finding, two for the failed-return scenario and six written from surviving mutants) and eight are coursework HTTP methods for the missing route scenarios and fault cells. One calibrates a checker and 21 test the application. They exposed one product defect, F5, so the yield for the day's additions is 1/21, reported apart from the October 0/47. The second coverage snapshot, taken after the first additions, is in `evidence/lo3/coverage/after-additions/` and moved the figures very little. Structural coverage after all additions is in the third snapshot (`evidence/lo3/coverage/final/`): `ValidationService` rose from 60.3% to 81.7% of branches and `PathPlanningService` from 60.9% to 62.3%. Their line coverage is now 56/57 (98.2%) and 281/343 (81.9%). Over all classes the drone service stands at 706/1128 lines (62.6%) and 340/791 branches (43.0%), and the editor at 264/277 lines (95.3%) and 145/174 branches (83.3%).
