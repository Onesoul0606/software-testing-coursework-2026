package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.integration.RestrictedAreaProvider;
import ilp.ilp_submission_2.integration.AreaNormalizer;
import ilp.ilp_submission_2.dto.DeliveryPathResponse;
import ilp.ilp_submission_2.dto.IsInRegionRequest;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.model.*;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Assigns deliveries and constructs bounded 2D routes.
 */
@Service
public class PathPlanningService {

    private final IlpRestClient ilpClient;
    private final GeometryService geometryService;
    private final RestrictedAreaProvider restrictedAreaProvider;

    private static final double MOVE_DISTANCE = 0.00015;
    private static final double CLOSE_THRESHOLD = 0.00015;

    private static final double[] VALID_ANGLES = {
            0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5,
            180, 202.5, 225, 247.5, 270, 292.5, 315, 337.5
    };

    public PathPlanningService(IlpRestClient ilpClient,
                               GeometryService geometryService,
                               RestrictedAreaProvider restrictedAreaProvider) {
        this.ilpClient = ilpClient;
        this.geometryService = geometryService;
        this.restrictedAreaProvider = restrictedAreaProvider;
    }

    public DeliveryPathResponse planDeliveryPath(List<MedDispatchRec> dispatches) {
        List<Drone> allDrones = ilpClient.getDrones();
        List<ServicePoint> servicePoints = ilpClient.getServicePoints();
        List<RestrictedArea> restrictedAreas = restrictedAreaProvider.getRestrictedAreas();
        List<DroneForServicePoint> droneSchedules = ilpClient.getDronesForServicePoints();

        Map<Integer, List<Drone>> servicePointDrones = buildServicePointDroneMap(
                servicePoints, allDrones, droneSchedules
        );

        List<DroneAssignment> assignments = assignDispatchesToDrones(
                dispatches, servicePointDrones, servicePoints, droneSchedules
        );

        double totalCost = 0;
        int totalMoves = 0;
        List<DeliveryPathResponse.DronePath> dronePaths = new ArrayList<>();

        for (DroneAssignment assignment : assignments) {
            DeliveryPathResponse.DronePath dronePath = calculateDronePath(
                    assignment, restrictedAreas
            );
            dronePaths.add(dronePath);

            Drone drone = assignment.drone;
            int moves = countTotalMoves(dronePath);
            
            boolean allPathsEmpty = dronePath.getDeliveries().stream()
                    .allMatch(delivery -> delivery.getFlightPath().isEmpty());
            
            if (allPathsEmpty) {
                continue;
            }
            
            double cost = drone.getCapability().getCostInitial() +
                    drone.getCapability().getCostFinal() +
                    (moves * drone.getCapability().getCostPerMove());

            if (!meetsMaxCostProRata(assignment.dispatches, cost)) {
                continue;
            }

            totalCost += cost;
            totalMoves += moves;
        }

        return new DeliveryPathResponse(totalCost, totalMoves, dronePaths);
    }

    private Map<Integer, List<Drone>> buildServicePointDroneMap(
            List<ServicePoint> servicePoints,
            List<Drone> allDrones,
            List<DroneForServicePoint> schedules) {

        Map<Integer, List<Drone>> map = new HashMap<>();

        for (ServicePoint sp : servicePoints) {
            map.put(sp.getId(), new ArrayList<>());
        }

        for (DroneForServicePoint schedule : schedules) {
            Integer spId = schedule.getServicePointId();
            List<Drone> availableDrones = map.getOrDefault(spId, new ArrayList<>());

            if (schedule.getDrones() != null) {
                for (DroneForServicePoint.DroneAvailability droneAvail : schedule.getDrones()) {
                    String droneId = droneAvail.getId();
                    for (Drone d : allDrones) {
                        if (d.getId() != null && d.getId().equals(droneId)) {
                            availableDrones.add(d);
                            break;
                        }
                    }
                }
            }

            map.put(spId, availableDrones);
        }
        return map;
    }

