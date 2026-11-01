"""Bounded stdlib unittest gates; retain real outcomes, never infer a hosted CI pass."""
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import platform
import signal
import subprocess
import sys
import time
import traceback
import unittest

ROOT = Path(__file__).resolve().parents[2]
SUITES = {'oracle': ('test_route_reference.py', 9),
          'coursework-http': ('test_coursework_routes.py', 11)}


def now():
    return datetime.now(timezone.utc).isoformat()


def write(path, value):
    with path.open('x', encoding='utf-8') as stream:
        stream.write(json.dumps(value, indent=2) + '\n')


def identity(path):
    data = path.read_bytes()
    return {'path': str(path), 'bytes': len(data), 'sha256': hashlib.sha256(data).hexdigest()}


def leaves(suite):
    for item in suite:
        if isinstance(item, unittest.TestSuite):
            yield from leaves(item)
        else:
            yield item


class Outcomes(unittest.TextTestResult):
    """Method outcomes and separate subtest/fixture events come from unittest callbacks."""
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.methods, self.events = {}, []

    def startTest(self, test):
        self.methods[test.id()] = {'started_utc': now(), 'outcome': 'started'}
        super().startTest(test)

    def stopTest(self, test):
        self.methods[test.id()]['finished_utc'] = now()
        super().stopTest(test)

    def mark(self, test, outcome):
        if test.id() in self.methods:
            self.methods[test.id()]['outcome'] = outcome

    def addSuccess(self, test):
        self.mark(test, 'passed')
        super().addSuccess(test)

    def addFailure(self, test, err):
        self.mark(test, 'failed')
        super().addFailure(test, err)

    def addError(self, test, err):
        self.mark(test, 'errored')
        super().addError(test, err)

    def addSkip(self, test, reason):
        self.mark(test, 'skipped')
        super().addSkip(test, reason)

    def addSubTest(self, test, subtest, err):
        if err:
            outcome = 'failed' if issubclass(err[0], test.failureException) else 'errored'
            # Several failed subtests remain one non-passing parent method.
            if self.methods[test.id()]['outcome'] != 'errored':
                self.mark(test, outcome)
            self.events.append({'parent': test.id(), 'subtest': subtest.id(), 'outcome': outcome})
        super().addSubTest(test, subtest, err)


