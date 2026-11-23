# Local replays of the pipeline

- **Shows:** three local replays of the workflow's shell blocks, none of them a GitHub Actions run. `positive/` is the partial replay in which the host build and test blocks pass and the Docker step fails (`step-12.stderr`), with the Node output (`step-09.stdout`), the baseline HTTP output (`step-10.stderr`) and the two gate summaries under `gates/`. `oracle-assertion/` injects one failing calibration test and records gate exit 1. `container-cleanup/` replays the container stage with a command stub.
- **Cited by:** sub-criteria 3.3 and 5.4 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md); discussion: [LO5](../../../docs/coursework/LO5.md#earlier-local-and-synthetic-controls)).
- **Produced by:** a local evaluator that ran the YAML shell blocks through Git Bash on Windows; the gate summaries were written by [run_suite.py](../../../tests/ci/run_suite.py).
- **Date:** 30 October 2026 according to the `started_utc` fields of the gate summaries and the run folder name `20261030T154553Z`.
- **Commit:** the gate summaries record HEAD 8f10455 of the earlier working copy with uncommitted changes listed; that commit is not in this repository ([LO2](../../../docs/coursework/LO2.md#repository-history)). The files entered this repository with the first commit, 9abc9a4.
- **Old paths in the data:** the JSON files contain local paths of the earlier working copy, including `.build\lo54\`. They were not edited.

Moved on 23 Nov 2026 from `evidence/coursework/lo54/cases/`; content unchanged.