    private List<DroneAssignment> assignDispatchesToDrones(
            List<MedDispatchRec> dispatches,
            Map<Integer, List<Drone>> servicePointDrones,
            List<ServicePoint> servicePoints,
            List<DroneForServicePoint> droneSchedules) {

        List<DroneAssignment> assignments = new ArrayList<>();
        Set<Integer> assignedDispatchIds = new HashSet<>();

        List<MedDispatchRec> sortedDispatches = new ArrayList<>(dispatches);
        sortedDispatches.sort((a, b) -> {
            LocalDate dateA = a.getDate() != null ? a.getDate() : LocalDate.now();
            LocalDate dateB = b.getDate() != null ? b.getDate() : LocalDate.now();
            int dateComp = dateA.compareTo(dateB);
            if (dateComp != 0) return dateComp;

            LocalTime timeA = a.getTime() != null ? a.getTime() : LocalTime.now();
            LocalTime timeB = b.getTime() != null ? b.getTime() : LocalTime.now();
            return timeA.compareTo(timeB);
        });

        for (MedDispatchRec dispatch : sortedDispatches) {
            if (assignedDispatchIds.contains(dispatch.getId())) {
                continue;
            }

            DroneAssignment assignment = findBestDroneForDispatch(
                    dispatch, servicePointDrones, servicePoints,
                    sortedDispatches, assignedDispatchIds, droneSchedules
            );

            if (assignment != null) {
                assignments.add(assignment);
                for (MedDispatchRec d : assignment.dispatches) {
                    assignedDispatchIds.add(d.getId());
                }
            }
        }
        return assignments;
    }

    private DroneAssignment findBestDroneForDispatch(
            MedDispatchRec primaryDispatch,
            Map<Integer, List<Drone>> servicePointDrones,
            List<ServicePoint> servicePoints,
            List<MedDispatchRec> allDispatches,
            Set<Integer> assignedDispatchIds,
            List<DroneForServicePoint> droneSchedules) {

        DroneAssignment bestAssignment = null;
        double bestCost = Double.MAX_VALUE;

        for (ServicePoint sp : servicePoints) {
            List<Drone> drones = servicePointDrones.get(sp.getId());
            if (drones == null || drones.isEmpty()) continue;

            for (Drone drone : drones) {
                if (!meetsRequirements(drone, primaryDispatch)) {
                    continue;
                }
                
                if (primaryDispatch.getDate() != null && primaryDispatch.getTime() != null) {
                    if (!isDroneAvailableAtDateTime(drone, primaryDispatch.getDate(), 
                            primaryDispatch.getTime(), droneSchedules)) {
                        continue;
                    }
                }

                List<MedDispatchRec> tripDispatches = new ArrayList<>();
                tripDispatches.add(primaryDispatch);

                double usedCapacity = primaryDispatch.getRequirements().getCapacity();

                for (MedDispatchRec other : allDispatches) {
                    if (assignedDispatchIds.contains(other.getId()) ||
                            other.getId().equals(primaryDispatch.getId())) {
                        continue;
                    }

                    if (!meetsRequirements(drone, other)) {
                        continue;
                    }
                    
                    if (other.getDate() != null && other.getTime() != null) {
                        if (!isDroneAvailableAtDateTime(drone, other.getDate(), 
                                other.getTime(), droneSchedules)) {
                            continue;
                        }
                    }

                    double newCapacity = usedCapacity + other.getRequirements().getCapacity();
                    if (newCapacity <= drone.getCapability().getCapacity()) {
                        tripDispatches.add(other);
                        usedCapacity = newCapacity;
                    }
                }

                double cost = estimateTripCost(drone, sp, tripDispatches);
                
                if (!meetsMaxCostProRata(tripDispatches, cost)) {
                    continue;
                }

                if (cost < bestCost) {
                    bestCost = cost;
                    bestAssignment = new DroneAssignment(drone, sp, tripDispatches);
                }
            }
        }

        return bestAssignment;
    }

    private boolean meetsRequirements(Drone drone, MedDispatchRec dispatch) {
        MedDispatchRec.Requirements req = dispatch.getRequirements();

        if (req.getCapacity() > drone.getCapability().getCapacity()) {
            return false;
        }

        Boolean needsCooling = req.getCooling();
        if (needsCooling && !drone.getCapability().getCooling()) {
            return false;
        }

        Boolean needsHeating = req.getHeating();
        if (needsHeating && !drone.getCapability().getHeating()) {
            return false;
        }

        return true;
    }

    private boolean meetsMaxCostProRata(List<MedDispatchRec> dispatches, double totalCost) {
        if (dispatches == null || dispatches.isEmpty()) {
            return true;
        }
        
        int dispatchCount = dispatches.size();
        double proRataCost = totalCost / dispatchCount;
        
        for (MedDispatchRec dispatch : dispatches) {
            if (dispatch.getRequirements() != null && dispatch.getRequirements().getMaxCost() != null) {
                double maxCost = dispatch.getRequirements().getMaxCost();
                if (proRataCost > maxCost) {
                    return false;
                }
            }
        }
        
        return true;
    }

