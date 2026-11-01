"""Analytic calibration, independent of all production code and processes."""
from decimal import Decimal
from fractions import Fraction
import math
import unittest
from route_reference import (Rectangle, SAFE, UNSAFE, UNRESOLVED, classify,
                             contact_interval, observe_routes, number)


def coord(x, y):
    return {"lng": x, "lat": y}


def response(paths):
    return {"dronePaths": [{"droneId": drone, "deliveries": [
        {"deliveryId": did, "flightPath": [coord(*p) for p in points]}
        for did, points in deliveries]} for drone, deliveries in paths]}


class RectangleReferenceTests(unittest.TestCase):
    def setUp(self):
        self.rect = Rectangle("square", -1, -1, 1, 1)

    def test_analytic_crossing_interval_and_disjoint_control(self):
        self.assertEqual((Fraction(1, 4), Fraction(3, 4)),
                         contact_interval((-2, 0), (2, 0), (-1, -1, 1, 1)))
        self.assertEqual(UNSAFE, classify((-2, 0), (2, 0), self.rect)[0])
        self.assertEqual(SAFE, classify((-2, 2), (2, 2), self.rect)[0])

    def test_inclusive_contact_directions_and_zero_length(self):
        # Contact labels follow the closed square inequalities, not SUT output.
        cases = [((-2, 0), (2, 0)), ((0, -2), (0, 2)), ((2, 0), (-2, 0)),
                 ((-2, 1), (2, 1)), ((-2, 0), (0, 2)), ((0, 0), (2, 0)),
                 ((2, 0), (0, 0)), ((0, 0), (0, 0)), ((1, 1), (1, 1))]
        for a, b in cases:
            with self.subTest(a=a, b=b):
                self.assertEqual(UNSAFE, classify(a, b, self.rect)[0])
        for a, b in [((2, -2), (2, 2)), ((2, 2), (2, 2)), ((-2, -2), (-2, 2))]:
            with self.subTest(a=a, b=b):
                self.assertEqual(SAFE, classify(a, b, self.rect)[0])

    def test_thin_positive_area_crossing_with_both_endpoints_outside(self):
        thin = Rectangle("thin", 0, Fraction(-1, 16), Fraction(1, 65536), Fraction(1, 16))
        self.assertEqual(UNSAFE, classify((-1, 0), (1, 0), thin)[0])

    def test_adjacent_binary64_clearance_is_unresolved_not_safe(self):
        y = Decimal(str(math.nextafter(1.0, math.inf)))
        self.assertEqual(UNRESOLVED, classify((-2, y), (2, y), self.rect)[0])

    def test_rejects_invalid_and_nonrectangular_domain(self):
        for value in [float('nan'), float('inf'), True]:
            with self.assertRaises(ValueError):
                number(value)
        with self.assertRaises(ValueError):
            Rectangle("zero", 1, 0, 1, 1)
        with self.assertRaises(ValueError):
            Rectangle.from_area("triangle", {"vertices": [coord(0, 0), coord(1, 0),
                                                           coord(0, 1), coord(0, 0)]})

    def test_safe_structured_route_keeps_hover_and_return_observations(self):
        route = response([("a", [(7, [(-2, 2), (2, 2), (2, 2), (-2, 2)])])])
        report = observe_routes(route, [self.rect], {"a": coord(-2, 2)})
        self.assertEqual(SAFE, report['verdict'])
        self.assertEqual([1], report['entries'][0]['deliveries'][0]['hover_indices'])
        self.assertTrue(any(c['kind'] == 'remaining-depot-connection' for c in report['checks']))

    def test_unsafe_later_segment_delivery_entry_and_return_are_detected(self):
        safe = [(-2, 2), (2, 2), (-2, 2)]
        bad = [(-2, 2), (2, 2), (2, 0), (-2, 0), (-2, 2)]
        variants = [response([('a', [(1, bad)])]),
                    response([('a', [(1, safe), (2, bad)])]),
                    response([('a', [(1, safe)]), ('a', [(2, bad)])]),
                    response([('a', [(1, [(-2, 2), (2, 2), (2, 0), (-2, 2)])])])]
        for index, route in enumerate(variants):
            with self.subTest(later_fragment=index):
                report = observe_routes(route, [self.rect], {'a': coord(-2, 2)})
                self.assertEqual(UNSAFE, report['verdict'])
                self.assertTrue(any(c['verdict'] == UNSAFE for c in report['checks']))

    def test_separate_entries_are_not_concatenated_and_empty_is_not_success(self):
        route = response([('a', [(1, [(-2, 2), (-2, 2)])]),
                          ('b', [(2, [(2, -2), (2, -2)])])])
        self.assertEqual(SAFE, observe_routes(route, [self.rect],
                         {'a': coord(-2, 2), 'b': coord(2, -2)})['verdict'])
        self.assertEqual(UNRESOLVED, observe_routes({'dronePaths': []}, [], {})['verdict'])

    def test_strict_depot_threshold_and_remaining_connection(self):
        depot = coord(0, 0)
        for x, expected in [('0.00014', SAFE), ('0.00015', UNSAFE)]:
            route = response([('a', [(1, [(0, 0), (Decimal(x), 0)])])])
            report = observe_routes(route, [], {'a': depot})
            self.assertEqual(expected, report['verdict'])
            self.assertTrue(any(c['kind'] == 'returned-segment' for c in report['checks']))
        # The last point is close, but its unreturned connection crosses a zone.
        thin = Rectangle('depot-connector', '0.00005', '-0.00001', '0.00006', '0.00001')
        route = response([('a', [(1, [(0, 0), (0, Decimal('0.0002')),
                                     (Decimal('0.00014'), Decimal('0.0002')),
                                     (Decimal('0.00014'), 0)])])])
        report = observe_routes(route, [thin], {'a': depot})
        self.assertTrue(any(c['kind'] == 'remaining-depot-connection' and
                            c['verdict'] == UNSAFE for c in report['checks']))


if __name__ == '__main__':
    unittest.main()
