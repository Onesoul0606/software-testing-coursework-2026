package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.model.Drone;
import ilp.ilp_submission_2.model.DroneForServicePoint;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.ServicePoint;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks if drones can fulfill dispatch records.
 */
@Service
public class DroneAvailabilityService {

    private final IlpRestClient ilpRestClient;
    private final GeometryService geometryService;

    public DroneAvailabilityService(IlpRestClient ilpRestClient, GeometryService geometryService) {
        this.ilpRestClient = ilpRestClient;
        this.geometryService = geometryService;
    }

    /**
     * Finds drones that can fulfill all dispatch records.
     */
    public List<String> findAvailableDrones(List<MedDispatchRec> records) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        List<Drone> allDrones = ilpRestClient.getDrones();
        List<DroneForServicePoint> dronesForServicePoints = ilpRestClient.getDronesForServicePoints();

        List<Drone> candidates = new ArrayList<>(allDrones);

        // Progressive filtering: apply each dispatch record sequentially
        // Each record must be fulfillable by the drone (AND logic)
        for (MedDispatchRec record : records) {
            List<Drone> filtered = new ArrayList<>();
            for (Drone drone : candidates) {
                if (canFulfillRecord(drone, record, dronesForServicePoints)) {
                    filtered.add(drone);
                }
            }
            candidates = filtered;

            // Early termination: if no candidates remain, no need to check further records
            if (candidates.isEmpty()) {
                break;
            }
        }

        // Final check: pro-rata cost validation for remaining candidates
        List<String> result = new ArrayList<>();
        for (Drone drone : candidates) {
            if (meetsMaxCostProRata(drone, records)) {
                result.add(drone.getId());
            }
        }
        return result;
    }

    private boolean canFulfillRecord(Drone drone, MedDispatchRec record,
                                     List<DroneForServicePoint> dronesForServicePoints) {
        if (!meetsCapabilityRequirements(drone, record)) {
            return false;
        }
        if (record.getDate() != null && record.getTime() != null) {
            if (!isAvailableAtDateTime(drone, record.getDate(), record.getTime(), 
                    record.getDelivery(), dronesForServicePoints)) {
                return false;
            }
        }
        return true;
    }

    private boolean meetsCapabilityRequirements(Drone drone, MedDispatchRec record) {
        if (drone.getCapability() == null || record.getRequirements() == null) {
            return false;
        }

        Drone.DroneCapability capability = drone.getCapability();
        MedDispatchRec.Requirements requirements = record.getRequirements();

        if (requirements.getCapacity() != null && capability.getCapacity() != null) {
            if (capability.getCapacity() < requirements.getCapacity()) {
                return false;
            }
        }
        if (requirements.hasCoolingRequirement() && requirements.getCooling()) {
            Boolean droneCooling = capability.getCooling();
            if (droneCooling == null || !droneCooling) {
                return false;
            }
        }
        if (requirements.hasHeatingRequirement() && requirements.getHeating()) {
            Boolean droneHeating = capability.getHeating();
            if (droneHeating == null || !droneHeating) {
                return false;
            }
        }
        return true;
    }

    private boolean meetsMaxCostProRata(Drone drone, List<MedDispatchRec> records) {
        if (drone.getCapability() == null) {
            return false;
        }
        
        Drone.DroneCapability capability = drone.getCapability();
        Double costInitial = capability.getCostInitial();
        Double costFinal = capability.getCostFinal();
        
        if (costInitial == null || costFinal == null) {
            return true;
        }
        
        double baseCost = costInitial + costFinal;
        int recordCount = records.size();
        double proRataBaseCost = baseCost / recordCount;
        
        for (MedDispatchRec record : records) {
            if (record.getRequirements() != null && record.getRequirements().getMaxCost() != null) {
                double maxCost = record.getRequirements().getMaxCost();
                if (proRataBaseCost > maxCost) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isAvailableAtDateTime(Drone drone, LocalDate date, LocalTime time,
                                          LngLat delivery, List<DroneForServicePoint> dronesForServicePoints) {
        String droneId = drone.getId();
        if (droneId == null) {
            return false;
        }

        DayOfWeek dayOfWeek = date.getDayOfWeek();

        // If delivery coordinates are provided, check availability at closest service point
        if (delivery != null && delivery.getLng() != null && delivery.getLat() != null) {
            List<ServicePoint> servicePoints = ilpRestClient.getServicePoints();
            ServicePoint closestServicePoint = findClosestServicePoint(delivery, servicePoints);
            
            if (closestServicePoint != null) {
                for (DroneForServicePoint servicePointSchedule : dronesForServicePoints) {
                    if (servicePointSchedule.getServicePointId() != null && 
                        servicePointSchedule.getServicePointId().equals(closestServicePoint.getId())) {
                        if (servicePointSchedule.getDrones() == null) {
                            return false;
                        }
                        for (DroneForServicePoint.DroneAvailability droneAvail : servicePointSchedule.getDrones()) {
                            if (droneAvail.getId() != null && droneAvail.getId().equals(droneId)) {
                                return isAvailableInSchedule(droneAvail, dayOfWeek, time);
                            }
                        }
                        return false;
                    }
                }
            }
        }

        // If no delivery coordinates, check availability at any service point
        for (DroneForServicePoint servicePoint : dronesForServicePoints) {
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

    private ServicePoint findClosestServicePoint(LngLat delivery, List<ServicePoint> servicePoints) {
        if (servicePoints == null || servicePoints.isEmpty()) {
            return null;
        }

        ServicePoint closest = null;
        double minDistance = Double.MAX_VALUE;

        for (ServicePoint sp : servicePoints) {
            if (sp.getLocation() == null || 
                sp.getLocation().getLng() == null || 
                sp.getLocation().getLat() == null) {
                continue;
            }

            LngLat servicePointLocation = new LngLat(
                sp.getLocation().getLng(),
                sp.getLocation().getLat()
            );

            double distance = geometryService.distanceEuclidean(delivery, servicePointLocation);
            if (distance < minDistance) {
                minDistance = distance;
                closest = sp;
            }
        }

        return closest;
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
}