    private double estimateTripCost(Drone drone, ServicePoint startSp,
                                    List<MedDispatchRec> dispatches) {
        LngLat current = new LngLat(
                startSp.getLocation().getLng(),
                startSp.getLocation().getLat()
        );
        double totalDistance = 0;

        for (MedDispatchRec dispatch : dispatches) {
            LngLat target = dispatch.getDelivery();
            totalDistance += geometryService.distanceEuclidean(current, target);
            current = target;
        }

        totalDistance += geometryService.distanceEuclidean(
                current,
                new LngLat(startSp.getLocation().getLng(), startSp.getLocation().getLat())
        );

        int estimatedMoves = (int) ((totalDistance / MOVE_DISTANCE) * 2.0);
        estimatedMoves += dispatches.size() * 2; // Hover moves

        if (estimatedMoves > drone.getCapability().getMaxMoves()) {
            return Double.MAX_VALUE;
        }

        return drone.getCapability().getCostInitial() +
                drone.getCapability().getCostFinal() +
                (estimatedMoves * drone.getCapability().getCostPerMove());
    }

    private DeliveryPathResponse.DronePath calculateDronePath(
            DroneAssignment assignment,
            List<RestrictedArea> restrictedAreas) {

        List<DeliveryPathResponse.Delivery> deliveries = new ArrayList<>();
        LngLat currentPos = new LngLat(
                assignment.servicePoint.getLocation().getLng(),
                assignment.servicePoint.getLocation().getLat()
        );

        for (MedDispatchRec dispatch : assignment.dispatches) {
            List<LngLat> flightPath = new ArrayList<>();
            flightPath.add(new LngLat(currentPos.getLng(), currentPos.getLat()));

            LngLat targetPos = dispatch.getDelivery();

            if (isInNoFlyZone(targetPos, restrictedAreas) || isInNoFlyZone(currentPos, restrictedAreas)) {
                deliveries.add(new DeliveryPathResponse.Delivery(dispatch.getId(), new ArrayList<>()));
                continue;
            }

            List<LngLat> pathSegment = findPath(currentPos, targetPos, restrictedAreas);
            // Integration correction: an incomplete search cannot become a final jump.
            LngLat reached = pathSegment.isEmpty() ? currentPos : pathSegment.getLast();
            if (geometryService.distanceEuclidean(reached, targetPos) >= CLOSE_THRESHOLD ||
                    !isClearSegment(reached, targetPos, restrictedAreas)) {
                deliveries.add(new DeliveryPathResponse.Delivery(dispatch.getId(), new ArrayList<>()));
                continue;
            }
            flightPath.addAll(pathSegment);

            if (!pathSegment.isEmpty() || 
                geometryService.distanceEuclidean(currentPos, targetPos) < CLOSE_THRESHOLD) {
                flightPath.add(new LngLat(targetPos.getLng(), targetPos.getLat()));
                flightPath.add(new LngLat(targetPos.getLng(), targetPos.getLat()));
            }

            for (LngLat point : flightPath) {
                if (isInNoFlyZone(point, restrictedAreas)) {
                    throw new IllegalStateException(
                        "Path passes through restricted area at (" + 
                        point.getLng() + ", " + point.getLat() + ")");
                }
            }
            
            for (int i = 0; i < flightPath.size() - 1; i++) {
                LngLat p1 = flightPath.get(i);
                LngLat p2 = flightPath.get(i + 1);
                
                double dist = geometryService.distanceEuclidean(p1, p2);
                int samples = Math.max(1, (int) (dist / MOVE_DISTANCE));
                
                for (int j = 1; j < samples; j++) {
                    double t = (double) j / samples;
                    double lng = p1.getLng() + t * (p2.getLng() - p1.getLng());
                    double lat = p1.getLat() + t * (p2.getLat() - p1.getLat());
                    LngLat samplePoint = new LngLat(lng, lat);
                    
                    if (isInNoFlyZone(samplePoint, restrictedAreas)) {
                        throw new IllegalStateException(
                            "Path segment passes through restricted area between (" +
                            p1.getLng() + ", " + p1.getLat() + ") and (" +
                            p2.getLng() + ", " + p2.getLat() + ")");
                    }
                }
            }

            deliveries.add(new DeliveryPathResponse.Delivery(dispatch.getId(), flightPath));
            currentPos = targetPos;
        }

        if (deliveries.stream().anyMatch(d -> !d.getFlightPath().isEmpty())) {
            LngLat spPos = new LngLat(
                    assignment.servicePoint.getLocation().getLng(),
                    assignment.servicePoint.getLocation().getLat()
            );

            List<LngLat> returnPath = findPath(currentPos, spPos, restrictedAreas);
            LngLat reached = returnPath.isEmpty() ? currentPos : returnPath.getLast();
            if (geometryService.distanceEuclidean(reached, spPos) >= CLOSE_THRESHOLD ||
                    !isClearSegment(reached, spPos, restrictedAreas)) {
                // No complete return trip is available: preserve IDs but reject the trip.
                deliveries.forEach(d -> d.getFlightPath().clear());
                return new DeliveryPathResponse.DronePath(assignment.drone.getId(), deliveries);
            }
            
            DeliveryPathResponse.Delivery lastDelivery = deliveries.stream()
                    .filter(d -> !d.getFlightPath().isEmpty()).reduce((a, b) -> b).orElseThrow();
            lastDelivery.getFlightPath().addAll(returnPath);
            
            if (geometryService.distanceEuclidean(currentPos, spPos) >= CLOSE_THRESHOLD) {
                lastDelivery.getFlightPath().add(new LngLat(spPos.getLng(), spPos.getLat()));
            }
        }

        return new DeliveryPathResponse.DronePath(assignment.drone.getId(), deliveries);
    }

