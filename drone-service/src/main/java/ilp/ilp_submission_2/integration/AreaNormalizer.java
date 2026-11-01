package ilp.ilp_submission_2.integration;

import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.RestrictedArea;
import java.util.*;

/** Validates and copies source data before the original planner consumes it. */
public final class AreaNormalizer {
    private AreaNormalizer() {}

    public static RestrictedArea normalize(RestrictedArea area) {
        if (area == null || area.getLimits() == null) throw invalid();
        var limits = area.getLimits();
        Integer lower = limits.getLower(), upper = limits.getUpper();
        if (lower == null || upper == null || lower < 0 ||
                !(upper > lower || upper == -1)) throw invalid();
        if (area.getVertices() == null) throw invalid();
        List<LngLat> vertices = new ArrayList<>();
        for (LngLat v : area.getVertices()) {
            if (v == null || v.getLng() == null || v.getLat() == null ||
                    !Double.isFinite(v.getLng()) || !Double.isFinite(v.getLat()) ||
                    Math.abs(v.getLng()) > 180 || Math.abs(v.getLat()) > 90) throw invalid();
            vertices.add(new LngLat(v.getLng() == 0 ? 0.0 : v.getLng(), v.getLat() == 0 ? 0.0 : v.getLat()));
        }
        if (vertices.size() > 1 && same(vertices.getFirst(), vertices.getLast())) vertices.removeLast();
        if (vertices.size() < 3) throw invalid();
        Set<String> unique = new HashSet<>();
        double twiceArea = 0;
        LngLat origin = vertices.getFirst();
        for (int i = 0; i < vertices.size(); i++) {
            LngLat a = vertices.get(i), b = vertices.get((i + 1) % vertices.size());
            if (!unique.add(pointKey(a))) throw invalid();
            twiceArea += (a.getLng() - origin.getLng()) * (b.getLat() - origin.getLat())
                    - (b.getLng() - origin.getLng()) * (a.getLat() - origin.getLat());
            for (int j = i + 2; j < vertices.size(); j++) {
                if (i == 0 && j == vertices.size() - 1) continue;
                if (segmentsIntersect(a, b, vertices.get(j), vertices.get((j + 1) % vertices.size()))) throw invalid();
            }
        }
        if (Math.abs(twiceArea) <= 1e-18) throw invalid();
        vertices.add(new LngLat(origin.getLng(), origin.getLat()));
        return new RestrictedArea(area.getId(), area.getName(),
                new RestrictedArea.AltitudeLimits(lower, upper), vertices);
    }

    /** Exact coordinate identity, independent of starting vertex and winding. */
    public static String key(RestrictedArea area) {
        List<LngLat> v = area.getVertices().subList(0, area.getVertices().size() - 1);
        List<String> candidates = new ArrayList<>();
        for (int start = 0; start < v.size(); start++) {
            for (int direction : new int[]{1, -1}) {
                StringJoiner ring = new StringJoiner(";");
                for (int i = 0; i < v.size(); i++) ring.add(pointKey(v.get(Math.floorMod(start + direction * i, v.size()))));
                candidates.add(ring.toString());
            }
        }
        return area.getLimits().getLower() + ":" + area.getLimits().getUpper() + ":" + Collections.min(candidates);
    }

    public static boolean segmentsIntersect(LngLat a, LngLat b, LngLat c, LngLat d) {
        double abC = cross(a, b, c), abD = cross(a, b, d), cdA = cross(c, d, a), cdB = cross(c, d, b);
        if (((abC > 0 && abD < 0) || (abC < 0 && abD > 0)) &&
                ((cdA > 0 && cdB < 0) || (cdA < 0 && cdB > 0))) return true;
        return (Math.abs(abC) <= 1e-18 && within(a, b, c)) ||
                (Math.abs(abD) <= 1e-18 && within(a, b, d)) ||
                (Math.abs(cdA) <= 1e-18 && within(c, d, a)) ||
                (Math.abs(cdB) <= 1e-18 && within(c, d, b));
    }
    private static double cross(LngLat a, LngLat b, LngLat c) {
        return (b.getLng() - a.getLng()) * (c.getLat() - a.getLat()) -
                (b.getLat() - a.getLat()) * (c.getLng() - a.getLng());
    }
    private static boolean within(LngLat a, LngLat b, LngLat p) {
        return p.getLng() >= Math.min(a.getLng(), b.getLng()) && p.getLng() <= Math.max(a.getLng(), b.getLng()) &&
                p.getLat() >= Math.min(a.getLat(), b.getLat()) && p.getLat() <= Math.max(a.getLat(), b.getLat());
    }
    private static boolean same(LngLat a, LngLat b) { return pointKey(a).equals(pointKey(b)); }
    private static String pointKey(LngLat p) { return p.getLng() + "," + p.getLat(); }
    private static AreaSourceException invalid() { return new AreaSourceException("Invalid restricted-area source data"); }
}
