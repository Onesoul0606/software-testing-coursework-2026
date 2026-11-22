"""Deterministic local ILP API; no credentials or external network required."""
import argparse
import json
from copy import deepcopy
import hashlib
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.error import HTTPError
from urllib.request import urlopen

DRONE = {
    "id": "d1", "name": "Fixture drone",
    "capability": {"cooling": True, "heating": True, "capacity": 10.0,
                   "maxMoves": 1000, "costPerMove": 0.1, "costInitial": 1.0, "costFinal": 1.0},
}
SERVICE_POINT = {"id": 1, "name": "Fixture depot", "location": {"lng": -3.189, "lat": 55.9445}}
ORIGINAL_AREA = {
    "id": 1, "name": "Original ILP no-fly zone", "limits": {"lower": 0, "upper": -1},
    "vertices": [{"lng": x, "lat": y} for x, y in [
        (-3.1876, 55.9444), (-3.1874, 55.9444), (-3.1874, 55.9446),
        (-3.1876, 55.9446), (-3.1876, 55.9444)]],
}
SCHEDULE = {"servicePointId": 1, "drones": [{"id": "d1", "availability": [
    {"dayOfWeek": "MONDAY", "from": "00:00:00", "until": "23:59:59"}]}]}
FIXTURES = {"drones": [DRONE], "service-points": [SERVICE_POINT],
            "restricted-areas": [ORIGINAL_AREA], "drones-for-service-points": [SCHEDULE]}


class FixtureHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        key = self.path.strip("/")
        if getattr(self.server, "unavailable", False):
            self.send_error(503, "Fixture outage")
            return
        if key not in FIXTURES:
            self.send_error(404)
            return
        data = json.dumps(FIXTURES[key]).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def log_message(self, *_):
        pass


class RecordingFixtureServer(ThreadingHTTPServer):
    """Test-owned endpoint controls; the original CLI/global fixture is unchanged.

    Received/headers/body-written events describe server observations, not client
    connection attempts or successful consumer parsing. One case runs at a time.
    """
    daemon_threads = False

    def __init__(self, payloads=None, editor_origin=None, port=0):
        # A fixed port is only used to bring a deliberately stopped listener back on its old address.
        super().__init__(("127.0.0.1", port), RecordingFixtureHandler)
        self.lock = threading.Lock()
        self.idle = threading.Condition(self.lock)
        self.active = 0
        self.payloads = deepcopy(FIXTURES if payloads is None else payloads)
        self.editor_origin = editor_origin
        self.case, self.modes, self.events = "startup", {}, []
        self.release = threading.Event()
        self.stalled = threading.Event()
        self.thread = threading.Thread(target=self.serve_forever, kwargs={"poll_interval": 0.05},
                                       name=f"fixture-{self.server_port}")
        self.thread.start()

    @property
    def url(self):
        return f"http://127.0.0.1:{self.server_port}"

    def begin(self, case, payloads=None, modes=None):
        # Only after the previous request/worker has completed.
        self.wait_idle()
        with self.lock:
            self.case, self.events, self.modes = case, [], dict(modes or {})
            if payloads is not None:
                self.payloads = deepcopy(payloads)
            self.release.clear()
            self.stalled.clear()

    def record(self, case, endpoint, mode, event, **details):
        with self.lock:
            self.events.append(dict(case=case, sequence=len(self.events), endpoint=endpoint,
                                    mode=mode, event=event, monotonic_ns=time.monotonic_ns(), **details))

    def journal(self):
        with self.lock:
            return deepcopy(self.events)

    def wait_idle(self):
        with self.idle:
            if not self.idle.wait_for(lambda: self.active == 0, timeout=10):
                raise RuntimeError('Previous fixture request is still active')

    def stop_listening(self):
        """Stop accepting and close the listening socket, so that the next connection attempt is refused.

        Safe to call from a request worker: requests already accepted finish on their own connections.
        """
        self.shutdown()
        self.socket.close()

    def close(self):
        self.release.set()
        self.shutdown()
        self.server_close()  # joins non-daemon request workers; their I/O is bounded
        self.thread.join(timeout=5)
        if self.thread.is_alive():
            raise RuntimeError("Fixture server did not stop")


