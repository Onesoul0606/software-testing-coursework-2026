# HTTP observations (October)

One JSON record for each of the eleven coursework HTTP tests that existed in October, named after its test method in `tests/integration/test_coursework_routes.py`. A record holds the requests sent and the public responses, the final journals of the ILP fixture and of the editor, the controlled payloads and the accepted-editor model. The test writes it into its output folder (`ST_EVIDENCE_DIR`) while both services run as separate processes.

No run timestamp and no runtime or source identity was recorded with these files. The only date in them is an area `createdAt` of 2026-10-27T15:18:41 inside the recorded editor responses. The value 2026-10-12 is the dispatch date used as test input. The files came in with the first commit, 9abc9a4. The records of the eight tests added on 22 November 2026 are in `../route-scenarios-and-fault-cells/`.