def worker(args, output):
    pattern, minimum = SUITES[args.suite]
    test_dir = ROOT/'tests/integration'
    if not (test_dir/pattern).is_file():
        write(output/'runner.json', {'status': 'MISSING_TEST_FILE', 'gate_exit_code': 2})
        return 2
    loader = unittest.TestLoader()
    suite = loader.discover(str(test_dir), pattern=pattern)
    tests = list(leaves(suite))
    inventory = [t.id() for t in tests]
    discovery = {'pattern': pattern, 'minimum_tests': minimum, 'discovered': len(tests),
                 'inventory': inventory, 'import_errors': loader.errors}
    write(output/'discovery.json', discovery)
    if loader.errors or len(tests) < minimum or len(set(inventory)) != len(inventory):
        status = 'IMPORT_ERROR' if loader.errors else 'ZERO_TESTS' if not tests else 'DISCOVERY_CONTRACT_ERROR'
        print(status, json.dumps(discovery), file=sys.stderr)
        write(output/'runner.json', {'status': status, 'gate_exit_code': 2, 'discovery': discovery})
        return 2
    files = [Path(__file__), test_dir/pattern, test_dir/'route_reference.py', test_dir/'ilp_fixture.py',
             ROOT/'drone-service/pom.xml', ROOT/'area-editor-service/pom.xml', ROOT/'frontend/package-lock.json']
    source = {str(p.relative_to(ROOT)): identity(p) for p in files if p.is_file()}
    env = {'python': sys.version, 'executable': sys.executable, 'platform': platform.platform(),
           'os': os.name, 'sources': source, 'jars': {}}
    if args.suite == 'coursework-http':
        try:
            env['java'] = sys.modules['test_coursework_routes'].resolve_java()
            env['java_binary'] = identity(Path(env['java']['executable']))
            import shutil
            node = shutil.which('node')
            if not node or not (ROOT/'frontend/node_modules/vite/bin/vite.js').is_file():
                raise FileNotFoundError('Node and installed frontend Vite are required')
            probe = subprocess.run([node, '--version'], capture_output=True, text=True, check=True, timeout=10)
            env['node'] = {'executable': node, 'version': probe.stdout.strip()}
            jar_root = Path(os.environ.get('ST_JAR_ROOT', str(ROOT))).resolve()
            if jar_root != ROOT and not jar_root.is_relative_to(ROOT/'.build'):
                raise ValueError('Isolated JAR root must be inside workspace .build')
            for component in ('drone-service', 'area-editor-service'):
                jars = list((jar_root/component/'target').glob('*.jar'))
                if len(jars) != 1:
                    raise FileNotFoundError('Expected one freshly built JAR for '+component)
                env['jars'][component] = identity(jars[0])
        except Exception as error:
            write(output/'environment.json', env)
            write(output/'runner.json', {'status': 'PREREQUISITE_ERROR', 'gate_exit_code': 4,
                                        'error': repr(error), 'discovery': discovery})
            traceback.print_exc()
            return 4
    write(output/'environment.json', env)
    if args.discover_only:
        write(output/'runner.json', {'status': 'DISCOVERED_ONLY', 'gate_exit_code': 0, 'discovery': discovery})
        return 0
    started = now()
    result = None
    interrupted = False
    cleanup_errors = []
    results = []
    def result_factory(*positional, **keywords):
        actual = Outcomes(*positional, **keywords)
        results.append(actual)
        return actual
    runner = unittest.TextTestRunner(stream=sys.stderr, verbosity=2, resultclass=result_factory)
    try:
        result = runner.run(suite)
    except KeyboardInterrupt:
        interrupted = True
        result = results[0]
    finally:
        for cls in {type(t) for t in tests}:
            if getattr(cls, '_class_cleanups', None):
                cls.doClassCleanups()
                cleanup_errors.extend(''.join(traceback.format_exception(*e)) for e in cls.tearDown_exceptions)
    counts = {name: sum(m['outcome'] == name for m in result.methods.values())
              for name in ('passed', 'failed', 'errored', 'skipped')}
    counts['unfinished'] = sum(m['outcome'] == 'started' for m in result.methods.values())
    strict_pass = (result.wasSuccessful() and result.testsRun == len(tests) and
                   counts['passed'] == len(tests) and not result.skipped and
                   not result.expectedFailures and not result.unexpectedSuccesses and not cleanup_errors)
    code = 130 if interrupted else 0 if strict_pass else 1
    write(output/'runner.json', {'status': 'INTERRUPTED' if interrupted else 'PASS' if code == 0 else 'TEST_FAILURE',
          'gate_exit_code': code, 'started_utc': started, 'finished_utc': now(), 'discovery': discovery,
          'counts': {'discovered': len(tests), 'started': result.testsRun,
                     'executed_non_skipped': result.testsRun-counts['skipped'], **counts,
                     'unittest_failure_events': len(result.failures), 'unittest_error_events': len(result.errors),
                     'unittest_skip_events': len(result.skipped), 'expected_failures': len(result.expectedFailures),
                     'unexpected_successes': len(result.unexpectedSuccesses)},
          'methods': result.methods, 'subtest_events': result.events,
          'failures': [(t.id(), detail) for t, detail in result.failures],
          'errors': [(t.id(), detail) for t, detail in result.errors],
          'skips': [(t.id(), reason) for t, reason in result.skipped], 'extra_cleanup_errors': cleanup_errors})
    return code


