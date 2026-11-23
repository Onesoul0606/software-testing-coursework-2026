# R6 response-time measurement, 22 November 2026

- **Date:** 22 November 2026, one local session.
- **Commit:** 523868b, clean working tree (recorded in `summary.json`).
- **Environment:** Windows 11 (10.0.26200), 16 logical CPUs, OpenJDK 21.0.4 (Zulu), Python 3.13.5. Both services were started from the JARs built at this commit; their SHA-256 values are in `summary.json`.
- **Command**, from the repository root, after `mvnw clean verify` for both services and `npm ci` in `frontend`:

      python -B tests/performance/measure_response_time.py --output .build/perf-2026-11-22

  The defaults were used: 3 runs with freshly started services, and per run and workload 20 discarded warm-up requests followed by 200 measured requests.
- **Files:**
  - `raw-latencies.csv`: every request, including warm-up, with run, workload, phase, sequence, HTTP status, validity and latency in milliseconds (1,320 rows).
  - `summary.json`: parameters, environment, and the pooled and per-run statistics exactly as the script wrote them.
- The per-run harness folders (process logs and fixture journals) are not kept because they contain local paths; the command recreates them.

## Result

The limit, the workloads W1 and W2 and the validity rule are defined under R6 in [LO1](../../../docs/coursework/LO1.md#requirements). The limit of 1000 ms was committed (c846ec7) before any timing was collected.

| Workload | n | Violations | Median | p95 | 95% bootstrap interval for p95 | Maximum | Limit | Met |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| W1 direct route | 600 | 0 | 30.9 ms | 46.9 ms | 46.4 to 48.4 ms | 60.7 ms | 1000 ms | Yes |
| W2 detour round a thin zone | 600 | 0 | 30.6 ms | 46.4 ms | 43.5 to 47.0 ms | 61.8 ms | 1000 ms | Yes |

The percentile is the nearest-rank value. The interval is a percentile bootstrap with 10,000 resamples and a fixed seed, so the script reproduces it from the CSV. Per-run p95 values lie between 45.9 and 48.4 ms.

## What this does and does not show

Time is measured by one client on the same machine, from sending the request to reading the whole body. The planner's calls to the local ILP fixture and, through the recording proxy, to the editor are included; network latency to a real ILP service, concurrent users and service start-up are not. Requests within a run are not independent of each other, so the bootstrap interval describes this sample and machine rather than a population of deployments. The two workloads are small, and the result is about twenty times below the limit, so this measurement cannot tell a comfortable margin from a limit that is simply too loose for these inputs.

**Commit identifiers.** The commit messages of this branch were rewritten later on 22 November 2026 without changing any file, so the commits named here have new identifiers with identical content: bbf641d is now c846ec7, 4e06602 is now 523868b. No data file was changed; `summary.json` keeps the earlier identifier in `git_head`.

Moved on 23 Nov 2026 from `evidence/coursework/lo4-performance-2026-11-22/`; content unchanged.
