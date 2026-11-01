package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.dto.QueryAttribute;
import ilp.ilp_submission_2.model.Drone;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DroneQueryService {

    private final IlpRestClient ilpRestClient;

    public DroneQueryService(IlpRestClient ilpRestClient) {
        this.ilpRestClient = ilpRestClient;
    }

    public List<String> findDronesWithCooling(boolean needsCooling) {
        List<Drone> allDrones = ilpRestClient.getDrones();
        List<String> result = new ArrayList<>();

        for (Drone drone : allDrones) {
            if (drone.getCapability() == null) {
                continue;
            }
            Boolean cooling = drone.getCapability().getCooling();
            boolean hasCooling = cooling != null && cooling;
            if (hasCooling == needsCooling) {
                result.add(drone.getId());
            }
        }
        return result;
    }

    public Optional<Drone> findDroneById(String id) {
        List<Drone> allDrones = ilpRestClient.getDrones();

        for (Drone drone : allDrones) {
            if (drone.getId() != null && drone.getId().equals(id)) {
                return Optional.of(drone);
            }
        }
        return Optional.empty();
    }

    public List<Drone> getAllDrones() {
        return ilpRestClient.getDrones();
    }

    public List<String> queryByAttribute(String attribute, String value) {
        List<Drone> allDrones = ilpRestClient.getDrones();
        List<String> result = new ArrayList<>();

        for (Drone drone : allDrones) {
            if (matchesAttribute(drone, attribute, "=", value)) {
                result.add(drone.getId());
            }
        }
        return result;
    }

    public List<String> queryByAttributes(String attribute, String operator, String value) {
        List<Drone> allDrones = ilpRestClient.getDrones();
        List<String> result = new ArrayList<>();

        for (Drone drone : allDrones) {
            if (matchesAttribute(drone, attribute, operator, value)) {
                result.add(drone.getId());
            }
        }
        return result;
    }

    public List<String> queryByMultipleAttributes(List<QueryAttribute> queries) {
        if (queries == null || queries.isEmpty()) {
            List<Drone> allDrones = ilpRestClient.getDrones();
            List<String> result = new ArrayList<>();
            for (Drone drone : allDrones) {
                result.add(drone.getId());
            }
            return result;
        }

        List<Drone> candidates = new ArrayList<>(ilpRestClient.getDrones());

        for (QueryAttribute query : queries) {
            List<Drone> filtered = new ArrayList<>();
            for (Drone drone : candidates) {
                if (matchesAttribute(drone, query.getAttribute(), query.getOperator(), query.getValue())) {
                    filtered.add(drone);
                }
            }
            candidates = filtered;

            if (candidates.isEmpty()) {
                break;
            }
        }

        List<String> result = new ArrayList<>();
        for (Drone drone : candidates) {
            result.add(drone.getId());
        }
        return result;
    }

    private boolean matchesAttribute(Drone drone, String attribute, String operator, String value) {
        if (drone == null || drone.getCapability() == null) {
            return false;
        }
        try {
            Object actualValue = getAttributeValue(drone, attribute);
            
            String attrLower = attribute.toLowerCase();
            boolean isNum = attrLower.equals("capacity") || 
                          attrLower.equals("maxmoves") || attrLower.equals("costpermove") || 
                          attrLower.equals("costinitial") || attrLower.equals("costfinal");

            if (isNum) {
                if (actualValue == null) {
                    return false;
                }
                double actual = convertToDouble(actualValue);
                double expected = Double.parseDouble(value);
                
                return switch (operator) {
                    case "=" -> Double.compare(actual, expected) == 0;
                    case "!=" -> Double.compare(actual, expected) != 0;
                    case "<" -> actual < expected;
                    case ">" -> actual > expected;
                    default -> false;
                };
            } else {
                if (actualValue instanceof Boolean) {
                    boolean actual = (Boolean) actualValue;
                    boolean expected = Boolean.parseBoolean(value);
                    return actual == expected;
                } else if (actualValue == null) {
                    if (attrLower.equals("cooling") || attrLower.equals("heating")) {
                        boolean expected = Boolean.parseBoolean(value);
                        return !expected;
                    }
                    return false;
                } else if (actualValue instanceof String) {
                    return actualValue.equals(value);
                }
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private Object getAttributeValue(Drone drone, String attribute) {
        Drone.DroneCapability cap = drone.getCapability();

        return switch (attribute.toLowerCase()) {
            case "cooling" -> cap.getCooling();
            case "heating" -> cap.getHeating();
            case "capacity" -> cap.getCapacity();
            case "maxmoves" -> cap.getMaxMoves();
            case "costpermove" -> cap.getCostPerMove();
            case "costinitial" -> cap.getCostInitial();
            case "costfinal" -> cap.getCostFinal();
            default -> null;
        };
    }

    private double convertToDouble(Object value) {
        if (value instanceof Integer) {
            return ((Integer) value).doubleValue();
        } else if (value instanceof Double) {
            return (Double) value;
        }
        throw new IllegalArgumentException("Cannot convert to double: " + value);
    }
}