# Failure-propagation controls

`failure-propagation.json` records fourteen controlled cases run against `tests/ci/run_suite.py`, each with its exit code: missing, import-failing, empty and under-minimum suites, an assertion failure, an error, all tests skipped, a cleanup failure, an interruption, a collection error, a timeout with an owned child process, a success control, missing Java and a duplicate output folder. `probes/collector-error/stderr.log.txt` is the output of the collection-error case. `check_failures.py` is the archived script that ran the controls. Two of its input files were not kept, so it cannot replay all fourteen from this repository.

The run folder name in the recorded commands, `20261030T145953Z`, dates the run to 30 October 2026. The commit is not recorded. The files came in with the first commit, 9abc9a4. The JSON contains local paths of the earlier working copy, including `.build\lo53\`. They were left as they are.
