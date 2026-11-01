# LO1 Requirements and test choices

I focused on how an accepted area edit affects a delivery route. The main roles are an area editor, a dispatch operator and an API consumer. These come from the project description and my analysis, not interviews. The original ILP assignment specification was not independently available.

## Requirements

1. **Valid areas.** Accept a nonblank name, no-fly or restricted type, integer limits and finite coordinates in longitude [-180,180] and latitude [-90,90]. No-fly requires 0/-1; restricted requires 0 <= lower < upper. A simple ring needs three distinct vertices and closes once. Invalid input should return 400 without publication.
2. **Consistent state.** Accepted CRUD calls should expose the last accepted record. Updates retain ID, createdAt and omitted/null fields. Rejected updates preserve state. Delete removes only its ID; later access returns 404. This covers one running instance, not persistence.
3. **Safe returned routes.** Every nonempty path should avoid no-fly interiors and boundaries, including final and return connections. Incomplete paths should be withheld rather than joined by an arbitrary jump. Return uses strict distance below 0.00015 with a clear remaining connection. Search completeness is not promised.
4. **Preserved source meaning.** Both restriction sources should contribute. Exact rings with equal limits deduplicate despite rotation/reversal, keeping original metadata. Different geometry or limits must survive ID/name collisions. Bounded limits remain data.
5. **Honest refusal.** An unavailable or invalid required restriction source should cause 503, not successful routing with incomplete data. Valid empty lists and empty dispatch are different from failure.
6. **Response time.** End-to-end p95 should meet a justified L95 for a defined workload and environment. That limit is still undefined and no final performance result exists.
7. **Useful errors.** Clients should distinguish invalid input, missing state and dependency failure without raw exception details. V3 uses its success/data/error envelope; V2 retains generic dependency 503 and empty 400. Automatic checks do not prove human understanding.

The first five concern functions, safety, integrity and robustness. The last two cover measurable and qualitative quality. I prioritised unsafe routes and unknown restrictions because a successful-looking result could conceal a more serious problem.

## Test levels

At Unit level, [ValidationTests](../../area-editor-service/src/test/java/ilp/ilp_submission_3/ValidationTests.java) checks coordinate and polygon decisions directly. At Integration level, [AreaApiTests](../../area-editor-service/src/test/java/ilp/ilp_submission_3/AreaApiTests.java) checks real binding, validation and state publication through MVC. At System level, [test_coursework_routes.py](../../tests/integration/test_coursework_routes.py) runs both services and Vite over HTTP, replacing only controlled external boundaries.

These observations are complementary. A correct validator does not prove that JSON binding preserved the input. A correct segment helper does not show that the planner used every restriction. MockMvc and mocked fetch are not browser tests.

Source combination is an Integration concern at the provider/adapter boundary; the [source-frame tests](../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java) check actual conversion and merging with controlled suppliers. Dependency refusal also needs System evidence from healthy prerequisites through to a public 503. Response time and human error interpretation concern the complete client-visible outcome; lower-level timings or handler assertions cannot establish them.

## Choices and their limits

I used partitions and adjacent boundary values to target missing checks and wrong inequalities. Source combinations test collisions, duplicate rings and altitude meaning together. An independent accepted-state model checks rejected updates and unaffected records. Rotation/reversal relations check identity without requiring one literal route.

For route safety I used a separate rectangle/segment reference rather than calling production geometry again. Targeted source faults keep earlier prerequisites healthy, so a 503 can be linked to the intended failure. Positive controls prevent empty output from passing as safe.

Random inputs could broaden the search but need reliable expected results; invalid polygons may repeatedly stop at the same early guard. Complete branch coverage could still miss absent logic. The rectangle reference is easier to inspect but does not support general polygons or every Java rounding effect. Performance and human interpretation need separate evidence.

[LO3](LO3.md) reports the actual coverage of these choices. The structure follows the course's LO1 criteria and the requirements and test-selection lectures.
