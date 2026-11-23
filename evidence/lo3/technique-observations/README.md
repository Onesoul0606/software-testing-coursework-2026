# Technique observations (October)

Inputs and results written by `CourseworkTechniqueTests` in each service when the system property `st.technique.evidence.dir` is set, one JSON file per test method. `drone-service/` has the 29 source frames, each with its inputs and its expected and actual result. `area-editor-service/` has the coordinate boundary inputs (12 slots and one interior control) and the 18-command trace of the CRUD state model (14 of 18 transitions).

The two editor files contain `createdAt` values of 2026-10-27T17:55:24. The drone-service file has no timestamp, so its date is not recorded. The commit is not recorded either. The files came in with the first commit, 9abc9a4. The second CRUD trace of 22 November 2026 is in `../added-tests/`.
