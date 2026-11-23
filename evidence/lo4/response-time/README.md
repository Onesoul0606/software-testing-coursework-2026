# Response-time measurement (R6)

`raw-latencies.csv` has every request of the measurement, including warm-up: run, workload, phase, sequence, HTTP status, validity and latency in milliseconds (1,320 rows). `summary.json` has the parameters, the environment, the SHA-256 of both JARs and the pooled and per-run statistics exactly as the script wrote them.

One local session on 22 November 2026 at commit 523868b with a clean working tree, after `mvnw clean verify` for both services and `npm ci` in `frontend`:

    python -B tests/performance/measure_response_time.py --output .build/perf-2026-11-22

The defaults were used: 3 runs with freshly started services, and per run and workload 20 discarded warm-up requests followed by 200 measured requests. The per-run harness folders are not kept because they contain local paths. The result is discussed in LO4.md (Performance and human evidence).

`summary.json` records the commit as 4e06602 in `git_head`. The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, and that commit is now 523868b.
