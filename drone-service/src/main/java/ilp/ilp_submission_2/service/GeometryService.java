package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.dto.*;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.Region;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeometryService {

    public double distanceEuclidean(LngLat a, LngLat b) {
        double dx = b.getLng() - a.getLng();
        double dy = b.getLat() - a.getLat();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public double distance(DistanceRequest req) {
        if (!validLngLat(req.getPosition1()) || !validLngLat(req.getPosition2())) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
        return distanceEuclidean(req.getPosition1(), req.getPosition2());
    }

    public boolean isClose(IsCloseToRequest req) {
        if (!validLngLat(req.getPosition1()) || !validLngLat(req.getPosition2())) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
        return distanceEuclidean(req.getPosition1(), req.getPosition2()) < 0.00015;
    }

    public LngLat nextPosition(NextPositionRequest req) {
        if (!validLngLat(req.getStart()) || req.getAngle() == null) {
            throw new IllegalArgumentException("Invalid input");
        }

        double angle = req.getAngle();
        if (angle < -360.0 || angle > 360.0) {
            throw new IllegalArgumentException("Invalid angle");
        }

        final double STEP = 0.00015;

        double a = ((angle % 360) + 360) % 360;
        double snapped = Math.round(a / 22.5) * 22.5;
        double rad = Math.toRadians(snapped);
        double dx = STEP * Math.cos(rad);
        double dy = STEP * Math.sin(rad);

        LngLat s = req.getStart();
        return new LngLat(s.getLng() + dx, s.getLat() + dy);
    }


    public boolean isInRegion(IsInRegionRequest req) {
        LngLat p = req.getPosition();
        Region region = req.getRegion();
        if (!validLngLat(p) || region == null || region.getVertices() == null) {
            throw new IllegalArgumentException("Invalid input");
        }
        List<LngLat> v = region.getVertices();
        if (v.size() < 4) {
            throw new IllegalArgumentException("Region not closed or too few vertices");
        }

        for (LngLat vertex : v) {
            if (!validLngLat(vertex)) {
                throw new IllegalArgumentException("Invalid coordinates");
            }
        }

        LngLat first = v.get(0);
        LngLat last  = v.get(v.size() - 1);
        if (!samePoint(first, last)) {
            throw new IllegalArgumentException("Open region (not closed by vertices)");
        }
        return pointInPolygonInclusive(p, v);
    }

    private boolean validLngLat(LngLat p) {
        if (p == null || p.getLng() == null || p.getLat() == null) {
            return false;
        }
        double lng = p.getLng();
        double lat = p.getLat();
        return lng >= -180.0 && lng <= 180.0 && lat >= -90.0 && lat <= 90.0;
    }

    private boolean samePoint(LngLat a, LngLat b) {
        return a != null && b != null &&
                Double.compare(a.getLng(), b.getLng()) == 0 &&
                Double.compare(a.getLat(), b.getLat()) == 0;
    }

    private boolean pointInPolygonInclusive(LngLat p, List<LngLat> poly) {
        if (onBoundary(p, poly)) return true;

        boolean inside = false;
        for (int i = 0, j = poly.size() - 1; i < poly.size(); j = i++) {
            double xi = poly.get(i).getLng(), yi = poly.get(i).getLat();
            double xj = poly.get(j).getLng(), yj = poly.get(j).getLat();

            boolean crosses = ((yi > p.getLat()) != (yj > p.getLat())) && (p.getLng() < (xj - xi) * (p.getLat() - yi) / (yj - yi) + xi);

            if (crosses) inside = !inside;
        }
        return inside;
    }

    private boolean onBoundary(LngLat p, List<LngLat> poly) {
        for (int i = 1; i < poly.size(); i++) {
            if (pointOnSegment(p, poly.get(i - 1), poly.get(i))) return true;
        }
        return false;
    }

    private boolean pointOnSegment(LngLat p, LngLat a, LngLat b) {
        double cross = (p.getLat() - a.getLat()) * (b.getLng() - a.getLng()) - (p.getLng() - a.getLng()) * (b.getLat() - a.getLat());
        if (Math.abs(cross) > 1e-12) return false;

        double dot = (p.getLng() - a.getLng()) * (b.getLng() - a.getLng()) + (p.getLat() - a.getLat()) * (b.getLat() - a.getLat());
        if (dot < 0) return false;

        double len2 = (b.getLng() - a.getLng()) * (b.getLng() - a.getLng()) + (b.getLat() - a.getLat()) * (b.getLat() - a.getLat());
        return dot <= len2 + 1e-15;
    }
}
