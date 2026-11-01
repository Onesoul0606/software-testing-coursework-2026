package ilp.ilp_submission_3.service;

import ilp.ilp_submission_3.dto.CreateAreaRequest;
import ilp.ilp_submission_3.dto.UpdateAreaRequest;
import ilp.ilp_submission_3.model.AreaType;
import ilp.ilp_submission_3.model.RestrictedArea;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

// Service for managing restricted areas in memory
@Service
public class AreaService {
    
    private final Map<Integer, RestrictedArea> areas = Collections.synchronizedMap(new HashMap<>());
    private int nextId = 1;
    private final ValidationService validation;

    public AreaService(ValidationService validation) { this.validation = validation; }
    
    public synchronized List<RestrictedArea> getAllAreas(String typeFilter, String searchTerm) {
        List<RestrictedArea> result = new ArrayList<>();
        
        synchronized (areas) {
            for (RestrictedArea area : areas.values()) {
                result.add(area);
            }
        }
        
        if (typeFilter != null && !typeFilter.equalsIgnoreCase("all")) {
            List<RestrictedArea> filtered = new ArrayList<>();
            for (RestrictedArea area : result) {
                if (area.getType().getValue().equalsIgnoreCase(typeFilter)) {
                    filtered.add(area);
                }
            }
            result = filtered;
        }
        
        if (searchTerm != null && !searchTerm.isEmpty()) {
            String lowerSearch = searchTerm.toLowerCase();
            List<RestrictedArea> filtered = new ArrayList<>();
            for (RestrictedArea area : result) {
                if (area.getName().toLowerCase().contains(lowerSearch)) {
                    filtered.add(area);
                }
            }
            result = filtered;
        }
        
        return result;
    }
    
    public synchronized Optional<RestrictedArea> getAreaById(Integer id) {
        return Optional.ofNullable(areas.get(id));
    }
    
    public synchronized RestrictedArea createArea(CreateAreaRequest request) {
        validation.validateArea(request.getName(), request.getType(), request.getLimits(), request.getVertices());
        RestrictedArea area = new RestrictedArea();
        
        area.setId(nextId);
        nextId++;
        
        area.setName(request.getName());
        area.setType(AreaType.fromValue(request.getType()));
        area.setLimits(request.getLimits());
        area.setVertices(validation.ensurePolygonClosed(request.getVertices()));
        area.setCreatedAt(LocalDateTime.now());
        area.setUpdatedAt(LocalDateTime.now());
        
        areas.put(area.getId(), area);
        return area;
    }
    
    // Update existing area (only updates provided fields)
    public synchronized Optional<RestrictedArea> updateArea(Integer id, UpdateAreaRequest request) {
        RestrictedArea area = areas.get(id);
        if (area == null) {
            return Optional.empty();
        }
        // Validate the resulting record before changing stored state; publish a new snapshot.
        String name = request.getName() == null ? area.getName() : request.getName();
        String type = request.getType() == null ? area.getType().getValue() : request.getType();
        var limits = request.getLimits() == null ? area.getLimits() : request.getLimits();
        var vertices = request.getVertices() == null ? area.getVertices() : request.getVertices();
        validation.validateArea(name, type, limits, vertices);
        area = new RestrictedArea(id, name, AreaType.fromValue(type), limits,
            validation.ensurePolygonClosed(vertices));
        area.setCreatedAt(areas.get(id).getCreatedAt());
        
        area.setUpdatedAt(LocalDateTime.now());
        areas.put(id, area);
        return Optional.of(area);
    }
    
    public synchronized boolean deleteArea(Integer id) {
        return areas.remove(id) != null;
    }
}

