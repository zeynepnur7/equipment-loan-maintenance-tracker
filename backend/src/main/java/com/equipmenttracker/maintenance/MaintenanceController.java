package com.equipmenttracker.maintenance;

import com.equipmenttracker.security.AuthenticationRoles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceResponse> getRecords(
            @RequestParam(required = false) String equipmentId,
            Authentication authentication) {

        return service.getMaintenanceRecords(
                equipmentId,
                AuthenticationRoles.getRole(authentication));
    }

    @PostMapping
    public ResponseEntity<MaintenanceResponse> create(
            @RequestBody CreateRequest request,
            Authentication authentication) {

        MaintenanceRecord record = service.createManualMaintenance(
                request.equipmentId(),
                request.description(),
                AuthenticationRoles.getRole(authentication));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MaintenanceResponse.from(record));
    }

    @PostMapping("/{id}/start")
    public MaintenanceResponse start(
            @PathVariable String id,
            Authentication authentication) {

        return MaintenanceResponse.from(
                service.startMaintenance(
                        id,
                        authentication.getName(),
                        AuthenticationRoles.getRole(authentication)));
    }

    @PutMapping("/{id}")
    public MaintenanceResponse update(
            @PathVariable String id,
            @RequestBody UpdateRequest request,
            Authentication authentication) {

        return MaintenanceResponse.from(
                service.updateMaintenance(
                        id,
                        request.description(),
                        request.notes(),
                        AuthenticationRoles.getRole(authentication)));
    }

    @PostMapping("/{id}/complete")
    public MaintenanceResponse complete(
            @PathVariable String id,
            Authentication authentication) {

        return MaintenanceResponse.from(
                service.completeMaintenance(
                        id,
                        AuthenticationRoles.getRole(authentication)));
    }

    public record CreateRequest(
            String equipmentId,
            String description) {}

    public record UpdateRequest(
            String description,
            String notes) {}
}
