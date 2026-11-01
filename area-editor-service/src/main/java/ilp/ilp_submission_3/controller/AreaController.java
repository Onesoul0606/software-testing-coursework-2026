package ilp.ilp_submission_3.controller;

import ilp.ilp_submission_3.dto.ApiResponse;
import ilp.ilp_submission_3.dto.CreateAreaRequest;
import ilp.ilp_submission_3.dto.ListAreasResponse;
import ilp.ilp_submission_3.dto.UpdateAreaRequest;
import ilp.ilp_submission_3.model.RestrictedArea;
import ilp.ilp_submission_3.service.AreaService;
import ilp.ilp_submission_3.service.ValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/areas")
@CrossOrigin(origins = "${frontend.allowed-origins:http://localhost:5173,http://localhost:3000,http://localhost:80,http://localhost}")
public class AreaController {
    
    private final AreaService areaService;
    private final ValidationService validationService;
    
    public AreaController(AreaService areaService, ValidationService validationService) {
        this.areaService = areaService;
        this.validationService = validationService;
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<ListAreasResponse>> getAllAreas(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search) {
        
        List<RestrictedArea> areas = areaService.getAllAreas(type, search);
        ListAreasResponse response = new ListAreasResponse(areas);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestrictedArea>> getAreaById(@PathVariable Integer id) {
        Optional<RestrictedArea> area = areaService.getAreaById(id);
        
        if (area.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(area.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Area not found"));
        }
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<RestrictedArea>> createArea(
            @RequestBody CreateAreaRequest request) {
        
        if (!validationService.areValidVertices(request.getVertices())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Invalid vertices coordinates"));
        }
        
        request.setVertices(validationService.ensurePolygonClosed(request.getVertices()));
        
        RestrictedArea area = areaService.createArea(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(area));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RestrictedArea>> updateArea(
            @PathVariable Integer id,
            @RequestBody UpdateAreaRequest request) {
        
        if (request.getVertices() != null 
            && !validationService.areValidVertices(request.getVertices())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Invalid vertices coordinates"));
        }
        
        if (request.getVertices() != null) {
            request.setVertices(validationService.ensurePolygonClosed(request.getVertices()));
        }
        
        Optional<RestrictedArea> updated = areaService.updateArea(id, request);
        
        if (updated.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(updated.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Area not found"));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArea(@PathVariable Integer id) {
        boolean deleted = areaService.deleteArea(id);
        
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success(null));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Area not found"));
        }
    }
}

