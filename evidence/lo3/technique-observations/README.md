# Observations of the technique tests

- **Shows:** the inputs and results behind three adequacy criteria. `drone-service/` holds the 29 source frames, each with its inputs and its expected and actual result. `area-editor-service/` holds the coordinate boundary inputs (12 slots and one interior control) and the 18-command CRUD trace of the independent state model (14 of 18 transitions).
- **Cited by:** sub-criterion 3.2 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md)). The results table in [LO3](../../../docs/coursework/LO3.md#criteria-and-results) links each file as direct evidence.
- **Produced by:** the `CourseworkTechniqueTests` class of each service ([drone-service](../../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java), [area-editor-service](../../../area-editor-service/src/test/java/ilp/ilp_submission_3/CourseworkTechniqueTests.java)), which writes one JSON file per test method when the system property `st.technique.evidence.dir` is set. Each file is named after its method.
- **Date:** the two editor files contain `createdAt` values of 2026-10-27T17:55:24 (27 October 2026). The drone-service file carries no timestamp: date not recorded.
- **Commit:** not recorded; the files entered this repository with the first commit, 9abc9a4.
- **Later records:** the second CRUD trace of 22 November 2026 is in [added-tests](../added-tests/).

Moved on 23 Nov 2026 from `evidence/coursework/lo31/v2-observations/` and `evidence/coursework/lo31/v3-observations/`; content unchanged.
