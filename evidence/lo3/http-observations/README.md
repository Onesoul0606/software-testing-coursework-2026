# HTTP observations of the October coursework suite

- **Shows:** for each of the eleven October methods of the coursework HTTP suite, the observations (requests sent and public responses received), the final journals of the ILP fixture and of the editor, the controlled payloads and the accepted-editor model. Each file is named after its test method.
- **Cited by:** sub-criteria 2.3, 2.4 and 3.3 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md); discussion: [LO3](../../../docs/coursework/LO3.md#routes-and-faults)).
- **Produced by:** [test_coursework_routes.py](../../../tests/integration/test_coursework_routes.py), which writes one record per method into its output folder (`ST_EVIDENCE_DIR`) while both services run as separate processes.
- **Date:** 27 October 2026 as far as the files show: the only timestamp is an area `createdAt` of 2026-10-27T15:18:41 inside the recorded editor responses. No run-level timestamp was recorded. The value 2026-10-12 in the files is the dispatch date used as test input, not a run date.
- **Commit:** not recorded; no runtime or source identity was kept with these records ([LO2](../../../docs/coursework/LO2.md#actual-instrumentation)). They entered this repository with the first commit, 9abc9a4.
- **Later records:** the eight methods added on 22 November 2026 are in [route-scenarios-and-fault-cells](../route-scenarios-and-fault-cells/).

Moved on 23 Nov 2026 from `evidence/coursework/lo23/http-actual-http-final/`; content unchanged.
