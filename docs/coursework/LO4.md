# LO4 Limitations and further testing

The tests give useful evidence for small, explicit domains. They leave gaps where the reference is narrow, a distinguishing input is missing or the quality criterion is undefined. The targets below were proposed after the recorded results; the earlier runs did not prospectively achieve them.

## Gaps and target comparison

For CRUD, I would target all 18 transitions and seven rejected mutations, compared with the recorded 14 and five. The four missing actions can expose different retention or publication faults even though every state was visited. This is relatively small work with the existing independent model. It was done on 22 November: a second trace covers M10, M12, M13 and M15, so the two traces together cover 18/18 transitions and 7/7 rejected mutations (see [LO3](LO3.md#additions-on-22-november-2026)). The October trace alone remains 14/18 and 5/7.

For the provider, the target is all 14 selected conditional directions with a trustworthy runtime report. Only static disassembly exists. The tool, source and class must match; source-directed inputs are not a runtime numerator. That was the position on 1 November. The 22 November JaCoCo measurement executed 14 of the provider's 14 branches; see [Structural coverage target](#structural-coverage-target).

For routes, the selected target is all 12 scenarios with complete nonempty or justified refusal observations. The retrospective [LO3 calculation](LO3.md#routes-and-faults) qualifies 7/12; the other five have partial, lower-level or missing evidence. Safe outward followed by failed return and exact System contact remained important omissions on 1 November; both were tested on 22 November, together with the bounded, blocked-start and blocked-target scenarios, so the combined count is 12/12 (see [LO3](LO3.md#route-scenarios-and-fault-cells)). Two separate witnesses are also needed for the unchanged 50,000 A* and greedy limits. Empty paths and 495 membership returns do not identify those exits.

For faults, the target is all 14 source/mechanism cells. Applying the [LO3 eligibility rule](LO3.md#routes-and-faults) gives 11/14 from 13 observations. Duplicate editor snapshot variants count once. Both refused-connection System witnesses and the editor held-body timeout were missing on 1 November and were added on 22 November, which makes the combined count 14/14. Empty-dispatch attempt absence also needs stronger evidence than server silence.

The 8/8 classes, 12/12 boundary slots and 29/29 source frames should be retained in later regression. Their small domains explain the target; passing them does not close wider input or geometry requirements.

## Review findings carried into the gaps

The [review findings log](REVIEW_FINDINGS.md) adds three gaps that the test results alone did not show. No test combines a returned path with a cost rejection, so the inconsistency between returned paths and totals (F6) is unobserved, and line 82 of the planner was never executed by the Java tests. No workload uses polygons with many vertices, so the quadratic text built for ring identity (F2) has no measurement. The second greedy scan (F3) is unreachable and will stay unexecuted whatever tests are added, which matters for the coverage target below. The longitude finding (F5) is no longer a gap: it was confirmed and fixed on 22 November.

## Structural coverage target

This target was set on 22 November 2026, after the [baseline measurement](../../evidence/coursework/lo34-coverage-2026-11-22-baseline/README.md) made the same day. It did not exist during the October campaign or the 1 November runs, so those runs were not planned against it and cannot be said to have met or missed it at the time.

The target applies to the classes that implement R1-R5: `PathPlanningService`, `GeometryService`, `RestrictedAreaProvider`, `AreaNormalizer` and `EditorAreaAdapter` in the drone service, and `ValidationService`, `AreaService` and `AreaController` in the editor. For each class the Java tests should execute at least 80% of its branches, and every branch left unexecuted should be listed with a reason: an unreachable defensive check, a path exercised only by the HTTP suites, or a named gap. For `RestrictedAreaProvider` the target is 100%, because it is the fail-closed gate for R5 and has only 14 branches.

I use branch coverage to find untested logic, not as a completion criterion. A goal below 100% with a justification for what is left is the approach the structural-testing lecture recommends for code that contains infeasible or defensive branches. The figure of 80% is a conventional round number and is not derived from a standard. I chose it because the editor's service and controller classes already exceeded it at the baseline, which shows it is attainable for code of this kind, and because it is far enough above the planner's 60.9% that the planner's unexecuted branches have to be examined one by one. There is no service-wide target: the drone-service denominator is dominated by the out-of-scope query and availability classes described in [LO3](LO3.md#structural-coverage).

| Class | Baseline branch coverage | Target | Met at baseline |
| --- | --- | --- | --- |
| `RestrictedAreaProvider` | 14/14 (100.0%) | 100% | Yes |
| `AreaService` | 26/30 (86.7%) | 80% | Yes |
| `AreaController` | 12/14 (85.7%) | 80% | Yes |
| `AreaNormalizer` | 78/102 (76.5%) | 80% | No |
| `GeometryService` | 56/80 (70.0%) | 80% | No |
| `EditorAreaAdapter` | 15/22 (68.2%) | 80% | No |
| `PathPlanningService` | 145/238 (60.9%) | 80% | No |
| `ValidationService` | 76/126 (60.3%) | 80% | No |

Five of the eight classes missed the target at the baseline. In `PathPlanningService` the maximum-cost rejection and the multi-dispatch trip building need only different fixture data, while the failed-return and greedy-fallback branches need the triggers discussed below, which were uncertain at the baseline; a failed-return trigger was found later that day. In `ValidationService`, `GeometryService`, `AreaNormalizer` and `EditorAreaAdapter` the missed branches sit inside compound conditions on null, missing and out-of-range operands; one input per operand that independently decides the outcome would cover them. The per-branch list of reasons had not been written at the baseline.

### Position after the 22 November additions

The [third snapshot](../../evidence/coursework/lo34-coverage-2026-11-22-final/) was taken after all tests added that day. `ValidationService` now meets the target; the tests that moved it were written because mutation testing showed that polygon validity was weakly checked, not to raise the figure. Four classes remain below 80%.

| Class | Baseline | After all additions | Target | Met |
| --- | --- | --- | --- | --- |
| `RestrictedAreaProvider` | 14/14 (100.0%) | 14/14 (100.0%) | 100% | Yes |
| `AreaService` | 26/30 (86.7%) | 26/30 (86.7%) | 80% | Yes |
| `AreaController` | 12/14 (85.7%) | 12/14 (85.7%) | 80% | Yes |
| `ValidationService` | 76/126 (60.3%) | 103/126 (81.7%) | 80% | Yes |
| `AreaNormalizer` | 78/102 (76.5%) | 79/102 (77.5%) | 80% | No |
| `GeometryService` | 56/80 (70.0%) | 56/80 (70.0%) | 80% | No |
| `EditorAreaAdapter` | 15/22 (68.2%) | 15/22 (68.2%) | 80% | No |
| `PathPlanningService` | 145/238 (60.9%) | 157/252 (62.3%) | 80% | No |

The planner's branch total grew from 238 to 252 because the F5 fix added a coordinate-range check.

### Unexecuted branches in the classes below the target

The table lists every line that JaCoCo reports with a missed branch in the four classes below 80%, grouped by cause. Line numbers are those of commit 450d9f8, and the number in brackets is the count of missed branches in the group. Each reason is one of three: the branch is unreachable or defensive, no input is known that triggers it, or it is reachable and simply not yet tested by a Java test. I did not add tests only to raise these figures.

| Class | Unexecuted branches (lines) | Reason | Action |
| --- | --- | --- | --- |
| `PathPlanningService` | 135, 136, 138, 140, 141, 146, 198, 199, 203, 207, 208, 215 (23): ordering several dispatches and building a multi-delivery trip | Not yet tested. Every Java test sends one dispatch; the HTTP suite sends two, where coverage is not measured | Add a two-dispatch Java test if multi-delivery trips become a requirement |
| `PathPlanningService` | 81, 223, 227, 258, 266, 268, 299 (10): maximum-cost and maximum-moves rejection, choice between drones by cost | Not yet tested. This is the accounting behind review finding F6 | Decide the F6 contract first, then test both sides of each rejection |
| `PathPlanningService` | 245, 250 (6): cooling and heating mismatch | Not yet tested in Java; the distinct-drones HTTP test exercises it | None planned; drone eligibility has no requirement |
| `PathPlanningService` | 107, 110, 111, 178, 185, 186, 587, 593, 594, 597, 598, 599, 610, 613, 614, 618, 619 (22): schedule lookups with missing lists, unknown drones, missing times and unavailable slots | Unreachable or defensive for the null checks, which guard against malformed ILP data; not yet tested for the unavailable-slot branches | None planned; availability has no requirement |
| `PathPlanningService` | 339, 340, 398, 408 (5): delivery point or last position within one move of the depot | Not yet tested | Add a test with a delivery point closer than 0.00015 to the depot |
| `PathPlanningService` | 333, 388 (2): final connection blocked after a path was found | Unreachable or defensive. The search returns a path only when its last position has a clear connection to the goal | Justified; no test |
| `PathPlanningService` | 346, 360, 366, 395 (5): re-check of a finished path, sampling inside a move, empty-trip guard | Unreachable or defensive. Every waypoint was already checked by the search, and no segment is longer than one move, so the sampling loop never runs | Justified; no test |
| `PathPlanningService` | 412, 488, 511 (3): goal inside a zone at search start, missing area list, start inside a zone in the segment check | Unreachable or defensive. Callers check the start and goal first, and the provider never returns a missing list | Justified; no test |
| `PathPlanningService` | 430, 541, 550, 552, 576, 577 (11): the 50,000-step limits and a greedy fallback that makes progress | No known triggering input. The greedy fallback can succeed only after the first search has exhausted its limit, which needs a very large obstacle field | Open; a workload large enough to exhaust the limit has not been built |
| `PathPlanningService` | 559, 562, 567 (4): second greedy scan | Unreachable or defensive. It repeats the test that has just failed (review finding F3) | Justified; candidate for removal |
| `PathPlanningService` | 461 (1): reaching a known position again by a shorter path | No known triggering input | Open |
| `PathPlanningService` | 483, 484 (3): candidate beyond longitude -180 or latitude +/-90 | Not yet tested. Only the +180 side has a test (F5) | Add the three mirrored cases |
| `GeometryService` | 20, 27, 34, 39 (9): input validation of the distance, closeness and next-position endpoints | Not yet tested. These inherited endpoints are outside R1-R7 | None planned |
| `GeometryService` | 59, 63, 68, 82, 87, 91, 92 (13): invalid position, missing region, short or open ring, invalid vertex in the point-in-region check | Not yet tested for the individual operands. The planner passes only normalised areas, so these guard the public endpoint | Add one input per operand if the geometry endpoint is brought into scope |
| `GeometryService` | 123, 126 (2): point on the line of an edge but beyond its ends | Not yet tested. Mutation testing shows the same weakness in this method | Add points just before and just after each end of an edge; this supports R3 |
| `AreaNormalizer` | 12, 15, 16, 17, 20, 21, 22 (11): missing area, limits, vertex or coordinate; non-finite and out-of-range values | Not yet tested for each operand. The invalid-area fault cases exercise one operand | Add one malformed area per operand; this supports R5 |
| `AreaNormalizer` | 25, 26, 32 (4): ring with a single vertex, fewer than three vertices, repeated vertex | Not yet tested | Add the same cases as `PolygonValidityTests` through the normaliser |
| `AreaNormalizer` | 66, 67, 75 (8): an endpoint of one segment lying on the other | Not yet tested. Two of the four touching arrangements are exercised | Add the two missing arrangements; this supports R3 |
| `EditorAreaAdapter` | 8, 11, 12, 15, 16 (7): missing area, missing limits, missing lower or upper limit, negative lower limit | Not yet tested for each operand | Add a table-driven test with one malformed editor area per operand; this supports R5 |

Of the 149 missed branches in these four classes, 14 are in code that I judge unreachable or defensive, 12 have no known triggering input, 22 are the schedule lookups that mix defensive null checks with untested cases, and 101 are reachable but untested. The untested ones that bear on a requirement are the geometry and normalisation cases marked R3 and R5; they are the first to add. Leaving out the 14 unreachable or defensive branches and the 12 with no known input would raise the planner only to 157/226 (69.5%), so the target cannot be met there without the multi-dispatch and accounting tests.

## How the testing could improve

Start with missing model actions and stronger bounded/start/target System observations, using full independent state and meaningful positive controls. These can progress while harder triggers are investigated. Both were done on 22 November (18/18 transitions and the bounded, blocked-start and blocked-target scenarios); what comes first now is stated at the end of the [unexecuted-branch list](#unexecuted-branches-in-the-classes-below-the-target).

For failed return and caps, first establish valid data that reaches the intended stage and a test-scoped way to observe the exit. I wrote on 1 November that static routes may allow retracing, so that a natural failed-return trigger was uncertain. On 22 November a trigger was found: a delivery point inside a cup whose only opening lies between two legal move directions. The caps are still unobserved. Do not lower caps or change the planner just to obtain a witness.

For geometry, validate a small rotated convex ring, a concave ring and contact/small-scale controls before broader System tests. The rectangle reference cannot judge arbitrary shapes. Preserve unresolved cases rather than tune tolerances to the observed answer.

For transport, keep earlier endpoints healthy and observe the actual client attempt. Making the whole ILP base unavailable fails too early. Editor timeout needs a direct held-body endpoint because the forwarding proxy has its own timeout. Cleanup must release owned work after failure.

## What mutation testing adds

The coverage figures say which code the Java tests execute. The [mutation scores](LO3.md#mutation-testing) say how often the tests notice when that code is changed: 59.0% of 468 seeded faults in the drone service's in-scope classes and 64.5% of 183 in the editor's, measured on 22 November before any test was written in response. After the six methods written in response the figures are 59.4% of 468 and 77.1% of 175. In the first run about one executed mutant in three survives in the drone service (test strength 66.2%), so a substantial part of the code that is executed is not checked closely enough to detect a wrong operator or a shifted boundary.

Treated as an estimate of residual faults, the scores carry little weight here. The method assumes that seeded faults are detected at the same rate as real ones. With one real defect found in the drone service and none in the editor, the arithmetic gives less than one remaining fault in the first and nothing at all for the second, and neither number means much. The scores are more useful as a map: `RestrictedAreaProvider` is at 8/8, while the geometric predicates that R3 depends on have the most survivors. I set no mutation target on 22 November. A figure chosen after seeing the result would only restate the result.

## Performance and human evidence

Until 22 November, performance had no justified L95 and no measurement, and the rest of this paragraph was written as a proposal. Define an acceptable-wait basis, fixed workload/environment, warm-up and outcome rules before evaluation. Use a separate pilot, monotonic submission-to-body timing and a checked p95 calculation. Keep failed/censored outcomes visible; fast failures cannot count as successful latency.

On 22 November 2026 I set the R6 limit and then measured against it. The limit of 1000 ms for the 95th percentile, the two workloads and the validity rule are stated in [LO1](LO1.md#requirements) and were committed before any timing was collected. The [measurement record](../../evidence/coursework/lo4-performance-2026-11-22/README.md) holds the script's raw data and summary.

| Workload | Measured requests | Invalid responses | Median | p95 | 95% bootstrap interval for p95 | Limit | Met |
| --- | --- | --- | --- | --- | --- | --- | --- |
| W1 direct route | 600 | 0 | 30.9 ms | 46.9 ms | 46.4 to 48.4 ms | 1000 ms | Yes |
| W2 detour round a thin zone | 600 | 0 | 30.6 ms | 46.4 ms | 43.5 to 47.0 ms | 1000 ms | Yes |

Each workload was measured in three runs with freshly started services, with 20 warm-up requests discarded and 200 measured per run. The percentile uses the nearest-rank method, and the interval is a percentile bootstrap with 10,000 resamples. The upper end of each interval is far below the limit, so sampling variation does not affect the conclusion for these workloads on this machine.

The result is narrow. One client sent requests one after another on the same machine as the services, the ILP service was a local fixture, and both routes are a few moves long. It does not cover concurrent requests, network latency to the real ILP service, long routes or many restricted areas, and requests within a run are not independent samples. The two workloads do not discriminate against the limit. The observed p95 is about one twentieth of 1000 ms, so the result would look the same whether the planner has ample margin or the limit is simply too loose for inputs this small. A workload at realistic delivery scale is missing: longer routes, several dispatches in one request and many restricted areas. I have no data from which to derive one, and until it exists R6 is shown only for W1 and W2. The inefficiencies recorded as review findings F1 and F2 had no visible effect at this scale.

Error interpretation needs suitable roles and nonleading tasks. Ask what happened and what action follows, with agreed judging rules and voluntary participation. Status/string tests and an expert walkthrough cannot establish user satisfaction.

These studies have their own prerequisites. Model checks are relatively cheap; causal transport costs more; natural triggers and wider geometry are uncertain. Future records also need matching source/build identity and owned-process cleanup.

The SUT still has in-memory state, 2D routing, incomplete scheduling and known cost/maxMoves limitations. The map's above/below wording overstates the planner; HTTP tests did not assess browser interaction. The improvements above are proposals, not completed experiments.
