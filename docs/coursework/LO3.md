# LO3 Results and evaluation

The catalogue contains 31 V2 Java, 18 V3 Java, three Node, nine reference-calibration, seven preparation-stage HTTP and eleven coursework HTTP methods: 79 identities. Assertions, frames, fault variants and repeated runs are not extra methods.

The retained [Java XML](../../evidence/coursework/lo31/final-surefire/) records 47 behavioural passes from the final 27 October campaign. That date is taken from the application log timestamps inside the reports' `system-out` (2026-10-27T17:55); the reports carry no suite-level timestamp attribute, and this repository's Git history starts on 1 November, so the date cannot be confirmed from Git. The two original context-load methods are excluded from this count; their XML is not included. The 30 October local workflow records [three Node passes](../../evidence/coursework/lo54/cases/positive/step-09.stdout), [nine calibration passes](../../evidence/coursework/lo54/cases/positive/gates/oracle/summary.json), [seven baseline HTTP passes](../../evidence/coursework/lo54/cases/positive/step-10.stderr) and [eleven coursework HTTP passes](../../evidence/coursework/lo54/cases/positive/gates/coursework-http/summary.json). Detailed HTTP observations below come from the earlier LO2 run. These are historical executions.

Separately, the [1 November hosted regression](https://github.com/Onesoul0606/software-testing-coursework-2026/actions/runs/41258347505) passed all 79 catalogue methods: 49 Java, three Node, nine calibration, seven baseline HTTP and eleven coursework HTTP. The [calibration](../../evidence/coursework/lo54/github-actions/41258347505-1/oracle/summary.json) and [coursework HTTP](../../evidence/coursework/lo54/github-actions/41258347505-1/coursework-http/summary.json) records identify clean commit 9abc9a4. This later execution does not change the fixed yield below.

The four LO3 additions used boundary values, source combinations, source-directed guards and an independent state model. Their [Java code](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java) and [MVC/validation code](../../area-editor-service/src/test/java/ilp/ilp_submission_3/CourseworkTechniqueTests.java) show the assertions.

## Criteria and results

These counts are a retrospective calculation over the saved observations. The route and fault totals were checked on 1 November without rerunning the earlier experiments. I counted distinct eligible obligations separately from agreement. Wrong output can still exercise an obligation; missing or unresolved evidence cannot count as a pass. Duplicate observations add no coverage, and different denominators cannot be averaged.

| Criterion | Recorded result | Direct evidence |
| --- | --- | --- |
| Coordinate classes | 8/8 selected classes | [Assertions](../../area-editor-service/src/test/java/ilp/ilp_submission_3/ValidationTests.java) and [recorded pass](../../evidence/coursework/lo31/final-surefire/area-editor-service/TEST-ilp.ilp_submission_3.ValidationTests.xml) |
| Coordinate boundaries | 12/12 slots, plus an interior control | [Inputs and results](../../evidence/coursework/lo31/v3-observations/coordinateRangeNeighboursFollowTheInclusiveContract.json) |
| Healthy source frames | 29/29, no value mismatch | [Frame results](../../evidence/coursework/lo31/v2-observations/constrainedSourceFramesPreserveTheExpectedUnionAndAltitudeMeaning.json) |
| CRUD model | 14/18 transitions, 3/3 states, 5/7 rejected mutations | [State sequence](../../evidence/coursework/lo31/v3-observations/independentCrudModelChecksAcceptedTransitionsAndRejectedSelfLoops.json) |
| Provider structure | Runtime not measured; 14 static directions | [Disassembly](../../evidence/coursework/lo32/provider-javap.txt) |
| Route scenarios | 7/12 with complete System evidence | [HTTP suite](../../tests/integration/test_coursework_routes.py) |
| Source faults | 11/14 distinct eligible cells | [ILP](../../evidence/coursework/lo23/http-actual-http-final/test_cw_targeted_ilp_faults_reach_restrictions_after_healthy_prerequisites.json) and [editor](../../evidence/coursework/lo23/http-actual-http-final/test_cw_editor_fault_boundary_is_explicitly_substituted.json) |

The eight selected coordinate classes are a null coordinate object, missing coordinate values, nonfinite values, longitude below/above its bounds, latitude below/above its bounds and valid input. Null/missing/nonfinite evidence comes from fixed assertions and passing XML, without per-assertion JSON. Boundary slots use below/exact/above binary64 neighbours at both bounds of both axes, with the other axis zero. The separate (0,0) control makes 13 inputs but is outside the 12-slot denominator.

The 29 frames contain 24 both-source combinations, two original-only, two editor-only and one both-empty. The 24 combine two original meanings (0/-1 no-fly or 20/-1 unbounded but not no-fly), two editor meanings (0/-1 no-fly or 20/40 bounded), three ring relations (same, overlapping-distinct or disjoint), and IDs/names that both collide or both differ: 2 x 2 x 3 x 2. Ring relation and identity apply only when both sources are present. Expected closed coordinates, limits and flags are prepared independently. This exhausts the selected healthy domain, not arbitrary source data or general pairwise coverage.

The CRUD model uses per-record states A (absent), N (no-fly) and B (bounded). Its 18 distinct edges are:

- From A: create no-fly to N (M01, 201), create bounded to B (M02, 201), get (M03, 404), valid update (M04, 404), delete (M05, 404), and invalid create (M06, 400). Refused operations remain in A.
- From N: get (M07, 200), same-type partial update (M09, 200), convert to B (M11, 200), semantic rejection (M13, 400), geometry rejection (M15, 400), and delete to A (M17, 200).
- From B: get (M08, 200), same-type partial update (M10, 200), convert to N (M12, 200), semantic rejection (M14, 400), geometry rejection (M16, 400), and delete to A (M18, 200).

Retrieval, same-type updates and rejections preserve N or B. The 18-command trace covers 14 distinct edges and all three states. Missing edges are M10, M12, M13 and M15: bounded partial update, reverse conversion and two no-fly rejection edges. The rejected-mutation denominator is M04, M05, M06, M13, M14, M15 and M16; five are observed, with M13/M15 missing. Full state visitation does not cover these action differences.

Six envelope inputs in the [V2 technique tests](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java) target short-circuit positions and a healthy control. The [passing method](../../evidence/coursework/lo31/final-surefire/drone-service/TEST-ilp.ilp_submission_2.integration.CourseworkTechniqueTests.xml) supports these input distinctions. The provider disassembly has seven conditional instructions, giving 14 static directions. They check the original snapshot, iteration of each source list, and the editor envelope, success flag, data and areas list. Each decision has two directions. No runtime edge count or coverage percentage was measured in October; the first runtime measurement was made on 22 November and is reported under [Structural coverage](#structural-coverage).

## Routes and faults

The 12 route distinctions are unobstructed delivery, editor/original thin zones, [multiple deliveries](../../evidence/coursework/lo23/http-actual-http-final/test_cw_multiple_deliveries_in_one_entry.json), [repeated drone entries](../../evidence/coursework/lo23/http-actual-http-final/test_cw_separate_entries_with_same_drone_id.json), [distinct drones](../../evidence/coursework/lo23/http-actual-http-final/test_cw_distinct_drones_have_exclusive_temperature_eligibility.json), bounded restrictions, blocked start/target, [enclosed clear start](../../evidence/coursework/lo23/http-actual-http-final/test_cw_enclosed_clear_start_refuses_incomplete_outward_connection.json), exact contact and failed return.

A scenario counts once when its intended condition is present and the public outcome is fully checked. A positive route needs expected nonempty deliveries, all response entries, target visits, joins, segments and depot return checked against the independently known restrictions. Refusal needs healthy prerequisites and an assigned but withheld path for the intended geometric condition. Repeated controls add no scenarios.

The first six and enclosed-start cases qualify: 7/12. Unobstructed delivery is witnessed by the valid-empty-source case; the dynamic-zone case supplies the editor thin zone. The linked multiple-delivery, original-zone, repeated-entry, distinct-drone and enclosed-start records supply the other five. Bounded equality and flattened target refusal are partial; blocked-start evidence is Integration; exact contact is calibration; failed return has no confirmed trigger. Fourteen route reports contain 667 SAFE checks, which are correlated checks rather than independent flights.

The [dynamic-zone observations](../../evidence/coursework/lo23/http-actual-http-final/test_cw_single_route_dynamic_thin_area_and_rejected_update.json) record route changes after accepted edits. Rejected-update state preservation is checked in the [HTTP method](../../tests/integration/test_coursework_routes.py) and covered by its [30 October pass](../../evidence/coursework/lo54/cases/positive/gates/coursework-http/summary.json). The [original-zone result](../../evidence/coursework/lo23/http-actual-http-final/test_cw_original_thin_zone_is_retained_with_colliding_editor_id.json) checks that an ID collision does not erase the original restriction.

Fault cells cross two origins with seven mechanisms: HTTP error, malformed JSON, invalid/missing snapshot, invalid area, mixed list, refused connection and held-body timeout. A cell qualifies when a nonempty healthy route provides a control, earlier endpoints return healthy data, the intended restriction endpoint receives the fault, and the public response is 503 without a route or private source marker.

The ILP record covers the first five mechanisms; the editor record covers the same five. Its unsuccessful, missing and null envelopes are three observations of one invalid-snapshot cell. The held-body record adds ILP timeout: 13 observations give 11/14 distinct cells. Both System refused-connection witnesses and editor held-body timeout remain unobserved. The count concerns controlled fault exposure and public refusal, not proof of every internal parsing step.

The [held-body case](../../evidence/coursework/lo23/http-actual-http-final/test_cw_actual_read_timeout_refuses_before_fixture_body_is_released.json) returned 503 before release, after 10.0166864 seconds with 2000/5000 ms connect/read settings. This is transport evidence, not an end-to-end SLA or proof of retry.

[Two valid empty sources](../../evidence/coursework/lo23/http-actual-http-final/test_cw_two_valid_empty_sources_still_return_a_complete_nonempty_route.json) produce a meaningful route. MVC no-planner interaction and [empty-dispatch zero received traffic](../../evidence/coursework/lo23/http-actual-http-final/test_cw_empty_dispatch_separates_received_requests_from_unavailable_sources.json) establish different boundaries, not strict System absence of client attempts.

## Structural coverage

Structural coverage was first measured on 22 November 2026, after the October campaign and the 1 November hosted runs. JaCoCo 0.8.13 is attached to the Maven test JVM by both `pom.xml` files and writes its report during `mvn verify`. The [baseline record](../../evidence/coursework/lo34-coverage-2026-11-22-baseline/README.md) gives the commands, environment and commit; the per-class figures are in its two CSV files.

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

The provider's 14 branches match the 14 static directions counted from the disassembly, and all 14 were executed. This replaces the static count with a runtime measurement for that class. Executing a branch does not show that its outcome was checked; the frame and envelope assertions in the [V2 technique tests](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java) do that.

`DroneQueryService`, `DroneAvailabilityService` and six of the seven `DroneController` endpoints implement the drone query, availability and GeoJSON features of the original ILP service. None of R1-R7 concerns them and the planner does not call them, so I left them out of scope for the Java tests rather than writing tests without a requirement. The two services alone account for 221 of the 437 uncovered drone-service lines, and `DroneController` and `GeoJsonService` add another 67, which is why the service-wide figure is low. The seventh endpoint, `calcDeliveryPath`, is in scope: the Java tests reach it only through the empty-dispatch MVC test, and its other paths are exercised by the HTTP suites, where coverage is not measured. The out-of-scope endpoints are touched only by the baseline HTTP suite and the container smoke check.

For the in-scope classes, the unexecuted branches are the informative part. In `PathPlanningService` (60.9%) the unexecuted lines are the failed-return rejection (390-391), the greedy fallback's progress steps (540-543, 561-566), the maximum-cost and maximum-moves rejections (82, 267-269, 300), the multi-dispatch trip building (203-219) and the defensive re-check of a finished path (347-349, 361-370). The first three match gaps already listed in [LO4](LO4.md); the Java tests never combine several dispatches in one trip, which only the HTTP suites do. `ValidationService` at 60.3% and `GeometryService` at 70.0% show that the boundary and partition sets cover the selected coordinate classes but not every combination inside the compound polygon conditions. Branch coverage is used here to find untested logic; it cannot show missing logic, and I did not use it to select the October test inputs.

## Failure interpretation and yield

Earlier build setup failures stopped before test discovery. I did not count them as failed SUT assertions. The retained final behavioural Java reports contain no failures, errors or skips.

The fixed yield campaign consists of the two final Java component verification runs on 27 October. Of 49 discovered methods, I excluded the two original context-load checks by role, leaving 47 behavioural specifications. E is the number of distinct fully qualified behavioural JUnit methods in the nine retained reports. Internal frames, assertions and repeated runs do not add to E.

D counts distinct confirmed product-defect discoveries attributable to that campaign. I found none: D=0, E=47, so yield is 0/47. Deliberate 500/503 responses and connection refusals matched negative-test expectations. JVM warnings and build failures before discovery were not product discoveries. Existing cost/move/scheduling limitations were already known.

That means no confirmed discoveries in that campaign, not defect-free software or reliability. Later runs and diagnostics are not added retrospectively. The main remaining limits are the narrow reference, missing return/cap and transport cases, unmeasured runtime structure, undefined L95 and absent human interpretation.

## Additions on 22 November 2026

On 22 November I added six Java methods and one fix. They are reported here separately. None of the October counts or the 1 November catalogue figures above is changed by them, and no hosted run covers these commits yet; all results in this section are local.

| Method | Purpose | Result |
| --- | --- | --- |
| [`independentCrudModelCoversRemainingNoFlyAndBoundedTransitions`](../../area-editor-service/src/test/java/ilp/ilp_submission_3/CourseworkTechniqueTests.java) | R2: transitions M10, M12, M13 and M15 in the same independent model | Pass |
| [`everyEditorFailureClassHasItsStatusEnvelopeAndNoRawExceptionDetail`](../../area-editor-service/src/test/java/ilp/ilp_submission_3/ErrorCatalogueTests.java) | R7: failure classes E1-E9 | Pass, 9/9 |
| [`leakPatternRecognisesRawExceptionDetail`](../../area-editor-service/src/test/java/ilp/ilp_submission_3/ErrorCatalogueTests.java) | Calibrates the R7 checker; not a test of the application | Pass |
| [`everyPlannerFailureClassHasItsStatusFormatAndNoRawExceptionDetail`](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/ErrorCatalogueTests.java) | R7: failure classes E10-E12 | Pass, 3/3 |
| [`validRouteBesideTheAntimeridianIsPlannedWithoutLeavingTheCoordinateRange`](../../drone-service/src/test/java/ilp/ilp_submission_2/service/ReviewFindingTests.java) | R3 and review finding F5 | Failed before the fix, passes after it |
| [`sameRouteAwayFromTheAntimeridianIsPlanned`](../../drone-service/src/test/java/ilp/ilp_submission_2/service/ReviewFindingTests.java) | Control for F5 | Pass |

The [retained observations](../../evidence/coursework/lo3-additions-2026-11-22/README.md) hold the second CRUD trace, the twelve failure-class responses and the result lines of the full Java runs.

With the second trace, the CRUD model covers 18/18 transitions and 7/7 rejected mutations across two traces, compared with 14/18 and 5/7 in October. The R7 criterion defined in [LO1](LO1.md#requirements) is met by 12/12 failure classes. This shows the status, format and absence of raw exception detail for those twelve classes only; it says nothing about whether a person finds the messages useful.

The Java suites now contain 34 drone-service and 21 area-editor-service methods, 55 in place of 49. With the unchanged three Node, nine calibration, seven baseline HTTP and eleven coursework HTTP methods, the catalogue has 85 identities in place of 79. All 85 passed locally on 22 November.

The antimeridian test exposed a product defect: a valid dispatch from a depot within one move of longitude 180 was refused with an exception when any no-fly zone existed. The [review findings log](REVIEW_FINDINGS.md) records it as F5, and the [before and after output](../../evidence/coursework/lo51-review-2026-11-22/README.md) is retained. For this addition set I count five behavioural methods and one confirmed defect, a yield of 1/5. The calibration method is excluded because it does not test the application. I do not combine this with the October 0/47: the denominators differ, and this defect was predicted by the 30 October inspection and then confirmed by a test written for it, so it credits the review more than any test-selection technique.
