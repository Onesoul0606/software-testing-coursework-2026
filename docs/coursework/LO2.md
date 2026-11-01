# LO2 Plan and instrumentation

The plan was recorded on 27 October 2026. I prioritised prohibited segments and incomplete restriction data, then worked from small expected results towards complete HTTP responses.

## Plan

The planned activities were to validate the reference and fixture; check supporting predicates; test planner/geometry collaboration; test acquisition and merging; inspect complete HTTP routes and edit visibility; inject targeted failures with empty controls; and check state/error propagation.

Reference calibration had to precede geometric verdicts. Matching JARs and installed frontend dependencies were needed before HTTP. Error-envelope checks could proceed independently of unfinished geometry cases.

This incremental order made failures easier to locate than System-only testing. It also avoided waiting for every Unit case before trying a complete route. Not every planned activity was completed.

A state case needed an independent expected record and later retrieval. A positive route needed meaningful assignments and complete segment/depot checks against both known sources. A fault case needed the intended endpoint, healthy earlier calls and public refusal. Without those observations, a case remained partial rather than counting as coverage.

The main weaknesses were a narrow rectangle reference, unclear private search outcomes, possible loss of a far-away source area despite a clear route, and the difference between attempted, received and parsed requests. One drone could also hide other response fragments. Later multi-entry cases and targeted journals address parts of these issues; [LO4](LO4.md) records the remaining gaps.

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
