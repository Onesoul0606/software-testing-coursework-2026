# Instrumentation observations (Java)

- **Shows:** what the test-scoped instrumentation recorded: the HTTP interceptor's attempts and responses in a healthy call (`healthy-call-through.json`) and under two targeted faults (`targeted-wire-failures.json`), a refused connection (`refused-connection.json`), and the 495 geometry membership returns of the enclosed-start case (`enclosed-clear-start.json`).
- **Cited by:** sub-criteria 2.3 and 2.4 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md); discussion: [LO2](../../../docs/coursework/LO2.md#actual-instrumentation)).
- **Produced by:** the methods of [CourseworkInstrumentationTests](../../../drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkInstrumentationTests.java), which write one JSON record each when the system property `st.evidence.dir` is set. The fifth record, `empty-controller`, is not kept here.
- **Date:** date not recorded. The files carry no timestamp; LO2 describes them as coming from the earlier LO2 instrumentation run.
- **Commit:** not recorded. The files were made before this repository's history starts and entered it with the first commit, 9abc9a4 (1 November 2026).

Moved on 23 Nov 2026 from `evidence/coursework/lo23/java-final/`; content unchanged.
