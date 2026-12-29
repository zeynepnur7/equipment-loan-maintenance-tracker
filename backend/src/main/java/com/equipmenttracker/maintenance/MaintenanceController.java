package com.equipmenttracker.maintenance;

import com.equipmenttracker.security.AuthenticationRoles;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
            @Valid @RequestBody CreateRequest request,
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

        return service.startMaintenanceResponse(
                        id,
                        authentication.getName(),
                        AuthenticationRoles.getRole(authentication));
    }

    @PutMapping("/{id}")
    public MaintenanceResponse update(
            @PathVariable String id,
            @Valid @RequestBody UpdateRequest request,
            Authentication authentication) {

        return service.updateMaintenanceResponse(
                        id,
                        request.description(),
                        request.notes(),
                        AuthenticationRoles.getRole(authentication));
    }

    @PostMapping("/{id}/complete")
    public MaintenanceResponse complete(
            @PathVariable String id,
            Authentication authentication) {

        return service.completeMaintenanceResponse(
                        id,
                        AuthenticationRoles.getRole(authentication));
    }

    public record CreateRequest(
            @NotBlank @Size(max = 64) String equipmentId,
            @NotBlank @Size(max = 1000) String description) {}

    public record UpdateRequest(
            @NotBlank @Size(max = 1000) String description,
            @Size(max = 1000) String notes) {}
}
