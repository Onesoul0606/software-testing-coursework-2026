# Instrumentation observations

Four JSON records written by `CourseworkInstrumentationTests` in the drone service: the interceptor's log of a healthy call, of two targeted faults and of a refused connection, and the 495 geometry membership returns of the enclosed-start case. Each test writes its record when the system property `st.evidence.dir` is set. The fifth record the tests can write, `empty-controller`, was not kept.

The files carry no timestamp, so the date is not recorded. LO2.md describes them as coming from the earlier LO2 instrumentation run. They were made before this repository's history starts and came in with the first commit, 9abc9a4 (1 November 2026).
