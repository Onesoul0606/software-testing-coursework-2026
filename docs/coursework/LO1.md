# LO1 Requirements and test choices

I focused on how an accepted area edit affects a delivery route. The main roles are an area editor, a dispatch operator and an API consumer. These come from the project description and my analysis, not interviews. The original ILP assignment specification was not independently available.

## Requirements

1. **R1 Valid areas.** Accept a nonblank name, no-fly or restricted type, integer limits and finite coordinates in longitude [-180,180] and latitude [-90,90]. No-fly requires 0/-1; restricted requires 0 <= lower < upper. A simple ring needs three distinct vertices and closes once. Invalid input should return 400 without publication.
2. **R2 Consistent state.** Accepted CRUD calls should expose the last accepted record. Updates retain ID, createdAt and omitted/null fields. Rejected updates preserve state. Delete removes only its ID; later access returns 404. This covers one running instance, not persistence.
3. **R3 Safe returned routes.** Every nonempty path should avoid no-fly interiors and boundaries, including final and return connections. Incomplete paths should be withheld rather than joined by an arbitrary jump. Return uses strict distance below 0.00015 with a clear remaining connection. Search completeness is not promised.
4. **R4 Preserved source meaning.** Both restriction sources should contribute. Exact rings with equal limits deduplicate despite rotation/reversal, keeping original metadata. Different geometry or limits must survive ID/name collisions. Bounded limits remain data.
5. **R5 Honest refusal.** An unavailable or invalid required restriction source should cause 503, not successful routing with incomplete data. Valid empty lists and empty dispatch are different from failure.
6. **R6 Response time.** For each workload below, the 95th percentile of the time from sending a valid `POST /api/v1/calcDeliveryPath` request to receiving its complete response should be at most 1000 ms. The workloads run in one environment: both services started from the built JARs on one machine, the original ILP service replaced by the local fixture, and one client sending requests one after another. W1 is a single dispatch to (0.0009, 0) from a depot at (0, 0) with no restriction near the route. W2 is the same dispatch with a thin no-fly zone across the direct route, so that both legs need a detour. Each run discards 20 warm-up requests and then measures at least 200. A measured request counts only if it returns 200 with a nonempty flight path; any other response is a violation and stays in the sample.
7. **R7 Useful errors.** Clients should distinguish invalid input, missing state and dependency failure without raw exception details. V3 uses its success/data/error envelope; V2 retains generic dependency 503 and empty 400. The measurable part is a catalogue of twelve client-visible failure classes, E1-E12: nine for the editor (invalid create by type and by geometry, malformed JSON, non-numeric identifier, retrieve, update and delete of an absent area, invalid update, unexpected failure) and three for the planner (malformed dispatch body, unavailable restriction source, dispatch without coordinates). Each class should return its specified status, use its service's error format, and contain no stack frame, exception type or Java package name. The result is the number of classes out of twelve that meet all three conditions. Automatic checks do not prove human understanding.

The identifiers R1-R7, the R6 workloads and limit, and the R7 catalogue were added on 22 November 2026; the wording of R1-R5 is otherwise unchanged. The R6 limit was set after the October campaign and the 1 November runs but before any response time had been measured. One second is the commonly cited limit for a response that does not interrupt a user's train of thought, which fits an operator waiting for a route; it is a single-user local figure, not a production service level. The table under Traceability below follows each requirement to its tests and results.

The first five concern functions, safety, integrity and robustness. The last two cover measurable and qualitative quality. I prioritised unsafe routes and unknown restrictions because a successful-looking result could conceal a more serious problem.

## Test levels

At Unit level, `ValidationTests` checks coordinate and polygon decisions directly. At Integration level, `AreaApiTests` checks real binding, validation and state publication through MVC. At System level, `tests/integration/test_coursework_routes.py` runs both services and Vite over HTTP, replacing only controlled external boundaries.

These observations are complementary. A correct validator does not prove that JSON binding preserved the input. A correct segment helper does not show that the planner used every restriction. MockMvc and mocked fetch are not browser tests.

