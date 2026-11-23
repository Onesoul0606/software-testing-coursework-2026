# LO5 Code review and automation

## Applied review

I inspected route construction and restriction acquisition on 30 October 2026 using the [checklist](../../evidence/coursework/lo51/checklist-before-inspection.json). I worked from contracts, then control/data flow and resources, and finally checked alternative explanations. This was a single-reviewer inspection. The saved checklist timestamp states its date; it does not independently establish when the checklist was first written.

I checked contracts, loop/exit boundaries, complete route connections, failure propagation, copying and identity, coordinate assumptions, resource use and diagnosis. The main findings were:

- [Path reconstruction](../../drone-service/src/main/java/ilp/ilp_submission_2/service/PathPlanningService.java) prepends to an ArrayList, shifting m(m-1)/2 references for m positions. Order is correct, but work is quadratic.
- [Canonical ring identity](../../drone-service/src/main/java/ilp/ilp_submission_2/integration/AreaNormalizer.java) retains 2n full candidate strings before choosing the minimum. Work and retained text grow quadratically; heap or latency impact was not measured.
- Greedy fallback repeats the same sixteen-direction scan after no clear finite candidate was found. With stable restrictions and deterministic geometry, it cannot rescue that case.
- Several normalisation errors lack stable private source/entry/rule fields. Causes and stack locations can survive, so diagnostic information is not entirely lost.
- A generated eastward candidate from longitude 179.99999 can exceed 180 and reach throwing validation before a legal westward alternative. At the inspection this was an unexecuted domain/availability risk, not a confirmed flight-safety violation.
- A path is added before actual cost rejection, which can leave returned paths while totals omit them. Post-detour maxMoves is not rechecked. These were already known limitations.

Each finding is recorded with its location, checklist criterion, severity, evidence and disposition in the [review findings log](REVIEW_FINDINGS.md), written on 22 November 2026. On that day the longitude finding was confirmed by a test and fixed test-first; the description above gives its status at the inspection. The other five findings are deferred there with reasons.

I also checked alternative explanations. Final-connection and return-clearing guards exist; invalid source failures propagate; A* improvements create new nodes rather than rewriting queued scores. Missing tests do not prove these mechanisms are absent.

Inspection identifies code mechanisms that passing examples may miss. It does not measure incident rates or performance benefit. None of these findings was added retrospectively to the Java campaign's 0/47 yield.

## CI construction and automation

The [workflow](../../.github/workflows/ci.yml) extends an [inherited pipeline](../../evidence/coursework/lo52/ci-before.yml). It adds explicit tool/action choices, identity recording, nonempty clean Java verification, reference/coursework HTTP gates, bounds, cleanup and diagnostic retention. New workflow artifacts are retained for 90 days; selected records from the first hosted run are also kept in this repository.

One sequential job avoids transferring JARs and sharing mutable fixtures between jobs. Calibration precedes route judgements; builds and frontend dependencies precede HTTP. Parallel jobs could save time, but no measured bottleneck justified the extra coordination.

[run_suite.py](../../tests/ci/run_suite.py) discovers exact identities and records actual unittest outcomes in an owned worker. Missing/import-invalid/zero/under-minimum discovery, skips, errors, cleanup failures and timeout cannot pass. The supervisor checks the record against the actual worker exit. Fresh output directories protect earlier results.

The [helper controls](../../evidence/coursework/lo53/failure-propagation.json) cover fourteen failure/ownership situations, including skipped tests, collection failure, interruption, timeout and missing Java. These controlled automation checks are separate from the test catalogue and are not SUT defects.

## Verification results

### Hosted execution

