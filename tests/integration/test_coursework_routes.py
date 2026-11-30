"""LO2.3 actual-process observations; test-owned fixtures, no production hooks.

Uses the existing ILP schemas. Lifecycle handling follows test_system.py but
adds source identity, fresh output ownership, OS-selected backend ports and
bounded fixture release. This suite does not duplicate the historical suite.
"""
from copy import deepcopy
from datetime import date, datetime, timezone
from decimal import Decimal
import hashlib
import json
import math
import os
from pathlib import Path
import re
import shutil
import socket
import subprocess
import time
import unittest
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

from ilp_fixture import FIXTURES, RecordingFixtureServer
from route_reference import SAFE, UNSAFE, Rectangle, classify, observe_routes, expected_rectangles, point

ROOT = Path(__file__).resolve().parents[2]
DISPATCH = {"id": 1, "date": "2026-10-12", "time": "12:00:00",
            "delivery": {"lng": 0.0009, "lat": 0},
            "requirements": {"capacity": 1, "cooling": False, "heating": False}}


def resolve_java():
    """Prefer a valid JAVA_HOME; resolve launchers to the actual platform JVM."""
    binary = 'java.exe' if os.name == 'nt' else 'java'
    configured = os.environ.get('JAVA_HOME')
    candidate = Path(configured)/'bin'/binary if configured else None
    notes = []
    if candidate and candidate.is_file() and os.access(candidate, os.X_OK):
        selected, origin = str(candidate.resolve()), 'JAVA_HOME'
    else:
        if configured:
            notes.append('JAVA_HOME executable unavailable; trying PATH')
        selected, origin = shutil.which('java'), 'PATH'
    if not selected:
        raise FileNotFoundError('Java unavailable: set a valid JAVA_HOME or put java on PATH')
    settings = subprocess.run([selected, '-XshowSettings:properties', '-version'],
                              capture_output=True, text=True, check=True, timeout=10)
    home = re.search(r'^\s*java\.home\s*=\s*(.+)$', settings.stderr, re.MULTILINE)
    if home:
        actual = Path(home.group(1).strip())/'bin'/binary
        if actual.is_file() and os.access(actual, os.X_OK):
            selected = str(actual.resolve())
        else:
            notes.append('Reported java.home has no executable; retaining the probed executable')
    return {'executable': selected, 'selected_from': origin, 'java_home_env': configured,
            'java_home_property': home.group(1).strip() if home else None,
            'settings': settings.stderr, 'notes': notes}


# Failed-return scenario: the delivery point lies inside a cup of thin no-fly walls.
# The approach waypoint is reachable in six moves (one at 67.5 degrees, five due east) and sees the delivery
# point through a slit in the top wall. See FailedReturnTests.java for the same construction at Integration level.
MOVE = 0.00015
CUP_TARGET = {'lng': 0.000824767, 'lat': 0.000040101}
CUP_APPROACH = (5*MOVE + MOVE*math.cos(math.radians(67.5)), MOVE*math.sin(math.radians(67.5)))


def cup(slit_left, slit_right, inner=0.000025, outer=0.00005):
    """Five original-source no-fly rectangles around CUP_TARGET; offsets are relative to it."""
    x, y = CUP_TARGET['lng'], CUP_TARGET['lat']
    walls = []
    for index, (left, bottom, right, top) in enumerate([
            (-outer, -outer, -inner, outer), (inner, -outer, outer, outer), (-inner, -outer, inner, -inner),
            (-inner, inner, slit_left, outer), (slit_right, inner, inner, outer)]):
        area = rectangle(round(x+left, 9), round(y+bottom, 9), round(x+right, 9), round(y+top, 9), f'cup wall {index}')
        del area['type']
        area['id'] = 30+index
        area['vertices'].append(deepcopy(area['vertices'][0]))
        walls.append(area)
    return walls


def rectangle(left, bottom, right, top, name='controlled zone'):
    return {"name": name, "type": "no-fly", "limits": {"lower": 0, "upper": -1},
            "vertices": [{"lng": x, "lat": y} for x, y in
                         [(left, bottom), (right, bottom), (right, top), (left, top)]]}


def payloads():
    data = deepcopy(FIXTURES)
    data['service-points'][0]['location'] = {'lng': 0, 'lat': 0}
    area = rectangle(0.002, 0.001, 0.003, 0.002, 'original away from route')
    del area['type']
    area['id'] = 1
    area['vertices'].append(deepcopy(area['vertices'][0]))
    data['restricted-areas'] = [area]
    return data


