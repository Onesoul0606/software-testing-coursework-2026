"""OR-03: exact decimal-wire geometry for closed axis-aligned rectangles only.

No production helpers or producer-filtered areas are used. Fractions remove
arithmetic rounding in interval clipping. A clear nominal result is withheld
when an adjacent-binary64 sensitivity envelope can touch the rectangle. This
is a disclosed sensitivity guard, not a universal producer-error bound, an
epsilon or a physical safety margin. JSON floats should be parsed as Decimal.
"""
from dataclasses import dataclass
from decimal import Decimal
from fractions import Fraction
import math

SAFE, UNSAFE, UNRESOLVED = "SAFE", "UNSAFE", "UNRESOLVED"


def number(value):
    if isinstance(value, bool):
        raise ValueError("Boolean is not a coordinate")
    if isinstance(value, Fraction):
        return value
    value = Decimal(str(value))
    if not value.is_finite():
        raise ValueError("Coordinate must be finite")
    return Fraction(value)


def point(value):
    return number(value["lng"]), number(value["lat"])


def wire(p):
    return {"lng": str(p[0]), "lat": str(p[1])}


def rounding_radius(x):
    """Conservatively enclose the adjacent binary64 values around x."""
    f = float(x)
    if not math.isfinite(f):
        raise ValueError("Outside the finite binary64 observation domain")
    neighbours = (math.nextafter(f, -math.inf), math.nextafter(f, math.inf))
    if not all(math.isfinite(n) for n in neighbours):
        raise ValueError("Unbounded binary64 sensitivity envelope")
    return max(abs(x - Fraction.from_float(n)) for n in neighbours)


@dataclass(frozen=True)
class Rectangle:
    label: str
    left: Fraction
    bottom: Fraction
    right: Fraction
    top: Fraction

    def __post_init__(self):
        for key in ("left", "bottom", "right", "top"):
            object.__setattr__(self, key, number(getattr(self, key)))
        if not (-180 <= self.left < self.right <= 180 and
                -90 <= self.bottom < self.top <= 90):
            raise ValueError("Expected positive-area bounded rectangle")

    @classmethod
    def from_area(cls, label, area):
        vertices = [point(v) for v in area["vertices"]]
        if len(vertices) != 5 or vertices[0] != vertices[-1]:
            raise ValueError("Reference requires exactly four closed corners")
        xs, ys = {v[0] for v in vertices}, {v[1] for v in vertices}
        if len(xs) != 2 or len(ys) != 2 or len(set(vertices[:-1])) != 4:
            raise ValueError("General polygons are outside this reference")
        for a, b in zip(vertices, vertices[1:]):
            if (a[0] == b[0]) == (a[1] == b[1]):
                raise ValueError("Edges must be horizontal or vertical")
        return cls(label, min(xs), min(ys), max(xs), max(ys))


def contact_interval(a, b, bounds):
    """Clip p(t)=a+t(b-a) on each axis; closed intervals include contact."""
    a, b, bounds = (tuple(map(number, values)) for values in (a, b, bounds))
    lo, hi = Fraction(0), Fraction(1)
    for start, end, lower, upper in zip(a, b, bounds[:2], bounds[2:]):
        delta = end - start
        if delta == 0:
            if not lower <= start <= upper:
                return None
        else:
            enter, leave = sorted(((lower - start) / delta, (upper - start) / delta))
            lo, hi = max(lo, enter), min(hi, leave)
            if lo > hi:
                return None
    return lo, hi


def classify(a, b, rect):
    a, b = tuple(map(number, a)), tuple(map(number, b))
    bounds = (rect.left, rect.bottom, rect.right, rect.top)
    hit = contact_interval(a, b, bounds)
    if hit is not None:
        return UNSAFE, "closed contact interval [" + ", ".join(map(str, hit)) + "]"
    # Any endpoint perturbation within this envelope moves an interpolated
    # segment by at most the maximum endpoint perturbation on each axis.
    dx = max(rounding_radius(a[0]), rounding_radius(b[0]))
    dy = max(rounding_radius(a[1]), rounding_radius(b[1]))
    expanded = (rect.left - rounding_radius(rect.left) - dx,
                rect.bottom - rounding_radius(rect.bottom) - dy,
                rect.right + rounding_radius(rect.right) + dx,
                rect.top + rounding_radius(rect.top) + dy)
    if contact_interval(a, b, expanded) is not None:
        return UNRESOLVED, "nominally clear; adjacent-binary64 envelope can contact"
    return SAFE, "disjoint closed intervals, including sensitivity guard"