Source combination is an Integration concern at the provider/adapter boundary; the source-frame tests in the drone service's `CourseworkTechniqueTests` check actual conversion and merging with controlled suppliers. Dependency refusal also needs System evidence from healthy prerequisites through to a public 503. Response time and human error interpretation concern the complete client-visible outcome; lower-level timings or handler assertions cannot establish them.

## Choices and their limits

I used partitions and adjacent boundary values to target missing checks and wrong inequalities. Source combinations test collisions, duplicate rings and altitude meaning together. An independent accepted-state model checks rejected updates and unaffected records. Rotation/reversal relations check identity without requiring one literal route.

For route safety I used a separate rectangle/segment reference rather than calling production geometry again. Targeted source faults keep earlier prerequisites healthy, so a 503 can be linked to the intended failure. Positive controls prevent empty output from passing as safe.

Random inputs could broaden the search but need reliable expected results; invalid polygons may repeatedly stop at the same early guard. Complete branch coverage could still miss absent logic. The rectangle reference is easier to inspect but does not support general polygons or every Java rounding effect. Performance and human interpretation need separate evidence.

LO3.md reports the actual coverage of these choices. The structure follows the course's LO1 criteria and the requirements and test-selection lectures.

## Traceability

| Requirement | Level | Approach | Main tests | Latest result |
| --- | --- | --- | --- | --- |
| R1 Valid areas | Unit, Integration | Partitions and adjacent boundary values; binding and validation through MVC | `ValidationTests`, `PolygonValidityTests`, `AreaApiTests` | 8/8 coordinate classes and 12/12 boundary slots |
| R2 Consistent state | Integration, System | Independent state model, transition coverage | `CourseworkTechniqueTests` (editor), `AreaApiTests` | 18/18 transitions across two traces (14/18 in October) |
| R3 Safe returned routes | Unit, Integration, System | Geometry predicates; independent rectangle and segment reference, calibrated first | `GeometryRegressionTests`, `PathPlanningRegressionTests`, `FailedReturnTests`, `ReviewFindingTests`, `EnclosingZoneTests`, `tests/integration/test_coursework_routes.py`, `tests/integration/test_route_reference.py` | 12/12 route scenarios (7/12 on 1 November); one defect (F5) found and fixed |
| R4 Preserved source meaning | Integration, System | Constrained combinations of source frames | `CourseworkTechniqueTests` (drone service), `RestrictedAreaProviderTests` | 29/29 frames; 14/14 provider branches executed |
| R5 Honest refusal | Integration, System | Targeted faults with healthy prerequisites; fault cells of two origins by seven mechanisms | `CourseworkInstrumentationTests`, `tests/integration/test_coursework_routes.py` | 14/14 fault cells (11/14 on 1 November) |
| R6 Response time | System | Repeated timed requests for two workloads; p95 with a bootstrap interval | `tests/performance/measure_response_time.py` | p95 between 46.4 and 61.3 ms over four measurements, against 1000 ms |
| R7 Useful errors | Integration, System | Catalogue of twelve failure classes with a three-part check | `ErrorCatalogueTests` (both services), `ErrorResponseBaselineTests` | 12/12 failure classes; human understanding not measured |

The first level named for R1, R2 and R4 is their main level. R3, R5 and R6 are requirements on the complete system, and their lower-level tests support the System evidence. The seven basic HTTP tests in `tests/integration/test_system.py` also bear on R2 (the methods whose names begin `test_b` and `test_e`), R4 (`test_c`, `test_d`) and R5 (`test_f`, `test_z`); `test_a` checks inherited endpoints that none of R1-R7 concerns. The target for R7 is 12/12 failure classes; it was set on 22 November 2026 together with the catalogue.

The Java tests run in the V2 and V3 build stages of the pipeline and the HTTP suites in their own gates. The response-time script and the mutation profile are not CI stages. R3 has no test that reaches either 50,000-step search limit, and for the two refused-connection fault cells of R5 the evidence is a closed listener, not a journalled request. The context-load tests, the three Node tests and the nine calibration tests support the suite but trace to no requirement.
