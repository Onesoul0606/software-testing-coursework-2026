# Failure-propagation controls of the test runner

- **Shows:** fourteen controlled cases run against [run_suite.py](../../../tests/ci/run_suite.py), each with its exit code (`failure-propagation.json`): missing, import-failing, empty and under-minimum suites, assertion failure, error, all-skipped, cleanup failure, interruption, collection error, timeout with an owned child, a success control, missing Java and a duplicate output folder. `probes/collector-error/stderr.log.txt` is the output of the collection-error case.
- **Cited by:** sub-criterion 5.3 (index: [EVIDENCE.md](../../../docs/coursework/EVIDENCE.md); discussion: [LO5](../../../docs/coursework/LO5.md#ci-construction-and-automation)). LO5 also quotes its exit codes under [Earlier local and synthetic controls](../../../docs/coursework/LO5.md#earlier-local-and-synthetic-controls).
- **Produced by:** `check_failures.py`, kept here as the script that ran the controls. It is an archived experiment script: two of its historical input files are not retained, so it cannot replay all fourteen controls from this repository.
- **Date:** 30 October 2026 according to the run folder name `20261030T145953Z` in the recorded command paths.
- **Commit:** not recorded; the files entered this repository with the first commit, 9abc9a4.
- **Old paths in the data:** the JSON contains local paths of the earlier working copy, including `.build\lo53\`. They were not edited.

Moved on 23 Nov 2026 from `evidence/coursework/lo53/`; content unchanged.