def expected_rectangles(originals, accepted_editor):
    """Use controlled inputs/accepted-state values, never the provider result."""
    result = []
    for source, areas in (("ILP", originals), ("EDITOR", accepted_editor.values())):
        for index, area in enumerate(areas):
            if area["limits"] == {"lower": 0, "upper": -1}:
                result.append(Rectangle.from_area(f"{source}:{index}:{area['id']}", area))
    return result


def observe_routes(response, rectangles, depots):
    """Preserve response entries; never fabricate continuity between entries.

    SAFE requires a positive route and all recorded checks SAFE. UNRESOLVED is
    never accepted. Entry indices are observation keys, not public trip IDs.
    The raw wire response is retained separately by the HTTP driver.
    """
    checks, entries = [], []
    nonempty = 0

    def segments(a, b, context):
        if not rectangles:
            checks.append(dict(context, start=wire(a), end=wire(b), restriction=None,
                               verdict=SAFE, reason="independently known empty no-fly set"))
        for rect in rectangles:
            verdict, reason = classify(a, b, rect)
            checks.append(dict(context, start=wire(a), end=wire(b),
                               restriction=rect.label, verdict=verdict, reason=reason))

    for ei, entry in enumerate(response["dronePaths"]):
        drone = entry["droneId"]
        depot = point(depots[drone])
        previous, last_context = depot, None
        observed = {"entry_index": ei, "drone_id": drone, "deliveries": []}
        entries.append(observed)
        for di, delivery in enumerate(entry["deliveries"]):
            points = [point(p) for p in delivery["flightPath"]]
            context = {"entry_index": ei, "drone_id": drone,
                       "delivery_index": di, "delivery_id": delivery["deliveryId"]}
            observed["deliveries"].append(dict(context, points=[wire(p) for p in points],
                                               hover_indices=[i for i in range(len(points)-1)
                                                              if points[i] == points[i+1]]))
            if not points:
                continue
            nonempty += 1
            for pi, p in enumerate(points):
                segments(p, p, dict(context, kind="waypoint", point_index=pi))
            segments(previous, points[0], dict(context, kind="departure-or-join", segment_index=-1))
            if previous != points[0]:
                checks.append(dict(context, kind="continuity", verdict=UNRESOLVED,
                                   reason="response fragments do not share an endpoint"))
            for si, (a, b) in enumerate(zip(points, points[1:])):
                segments(a, b, dict(context, kind="returned-segment", segment_index=si))
            previous, last_context = points[-1], context
        if last_context is not None:
            d2 = sum((a-b)**2 for a, b in zip(previous, depot))
            threshold2 = Fraction(3, 20000)**2
            verdict = SAFE if d2 < threshold2 else UNSAFE
            if verdict == SAFE:
                upper2 = sum((abs(a-b) + rounding_radius(a) + rounding_radius(b))**2
                             for a, b in zip(previous, depot))
                if upper2 >= threshold2:
                    verdict = UNRESOLVED
            checks.append(dict(last_context, kind="strict-depot-closeness", verdict=verdict,
                               distance_squared=str(d2), threshold_squared=str(threshold2)))
            segments(previous, depot, dict(last_context, kind="remaining-depot-connection", segment_index=-1))
    if not nonempty:
        checks.append({"kind": "positive-route-control", "verdict": UNRESOLVED,
                       "reason": "no nonempty delivery observed; safety cannot pass vacuously"})
    verdicts = [x["verdict"] for x in checks]
    verdict = UNSAFE if UNSAFE in verdicts else UNRESOLVED if UNRESOLVED in verdicts else SAFE
    return {"verdict": verdict, "observed_entries": len(entries),
            "nonempty_deliveries": nonempty, "entries": entries, "checks": checks}
