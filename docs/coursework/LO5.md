# LO5 Code review and automation

## Applied review

I inspected route construction and restriction acquisition on 30 October 2026 using the checklist in `evidence/lo5/review-checklist/checklist-before-inspection.json`. I worked from contracts, then control/data flow and resources, and finally checked alternative explanations. This was a single-reviewer inspection. The saved checklist timestamp states its date; it does not independently establish when the checklist was first written.

I checked contracts, loop/exit boundaries, complete route connections, failure propagation, copying and identity, coordinate assumptions, resource use and diagnosis. The inspection produced six findings:

| Finding | Location | Criterion | Severity | What happened |
| --- | --- | --- | --- | --- |
| F1 Path reconstruction prepends to an `ArrayList`, so the work is quadratic | `PathPlanningService.java:527` | RC-07 Complexity and resources | Cosmetic | Deferred; no timing effect was observed |
| F2 Canonical ring identity keeps 2n full strings before choosing the minimum | `AreaNormalizer.java:49-57` | RC-07 Complexity and resources | Cosmetic | Deferred; it needs a workload with large polygons to matter |
| F3 The greedy fallback repeats the same sixteen-direction scan | `PathPlanningService.java:559-570` | RC-02 Control flow and termination | Cosmetic | Deferred; the second scan is unreachable code |
| F4 Normalisation errors lack stable source, entry and rule fields | `AreaNormalizer.java:12-40`, `EditorAreaAdapter.java:8-18` | RC-08 Testability and maintenance | Cosmetic | Deferred; it affects private diagnosis only |
| F5 A search move within one step of longitude +/-180 or latitude +/-90 left the valid range and reached region validation, so a valid dispatch was refused | `PathPlanningService.java:442-445`, `:550`, `:562` | RC-06 Numerical and boundary behaviour | Severe, within a narrow input region | Fixed on 22 November 2026, test first: commit 6950c16 adds the failing `ReviewFindingTests`, commit 8406866 skips out-of-range candidates |
| F6 A path is added to the response before the cost check, so a path rejected on cost stays in the response while the totals omit it | `PathPlanningService.java:65`, `:81-83`, `:299` | RC-01 Requirements and contract | Moderate | Deferred; a known limitation of the original service that needs a requirement decision |

The criterion is the checklist entry under which the finding was recorded. Line references are to commit 8406866. Severity uses four levels: critical, severe, moderate and cosmetic. The table was written on 22 November 2026; at the inspection F5 was an unexecuted risk, and the output before and after its fix is in `evidence/lo5/review-f5-fix/`. One of the six findings was confirmed as a defect and fixed. None concerns a route entering a no-fly zone. The inspection did not measure how often any of these occur, and a single reviewer who already knew the code is more likely to miss problems than an independent one.

I also checked alternative explanations. Final-connection and return-clearing guards exist; invalid source failures propagate; A* improvements create new nodes rather than rewriting queued scores. Missing tests do not prove these mechanisms are absent.

Inspection identifies code mechanisms that passing examples may miss. It does not measure incident rates or performance benefit. None of these findings was added retrospectively to the Java campaign's 0/47 yield.

## CI construction and automation

The workflow (`.github/workflows/ci.yml`) extends an inherited pipeline (`evidence/lo5/ci-before/ci-before.yml`). It adds explicit tool/action choices, identity recording, nonempty clean Java verification, reference/coursework HTTP gates, bounds, cleanup and diagnostic retention. New workflow artifacts are retained for 90 days; selected records from the first hosted run are also kept in this repository.

One sequential job avoids transferring JARs and sharing mutable fixtures between jobs. Calibration precedes route judgements; builds and frontend dependencies precede HTTP. Parallel jobs could save time, but no measured bottleneck justified the extra coordination.

`tests/ci/run_suite.py` discovers exact identities and records actual unittest outcomes in an owned worker. Missing/import-invalid/zero/under-minimum discovery, skips, errors, cleanup failures and timeout cannot pass. The supervisor checks the record against the actual worker exit. Fresh output directories protect earlier results.

The helper controls (`evidence/lo5/failure-propagation/failure-propagation.json`) cover fourteen cases: thirteen failure or ownership situations, including skipped tests, collection failure, interruption, timeout and missing Java, and one passing control. These controlled automation checks are separate from the test catalogue and are not SUT defects.