class RecordingFixtureHandler(FixtureHandler):
    def setup(self):
        super().setup()
        self.connection.settimeout(10)

    def do_GET(self):
        owner = self.server
        key = self.path.strip('/')
        with owner.lock:
            owner.active += 1
            case, mode = owner.case, owner.modes.get(key, 'healthy')
            payload = deepcopy(owner.payloads.get(key))
        owner.record(case, key, mode, 'received')
        try:
            status, content_type = 200, 'application/json'
            if mode == 'healthy' and key == 'api/areas' and owner.editor_origin:
                # Forward bytes/status/content type without JSON reserialisation.
                try:
                    remote = urlopen(owner.editor_origin + '/api/areas', timeout=8)
                except HTTPError as error:
                    remote = error
                with remote:
                    status = remote.status
                    content_type = remote.headers.get('Content-Type', 'application/json')
                    body = remote.read()
                owner.record(case, key, mode, 'forwarded', status=status,
                             body_sha256=hashlib.sha256(body).hexdigest())
            else:
                if mode == 'empty':
                    payload = {'success': True, 'data': {'areas': [], 'total': 0}} if key == 'api/areas' else []
                elif mode == 'http-error':
                    status, payload = 503, {'error': 'synthetic-private-source-marker'}
                elif mode == 'null':
                    payload = None
                elif mode == 'missing':
                    payload = {'success': True, 'data': {}}
                elif mode == 'unsuccessful':
                    payload = {'success': False, 'data': None}
                elif mode in ('invalid', 'mixed-invalid'):
                    good = deepcopy(ORIGINAL_AREA)
                    if key == 'api/areas':
                        good['type'] = 'no-fly'
                    bad = deepcopy(good)
                    del bad['vertices'][1]['lat']
                    areas = [good, bad] if mode == 'mixed-invalid' else [bad]
                    payload = {'success': True, 'data': {'areas': areas}} if key == 'api/areas' else areas
                elif mode not in ('healthy', 'malformed', 'read-stall', 'answer-then-stop-listening'):
                    raise ValueError(f'Unknown fixture mode: {mode}')
                body = b'[{not-json' if mode == 'malformed' else json.dumps(payload).encode('utf-8')
            digest = hashlib.sha256(body).hexdigest()
            if mode == 'answer-then-stop-listening':
                # The listener is gone before this healthy answer is sent, so the client's next call is refused.
                owner.stop_listening()
                owner.record(case, key, mode, 'listener-closed')
            self.send_response(status)
            self.send_header('Content-Type', content_type)
            self.send_header('Content-Length', str(len(body)))
            self.end_headers()
            self.wfile.flush()
            owner.record(case, key, mode, 'headers-sent', status=status,
                         content_type=content_type, content_length=len(body),
                         body_sha256=digest, intended_body=body.decode('utf-8'))
            if mode == 'read-stall':
                owner.record(case, key, mode, 'stalled')
                owner.stalled.set()
                if not owner.release.wait(timeout=15):
                    raise TimeoutError('Bounded fixture stall expired without release')
                owner.record(case, key, mode, 'released')
            self.wfile.write(body)
            self.wfile.flush()
            owner.record(case, key, mode, 'body-written', status=status, body_sha256=digest)
        except (OSError, ValueError) as error:
            owner.record(case, key, mode, 'exception', exception=type(error).__name__)
        finally:
            with owner.idle:
                owner.active -= 1
                owner.idle.notify_all()


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=9090)
    args = parser.parse_args()
    server = ThreadingHTTPServer((args.host, args.port), FixtureHandler)
    print(f"Local ILP fixture: http://{args.host}:{server.server_port}/", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
