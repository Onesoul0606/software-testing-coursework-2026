# Local replays of the pipeline

Three local replays of the workflow's shell blocks, run through Git Bash on Windows. None of them is a GitHub Actions run. `positive/` is the partial replay in which the host build and test blocks pass and the Docker step fails (`step-12.stderr`). It also holds the Node output (`step-09.stdout`), the baseline HTTP output (`step-10.stderr`) and the two gate summaries written by `tests/ci/run_suite.py`. `oracle-assertion/` injects one failing calibration test and records gate exit 1. `container-cleanup/` replays the container stage with a command stub.

The gate summaries are dated 30 October 2026 (`started_utc`), and the run folder name is `20261030T154553Z`. They record HEAD 8f10455 of the earlier working copy with uncommitted changes listed. That commit is not in this repository. The files came in with the first commit, 9abc9a4. The JSON files contain local paths of that working copy, including `.build\lo54\`. They were left as they are.
