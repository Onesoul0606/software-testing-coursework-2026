# LO4 Limitations and further testing

The tests give useful evidence for small, explicit domains. They leave gaps where the reference is narrow, a distinguishing input is missing or the quality criterion is undefined. The targets below were proposed after the recorded results; the earlier runs did not prospectively achieve them.

## Gaps and target comparison

For CRUD, I would target all 18 transitions and seven rejected mutations, compared with the recorded 14 and five. The four missing actions can expose different retention or publication faults even though every state was visited. This is relatively small work with the existing independent model. It was done on 22 November: a second trace covers M10, M12, M13 and M15, so the two traces together cover 18/18 transitions and 7/7 rejected mutations (see [LO3](LO3.md#additions-on-22-november-2026)). The October trace alone remains 14/18 and 5/7.

For the provider, the target is all 14 selected conditional directions with a trustworthy runtime report. Only static disassembly exists. The tool, source and class must match; source-directed inputs are not a runtime numerator. That was the position on 1 November. The 22 November JaCoCo measurement executed 14 of the provider's 14 branches; see [Structural coverage target](#structural-coverage-target).

For routes, the selected target is all 12 scenarios with complete nonempty or justified refusal observations. The retrospective [LO3 calculation](LO3.md#routes-and-faults) qualifies 7/12; the other five have partial, lower-level or missing evidence. Safe outward followed by failed return and exact System contact remain important omissions. Two separate witnesses are also needed for the unchanged 50,000 A* and greedy limits. Empty paths and 495 membership returns do not identify those exits.

For faults, the target is all 14 source/mechanism cells. Applying the [LO3 eligibility rule](LO3.md#routes-and-faults) gives 11/14 from 13 observations. Duplicate editor snapshot variants count once. Both refused-connection System witnesses and editor held-body timeout remain missing. Empty-dispatch attempt absence also needs stronger evidence than server silence.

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

Five of the eight classes miss the target. In `PathPlanningService` the maximum-cost rejection and the multi-dispatch trip building need only different fixture data, while the failed-return and greedy-fallback branches need the triggers discussed below, which are uncertain. In `ValidationService`, `GeometryService`, `AreaNormalizer` and `EditorAreaAdapter` the missed branches sit inside compound conditions on null, missing and out-of-range operands; one input per operand that independently decides the outcome would cover them. The per-branch list of reasons has not been written yet, so the second half of the target is unmet for every class.

## How the testing could improve

Start with missing model actions and stronger bounded/start/target System observations, using full independent state and meaningful positive controls. These can progress while harder triggers are investigated.

For failed return and caps, first establish valid data that reaches the intended stage and a test-scoped way to observe the exit. Static routes may allow retracing, so a natural failed-return trigger is uncertain. Do not lower caps or change the planner just to obtain a witness.

For geometry, validate a small rotated convex ring, a concave ring and contact/small-scale controls before broader System tests. The rectangle reference cannot judge arbitrary shapes. Preserve unresolved cases rather than tune tolerances to the observed answer.

For transport, keep earlier endpoints healthy and observe the actual client attempt. Making the whole ILP base unavailable fails too early. Editor timeout needs a direct held-body endpoint because the forwarding proxy has its own timeout. Cleanup must release owned work after failure.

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