    private List<LngLat> findPath(LngLat start, LngLat end,
                                  List<RestrictedArea> restrictedAreas) {
        if (geometryService.distanceEuclidean(start, end) < CLOSE_THRESHOLD) {
            return new ArrayList<>();
        }
        
        if (isInNoFlyZone(end, restrictedAreas)) {
            return new ArrayList<>();
        }

        PriorityQueue<PathNode> openSet = new PriorityQueue<>(
                Comparator.comparingDouble(n -> n.fScore)
        );
        Map<String, PathNode> allNodes = new HashMap<>();

        PathNode startNode = new PathNode(start, null, 0,
                geometryService.distanceEuclidean(start, end));
        openSet.add(startNode);
        allNodes.put(posKey(start), startNode);

        Set<String> closedSet = new HashSet<>();
        int iterations = 0;
        int maxIterations = 50000;

        while (!openSet.isEmpty() && iterations++ < maxIterations) {
            PathNode current = openSet.poll();
            String currentKey = posKey(current.position);

            if (geometryService.distanceEuclidean(current.position, end) < CLOSE_THRESHOLD &&
                    isClearSegment(current.position, end, restrictedAreas)) {
                return reconstructPath(current);
            }

            closedSet.add(currentKey);

            for (double angle : VALID_ANGLES) {
                LngLat nextPos = calculateNextPosition(current.position, angle);
                if (!isWithinCoordinateRange(nextPos)) {
                    continue;
                }
                String nextKey = posKey(nextPos);

                if (closedSet.contains(nextKey)) {
                    continue;
                }

                if (!isClearSegment(current.position, nextPos, restrictedAreas)) {
                    continue;
                }

                double newGScore = current.gScore + MOVE_DISTANCE;
                double hScore = geometryService.distanceEuclidean(nextPos, end);
                double fScore = newGScore + hScore;

                PathNode existingNode = allNodes.get(nextKey);
                if (existingNode == null || newGScore < existingNode.gScore) {
                    PathNode nextNode = new PathNode(nextPos, current, newGScore, fScore);
                    allNodes.put(nextKey, nextNode);
                    openSet.add(nextNode);
                }
            }
        }

        return greedyPath(start, end, restrictedAreas);
    }

    private LngLat calculateNextPosition(LngLat current, double angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        double newLng = current.getLng() + MOVE_DISTANCE * Math.cos(angleRadians);
        double newLat = current.getLat() + MOVE_DISTANCE * Math.sin(angleRadians);
        return new LngLat(newLng, newLat);
    }

    // A move generated beside the +/-180 or +/-90 limit can leave the valid coordinate range.
    // Such a candidate is not a legal position, so it is skipped before any region check
    // (review finding F5: region validation would otherwise reject the whole request).
    private boolean isWithinCoordinateRange(LngLat position) {
        return position.getLng() >= -180.0 && position.getLng() <= 180.0
                && position.getLat() >= -90.0 && position.getLat() <= 90.0;
    }