The [1 November GitHub Actions run](https://github.com/Onesoul0606/software-testing-coursework-2026/actions/runs/41258347505) checked out clean commit [9abc9a4](https://github.com/Onesoul0606/software-testing-coursework-2026/commit/9abc9a410139b04e6ca3cb27753f06729c50cf32) on Ubuntu 24.04. All stages passed: 49 Java methods, three Node methods, nine calibration methods, seven baseline HTTP methods and eleven coursework HTTP methods. Real application containers also passed the fixture-based deployment smoke check, including the nginx proxy and no-fly CRUD route effects. This does not test the live external ILP deployment or browser interaction.

Selected files were copied unchanged from artifact `ci-diagnostics-41258347505-1`:

- [Checkout/toolchain identity](../../evidence/coursework/lo54/github-actions/41258347505-1/identity.txt), [configuration hashes](../../evidence/coursework/lo54/github-actions/41258347505-1/config.sha256) and [built JAR hashes](../../evidence/coursework/lo54/github-actions/41258347505-1/jars.sha256) link the execution to its source and builds.
- [Calibration](../../evidence/coursework/lo54/github-actions/41258347505-1/oracle/summary.json) and [HTTP gate results](../../evidence/coursework/lo54/github-actions/41258347505-1/coursework-http/summary.json) record actual outcomes and clean Git status. The [HTTP environment](../../evidence/coursework/lo54/github-actions/41258347505-1/coursework-http/environment.json) records the same JAR hashes and selected source hashes.
- [HTTP cleanup](../../evidence/coursework/lo54/github-actions/41258347505-1/coursework-http/http/cleanup.json) records owned process exits, no live server threads or requests, and no cleanup errors. [Container cleanup](../../evidence/coursework/lo54/github-actions/41258347505-1/cleanup-status.txt) records zero exits for logs and down.

Hosted setup, tests, normal cleanup and diagnostic upload succeeded in this run. This verifies the submitted implementation at that commit; it does not recover missing build identity for the older observations.

### Earlier local and synthetic controls

The [30 October partial local replay](../../evidence/coursework/lo54/cases/positive/local-partial-replay.json) ran YAML shell blocks through Git Bash. Its host build/test blocks returned zero. The [calibration gate](../../evidence/coursework/lo54/cases/positive/gates/oracle/summary.json) records nine passes and the [coursework HTTP gate](../../evidence/coursework/lo54/cases/positive/gates/coursework-http/summary.json) records eleven. Node and baseline HTTP output are linked in [LO3](LO3.md).

Docker config parsed, but [daemon calls failed](../../evidence/coursework/lo54/cases/positive/step-12.stderr), so up/smoke did not run and the aggregate local path failed. This was Windows with local tools, not the configured Ubuntu/Node 22 hosted environment.

Selected negative controls show different failure mechanisms:

- In an isolated copy, I replaced the existing analytic-crossing calibration method on its test class with a function calling `self.fail('VFY-LO5-07 isolated assertion stimulus')`. The [output](../../evidence/coursework/lo54/cases/oracle-assertion/step-06.stdout) records one failure among nine tests and gate exit 1. The [trace](../../evidence/coursework/lo54/cases/oracle-assertion/replay.json) marks later ordinary stages as skipped in the local model.
- A module-level `RuntimeError` during import gives `IMPORT_ERROR` and gate exit 2 in the [import control](../../evidence/coursework/lo53/failure-propagation.json).
- The [timeout-owned-child control](../../evidence/coursework/lo53/failure-propagation.json) uses a one-second gate bound with a parent and child that sleep for 60 seconds. It records gate exit 124 and the owned child dead. This checks automation timeout and cleanup, not SUT latency.
- The [all-skipped control](../../evidence/coursework/lo53/failure-propagation.json) records nine skips, zero non-skipped methods and gate exit 1.
- The collector-error control makes `runner.json` a directory. Its [stderr](../../evidence/coursework/lo53/probes/collector-error/stderr.log.txt) prints nine tests OK before the record write raises `PermissionError`; the [collector-error result](../../evidence/coursework/lo53/failure-propagation.json) records gate exit 3.
- The [synthetic Docker case](../../evidence/coursework/lo54/cases/container-cleanup/synthetic-container-cleanup-replay.json) used a command stub and reused the earlier successful prefix. Its stimulus expected startup exit 17, logs exit 9 and a `down` attempt. The trace records startup 17 and cleanup 1. The individual `down` result is not established, and real containers were not started.

These are controlled automation tests, not product defects. The saved [helper-control implementation](../../evidence/coursework/lo53/check_failures.py) defines the wrapper inputs and exit checks; its historical `coursework-http-windows/http/cleanup.json` and `owned-processes.json` inputs are not retained, so it cannot independently replay all fourteen controls from this submission. The actual workflow attempts logs and down separately after an attempted container stage. Experiment-driver success does not turn a failed gate into a pass.

Hosted failure injection, cancellation and recovery from runner loss remain unverified. Automation repeats selected tests; it does not supply results that no test produces. The return, runtime-coverage and performance results that were missing on 1 November came from tests and measurements added on 22 November; the response-time script and the mutation profile are run by hand and are not pipeline stages. The search-limit and human results are still missing.
