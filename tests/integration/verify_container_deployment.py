"""Final-preparation deployment smoke check; actual containers, fixture ILP API.

First: docker compose -f docker-compose.yml -f tests/integration/docker-compose.fixture.yml up -d
No process spawning, destructive reset or live Azure dependency. Creates/deletes its own test area.
"""
import time
from urllib.error import URLError
from test_system import request, DISPATCH, ZONE, IntegratedSystemTests


def expect(base, path, status=200, method="GET", body=None):
    actual, data = request(base, path, method, body)
    assert actual == status, (path, status, actual, data)
    return data


def verify():
    ui = "http://127.0.0.1:3000"
    drone = "http://127.0.0.1:8080"
    editor = "http://127.0.0.1:8081"
    for base, path in [(drone, "/actuator/health"), (editor, "/api/areas"), (ui, "/")]:
        deadline = time.monotonic() + 60
        while True:
            try:
                expect(base, path)
                break
            except (AssertionError, URLError, OSError):
                if time.monotonic() >= deadline:
                    raise
                time.sleep(0.5)
    assert expect(drone, "/actuator/health")["status"] == "UP"
    assert expect(ui, "/api/v1/uid") == "s2527060"
    assert expect(drone, "/api/v1/dronesWithCooling/true") == ["d1"]
    assert expect(drone, "/api/v1/queryAvailableDrones", method="POST", body=DISPATCH) == ["d1"]
    expect(ui, "/api/areas")
    pair = {"position1": {"lng": 0, "lat": 0}, "position2": {"lng": 3, "lat": 4}}
    assert expect(drone, "/api/v1/distanceTo", method="POST", body=pair) == 5.0
    baseline = expect(ui, "/api/v1/calcDeliveryPath", method="POST", body=DISPATCH)
    assert any(IntegratedSystemTests.flights(baseline))
    geo = expect(ui, "/api/v1/calcDeliveryPathAsGeoJson", method="POST", body=DISPATCH)
    assert geo["type"] == "LineString" and geo["coordinates"]
    created = expect(ui, "/api/areas", status=201, method="POST", body=ZONE)
    area_id = created["data"]["id"]
    try:
        expect(editor, f"/api/areas/{area_id}")
        blocked = expect(ui, "/api/v1/calcDeliveryPath", method="POST", body=DISPATCH)
        assert not any(IntegratedSystemTests.flights(blocked))
        moved = [{"lng": v["lng"] + 0.01, "lat": v["lat"]} for v in ZONE["vertices"]]
        expect(ui, f"/api/areas/{area_id}", method="PUT", body={"vertices": moved})
        assert expect(ui, "/api/v1/calcDeliveryPath", method="POST", body=DISPATCH) == baseline
        # Original ILP no-fly zone is still present while an editor area exists.
        original_target = [{**DISPATCH[0], "delivery": {"lng": -3.1875, "lat": 55.9445}}]
        assert not any(IntegratedSystemTests.flights(expect(ui, "/api/v1/calcDeliveryPath", method="POST", body=original_target)))
    finally:
        expect(ui, f"/api/areas/{area_id}", method="DELETE")
    expect(editor, f"/api/areas/{area_id}", status=404)
    assert expect(ui, "/api/v1/calcDeliveryPath", method="POST", body=DISPATCH) == baseline
    print("PASS: actual Docker backends and nginx UI proxy; fixture ILP; geometry/query/availability/GeoJSON and no-fly CRUD route effects")


if __name__ == "__main__":
    verify()
