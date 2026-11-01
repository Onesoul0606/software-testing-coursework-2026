package ilp.ilp_submission_2.controller;

import ilp.ilp_submission_2.dto.DistanceRequest;
import ilp.ilp_submission_2.dto.IsCloseToRequest;
import ilp.ilp_submission_2.dto.IsInRegionRequest;
import ilp.ilp_submission_2.dto.NextPositionRequest;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.service.GeometryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Geometry endpoints return unwrapped values; invalid inputs use empty HTTP 400 responses.
 */
@RestController
@RequestMapping("/api/v1")
public class ApiController {

    private final GeometryService geometryService;

    public ApiController(GeometryService geometryService) {
        this.geometryService = geometryService;
    }

    /**
     * Endpoint: GET /api/v1/uid
     * Returns the student UID as plain text.
     */
    @GetMapping(value = "/uid", produces = "text/plain")
    public String uid() {
        return "s2527060";
    }

    /**
     * Endpoint: POST /api/v1/distanceTo
     * Returns a plain JSON number (double).
     */
    @PostMapping("/distanceTo")
    public double distanceTo(@Valid @RequestBody DistanceRequest req) {
        return geometryService.distance(req);
    }

    /**
     * Endpoint: POST /api/v1/isCloseTo
     * Returns a plain JSON boolean.
     */
    @PostMapping("/isCloseTo")
    public boolean isCloseTo(@Valid @RequestBody IsCloseToRequest req) {
        return geometryService.isClose(req);
    }

    /**
     * Endpoint: POST /api/v1/nextPosition
     * Returns a JSON object with lng/lat.
     */
    @PostMapping("/nextPosition")
    public LngLat nextPosition(@Valid @RequestBody NextPositionRequest req) {
        return geometryService.nextPosition(req);
    }

    /**
     * Endpoint: POST /api/v1/isInRegion
     * Returns a plain JSON boolean.
     */
    @PostMapping("/isInRegion")
    public boolean isInRegion(@Valid @RequestBody IsInRegionRequest req) {
        return geometryService.isInRegion(req);
    }
}