def request(base, path, method='GET', body=None, timeout=20):
    data = None if body is None else json.dumps(body).encode('utf-8')
    req = Request(base + path, data=data, method=method, headers={'Content-Type': 'application/json'})
    try:
        response = urlopen(req, timeout=timeout)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read().decode('utf-8')
        try:
            decoded = json.loads(raw, parse_float=Decimal)
        except json.JSONDecodeError:
            decoded = raw
        return response.status, decoded, raw


class CourseworkRouteTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.output = Path(os.environ.get('ST_EVIDENCE_DIR', str(ROOT/'.build'/'http-observations'/
                          datetime.now(timezone.utc).strftime('http-%Y%m%dT%H%M%SZ')))).resolve()
        if not cls.output.is_relative_to(ROOT/'.build'):
            raise ValueError('Evidence must remain inside the ignored workspace .build')
        cls.output.mkdir(parents=True, exist_ok=False)
        cls.processes, cls.logs, cls.servers, cls.owned = [], {}, [], []
        cls.addClassCleanup(cls.cleanup)
        cls.ilp = RecordingFixtureServer(payloads())
        cls.servers.append(cls.ilp)
        cls.java_resolution = resolve_java()
        cls.java = cls.java_resolution['executable']
        cls.jar_hashes = {}
        cls.editor_process = cls.jar('area-editor-service', {})
        cls.editor = cls.bound_url(cls.editor_process)
        cls.proxy = RecordingFixtureServer({'api/areas': None}, editor_origin=cls.editor)
        cls.servers.append(cls.proxy)
        cls.drone_process = cls.jar('drone-service', {'ILP_ENDPOINT': cls.ilp.url+'/',
                                                   'AREA_EDITOR_URL': cls.proxy.url})
        cls.drone = cls.bound_url(cls.drone_process)
        with socket.socket() as reservation:
            reservation.bind(('127.0.0.1', 0))
            port = reservation.getsockname()[1]
        cls.ui = f'http://127.0.0.1:{port}'
        cls.launch([shutil.which('node'), 'node_modules/vite/bin/vite.js', '--host',
                    '127.0.0.1', '--port', str(port), '--strictPort'], ROOT/'frontend',
                   dict(os.environ, AREA_EDITOR_URL=cls.editor, DRONE_SERVICE_URL=cls.drone))
        cls.ready(cls.ui, '/')
        direct, forwarded = request(cls.editor, '/api/areas'), request(cls.proxy.url, '/api/areas')
        if direct != forwarded or direct[0] != 200:
            raise AssertionError('Recording proxy changed the healthy editor response')
        cls.proxy.wait_idle()
        cls.save('healthy-forwarding.json', {'direct': direct, 'forwarded': forwarded,
                                           'journal': cls.proxy.journal()})
        cls.save('runtime.json', {'jars': cls.jar_hashes, 'java': cls.java,
                 'java_settings': cls.java_resolution['settings'], 'java_resolution': cls.java_resolution,
                 'read_timeout_ms': 5000,
                 'connect_timeout_ms': 2000, 'driver_timeout_seconds': 20,
                 'commands': [p.args for p in cls.processes]})

    @classmethod
    def save(cls, name, value):
        (cls.output/name).write_text(json.dumps(value, indent=2, default=str)+'\n', encoding='utf-8')

    @classmethod
    def launch(cls, command, cwd, env):
        path = cls.output/f'process-{len(cls.processes)}.log'
        log = path.open('xb')
        try:
            proc = subprocess.Popen(command, cwd=cwd, env=env, stdout=log, stderr=subprocess.STDOUT,
                                    creationflags=subprocess.CREATE_NO_WINDOW if os.name == 'nt' else 0)
        except Exception:
            log.close()
            raise
        cls.processes.append(proc)
        cls.logs[proc.pid] = (path, log)
        cls.owned.append({'pid': proc.pid, 'command': command, 'cwd': str(cwd), 'log': path.name,
                          'endpoints': {k: env[k] for k in ('ILP_ENDPOINT', 'AREA_EDITOR_URL',
                                                           'DRONE_SERVICE_URL') if k in env}})
        cls.save('owned-processes.json', cls.owned)
        return proc

    @classmethod
    def jar(cls, component, overrides):
        # Isolated local builds preserve historical target artefacts; CI uses ROOT.
        jar_root = Path(os.environ.get('ST_JAR_ROOT', str(ROOT))).resolve()
        if jar_root != ROOT and not jar_root.is_relative_to(ROOT/'.build'):
            raise ValueError('Isolated JAR root must remain inside the workspace .build')
        jars = [p for p in (jar_root/component/'target').glob('*.jar') if not p.name.endswith('.original')]
        if len(jars) != 1:
            raise RuntimeError('A freshly built unique jar is required: '+component)
        cls.jar_hashes[component] = hashlib.sha256(jars[0].read_bytes()).hexdigest()
        return cls.launch([cls.java, '-jar', str(jars[0]), '--server.port=0',
                           '--dependencies.connect-timeout-ms=2000', '--dependencies.read-timeout-ms=5000'],
                          ROOT, dict(os.environ, **overrides))

    @classmethod
    def bound_url(cls, process):
        deadline = time.monotonic()+45
        while time.monotonic() < deadline:
            if process.poll() is not None:
                raise RuntimeError('Owned JVM exited; inspect '+str(cls.logs[process.pid][0]))
            match = re.search(r'Tomcat started on port (\d+)',
                              cls.logs[process.pid][0].read_text(encoding='utf-8', errors='replace'))
            if match:
                return 'http://127.0.0.1:'+match.group(1)
            time.sleep(0.05)
        raise TimeoutError('Owned JVM did not report its bound port')

    @classmethod
    def ready(cls, base, path):
        deadline = time.monotonic()+45
        while time.monotonic() < deadline:
            if any(p.poll() is not None for p in cls.processes):
                raise RuntimeError('Owned process exited during readiness')
            try:
                if request(base, path, timeout=2)[0] == 200:
                    return
            except (URLError, OSError):
                pass
            time.sleep(0.05)
        raise TimeoutError('Readiness failed: '+base)

    @classmethod
    def cleanup(cls):
        errors = []
        for server in cls.servers:
            server.release.set()
        for proc in reversed(cls.processes):
            try:
                if proc.poll() is None:
                    proc.terminate()
                    try:
                        proc.wait(timeout=10)
                    except subprocess.TimeoutExpired:
                        proc.kill()
                        proc.wait(timeout=5)
            except Exception as error:
                errors.append('process '+str(proc.pid)+': '+repr(error))
        for _, log in cls.logs.values():
            try:
                log.close()
            except Exception as error:
                errors.append('log: '+repr(error))
        for server in reversed(cls.servers):
            try:
                server.close()
            except Exception as error:
                errors.append(repr(error))
        cls.save('cleanup.json', {'processes': [{'pid': p.pid, 'exit_code': p.poll()} for p in cls.processes],
                                 'server_threads_alive': [s.thread.is_alive() for s in cls.servers],
                                 'active_requests': [s.active for s in cls.servers], 'errors': errors})
        if (errors or any(p.poll() is None for p in cls.processes) or
                any(s.thread.is_alive() or s.active for s in cls.servers)):
            raise AssertionError('Owned resources did not close: '+repr(errors))

    def setUp(self):
        self.data, self.accepted, self.records = payloads(), {}, []
        areas = request(self.editor, '/api/areas')[1]['data']['areas']
        for area in areas:
            self.assertEqual(200, request(self.editor, f"/api/areas/{area['id']}", 'DELETE')[0])
        self.window(self._testMethodName)

    def window(self, label, ilp_modes=None, editor_modes=None):
        self.ilp.begin(label, self.data, ilp_modes)
        self.proxy.begin(label, modes=editor_modes)

    def tearDown(self):
        for server in (self.ilp, self.proxy):
            server.release.set()
            server.wait_idle()
        self.save(self._testMethodName+'.json', {'observations': self.records,
                  'final_ilp_journal': self.ilp.journal(), 'final_editor_journal': self.proxy.journal(),
                  'controlled_payloads': self.data, 'accepted_editor_model': self.accepted})

    def plan(self, dispatches=None, base=None):
        submitted = [deepcopy(DISPATCH)] if dispatches is None else dispatches
        result = request(base or self.ui, '/api/v1/calcDeliveryPath', 'POST',
                         submitted)
        self.records.append({'dispatches': deepcopy(submitted), 'public_response': result,
                             'public_response_at_ns': time.monotonic_ns()})
        return result

    def capture(self, label):
        self.ilp.wait_idle()
        self.proxy.wait_idle()
        self.records.append({'label': label, 'ilp': self.ilp.journal(), 'editor': self.proxy.journal()})

    def safe(self, dispatches=None, entries=1, deliveries=1):
        dispatches = [deepcopy(DISPATCH)] if dispatches is None else dispatches
        # Independent preconditions: fixed Monday, valid capabilities/schedule and one depot.
        self.assertEqual(0, date.fromisoformat(DISPATCH['date']).weekday())
        self.assertEqual(1, len(self.data['service-points']))
        self.assertEqual('MONDAY', self.data['drones-for-service-points'][0]['drones'][0]['availability'][0]['dayOfWeek'])
        drone_ids = [d['id'] for d in self.data['drones']]
        self.assertEqual(len(drone_ids), len(set(drone_ids)))
        self.assertEqual(len(dispatches), len({d['id'] for d in dispatches}))
        scheduled = self.data['drones-for-service-points'][0]
        self.assertEqual(self.data['service-points'][0]['id'], scheduled['servicePointId'])
        self.assertEqual(set(drone_ids), {d['id'] for d in scheduled['drones']})
        for drone in scheduled['drones']:
            self.assertEqual([{'dayOfWeek': 'MONDAY', 'from': '00:00:00', 'until': '23:59:59'}], drone['availability'])
        for dispatch in dispatches:
            required = dispatch['requirements']
            eligible = [d for d in self.data['drones'] if
                        d['capability']['capacity'] >= required['capacity'] and
                        all(not required[t] or d['capability'][t] for t in ('cooling', 'heating'))]
            self.assertTrue(eligible, 'Fixture dispatch must have an eligible drone')
        status, response, _ = self.plan(dispatches)
        self.assertEqual(200, status)
        depot = self.data['service-points'][0]['location']
        report = observe_routes(response, expected_rectangles(self.data['restricted-areas'], self.accepted),
                                {d['id']: depot for d in self.data['drones']})
        targets = {d['id']: point(d['delivery']) for d in dispatches}
        report['fixture_landmarks'] = [
            {'entry_index': ei, 'delivery_index': di, 'delivery_id': delivery['deliveryId'],
             'target_waypoint_indices': [pi for pi, p in enumerate(delivery['flightPath'])
                                         if point(p) == targets[delivery['deliveryId']]]}
            for ei, entry in enumerate(response['dronePaths'])
            for di, delivery in enumerate(entry['deliveries'])]
        report['expected_entries'], report['expected_nonempty_deliveries'] = entries, deliveries
        self.records.append({'route_report': report})
        self.assertEqual(SAFE, report['verdict'], [c for c in report['checks'] if c['verdict'] != SAFE][:3])
        self.assertEqual(entries, report['observed_entries'])
        self.assertEqual(deliveries, report['nonempty_deliveries'])
        observed = {d['deliveryId']: d['flightPath'] for e in response['dronePaths'] for d in e['deliveries']}
        self.assertEqual({d['id'] for d in dispatches}, set(observed))
        for dispatch in dispatches:
            self.assertIn(point(dispatch['delivery']), [point(p) for p in observed[dispatch['id']]])
        self.capture('complete-safe-control')
        return response

    def create(self, body):
        status, result, raw = request(self.ui, '/api/areas', 'POST', body)
        self.records.append({'editor_create': raw})
        self.assertEqual(201, status)
        expected = deepcopy(body)
        expected['id'] = result['data']['id']
        if expected['vertices'][0] != expected['vertices'][-1]:
            expected['vertices'].append(deepcopy(expected['vertices'][0]))
        self.assertEqual([point(p) for p in expected['vertices']],
                         [point(p) for p in result['data']['vertices']])
        for field in ('name', 'type', 'limits'):
            self.assertEqual(expected[field], result['data'][field])
        self.accepted[expected['id']] = expected
        return expected['id']

    def refusal(self):
        status, response, raw = self.plan()
        self.assertEqual(503, status)
        self.assertEqual({'error': 'Required upstream data unavailable or invalid'}, response)
        self.assertNotIn('dronePaths', response)
        self.assertNotIn('synthetic-private-source-marker', raw)

    @classmethod
    def restart_fixture(cls, name):
        """Bring a deliberately stopped fixture listener back on the same port for the remaining tests."""
        old = getattr(cls, name)
        old.close()
        new = RecordingFixtureServer(old.payloads, editor_origin=old.editor_origin, port=old.server_port)
        cls.servers[cls.servers.index(old)] = new
        setattr(cls, name, new)
        return new

    def received(self, server):
        return [e['endpoint'] for e in server.journal() if e['event'] == 'received']

    def withheld(self, label, dispatches=None):
        """Healthy sources, an assigned delivery and no returned path."""
        self.window(label)
        status, response, _ = self.plan(dispatches)
        self.assertEqual(200, status)
        self.assertEqual(1, len(response['dronePaths']))
        deliveries = response['dronePaths'][0]['deliveries']
        self.assertEqual([1], [d['deliveryId'] for d in deliveries])
        self.assertTrue(all(not d['flightPath'] for d in deliveries))
        self.assertEqual(0, response['totalMoves'])
        self.capture(label)
        self.assertEqual(['drones', 'service-points', 'restricted-areas', 'drones-for-service-points'],
                         self.received(self.ilp))
        self.assertTrue(any(e['event'] == 'forwarded' and e['status'] == 200 for e in self.proxy.journal()))
        return response

    def test_cw_single_route_dynamic_thin_area_and_rejected_update(self):
        self.safe()
        ident = self.create(rectangle(0.00035, -0.0001, 0.00037, 0.0001))
        self.safe()
        before = request(self.editor, f'/api/areas/{ident}')[1]
        self.assertEqual(400, request(self.editor, f'/api/areas/{ident}', 'PUT',
                                     {'vertices': [{'lng': 181, 'lat': 0}]*3})[0])
        self.assertEqual(before, request(self.editor, f'/api/areas/{ident}')[1])
        moved = [{'lng': v['lng']+0.01, 'lat': v['lat']} for v in self.accepted[ident]['vertices']]
        self.assertEqual(200, request(self.editor, f'/api/areas/{ident}', 'PUT', {'vertices': moved})[0])
        self.accepted[ident]['vertices'] = deepcopy(moved)
        self.safe()
        self.assertEqual(200, request(self.editor, f'/api/areas/{ident}', 'DELETE')[0])
        del self.accepted[ident]
        self.safe()

    def test_cw_multiple_deliveries_in_one_entry(self):
        other = deepcopy(DISPATCH)
        other['id'], other['delivery']['lng'] = 2, 0.0012
        self.safe([deepcopy(DISPATCH), other], entries=1, deliveries=2)

    def test_cw_original_thin_zone_is_retained_with_colliding_editor_id(self):
        area = rectangle(0.00035, -0.0001, 0.00037, 0.0001, 'original thin barrier')
        del area['type']
        area['id'] = 1
        area['vertices'].append(deepcopy(area['vertices'][0]))
        self.data['restricted-areas'] = [area]
        ident = self.create(rectangle(0.002, -0.002, 0.003, -0.001))
        self.data['restricted-areas'][0]['id'] = ident
        self.window('original-thin-plus-editor-id-collision')
        # Source IDs may collide; neither is used to filter the independent set.
        self.safe()

    def test_cw_separate_entries_with_same_drone_id(self):
        self.data['drones'][0]['capability']['capacity'] = 1
        self.window('capacity-one-separate-entries')
        other = deepcopy(DISPATCH)
        other['id'], other['delivery']['lng'] = 2, 0.0012
        response = self.safe([deepcopy(DISPATCH), other], entries=2, deliveries=2)
        self.assertEqual(['d1', 'd1'], [e['droneId'] for e in response['dronePaths']])

    def test_cw_distinct_drones_have_exclusive_temperature_eligibility(self):
        first = self.data['drones'][0]
        first['capability'].update(capacity=1, cooling=True, heating=False)
        second = deepcopy(first)
        second['id'] = 'd2'
        second['capability'].update(cooling=False, heating=True)
        self.data['drones'].append(second)
        availability = deepcopy(self.data['drones-for-service-points'][0]['drones'][0])
        availability['id'] = 'd2'
        self.data['drones-for-service-points'][0]['drones'].append(availability)
        a, b = deepcopy(DISPATCH), deepcopy(DISPATCH)
        a['requirements']['cooling'] = True
        b['id'], b['delivery']['lng'], b['requirements']['heating'] = 2, 0.0012, True
        self.window('exclusive-temperature-drones')
        response = self.safe([a, b], entries=2, deliveries=2)
        self.assertEqual({'d1': [1], 'd2': [2]},
                         {e['droneId']: [d['deliveryId'] for d in e['deliveries']] for e in response['dronePaths']})

    def test_cw_targeted_ilp_faults_reach_restrictions_after_healthy_prerequisites(self):
        self.safe()
        for mode in ('http-error', 'invalid', 'mixed-invalid', 'malformed', 'null'):
            with self.subTest(mode=mode):
                self.window('ilp-'+mode, {'restricted-areas': mode})
                self.refusal()
                self.capture('ilp-'+mode)
                self.assertEqual(['drones', 'service-points', 'restricted-areas'],
                                 [e['endpoint'] for e in self.ilp.journal() if e['event'] == 'received'])
                self.assertEqual([], self.proxy.journal())
                served = [e for e in self.ilp.journal() if e['endpoint'] == 'restricted-areas' and e['event'] == 'headers-sent']
                self.assertEqual(1, len(served))
                self.assertEqual(503 if mode == 'http-error' else 200, served[0]['status'])
                if mode == 'malformed':
                    with self.assertRaises(json.JSONDecodeError):
                        json.loads(served[0]['intended_body'])

    def test_cw_editor_fault_boundary_is_explicitly_substituted(self):
        self.safe()
        for mode in ('http-error', 'unsuccessful', 'missing', 'null', 'malformed', 'invalid', 'mixed-invalid'):
            with self.subTest(mode=mode):
                self.window('editor-injected-'+mode, editor_modes={'api/areas': mode})
                self.refusal()
                self.capture('editor-injected-'+mode)
                self.assertEqual(['drones', 'service-points', 'restricted-areas'],
                                 [e['endpoint'] for e in self.ilp.journal() if e['event'] == 'received'])
                self.assertEqual(['api/areas'], [e['endpoint'] for e in self.proxy.journal() if e['event'] == 'received'])
                self.assertFalse(any(e['event'] == 'forwarded' for e in self.proxy.journal()))

    def test_cw_two_valid_empty_sources_still_return_a_complete_nonempty_route(self):
        self.data['restricted-areas'] = []
        self.window('two-valid-empty-snapshots')
        self.safe()
        self.assertTrue(any(e.get('intended_body') == '[]' for e in self.ilp.journal()))
        served = next(e for e in self.proxy.journal() if e['event'] == 'headers-sent')
        self.assertEqual([], json.loads(served['intended_body'])['data']['areas'])

    def test_cw_enclosed_clear_start_refuses_incomplete_outward_connection(self):
        self.safe()
        frame = []
        for index, bounds in enumerate([(-.00005,-.00005,-.000025,.00005), (.000025,-.00005,.00005,.00005),
                                        (-.000025,-.00005,.000025,-.000025), (-.000025,.000025,.000025,.00005)]):
            area = rectangle(*bounds)
            area['id'] = 20+index
            del area['type']
            area['vertices'].append(deepcopy(area['vertices'][0]))
            frame.append(area)
        self.data['restricted-areas'] = frame
        reference = expected_rectangles(frame, {})
        for p in [(0, 0), point(DISPATCH['delivery'])]:
            self.assertTrue(all(classify(p, p, r)[0] == SAFE for r in reference))
        self.window('closed-frame-start-and-target-clear')
        status, response, _ = self.plan()
        self.assertEqual(200, status)
        self.assertEqual(1, len(response['dronePaths']))
        deliveries = response['dronePaths'][0]['deliveries']
        self.assertEqual([1], [d['deliveryId'] for d in deliveries])
        self.assertTrue(all(not d['flightPath'] for d in deliveries))
        self.records.append({'scope': 'closed-frame incomplete outward refusal, not a failed-return trigger',
                             'geometric_argument': 'every 0.00015 first move exits the closed frame with outer half-width 0.00005'})
        self.capture('assigned-incomplete-outward-with-healthy-sources')

    def test_cw_empty_dispatch_separates_received_requests_from_unavailable_sources(self):
        self.safe()
        self.window('empty-healthy-recording-window')
        self.assertEqual((200, {'totalCost': 0, 'totalMoves': 0, 'dronePaths': []}), self.plan([])[:2])
        self.capture('zero-server-received-requests-only')
        self.assertEqual([], self.ilp.journal())
        self.assertEqual([], self.proxy.journal())
        stopped = RecordingFixtureServer()
        unavailable = stopped.url
        stopped.close()
        with self.assertRaises(URLError):
            request(unavailable, '/restricted-areas', timeout=2)
        process = self.jar('drone-service', {'ILP_ENDPOINT': unavailable+'/', 'AREA_EDITOR_URL': unavailable})
        base = self.bound_url(process)
        self.assertEqual((200, {'totalCost': 0, 'totalMoves': 0, 'dronePaths': []}), self.plan([], base=base)[:2])
        self.records.append({'unavailable_source': unavailable, 'strict_system_client_attempt_absence': 'UNVERIFIED'})

    def test_cw_actual_read_timeout_refuses_before_fixture_body_is_released(self):
        self.safe()
        self.window('actual-restriction-body-read-timeout', {'restricted-areas': 'read-stall'})
        try:
            self.refusal()
            public_at = self.records[-1]['public_response_at_ns']
            self.assertTrue(self.ilp.stalled.is_set())
            stalled = next(e for e in self.ilp.journal() if e['event'] == 'stalled')
            self.assertLess(stalled['monotonic_ns'], public_at)
            self.assertFalse(any(e['event'] in ('released', 'body-written') and
                                 e['endpoint'] == 'restricted-areas' for e in self.ilp.journal()))
            self.records.append({'read_timeout_configuration_ms': 5000, 'driver_bound_seconds': 20,
                                 'stall_to_refusal_seconds': (public_at-stalled['monotonic_ns'])/1e9})
        finally:
            self.ilp.release.set()
        self.capture('body-released-in-finally-after-public-refusal')

    # ---- Route scenarios: bounded zone, blocked start and target, exact contact, failed return. Fault cells: refused connections, editor held-body timeout ----

    def test_cw_bounded_zone_across_the_direct_route_does_not_block(self):
        baseline = self.safe()
        zone = rectangle(0.00035, -0.0001, 0.00037, 0.0001, 'bounded zone across the route')
        zone['type'], zone['limits'] = 'restricted', {'lower': 20, 'upper': 40}
        ident = self.create(zone)
        response = self.safe()
        self.assertEqual(baseline['dronePaths'], response['dronePaths'])
        # Intended condition: the returned route really crosses the accepted bounded rectangle.
        crossed = Rectangle.from_area('bounded', self.accepted[ident])
        path = [point(p) for p in response['dronePaths'][0]['deliveries'][0]['flightPath']]
        self.assertIn(UNSAFE, [classify(a, b, crossed)[0] for a, b in zip(path, path[1:])])
        self.assertEqual([], [r for r in expected_rectangles([], self.accepted)])

    def test_cw_blocked_start_withholds_the_assigned_path(self):
        self.safe()
        self.create(rectangle(-0.0001, -0.0001, 0.0001, 0.0001, 'zone over the depot'))
        reference = expected_rectangles(self.data['restricted-areas'], self.accepted)
        self.assertTrue(any(classify((0, 0), (0, 0), r)[0] == UNSAFE for r in reference))
        target = point(DISPATCH['delivery'])
        self.assertTrue(all(classify(target, target, r)[0] == SAFE for r in reference))
        self.withheld('depot-inside-accepted-no-fly-zone')

    def test_cw_blocked_target_withholds_the_assigned_path(self):
        self.safe()
        self.create(rectangle(0.0008, -0.0001, 0.001, 0.0001, 'zone over the delivery point'))
        reference = expected_rectangles(self.data['restricted-areas'], self.accepted)
        target = point(DISPATCH['delivery'])
        self.assertTrue(any(classify(target, target, r)[0] == UNSAFE for r in reference))
        self.assertTrue(all(classify((0, 0), (0, 0), r)[0] == SAFE for r in reference))
        self.withheld('delivery-point-inside-accepted-no-fly-zone')

    def test_cw_zone_edge_on_the_direct_line_forces_a_detour(self):
        baseline = self.safe()
        ident = self.create(rectangle(0.00035, 0.0, 0.00037, 0.0002, 'zone with an edge on the direct line'))
        touching = Rectangle.from_area('edge', self.accepted[ident])
        direct = [point(p) for p in baseline['dronePaths'][0]['deliveries'][0]['flightPath']]
        # Intended condition: the outward leg of the unobstructed route lies exactly on latitude 0, which is the
        # zone's bottom edge, so it touches the zone without entering it. (Return waypoints differ from 0 by
        # rounding of sin(180 degrees), so only the outward leg is used for the contact claim.)
        outward = direct[:direct.index(point(DISPATCH['delivery']))+1]
        self.assertGreater(len(outward), 2)
        self.assertTrue(all(p[1] == 0 for p in outward))
        self.assertEqual(0, touching.bottom)
        self.assertIn(UNSAFE, [classify(a, b, touching)[0] for a, b in zip(outward, outward[1:])])
        response = self.safe()   # the reference treats contact as unsafe, so SAFE here means no contact
        path = [point(p) for p in response['dronePaths'][0]['deliveries'][0]['flightPath']]
        self.assertNotEqual(direct, path)
        self.assertTrue(any(p[1] < 0 for p in path))

    def test_cw_safe_outward_leg_with_blocked_return_withholds_the_whole_trip(self):
        self.safe()
        dispatch = deepcopy(DISPATCH)
        dispatch['delivery'] = deepcopy(CUP_TARGET)
        target = point(CUP_TARGET)
        # Control: with a slit that also admits the 90 degree move, the same cup allows a complete round trip.
        self.data['restricted-areas'] = cup(-0.000018, 0.000005)
        self.window('cup-with-a-legal-return-direction')
        self.safe([dispatch])
        # Failed return: the slit lies strictly between the 90 and 112.5 degree moves.
        self.data['restricted-areas'] = cup(-0.000018, -0.000002)
        reference = expected_rectangles(self.data['restricted-areas'], {})
        for p in [(0, 0), target]:
            self.assertTrue(all(classify(p, p, r)[0] == SAFE for r in reference))
        # Independent geometric argument: the approach waypoint sees the delivery point ...
        self.assertTrue(all(classify(CUP_APPROACH, target, r)[0] == SAFE for r in reference))
        self.assertLess(math.dist(CUP_APPROACH, (CUP_TARGET['lng'], CUP_TARGET['lat'])), MOVE)
        # ... and none of the sixteen legal first moves of the return leg is clear.
        blocked = 0
        for k in range(16):
            step = (CUP_TARGET['lng'] + MOVE*math.cos(math.radians(22.5*k)),
                    CUP_TARGET['lat'] + MOVE*math.sin(math.radians(22.5*k)))
            blocked += any(classify(target, step, r)[0] == UNSAFE for r in reference)
        self.assertEqual(16, blocked)
        self.withheld('outward-through-slit-return-blocked', [dispatch])
        self.records.append({'scope': 'safe outward leg followed by a failed return; the return search itself is '
                                      'witnessed at Integration level by FailedReturnTests',
                             'first_return_moves_blocked': blocked})

    def test_cw_refused_ilp_restriction_connection_after_healthy_prerequisites(self):
        self.safe()
        address = self.ilp.url
        self.window('ilp-restrictions-refused', {'service-points': 'answer-then-stop-listening'})
        try:
            self.refusal()
            journal = self.ilp.journal()
            self.assertEqual(['drones', 'service-points'], self.received(self.ilp))
            self.assertTrue(any(e['event'] == 'listener-closed' for e in journal))
            self.assertTrue(any(e['event'] == 'body-written' and e['endpoint'] == 'service-points' for e in journal))
            self.assertEqual([], self.proxy.journal())
            with self.assertRaises(URLError):
                request(address, '/restricted-areas', timeout=3)
            self.records.append({'label': 'ilp-restrictions-refused', 'ilp': journal,
                                 'listener': 'closed before the service-points answer; no request was accepted afterwards'})
        finally:
            self.restart_fixture('ilp')
        self.assertEqual(address, self.ilp.url)
        self.window('ilp-listener-restored')
        self.safe()

    def test_cw_refused_editor_connection_after_healthy_ilp_sources(self):
        self.safe()
        address = self.proxy.url
        self.window('editor-refused')
        self.proxy.close()
        try:
            with self.assertRaises(URLError):
                request(address, '/api/areas', timeout=3)
            self.refusal()
            self.ilp.wait_idle()
            journal = self.ilp.journal()
            self.assertEqual(['drones', 'service-points', 'restricted-areas'], self.received(self.ilp))
            self.assertTrue(any(e['event'] == 'body-written' and e['endpoint'] == 'restricted-areas' for e in journal))
            self.records.append({'label': 'editor-refused', 'ilp': journal,
                                 'listener': 'editor-side listener closed before the request; nothing could be received'})
        finally:
            self.restart_fixture('proxy')
        self.assertEqual(address, self.proxy.url)
        self.window('editor-listener-restored')
        self.safe()

    def test_cw_editor_read_timeout_refuses_before_fixture_body_is_released(self):
        self.safe()
        self.window('editor-body-read-timeout', editor_modes={'api/areas': 'read-stall'})
        try:
            self.refusal()
            public_at = self.records[-1]['public_response_at_ns']
            self.assertTrue(self.proxy.stalled.is_set())
            stalled = next(e for e in self.proxy.journal() if e['event'] == 'stalled')
            self.assertLess(stalled['monotonic_ns'], public_at)
            self.assertFalse(any(e['event'] in ('released', 'body-written', 'forwarded')
                                 for e in self.proxy.journal()))
            self.assertEqual(['drones', 'service-points', 'restricted-areas'], self.received(self.ilp))
            self.records.append({'read_timeout_configuration_ms': 5000, 'driver_bound_seconds': 20,
                                 'stall_to_refusal_seconds': (public_at-stalled['monotonic_ns'])/1e9})
        finally:
            self.proxy.release.set()
        self.capture('editor-body-released-in-finally-after-public-refusal')


if __name__ == '__main__':
    unittest.main()