def stop_owned(proc):
    """Only the still-owned worker tree/group is targeted, never all Java/Node processes."""
    if proc.poll() is not None:
        return {'attempted': False, 'worker_exit': proc.returncode}
    if os.name == 'nt':
        kill = subprocess.run(['taskkill', '/PID', str(proc.pid), '/T', '/F'], capture_output=True,
                              timeout=15, creationflags=subprocess.CREATE_NO_WINDOW)
        status = {'method': 'taskkill owned PID tree', 'exit': kill.returncode,
                  'stdout': kill.stdout.decode(errors='replace'), 'stderr': kill.stderr.decode(errors='replace')}
    else:
        os.killpg(proc.pid, signal.SIGTERM)
        status = {'method': 'SIGTERM owned worker session'}
    try:
        proc.wait(timeout=15)
    except subprocess.TimeoutExpired:
        if os.name == 'nt':
            proc.kill()
        else:
            os.killpg(proc.pid, signal.SIGKILL)
        proc.wait(timeout=5)
        status['forced'] = True
    return dict(status, attempted=True, worker_exit=proc.returncode)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--suite', required=True, choices=SUITES)
    parser.add_argument('--output', required=True)
    parser.add_argument('--timeout', type=int, default=300)
    parser.add_argument('--discover-only', action='store_true')
    parser.add_argument('--worker', action='store_true', help=argparse.SUPPRESS)
    args = parser.parse_args()
    output = Path(args.output).resolve()
    if not output.is_relative_to(ROOT/'.build') or not 1 <= args.timeout <= 600:
        parser.error('Use an output inside workspace .build and timeout 1..600 seconds')
    if args.worker:
        return worker(args, output)
    output.mkdir(parents=True, exist_ok=False)
    started, clock = now(), time.monotonic()
    git = {}
    for label, cmd in [('head', ['rev-parse', 'HEAD']), ('status', ['status', '--porcelain', '--untracked-files=all'])]:
        p = subprocess.run(['git', *cmd], cwd=ROOT, capture_output=True, timeout=15,
                           env=dict(os.environ, GIT_OPTIONAL_LOCKS='0'))
        git[label] = {'exit': p.returncode, 'value': p.stdout.decode('utf-8', 'replace')}
    command = [sys.executable, '-B', str(Path(__file__).resolve()), '--suite', args.suite,
               '--output', str(output), '--timeout', str(args.timeout), '--worker']
    if args.discover_only:
        command.append('--discover-only')
    env = dict(os.environ, PYTHONDONTWRITEBYTECODE='1', ST_EVIDENCE_DIR=str(output/'http'))
    proc, boundary, cleanup = None, None, None
    with (output/'stdout.log').open('xb') as stdout, (output/'stderr.log').open('xb') as stderr:
        try:
            options = {'creationflags': subprocess.CREATE_NO_WINDOW | subprocess.CREATE_NEW_PROCESS_GROUP} if os.name == 'nt' else {'start_new_session': True}
            proc = subprocess.Popen(command, cwd=ROOT, env=env, stdout=stdout, stderr=stderr, **options)
            proc.wait(timeout=args.timeout)
        except subprocess.TimeoutExpired:
            boundary = 'TIMEOUT'
        except KeyboardInterrupt:
            boundary = 'INTERRUPTED'
        finally:
            if boundary and proc:
                cleanup = stop_owned(proc)
    evidence_error = None
    try:
        report = json.loads((output/'runner.json').read_text(encoding='utf-8'))
        if proc.returncode != report['gate_exit_code'] and not boundary:
            raise ValueError('Worker exit and recorded runner gate exit disagree')
    except Exception as error:
        report, evidence_error = None, repr(error)
    code = 124 if boundary == 'TIMEOUT' else 130 if boundary else 3 if evidence_error else proc.returncode
    summary = {'schema': 'st-unittest-gate-v1', 'suite': args.suite, 'run_id': output.name,
               'started_utc': started, 'finished_utc': now(), 'elapsed_seconds': time.monotonic()-clock,
               'git': git, 'command': command, 'worker_pid': proc.pid, 'worker_exit': proc.returncode,
               'gate_exit': code, 'status': boundary or ('EVIDENCE_ERROR' if evidence_error else report['status']),
               'boundary': boundary, 'forced_cleanup': cleanup, 'evidence_error': evidence_error,
               'runner': report, 'raw_logs': {n: identity(output/n) for n in ('stdout.log', 'stderr.log')},
               'execution_context': {'declared_github_actions': os.environ.get('GITHUB_ACTIONS') == 'true',
                    'github_run_id': os.environ.get('GITHUB_RUN_ID'),
                    'github_run_attempt': os.environ.get('GITHUB_RUN_ATTEMPT'),
                    'github_sha': os.environ.get('GITHUB_SHA')}}
    write(output/'summary.json', summary)
    for name in ('stdout.log', 'stderr.log'):
        print((output/name).read_text(encoding='utf-8', errors='replace'), end='')
    print(json.dumps({'suite': args.suite, 'status': summary['status'], 'worker_exit': proc.returncode,
                      'gate_exit': code, 'output': str(output)}))
    return code


if __name__ == '__main__':
    if os.name != 'nt':
        def interrupted(signum, frame):
            raise KeyboardInterrupt
        signal.signal(signal.SIGTERM, interrupted)
    try:
        raise SystemExit(main())
    except Exception:
        traceback.print_exc()
        raise SystemExit(3)
