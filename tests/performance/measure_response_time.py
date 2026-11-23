"""Measure R6: end-to-end response time of POST /api/v1/calcDeliveryPath.

The script starts the two services from their built JARs with the same harness as the
coursework HTTP suite (local ILP fixture, recording proxy in front of the editor), sends
requests one after another to the planner's own port and times each one from sending the
request to receiving the complete body.

Workloads (defined in docs/Software_Testing_LO1.pdf, R6):
    W1  one dispatch, no restriction near the route
    W2  the same dispatch with a thin no-fly zone across the direct route

A measured request is valid only if it returns 200 with a nonempty flight path. Any other
outcome is kept in the sample as a violation; it is never dropped.

Usage, from the repository root, after building both JARs and running `npm ci` in frontend:
    python -B tests/performance/measure_response_time.py --output .build/perf-run-1

Exit code: 0 if every workload meets the limit with no violation, 1 otherwise, 2 on a setup error.
"""
import argparse
import csv
import json
import math
import os
import platform
import random
import statistics
import subprocess
import sys
import time
from datetime import datetime, timezone
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tests' / 'integration'))

THIN_ZONE = (0.00035, -0.0001, 0.00037, 0.0001)   # same zone as the dynamic thin-area HTTP test
BOOTSTRAP_RESAMPLES = 10_000
BOOTSTRAP_SEED = 20261122


def percentile(values, fraction):
    """Nearest-rank percentile: the smallest value with at least `fraction` of the sample at or below it."""
    ordered = sorted(values)
    return ordered[max(1, math.ceil(fraction * len(ordered))) - 1]


def bootstrap_interval(values, fraction, rng, resamples=BOOTSTRAP_RESAMPLES, confidence=0.95):
    """Percentile bootstrap interval for the given percentile of `values`."""
    size = len(values)
    estimates = sorted(percentile(rng.choices(values, k=size), fraction) for _ in range(resamples))
    tail = (1 - confidence) / 2
    return estimates[int(tail * resamples)], estimates[min(resamples - 1, int((1 - tail) * resamples))]


def timed_post(url, body, timeout):
    """Return (elapsed_ms, status, raw_text). The clock stops when the whole body has been read."""
    data = json.dumps(body).encode('utf-8')
    request = Request(url, data=data, method='POST', headers={'Content-Type': 'application/json'})
    started = time.perf_counter_ns()
    try:
        response = urlopen(request, timeout=timeout)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read()
    elapsed = (time.perf_counter_ns() - started) / 1e6
    return elapsed, response.status, raw.decode('utf-8', errors='replace')


def valid_route(status, raw, delivery_id):
    if status != 200:
        return False
    try:
        decoded = json.loads(raw)
        paths = [d['flightPath'] for entry in decoded['dronePaths'] for d in entry['deliveries']
                 if d['deliveryId'] == delivery_id]
    except (ValueError, KeyError, TypeError):
        return False
    return len(paths) == 1 and len(paths[0]) > 1


def leaves_direct_line(raw):
    """True if any waypoint is further than the thin zone's half-height from the straight depot-delivery line."""
    decoded = json.loads(raw)
    return any(abs(float(p['lat'])) > THIN_ZONE[3] for entry in decoded['dronePaths']
               for d in entry['deliveries'] for p in d['flightPath'])


def summarise(latencies, valid_flags, limit_ms, rng):
    low, high = bootstrap_interval(latencies, 0.95, rng)
    p95 = percentile(latencies, 0.95)
    violations = valid_flags.count(False)
    return {'n': len(latencies), 'violations': violations,
            'min_ms': round(min(latencies), 3), 'median_ms': round(statistics.median(latencies), 3),
            'mean_ms': round(statistics.fmean(latencies), 3), 'p95_ms': round(p95, 3),
            'p95_bootstrap_95ci_ms': [round(low, 3), round(high, 3)], 'max_ms': round(max(latencies), 3),
            'limit_ms': limit_ms, 'meets_limit': violations == 0 and p95 <= limit_ms}


def git_value(*arguments):
    done = subprocess.run(['git', *arguments], cwd=ROOT, capture_output=True, text=True)
    return done.stdout.strip() if done.returncode == 0 else None


