package com.equipmenttracker.equipment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.service.CreateEquipmentRequest;
import com.equipmenttracker.equipment.service.EquipmentDeletionService;
import com.equipmenttracker.equipment.service.EquipmentRetirementService;
import com.equipmenttracker.equipment.service.EquipmentService;
import com.equipmenttracker.equipment.service.UpdateEquipmentRequest;
import org.springframework.security.core.Authentication;
import com.equipmenttracker.security.AuthenticationRoles;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final EquipmentRetirementService retirementService;
    private final EquipmentDeletionService deletionService;

    public EquipmentController(
            EquipmentService equipmentService,
            EquipmentRetirementService retirementService,
            EquipmentDeletionService deletionService) {
        this.equipmentService = equipmentService;
        this.retirementService = retirementService;
        this.deletionService = deletionService;
    }

    @PostMapping
    public ResponseEntity<EquipmentResponse> create(
            @RequestBody CreateEquipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EquipmentResponse.from(equipmentService.create(request)));
    }

    @PostMapping("/{equipmentId}/retire")
    public EquipmentResponse retire(
            @PathVariable String equipmentId,
            Authentication authentication) {
        return EquipmentResponse.from(
                retirementService.retire(
                        equipmentId,
                        AuthenticationRoles.getRole(authentication)));
    }
    
    @GetMapping("/{equipmentId}")
    public EquipmentResponse getById(@PathVariable String equipmentId) {
        return EquipmentResponse.from(equipmentService.getById(equipmentId));
    }

    @GetMapping
    public List<EquipmentResponse> list(
            @RequestParam(name = "query", required = false) String query,
            @RequestParam(name = "status", required = false) EquipmentStatus status,
            @RequestParam(name = "category", required = false) String category) {
        List<Equipment> equipment;
        if (query != null && !query.isBlank()) {
            String categoryTerm = (category == null || category.isBlank()) ? null : category.trim();
            equipment = equipmentService.search(query).stream()
                    .filter(item -> status == null || item.getStatus() == status)
                    .filter(item -> categoryTerm == null
                            || categoryTerm.equalsIgnoreCase(item.getCategory()))
                    .toList();
        } else {
            equipment = equipmentService.filter(status, category);
        }
        return equipment.stream().map(EquipmentResponse::from).toList();
    }

    @PutMapping("/{equipmentId}")
    public EquipmentResponse update(
            @PathVariable String equipmentId,
            @RequestBody UpdateEquipmentRequest request) {
        return EquipmentResponse.from(equipmentService.update(equipmentId, request));
    }
    
    @DeleteMapping("/{equipmentId}")
    public ResponseEntity<Void> delete(
            @PathVariable String equipmentId,
            Authentication authentication) {
        deletionService.delete(equipmentId, AuthenticationRoles.getRole(authentication));
        return ResponseEntity.noContent().build();
    }
}