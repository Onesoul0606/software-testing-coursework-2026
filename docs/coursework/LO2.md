# LO2 Plan and instrumentation

This note summarises the test plan. The original plan was written in an earlier local working copy; that plan file was last modified on 27 October 2026, was never committed and is not part of this repository, so the repository itself does not evidence the date (see [Repository history](#repository-history)). I prioritised prohibited segments and incomplete restriction data, then worked from small expected results towards complete HTTP responses.

## Plan

The planned activities were to validate the reference and fixture; check supporting predicates; test planner/geometry collaboration; test acquisition and merging; inspect complete HTTP routes and edit visibility; inject targeted failures with empty controls; and check state/error propagation.

Reference calibration had to precede geometric verdicts. Matching JARs and installed frontend dependencies were needed before HTTP. Error-envelope checks could proceed independently of unfinished geometry cases.

This incremental order made failures easier to locate than System-only testing. It also avoided waiting for every Unit case before trying a complete route. Not every planned activity was completed.

A state case needed an independent expected record and later retrieval. A positive route needed meaningful assignments and complete segment/depot checks against both known sources. A fault case needed the intended endpoint, healthy earlier calls and public refusal. Without those observations, a case remained partial rather than counting as coverage.

The main weaknesses were a narrow rectangle reference, unclear private search outcomes, possible loss of a far-away source area despite a clear route, and the difference between attempted, received and parsed requests. One drone could also hide other response fragments. Later multi-entry cases and targeted journals address parts of these issues; [LO4](LO4.md) records the remaining gaps.

## Planned and actual

The table compares the seven planned activities with what was done. It was compiled on 22 November 2026 from the results in [LO3](LO3.md) and [LO4](LO4.md); the activity labels P1-P7 follow the order of the plan above.

| Planned activity | Level | Actual result | Status |
| --- | --- | --- | --- |
| P1 Validate the reference and fixture | Supporting | Nine calibration methods pass; they run as the first CI gate | Completed |
| P2 Check supporting predicates | Unit | `ValidationTests` and `GeometryRegressionTests`; 8/8 coordinate classes and 12/12 boundary slots | Completed for coordinates. Polygon conditions were only partly exercised at the baseline (60.3% of `ValidationService` branches; 81.7% after the 22 November additions) |
| P3 Test planner and geometry collaboration | Integration | `PathPlanningRegressionTests` and the enclosed-start observation | Partial on 1 November. A failed return was reached on 22 November (`FailedReturnTests`); neither 50,000-step limit has been reached |
| P4 Test acquisition and merging | Integration | `RestrictedAreaProviderTests`, 29/29 source frames, six envelope inputs; 14/14 provider branches | Completed |
| P5 Inspect complete HTTP routes and edit visibility | System | 7/12 route scenarios with complete evidence on 1 November; 12/12 after the five tests added on 22 November | Completed late |
| P6 Inject targeted failures with empty controls | System | 11/14 fault cells on 1 November; 14/14 after the three tests added on 22 November | Completed late |
| P7 Check state and error propagation | Integration | 14/18 CRUD transitions in October; 18/18 after the second trace on 22 November; R7 failure classes 12/12 on 22 November | Completed late |

Four things were done that the plan did not contain. Structural coverage was not planned as a criterion and was first measured on 22 November. Mutation testing was not planned either; it was run on 22 November and led to six further test methods. A response-time measurement for R6 was not planned because R6 had no limit until 22 November. The code inspection of 30 October was planned as an LO5 activity, not as part of this test plan, and one of its findings led to a new test and a fix. Human interpretation of error messages was never planned and was not done.

## Risks and mitigations

This register was written on 22 November 2026. It collects the risks that the plan and the notes above already describe, together with events that happened during the work, and states what was done about each. It is a retrospective record, not a register kept from the start.

| Risk | Mitigation used | What remains |
| --- | --- | --- |
| The independent reference gives a wrong verdict, so unsafe routes pass | Calibration tests precede every route judgement, locally and as the first CI gate | The reference handles rectangles only; other shapes cannot be judged |
| The fixture does not represent the live ILP service, so tests pass on unrealistic data | The fixture uses the existing ILP schemas and records every request it serves | No test runs against the live service, so real data shapes and latency are unknown |
| Instrumentation changes the behaviour it observes | Spies call the real methods, and the instrumented result is compared with an uninstrumented control | Overhead was not measured, and the separately launched System JVMs carry no spies |
| A fault test fails for the wrong reason, for example because an earlier dependency failed | Each fault case keeps earlier endpoints healthy and checks the journal for the intended endpoint | A server journal shows what was received, not every client attempt |
| Hard-to-trigger cases (failed return, search limits) consume the available time | Cheaper model and boundary checks were scheduled first; limits were not lowered to force a witness | A failed return was reached on 22 November; the two search limits remain unobserved |
| The local toolchain differs from CI | Hosted runs on Ubuntu record tool versions and JAR hashes | The local Docker daemon failed on 30 October, so the container stage has only hosted evidence; hosted failure injection is unverified |
| Tests and code share one author, so the same misunderstanding can appear in both | Expected values come from an independent state model and a separate geometric reference; inspection used a checklist fixed beforehand | One reviewer who knows the code; no independent tester |
| Work was not committed while it was done, so its order cannot be verified | From 22 November, changes are committed in small steps | The order of the October work cannot be recovered; see [Repository history](#repository-history) |

## Actual instrumentation

Five methods in [CourseworkInstrumentationTests](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkInstrumentationTests.java) implement four observations. They are test-scoped; the independently launched System JVMs do not contain these spies.

- **HTTP calls:** an interceptor delegates once and records an attempt, response or execution exception. The [healthy record](../../evidence/coursework/lo23/java-final/healthy-call-through.json) has five attempts and five 200 responses. [Targeted failures](../../evidence/coursework/lo23/java-final/targeted-wire-failures.json) reach restrictions after healthy prerequisites. Status 200 does not establish completed parsing. [Connection refusal](../../evidence/coursework/lo23/java-final/refused-connection.json) records an attempt and exception without an HTTP response.
- **Provider return:** a spy calls the real provider, copies its returned values and returns the same list. One invocation produced two closed areas despite colliding IDs. Complete healthy responses agreed with the control, but the areas were away from the route, so equality alone does not prove enforcement.
- **Geometry queries:** the [enclosed-start case](../../evidence/coursework/lo23/java-final/enclosed-clear-start.json) records 495 real membership returns at 18 positions, all false, followed by an empty outward path. Segment crossings block the moves although endpoints are clear. These are not 495 iterations or proof of cap exhaustion.
- **Empty dispatch:** the [MVC test](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkInstrumentationTests.java) asserts zero totals, empty paths and no mocked planner interaction. Its pass is recorded in the regression report below. This establishes the controller boundary; System network attempts need separate evidence.

The retained [Java regression report](../../evidence/coursework/lo31/final-surefire/drone-service/TEST-ilp.ilp_submission_2.integration.CourseworkInstrumentationTests.xml) includes these five methods. The detailed observations above come from the earlier LO2 instrumentation run. The older HTTP observations do not include their shared runtime/source-identity records. The later [hosted HTTP gate](../../evidence/coursework/lo54/github-actions/41258347505-1/coursework-http/summary.json) verifies the submitted tests from a clean commit, but cannot identify the builds used for those earlier observations.

## Supporting tools and evaluation

[route_reference.py](../../tests/integration/route_reference.py) uses Decimal/Fraction rectangle clipping. Contact is unsafe; an adjacent-binary64 sensitivity case can be unresolved. [Nine calibration methods](../../tests/integration/test_route_reference.py) check known geometry, later fragments, vacuous output and depot distance.

The [fixture](../../tests/integration/ilp_fixture.py) records received endpoints, intended bytes/status and write outcomes. Healthy mode forwards the real editor; fault mode explicitly substitutes its response. The HTTP suite records all route entries and uses a separate accepted-editor model.

These observations helped separate source, conversion and route failures. Their limits matter: a server write is not client parsing, a provider return is not every downstream use, and server silence is not proof of no client attempt. The delivery-ID dictionary can hide repeated occurrences, and phase-specific state snapshots would improve checking.

Spies, snapshots and journals add work. No overhead study was run, so functional timings are not performance results. Setup failures were kept separate from product failures.

## Repository history

This repository's Git history starts on 1 November 2026. Its first commit (9abc9a4) imports the application, the tests and the retained records in one step, and the two later commits of that day only add documentation.

The work before that date was done in a separate local working copy. Its own Git history ends on 14 October 2026 with the SUT baseline commit 8f10455, which is the commit named in the 30 October local gate records under [lo54/cases/positive](../../evidence/coursework/lo54/cases/positive/gates/oracle/summary.json). The coursework tests, the plan and the LO notes were written in that working copy after the baseline and were never committed there, so the order in which they were written is not visible in any Git history.

This limits what the history can show. It cannot demonstrate test-first development or the evolution of the plan. What dates the earlier work is the content of the retained records: the 27 October log timestamps inside the [Java reports](../../evidence/coursework/lo31/final-surefire/), the 30 October timestamps in the [checklist](../../evidence/coursework/lo51/checklist-before-inspection.json) and the local gate summaries, and the 1 November hosted run records. Changes made from 22 November 2026 onwards are committed in small steps, so their order is visible.
