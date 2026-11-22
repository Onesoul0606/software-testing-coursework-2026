package ilp.ilp_submission_3;

import ilp.ilp_submission_3.model.LngLat;
import ilp.ilp_submission_3.service.ValidationService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * R1 polygon validity cases that the first tests left out (added 22 November 2026).
 * Each case was chosen after mutation testing showed that no existing test distinguished it.
 */
class PolygonValidityTests {
    private final ValidationService validation = new ValidationService();

    private static List<LngLat> ring(double... lngLat) {
        List<LngLat> vertices = new ArrayList<>();
        for (int i = 0; i < lngLat.length; i += 2) vertices.add(new LngLat(lngLat[i], lngLat[i + 1]));
        return vertices;
    }

    @Test void acceptsSimpleRingsWithMoreThanThreeVertices() {
        // Every earlier valid polygon was a triangle, so non-adjacent edges were never compared.
        assertTrue(validation.areValidVertices(ring(10, 10, 14, 10, 14, 13, 10, 13)), "rectangle");
        assertTrue(validation.areValidVertices(ring(10, 10, 14, 10, 14, 13, 10, 13, 10, 10)), "closed rectangle");
        assertTrue(validation.areValidVertices(ring(-3, 50, 1, 50, 1, 54, -1, 51, -3, 54)), "concave pentagon");
        assertTrue(validation.areValidVertices(ring(0, 0, 4, 1, 5, 5, 1, 4)), "skewed quadrilateral");
    }

    @Test void rejectsCollinearVerticesAwayFromTheOrigin() {
        // The earlier collinear case started at (0,0), where a wrong area formula still gives zero.
        assertFalse(validation.areValidVertices(ring(10, 10, 11, 11, 12, 12)));
        assertFalse(validation.areValidVertices(ring(5, 7, 6, 7, 9, 7)));
        assertFalse(validation.areValidVertices(ring(-3, 2, -3, 5, -3, 9)));
    }

    @Test void rejectsARepeatedVertexThatIsNotTheClosingVertex() {
        assertFalse(validation.areValidVertices(ring(0, 0, 0, 0, 2, 0, 0, 2)), "adjacent repeat");
        assertFalse(validation.areValidVertices(ring(0, 0, 2, 0, 0, 0, 0, 2)), "repeat after one vertex");
    }

    @Test void rejectsRingsThatCrossThemselvesInEitherOrientation() {
        assertFalse(validation.areValidVertices(ring(0, 0, 2, 2, 2, 0, 0, 2)), "bow tie");
        assertFalse(validation.areValidVertices(ring(0, 2, 2, 0, 2, 2, 0, 0)), "mirrored bow tie");
        assertFalse(validation.areValidVertices(ring(0, 0, 4, 0, 4, 4, 2, -1, 0, 4)), "one edge crosses another once");
    }

    @Test void rejectsRingsThatTouchThemselves() {
        // A vertex on a non-adjacent edge: the ring is not simple although no two edges properly cross.
        assertFalse(validation.areValidVertices(ring(0, 0, 4, 0, 4, 4, 2, 0, 0, 4)), "vertex on the first edge");
        assertFalse(validation.areValidVertices(ring(0, 0, 4, 0, 4, 4, 0, 4, 4, 2)), "vertex on a later edge");
    }
}
