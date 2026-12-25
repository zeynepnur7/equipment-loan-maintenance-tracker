package com.equipmenttracker.equipment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.equipmenttracker.equipment.service.CreateEquipmentRequest;
import com.equipmenttracker.equipment.service.EquipmentDeletionService;
import com.equipmenttracker.equipment.service.EquipmentRetirementService;
import com.equipmenttracker.equipment.service.EquipmentService;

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
    
    @GetMapping("/{equipmentId}")
    public EquipmentResponse getById(@PathVariable String equipmentId) {
        return EquipmentResponse.from(equipmentService.getById(equipmentId));
    }
}