def one_run(run_index, output, warmup, measured, timeout, rows):
    """Start fresh services, run both workloads, stop the services."""
    os.environ['ST_EVIDENCE_DIR'] = str(output / f'harness-run-{run_index}')
    import test_coursework_routes as harness      # imported late: it reads ST_EVIDENCE_DIR in setUpClass
    suite = harness.CourseworkRouteTests
    suite.setUpClass()
    try:
        endpoint = suite.drone + '/api/v1/calcDeliveryPath'
        body = [dict(harness.DISPATCH)]
        for workload in ('W1', 'W2'):
            for area in harness.request(suite.editor, '/api/areas')[1]['data']['areas']:
                harness.request(suite.editor, f"/api/areas/{area['id']}", 'DELETE')
            if workload == 'W2':
                status = harness.request(suite.editor, '/api/areas', 'POST', harness.rectangle(*THIN_ZONE))[0]
                if status != 201:
                    raise RuntimeError('The thin zone for W2 was not accepted: ' + str(status))
            suite.ilp.begin(f'perf-{workload}-run-{run_index}', harness.payloads())
            suite.proxy.begin(f'perf-{workload}-run-{run_index}')
            for phase, count in (('warmup', warmup), ('measured', measured)):
                for sequence in range(count):
                    elapsed, status, raw = timed_post(endpoint, body, timeout)
                    if sequence == 0 and status == 200 and leaves_direct_line(raw) != (workload == 'W2'):
                        # Workload control: W1 must fly the direct line and W2 must detour around the zone.
                        raise RuntimeError(f'{workload} did not produce the route shape it is defined by')
                    rows.append({'run': run_index, 'workload': workload, 'phase': phase, 'sequence': sequence,
                                 'status': status, 'valid': valid_route(status, raw, body[0]['id']),
                                 'latency_ms': round(elapsed, 3)})
            suite.ilp.wait_idle()
            suite.proxy.wait_idle()
        return dict(suite.jar_hashes), suite.java
    finally:
        suite.doClassCleanups()


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument('--output', required=True, type=Path, help='new folder inside the workspace .build directory')
    parser.add_argument('--runs', type=int, default=3, help='independent runs, each with freshly started services')
    parser.add_argument('--warmup', type=int, default=20, help='discarded requests per workload and run')
    parser.add_argument('--measured', type=int, default=200, help='measured requests per workload and run')
    parser.add_argument('--limit-ms', type=float, default=1000.0, help='R6 limit for the 95th percentile')
    parser.add_argument('--timeout', type=float, default=30.0, help='client timeout per request in seconds')
    args = parser.parse_args()
    output = args.output.resolve()
    if not output.is_relative_to(ROOT / '.build') or output.exists():
        parser.error('Use a new output folder inside the workspace .build directory')
    if min(args.runs, args.measured) < 1 or args.warmup < 0:
        parser.error('runs and measured must be positive; warmup cannot be negative')
    output.mkdir(parents=True)

    rows, jars, java = [], {}, None
    started = datetime.now(timezone.utc)
    try:
        for run_index in range(1, args.runs + 1):
            jars, java = one_run(run_index, output, args.warmup, args.measured, args.timeout, rows)
    finally:
        with (output / 'raw-latencies.csv').open('w', newline='', encoding='utf-8') as handle:
            writer = csv.DictWriter(handle, fieldnames=['run', 'workload', 'phase', 'sequence', 'status',
                                                        'valid', 'latency_ms'])
            writer.writeheader()
            writer.writerows(rows)

    rng = random.Random(BOOTSTRAP_SEED)
    results = {}
    for workload in ('W1', 'W2'):
        chosen = [r for r in rows if r['workload'] == workload and r['phase'] == 'measured']
        pooled = summarise([r['latency_ms'] for r in chosen], [r['valid'] for r in chosen], args.limit_ms, rng)
        pooled['per_run'] = {}
        for run_index in range(1, args.runs + 1):
            part = [r for r in chosen if r['run'] == run_index]
            pooled['per_run'][str(run_index)] = summarise([r['latency_ms'] for r in part],
                                                          [r['valid'] for r in part], args.limit_ms, rng)
        results[workload] = pooled
    summary = {
        'requirement': 'R6', 'started_utc': started.isoformat(), 'finished_utc': datetime.now(timezone.utc).isoformat(),
        'parameters': {'runs': args.runs, 'warmup_per_workload_and_run': args.warmup,
                       'measured_per_workload_and_run': args.measured, 'limit_ms': args.limit_ms,
                       'client_timeout_seconds': args.timeout, 'percentile_method': 'nearest rank',
                       'bootstrap': {'resamples': BOOTSTRAP_RESAMPLES, 'seed': BOOTSTRAP_SEED,
                                     'interval': 'percentile bootstrap, 95%'}},
        'environment': {'platform': platform.platform(), 'processor': platform.processor(),
                        'logical_cpus': os.cpu_count(), 'python': platform.python_version(), 'java': java,
                        'git_head': git_value('rev-parse', 'HEAD'),
                        'git_status_clean': git_value('status', '--porcelain', '--untracked-files=no') == '',
                        'jar_sha256': jars},
        'boundary': 'client on the same machine -> planner port; planner -> local ILP fixture and '
                    'recording proxy -> editor; sequential requests; no concurrency',
        'results': results}
    (output / 'summary.json').write_text(json.dumps(summary, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({w: {k: v for k, v in r.items() if k != 'per_run'} for w, r in results.items()}, indent=2))
    return 0 if all(r['meets_limit'] for r in results.values()) else 1


if __name__ == '__main__':
    try:
        sys.exit(main())
    except (RuntimeError, OSError, TimeoutError, AssertionError) as error:
        print('Setup or run error: ' + repr(error), file=sys.stderr)
        sys.exit(2)
