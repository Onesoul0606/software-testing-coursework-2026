package ilp.ilp_submission_3.service;

import ilp.ilp_submission_3.model.LngLat;
import ilp.ilp_submission_3.model.AltitudeLimits;
import ilp.ilp_submission_3.model.AreaType;
import org.springframework.stereotype.Service;

import java.util.List;

// Service for validating area coordinates
@Service
public class ValidationService {
    
    public boolean isValidCoordinate(LngLat coord) {
        return coord != null && coord.getLng() != null && coord.getLat() != null
            && Double.isFinite(coord.getLng()) && Double.isFinite(coord.getLat())
            && coord.getLng() >= -180 && coord.getLng() <= 180
            && coord.getLat() >= -90 && coord.getLat() <= 90;
    }
    
    public boolean areValidVertices(List<LngLat> vertices) {
        if (vertices == null || vertices.size() < 3) {
            return false;
        }
        
        for (LngLat vertex : vertices) {
            if (!isValidCoordinate(vertex)) {
                return false;
            }
        }
        int count = isPolygonClosed(vertices) ? vertices.size() - 1 : vertices.size();
        if (count < 3) return false;
        java.util.Set<String> unique = new java.util.HashSet<>();
        double twiceArea = 0;
        LngLat origin = vertices.get(0);
        for (int i = 0; i < count; i++) {
            LngLat a = vertices.get(i), b = vertices.get((i + 1) % count);
            if (!unique.add(a.getLng() + "," + a.getLat())) return false;
            twiceArea += (a.getLng() - origin.getLng()) * (b.getLat() - origin.getLat())
                - (b.getLng() - origin.getLng()) * (a.getLat() - origin.getLat());
            for (int j = i + 2; j < count; j++) {
                if (i == 0 && j == count - 1) continue;
                if (intersects(a, b, vertices.get(j), vertices.get((j + 1) % count))) return false;
            }
        }
        return Math.abs(twiceArea) > 1e-18;
    }
    
    public boolean isPolygonClosed(List<LngLat> vertices) {
        if (vertices == null || vertices.size() < 3) {
            return false;
        }
        
        LngLat first = vertices.get(0);
        LngLat last = vertices.get(vertices.size() - 1);
        
        return first != null && last != null && first.getLng() != null && first.getLat() != null
            && first.getLng().equals(last.getLng()) && first.getLat().equals(last.getLat());
    }
    
    public List<LngLat> ensurePolygonClosed(List<LngLat> vertices) {
        if (!areValidVertices(vertices)) throw new IllegalArgumentException("Invalid polygon vertices");
        if (isPolygonClosed(vertices)) {
            return vertices;
        }
        
        List<LngLat> closed = new java.util.ArrayList<>(vertices);
        LngLat first = vertices.get(0);
        closed.add(new LngLat(first.getLng(), first.getLat()));
        return closed;
    }

    public void validateArea(String name, String type, AltitudeLimits limits, List<LngLat> vertices) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Area name is required");
        AreaType areaType = AreaType.fromValue(type);
        if (limits == null || limits.getLower() == null || limits.getUpper() == null)
            throw new IllegalArgumentException("Altitude limits are required");
        if (areaType == AreaType.NO_FLY) {
            if (limits.getLower() != 0 || limits.getUpper() != -1)
                throw new IllegalArgumentException("No-fly limits must be lower=0, upper=-1");
        } else if (limits.getLower() < 0 || limits.getUpper() <= limits.getLower()) {
            throw new IllegalArgumentException("Restricted limits require 0 <= lower < upper");
        }
        if (!areValidVertices(vertices)) throw new IllegalArgumentException("Invalid polygon vertices");
    }

    private static double cross(LngLat a, LngLat b, LngLat c) {
        return (b.getLng() - a.getLng()) * (c.getLat() - a.getLat())
            - (b.getLat() - a.getLat()) * (c.getLng() - a.getLng());
    }
    private static boolean onSegment(LngLat a, LngLat b, LngLat p) {
        return p.getLng() >= Math.min(a.getLng(), b.getLng()) && p.getLng() <= Math.max(a.getLng(), b.getLng())
            && p.getLat() >= Math.min(a.getLat(), b.getLat()) && p.getLat() <= Math.max(a.getLat(), b.getLat());
    }
    private static boolean intersects(LngLat a, LngLat b, LngLat c, LngLat d) {
        double x = cross(a,b,c), y = cross(a,b,d), z = cross(c,d,a), w = cross(c,d,b);
        return (((x > 0 && y < 0) || (x < 0 && y > 0)) && ((z > 0 && w < 0) || (z < 0 && w > 0)))
            || (Math.abs(x) <= 1e-18 && onSegment(a,b,c)) || (Math.abs(y) <= 1e-18 && onSegment(a,b,d))
            || (Math.abs(z) <= 1e-18 && onSegment(c,d,a)) || (Math.abs(w) <= 1e-18 && onSegment(c,d,b));
    }
}