    private boolean isInNoFlyZone(LngLat position, List<RestrictedArea> restrictedAreas) {
        if (restrictedAreas == null || restrictedAreas.isEmpty()) {
            return false;
        }
        
        for (RestrictedArea area : restrictedAreas) {
            if (area.isNoFlyZone()) {
                Region region = new Region();
                region.setVertices(area.getVertices());

                IsInRegionRequest request = new IsInRegionRequest();
                request.setPosition(position);
                request.setRegion(region);

                if (geometryService.isInRegion(request)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Inclusive polygon-edge intersections also catch zones thinner than one move.
    boolean isClearSegment(LngLat start, LngLat end, List<RestrictedArea> areas) {
        if (isInNoFlyZone(start, areas) || isInNoFlyZone(end, areas)) return false;
        for (RestrictedArea area : areas) {
            if (!area.isNoFlyZone()) continue;
            List<LngLat> vertices = area.getVertices();
            for (int i = 1; i < vertices.size(); i++) {
                if (AreaNormalizer.segmentsIntersect(start, end, vertices.get(i - 1), vertices.get(i))) return false;
            }
        }
        return true;
    }

    private List<LngLat> reconstructPath(PathNode endNode) {
        List<LngLat> path = new ArrayList<>();
        PathNode current = endNode;

        while (current.parent != null) {
            path.add(0, current.position);
            current = current.parent;
        }

        return path;
    }

    private List<LngLat> greedyPath(LngLat start, LngLat end,
                                    List<RestrictedArea> restrictedAreas) {
        List<LngLat> path = new ArrayList<>();
        LngLat current = start;
        int maxSteps = 50000;
        int steps = 0;

        while (geometryService.distanceEuclidean(current, end) >= CLOSE_THRESHOLD
                && steps++ < maxSteps) {

            double bestDistance = Double.MAX_VALUE;
            LngLat bestNext = null;

            for (double angle : VALID_ANGLES) {
                LngLat candidate = calculateNextPosition(current, angle);

                if (isWithinCoordinateRange(candidate) && isClearSegment(current, candidate, restrictedAreas)) {
                    double dist = geometryService.distanceEuclidean(candidate, end);
                    if (dist < bestDistance) {
                        bestDistance = dist;
                        bestNext = candidate;
                    }
                }
            }

            if (bestNext == null) {
                for (double angle : VALID_ANGLES) {
                    LngLat candidate = calculateNextPosition(current, angle);
                    if (isWithinCoordinateRange(candidate) && isClearSegment(current, candidate, restrictedAreas)) {
                        bestNext = candidate;
                        break;
                    }
                }
                if (bestNext == null) {
                    return new ArrayList<>();
                }
            }

            path.add(bestNext);
            current = bestNext;
        }

        return geometryService.distanceEuclidean(current, end) < CLOSE_THRESHOLD &&
                isClearSegment(current, end, restrictedAreas) ? path : new ArrayList<>();
    }

    private String posKey(LngLat pos) {
        return String.format("%.10f,%.10f", pos.getLng(), pos.getLat());
    }

    private boolean isDroneAvailableAtDateTime(Drone drone, LocalDate date, LocalTime time,
                                               List<DroneForServicePoint> droneSchedules) {
        String droneId = drone.getId();
        if (droneId == null) {
            return false;
        }

        DayOfWeek dayOfWeek = date.getDayOfWeek();

        for (DroneForServicePoint servicePoint : droneSchedules) {
            if (servicePoint.getDrones() == null) {
                continue;
            }
            for (DroneForServicePoint.DroneAvailability droneAvail : servicePoint.getDrones()) {
                if (droneAvail.getId() != null && droneAvail.getId().equals(droneId)) {
                    if (isAvailableInSchedule(droneAvail, dayOfWeek, time)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isAvailableInSchedule(DroneForServicePoint.DroneAvailability droneAvail,
                                          DayOfWeek dayOfWeek, LocalTime time) {
        if (droneAvail.getAvailability() == null) {
            return false;
        }
        for (DroneForServicePoint.Availability slot : droneAvail.getAvailability()) {
            if (slot.getDayOfWeek() == dayOfWeek) {
                LocalTime from = slot.getFrom();
                LocalTime until = slot.getUntil();

                if (from != null && until != null) {
                    if (!time.isBefore(from) && !time.isAfter(until)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private int countTotalMoves(DeliveryPathResponse.DronePath dronePath) {
        int totalMoves = 0;
        for (DeliveryPathResponse.Delivery delivery : dronePath.getDeliveries()) {
            totalMoves += Math.max(0, delivery.getFlightPath().size() - 1);
        }
        return totalMoves;
    }

    private static class DroneAssignment {
        Drone drone;
        ServicePoint servicePoint;
        List<MedDispatchRec> dispatches;

        DroneAssignment(Drone drone, ServicePoint servicePoint, List<MedDispatchRec> dispatches) {
            this.drone = drone;
            this.servicePoint = servicePoint;
            this.dispatches = dispatches;
        }
    }

    private static class PathNode {
        LngLat position;
        PathNode parent;
        double gScore;
        double fScore;

        PathNode(LngLat position, PathNode parent, double gScore, double fScore) {
            this.position = position;
            this.parent = parent;
            this.gScore = gScore;
            this.fScore = fScore;
        }
    }
}
