package ilp.ilp_submission_2.controller;

import ilp.ilp_submission_2.dto.DeliveryPathResponse;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.dto.QueryAttribute;
import ilp.ilp_submission_2.model.Drone;
import ilp.ilp_submission_2.service.DroneAvailabilityService;
import ilp.ilp_submission_2.service.DroneQueryService;
import ilp.ilp_submission_2.service.GeoJsonService;
import ilp.ilp_submission_2.service.PathPlanningService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class DroneController {

    private final DroneQueryService droneQueryService;
    private final DroneAvailabilityService droneAvailabilityService;
    private final PathPlanningService pathPlanningService;
    private final GeoJsonService geoJsonService;

    public DroneController(DroneQueryService droneQueryService,
                           DroneAvailabilityService droneAvailabilityService,
                           PathPlanningService pathPlanningService,
                           GeoJsonService geoJsonService) {
        this.droneQueryService = droneQueryService;
        this.droneAvailabilityService = droneAvailabilityService;
        this.pathPlanningService = pathPlanningService;
        this.geoJsonService = geoJsonService;
    }

    /**
     * Endpoint: GET /api/v1/dronesWithCooling/{state}
     * Returns array of drone IDs.
     * State accepts case-insensitive "true" or "false"; other strings are invalid.
     */
    @GetMapping("/dronesWithCooling/{state}")
    public List<String> dronesWithCooling(@PathVariable String state) {
        if (!state.equalsIgnoreCase("true") && !state.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("State must be 'true' or 'false'");
        }
        boolean boolState = Boolean.parseBoolean(state);
        return droneQueryService.findDronesWithCooling(boolState);
    }

    /**
     * Endpoint: GET /api/v1/droneDetails/{id}
     * Returns the full JSON object for a drone. Returns 404 if not found.
     */
    @GetMapping("/droneDetails/{id}")
    public ResponseEntity<Drone> droneDetails(@PathVariable String id) {
        Optional<Drone> drone = droneQueryService.findDroneById(id);
        if (drone.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(drone.get());
    }

    /**
     * Endpoint: GET /api/v1/queryAsPath/{attributeName}/{attributeValue}
     * Queries drones by a single attribute with equals comparison.
     */
    @GetMapping("/queryAsPath/{attributeName}/{attributeValue}")
    public List<String> queryAsPath(
            @PathVariable String attributeName,
            @PathVariable String attributeValue) {
        return droneQueryService.queryByAttribute(attributeName, attributeValue);
    }

    /**
     * Endpoint: POST /api/v1/query
     * Queries drones by multiple attributes. All conditions are joined with AND.
     */
    @PostMapping("/query")
    public List<String> query(@RequestBody List<QueryAttribute> queries) {
        if (queries == null || queries.isEmpty()) {
            List<Drone> allDrones = droneQueryService.getAllDrones();
            List<String> result = new ArrayList<>();
            for (Drone drone : allDrones) {
                result.add(drone.getId());
            }
            return result;
        }
        return droneQueryService.queryByMultipleAttributes(queries);
    }

    /**
     * Endpoint: POST /api/v1/queryAvailableDrones
     * Finds drones that can fulfill all dispatch records.
     */
    @PostMapping("/queryAvailableDrones")
    public List<String> queryAvailableDrones(@RequestBody List<MedDispatchRec> records) {
        if (records == null || records.isEmpty()) {
            return List.of();
        }
        for (MedDispatchRec record : records) {
            if (record.getId() == null) {
                throw new IllegalArgumentException("Id is required");
            }
            if (record.getRequirements() == null) {
                throw new IllegalArgumentException("Requirements are required");
            }
            if (record.getRequirements().getCapacity() == null) {
                throw new IllegalArgumentException("Capacity is required");
            }
            record.getRequirements().validate();
        }
        return droneAvailabilityService.findAvailableDrones(records);
    }

    /**
     * Endpoint: POST /api/v1/calcDeliveryPath
     * Calculates delivery paths for all given dispatches.
     */
    @PostMapping("/calcDeliveryPath")
    public DeliveryPathResponse calcDeliveryPath(@RequestBody List<MedDispatchRec> dispatches) {
        if (dispatches == null || dispatches.isEmpty()) {
            return new DeliveryPathResponse(0.0, 0, List.of());
        }
        for (MedDispatchRec dispatch : dispatches) {
            if (dispatch.getRequirements() != null) {
                dispatch.getRequirements().validate();
            }
            if (dispatch.getDelivery() == null || 
                dispatch.getDelivery().getLng() == null || 
                dispatch.getDelivery().getLat() == null) {
                throw new IllegalArgumentException("Delivery coordinates are required");
            }
        }
        return pathPlanningService.planDeliveryPath(dispatches);
    }

    /**
     * Endpoint: POST /api/v1/calcDeliveryPathAsGeoJson
     * Returns delivery path as GeoJSON LineString.
     */
    @PostMapping("/calcDeliveryPathAsGeoJson")
    public Map<String, Object> calcDeliveryPathAsGeoJson(@RequestBody List<MedDispatchRec> dispatches) {
        if (dispatches == null || dispatches.isEmpty()) {
            return Map.of("type", "LineString", "coordinates", List.of());
        }
        for (MedDispatchRec dispatch : dispatches) {
            if (dispatch.getRequirements() != null) {
                dispatch.getRequirements().validate();
            }
            if (dispatch.getDelivery() == null || 
                dispatch.getDelivery().getLng() == null || 
                dispatch.getDelivery().getLat() == null) {
                throw new IllegalArgumentException("Delivery coordinates are required");
            }
        }
        DeliveryPathResponse pathResponse = pathPlanningService.planDeliveryPath(dispatches);
        return geoJsonService.convertToGeoJson(pathResponse);
    }
}