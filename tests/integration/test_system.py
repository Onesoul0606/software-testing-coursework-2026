"""Real-process HTTP integration tests. Build both jars and npm ci before running."""
import json
import os
from pathlib import Path
import shutil
import re
import socket
import subprocess
import threading
import time
import unittest
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
from http.server import ThreadingHTTPServer
from ilp_fixture import FixtureHandler

ROOT = Path(__file__).resolve().parents[2]
DISPATCH = [{"id": 1, "date": "2026-10-12", "time": "12:00:00",
             "delivery": {"lng": -3.1881, "lat": 55.9445},
             "requirements": {"capacity": 1.0, "cooling": False, "heating": False}}]
ZONE = {"name": "Editor no-fly zone", "type": "no-fly", "limits": {"lower": 0, "upper": -1},
        "vertices": [{"lng": x, "lat": y} for x, y in [
            (-3.1882, 55.9444), (-3.1880, 55.9444), (-3.1880, 55.9446), (-3.1882, 55.9446)]]}


def free_port():
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        return sock.getsockname()[1]


def request(base, path, method="GET", body=None):
    data = None if body is None else json.dumps(body).encode()
    req = Request(base + path, data=data, method=method, headers={"Content-Type": "application/json"})
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        content = response.read().decode()
        try:
            content = json.loads(content)
        except json.JSONDecodeError:
            pass
        return response.status, content


class IntegratedSystemTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.processes, cls.logs = [], []
        cls.fixture = ThreadingHTTPServer(("127.0.0.1", 0), FixtureHandler)
        cls.thread = threading.Thread(target=cls.fixture.serve_forever, daemon=True)
        cls.thread.start()
        cls.addClassCleanup(cls.cleanup)
        editor_port, drone_port, ui_port = free_port(), free_port(), free_port()
        cls.editor = f"http://127.0.0.1:{editor_port}"
        cls.drone = f"http://127.0.0.1:{drone_port}"
        cls.ui = f"http://127.0.0.1:{ui_port}"
        cls.editor_process = cls.launch_jar("area-editor-service", editor_port, {})
        cls.launch_jar("drone-service", drone_port, {
            "ILP_ENDPOINT": f"http://127.0.0.1:{cls.fixture.server_port}/", "AREA_EDITOR_URL": cls.editor})
        cls.wait_ready(cls.editor, "/api/areas")
        cls.wait_ready(cls.drone, "/api/v1/uid")
        env = dict(os.environ, AREA_EDITOR_URL=cls.editor, DRONE_SERVICE_URL=cls.drone)
        cls.launch([shutil.which("node") or "node", "node_modules/vite/bin/vite.js", "--host", "127.0.0.1",
                    "--port", str(ui_port)], ROOT / "frontend", env, "integration-frontend.log")
        cls.wait_ready(cls.ui, "/")

    @classmethod
    def launch(cls, command, cwd, env, log_name):
        log_dir = ROOT / ".build"
        log_dir.mkdir(exist_ok=True)
        log = (log_dir / log_name).open("w", encoding="utf-8")
        cls.logs.append(log)
        process = subprocess.Popen(command, cwd=cwd, env=env, stdout=log, stderr=subprocess.STDOUT,
                                   creationflags=subprocess.CREATE_NO_WINDOW if os.name == "nt" else 0)
        cls.processes.append(process)
        return process

    @classmethod
    def launch_jar(cls, component, port, extra_env):
        jars = [p for p in (ROOT / component / "target").glob("*.jar") if not p.name.endswith(".original")]
        if len(jars) != 1:
            raise RuntimeError(f"Build {component} first: expected one jar, found {jars}")
        # Oracle's Windows PATH launcher can spawn a child JVM and exit independently.
        # Resolve java.home and launch the real binary so outage/cleanup stop the service.
        java = shutil.which("java") or "java"
        settings = subprocess.run([java, "-XshowSettings:properties", "-version"],
                                  capture_output=True, text=True, check=True)
        home = re.search(r"^\s*java\.home\s*=\s*(.+)$", settings.stderr, re.MULTILINE)
        if home:
            java = str(Path(home.group(1).strip()) / "bin" / ("java.exe" if os.name == "nt" else "java"))
        return cls.launch([java, "-jar", str(jars[0])], ROOT,
                          dict(os.environ, SERVER_PORT=str(port), **extra_env), f"integration-{component}.log")

    @classmethod
    def wait_ready(cls, base, path):
        deadline = time.monotonic() + 45
        while time.monotonic() < deadline:
            if any(p.poll() is not None for p in cls.processes):
                raise RuntimeError("A component exited during startup; inspect .build/integration-*.log")
            try:
                if request(base, path)[0] == 200:
                    return
            except (URLError, OSError):
                pass
            time.sleep(0.2)
        raise RuntimeError(f"Startup timed out: {base}{path}; inspect .build logs")

    @classmethod
    def cleanup(cls):
        for process in reversed(cls.processes):
            if process.poll() is None:
                process.terminate()
                try:
                    process.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    process.kill()
                    process.wait(timeout=10)
        for log in cls.logs:
            log.close()
        cls.fixture.shutdown()
        cls.fixture.server_close()
        cls.thread.join(timeout=5)

    def setUp(self):
        self.fixture.unavailable = False
        status, data = request(self.editor, "/api/areas")
        self.assertEqual(200, status)
        for area in data["data"]["areas"]:
            self.assertEqual(200, request(self.editor, f'/api/areas/{area["id"]}', "DELETE")[0])

    def plan(self, dispatches=DISPATCH):
        status, data = request(self.ui, "/api/v1/calcDeliveryPath", "POST", dispatches)
        self.assertEqual(200, status, data)
        return data

    @staticmethod
    def flights(data):
        return [d["flightPath"] for drone in data["dronePaths"] for d in drone["deliveries"]]

    def test_a_original_v2_endpoints_and_frontend_proxy(self):
        self.assertEqual((200, "s2527060"), request(self.ui, "/api/v1/uid"))
        self.assertEqual(200, request(self.ui, "/")[0])
        self.assertEqual((200, ["d1"]), request(self.drone, "/api/v1/dronesWithCooling/true"))
        self.assertEqual(200, request(self.drone, "/api/v1/droneDetails/d1")[0])
        self.assertEqual(404, request(self.drone, "/api/v1/droneDetails/missing")[0])
        self.assertEqual((200, ["d1"]), request(self.drone, "/api/v1/queryAsPath/capacity/10"))
        self.assertEqual((200, ["d1"]), request(self.drone, "/api/v1/query", "POST", [
            {"attribute": "capacity", "operator": ">", "value": "1"}]))
        self.assertEqual((200, ["d1"]), request(self.drone, "/api/v1/queryAvailableDrones", "POST", DISPATCH))
        pair = {"position1": {"lng": 0, "lat": 0}, "position2": {"lng": 3, "lat": 4}}
        self.assertEqual((200, 5.0), request(self.drone, "/api/v1/distanceTo", "POST", pair))
        self.assertEqual((200, False), request(self.drone, "/api/v1/isCloseTo", "POST", pair))
        self.assertEqual(200, request(self.drone, "/api/v1/nextPosition", "POST", {"start": pair["position1"], "angle": 90})[0])
        polygon = {"position": {"lng": 0.5, "lat": 0.5}, "region": {"name": "square", "vertices": [
            {"lng": x, "lat": y} for x,y in [(0,0),(1,0),(1,1),(0,1),(0,0)]]}}
        self.assertEqual((200, True), request(self.drone, "/api/v1/isInRegion", "POST", polygon))
        status, geo = request(self.drone, "/api/v1/calcDeliveryPathAsGeoJson", "POST", DISPATCH)
        self.assertEqual(200,status); self.assertEqual("LineString",geo["type"]); self.assertTrue(geo["coordinates"])
        self.assertEqual((400, ""), request(self.drone, "/api/v1/distanceTo", "POST", {}))

    def test_b_editor_crud_through_frontend_changes_delivery_route(self):
        baseline = self.plan()
        self.assertTrue(any(self.flights(baseline)))
        status, created = request(self.ui, "/api/areas", "POST", ZONE)
        self.assertEqual(201,status); area_id = created["data"]["id"]
        self.assertEqual(5,len(created["data"]["vertices"]))
        self.assertFalse(any(self.flights(self.plan())), "Editor no-fly zone must prevent delivery into its polygon")
        moved = [{"lng": v["lng"]+0.01, "lat": v["lat"]} for v in ZONE["vertices"]]
        self.assertEqual(200, request(self.ui, f"/api/areas/{area_id}", "PUT", {"vertices": moved})[0])
        self.assertEqual(baseline,self.plan())
        self.assertEqual(200, request(self.ui, f"/api/areas/{area_id}", "PUT", {"vertices": ZONE["vertices"]})[0])
        self.assertFalse(any(self.flights(self.plan())))
        self.assertEqual(200, request(self.ui, f"/api/areas/{area_id}", "DELETE")[0])
        self.assertEqual(404, request(self.ui, f"/api/areas/{area_id}")[0])
        self.assertEqual(baseline,self.plan())

    def test_c_original_ilp_zone_is_preserved_with_editor_areas_present(self):
        bounded = dict(ZONE, type="restricted", limits={"lower": 20, "upper": 40})
        self.assertEqual(201,request(self.editor,"/api/areas","POST",bounded)[0])
        dispatch = json.loads(json.dumps(DISPATCH)); dispatch[0]["delivery"]["lng"] = -3.1875
        self.assertFalse(any(self.flights(self.plan(dispatch))))

    def test_d_bounded_restriction_does_not_become_a_no_fly_zone(self):
        baseline = self.plan()
        self.assertEqual(201, request(self.editor,"/api/areas","POST",
            dict(ZONE, type="restricted", limits={"lower": 20, "upper": 40}))[0])
        self.assertEqual(baseline,self.plan())

    def test_e_invalid_editor_polygon_is_rejected_and_route_unchanged(self):
        baseline = self.plan()
        self.assertEqual(400,request(self.ui,"/api/areas","POST",dict(ZONE,vertices=[{"lng": 181,"lat": 0}]*3))[0])
        self.assertEqual(baseline,self.plan())

    def test_f_external_ilp_outage_returns503_while_geometry_and_editor_work(self):
        self.fixture.unavailable = True
        try:
            self.assertEqual(503,request(self.drone,"/api/v1/calcDeliveryPath","POST",DISPATCH)[0])
            self.assertEqual(503,request(self.drone,"/api/v1/droneDetails/d1")[0])
            self.assertEqual(200,request(self.drone,"/api/v1/uid")[0])
            self.assertEqual(200,request(self.editor,"/api/areas")[0])
        finally:
            self.fixture.unavailable = False

    def test_z_editor_outage_returns503_and_preserves_other_v2_queries(self):
        self.editor_process.terminate(); self.editor_process.wait(timeout=10)
        with self.assertRaises(URLError):
            request(self.editor, "/api/areas")
        self.assertEqual(503,request(self.drone,"/api/v1/calcDeliveryPath","POST",DISPATCH)[0])
        self.assertEqual(200,request(self.drone,"/api/v1/droneDetails/d1")[0])


if __name__ == "__main__":
    unittest.main(verbosity=2)