## Verification results

### Hosted execution

The 1 November GitHub Actions run (run 41258347505) checked out clean commit 9abc9a4 on Ubuntu 24.04. All stages passed: 49 Java methods, three Node methods, nine calibration methods, seven baseline HTTP methods and eleven coursework HTTP methods. Real application containers also passed the fixture-based deployment smoke check, including the nginx proxy and no-fly CRUD route effects. This does not test the live external ILP deployment or browser interaction.

Selected files were copied unchanged from artifact `ci-diagnostics-41258347505-1` into `evidence/lo5/hosted-run-41258347505/`:

- Checkout/toolchain identity (`identity.txt`), configuration hashes (`config.sha256`) and built JAR hashes (`jars.sha256`) link the execution to its source and builds.
- Calibration (`oracle/summary.json`) and HTTP gate results (`coursework-http/summary.json`) record actual outcomes and clean Git status. The HTTP environment (`coursework-http/environment.json`) records the same JAR hashes and selected source hashes.
- HTTP cleanup (`coursework-http/http/cleanup.json`) records owned process exits, no live server threads or requests, and no cleanup errors. Container cleanup (`cleanup-status.txt`) records zero exits for logs and down.

Hosted setup, tests, normal cleanup and diagnostic upload succeeded in this run. This verifies the submitted implementation at that commit; it does not recover missing build identity for the older observations.

### Earlier local and synthetic controls

The 30 October partial local replay (`evidence/lo5/pipeline-replays/positive/local-partial-replay.json`) ran YAML shell blocks through Git Bash. Its host build/test blocks returned zero. The calibration gate (`positive/gates/oracle/summary.json`) records nine passes and the coursework HTTP gate (`positive/gates/coursework-http/summary.json`) records eleven. Node and baseline HTTP output are in the same folder (`step-09.stdout` and `step-10.stderr`).

Docker config parsed, but daemon calls failed (`positive/step-12.stderr`), so up/smoke did not run and the aggregate local path failed. This was Windows with local tools, not the configured Ubuntu/Node 22 hosted environment.

Selected negative controls show different failure mechanisms. The import, timeout, all-skipped and collector-error controls are recorded in `evidence/lo5/failure-propagation/failure-propagation.json`:

- In an isolated copy, I replaced the existing analytic-crossing calibration method on its test class with a function calling `self.fail('VFY-LO5-07 isolated assertion stimulus')`. The output (`evidence/lo5/pipeline-replays/oracle-assertion/step-06.stdout`) records one failure among nine tests and gate exit 1. The trace (`replay.json`) marks later ordinary stages as skipped in the local model.
- A module-level `RuntimeError` during import gives `IMPORT_ERROR` and gate exit 2 in the import control.
- The timeout-owned-child control uses a one-second gate bound with a parent and child that sleep for 60 seconds. It records gate exit 124 and the owned child dead. This checks automation timeout and cleanup, not SUT latency.
- The all-skipped control records nine skips, zero non-skipped methods and gate exit 1.
- The collector-error control makes `runner.json` a directory. Its stderr (`probes/collector-error/stderr.log.txt`) prints nine tests OK before the record write raises `PermissionError`; the collector-error result records gate exit 3.
- The synthetic Docker case (`evidence/lo5/pipeline-replays/container-cleanup/`) used a command stub and reused the earlier successful prefix. Its stimulus expected startup exit 17, logs exit 9 and a `down` attempt. The trace records startup 17 and cleanup 1. The individual `down` result is not established, and real containers were not started.

These are controlled automation tests, not product defects. The saved helper-control implementation (`check_failures.py`) defines the wrapper inputs and exit checks; its historical `coursework-http-windows/http/cleanup.json` and `owned-processes.json` inputs are not retained, so it cannot independently replay all fourteen controls from this submission. The actual workflow attempts logs and down separately after an attempted container stage. Experiment-driver success does not turn a failed gate into a pass.

Hosted failure injection, cancellation and recovery from runner loss remain unverified. Automation repeats selected tests; it does not supply results that no test produces. The return, runtime-coverage and performance results that were missing on 1 November came from tests and measurements added on 22 November; the response-time script and the mutation profile are run by hand and are not pipeline stages. The search-limit and human results are still missing.
