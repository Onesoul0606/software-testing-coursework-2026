# LO4 Limitations and further testing

The tests give useful evidence for small, explicit domains. They leave gaps where the reference is narrow, a distinguishing input is missing or the quality criterion is undefined. The targets below were proposed after the recorded results; the earlier runs did not prospectively achieve them.

## Gaps and target comparison

For CRUD, I would target all 18 transitions and seven rejected mutations, compared with the 14 and five recorded in October. A second trace on 22 November covers the four missing transitions, so the two traces together cover 18/18 transitions and 7/7 rejected mutations.

For the provider, the target is all 14 selected conditional directions with a trustworthy runtime report. On 1 November only the static disassembly existed. The 22 November JaCoCo measurement executed 14 of the provider's 14 branches.

For routes, the selected target is all 12 scenarios with complete observations. The retrospective count gave 7/12 on 1 November. The five missing scenarios, among them the failed return and exact contact, were tested on 22 November, so the combined count is 12/12. The two 50,000-step limits of the A* search and the greedy fallback still have no witness.

For faults, the target is all 14 source/mechanism cells. The count was 11/14 from 13 observations on 1 November. Both refused-connection cells and the editor held-body timeout were added on 22 November, which makes the combined count 14/14.

The 8/8 classes, 12/12 boundary slots and 29/29 source frames should be kept in later regression. Passing them does not close wider input or geometry requirements.

Other gaps remain. The rectangle reference cannot judge arbitrary shapes. No test combines a returned path with a cost rejection, so the inconsistency between returned paths and totals (review finding F6) is unobserved. No workload uses polygons with many vertices, so the quadratic text built for ring identity (F2) has no measurement.

## Structural coverage target

This target was set on 22 November 2026, after the baseline measurement made the same day (`evidence/lo3/coverage/baseline/`). It did not exist during the October campaign or the 1 November runs, so those runs were not planned against it.

The target applies to the eight classes that implement R1-R5. For each class the Java tests should execute at least 80% of its branches, and every branch left unexecuted should be listed with a reason. For `RestrictedAreaProvider` the target is 100%, because it is the fail-closed gate for R5 and has only 14 branches. I use branch coverage to find untested logic, not as a completion criterion. The figure of 80% is a conventional round number and is not derived from a standard. I chose it because the editor's service and controller classes already exceeded it at the baseline, and because it is far enough above the planner's 60.9% that the planner's unexecuted branches have to be examined one by one.

## Position after the 22 November additions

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

The third snapshot (`evidence/lo3/coverage/final/`) was taken after all tests added that day. Five of the eight classes missed the target at the baseline. `ValidationService` now meets it; the tests that moved it were written because mutation testing showed that polygon validity was weakly checked, not to raise the figure. Four classes remain below 80%. The planner's branch total grew from 238 to 252 because the F5 fix added a coordinate-range check.

## Unexecuted branches

The four classes below the target miss 149 branches. I looked at each line that JaCoCo reports with a missed branch and grouped them by reason:

- 14 are in code that I judge unreachable or defensive, for example the re-check of a finished path and the second greedy scan (review finding F3). Action: none; no test is planned for them.
- 12 have no known triggering input: the 50,000-step limits and a greedy fallback that makes progress, which needs a very large obstacle field, and one case of reaching a known position again by a shorter path. Action: they stay open until such a workload is built.
- 22 are schedule lookups that mix defensive null checks with untested cases. Action: none is planned, because availability has no requirement.
- 101 are reachable but not yet tested by a Java test. Examples are the building of a multi-delivery trip (23 branches, which only the HTTP suite exercises), the cost and move-limit rejections behind F6 (10 branches), the point-on-segment and touching-segment cases in `GeometryService` and `AreaNormalizer`, and the checks on each operand of a malformed area. Action: first add points just before and after each end of an edge and the two missing touching arrangements, which support R3, and one malformed area per operand in `AreaNormalizer` and `EditorAreaAdapter`, which supports R5; the multi-delivery and accounting tests wait for a requirement decision.

The untested ones that bear on a requirement are these geometry cases (R3) and malformed-area cases (R5); they are the first to add. Leaving out the 14 unreachable or defensive branches and the 12 with no known input would raise the planner only to 157/226 (69.5%), so the target cannot be met there without the multi-dispatch and accounting tests. I did not add tests only to raise these figures.

## How the testing could improve

The search limits need a workload large enough to exhaust them. The caps should not be lowered, and the planner should not be changed, just to obtain a witness. For geometry, a small rotated convex ring, a concave ring and contact controls should be validated before broader System tests, which needs a reference that handles more than rectangles. For transport, the actual client attempt should be observed, because a server journal shows only what was received.

## What mutation testing adds

Coverage says which code the Java tests execute. The mutation scores in LO3.md say how often the tests notice when that code is changed: 59.0% of 468 seeded faults in the drone service's in-scope classes and 64.0% of 175 in the editor's in the first run (the editor figure is from the clean re-run described in LO3.md). About one executed mutant in three survives in the drone service (test strength 66.2%). As an estimate of residual faults the scores carry little weight here, with one real defect found. They are more useful as a map: the geometric predicates that R3 depends on have the most survivors. I set no mutation target on 22 November, because a figure chosen after seeing the result would only restate the result.

## Performance and human evidence

Until 22 November, performance had no justified limit and no measurement. On that day I set the R6 limit and then measured against it. The limit of 1000 ms for the 95th percentile, the two workloads and the validity rule are stated in LO1.md and were committed (c846ec7) before any timing was collected. After that commit, at 02:06 on 22 November, two short pilot runs (20 and 10 requests per workload) were made to check the script; they were not kept as evidence. The data is in `evidence/lo4/response-time/`.

| Workload | Measured requests | Invalid responses | Median | p95 | 95% bootstrap interval for p95 | Limit | Met |
| --- | --- | --- | --- | --- | --- | --- | --- |
| W1 direct route | 600 | 0 | 30.9 ms | 46.9 ms | 46.4 to 48.4 ms | 1000 ms | Yes |
| W2 detour round a thin zone | 600 | 0 | 30.6 ms | 46.4 ms | 43.5 to 47.0 ms | 1000 ms | Yes |

Each workload was measured in three runs with freshly started services, with 20 warm-up requests discarded and 200 measured per run. The percentile uses the nearest-rank method, and the interval is a percentile bootstrap with 10,000 resamples.

Requests within one run are not independent of each other, and the 600 requests of a workload come from three runs in one session. The bootstrap interval therefore covers only the variation within those runs, not the difference between sessions. On 23 November 2026 I ran the same script three more times, one after another, at commit 901f994 with the same defaults (`evidence/lo4/response-time-repeat/`). The pooled p95 of the three repeats was 60.5, 60.7 and 61.1 ms for W1 and 57.7, 61.3 and 60.3 ms for W2, each from 600 requests with no invalid response. Over the four measurements the p95 lies between 46.4 and 61.3 ms, so the interval of the first session does not contain the later values. All of them are far below the limit.

The result is narrow. One client sent requests one after another on the same machine as the services, the ILP service was a local fixture, and both routes are a few moves long. The two workloads do not discriminate against the limit: every observed p95 is less than one fifteenth of 1000 ms. A workload at realistic delivery scale is missing, with longer routes, several dispatches in one request and many restricted areas.

Error interpretation needs suitable roles and nonleading tasks with real users. Status and string tests cannot establish that people understand the messages.
