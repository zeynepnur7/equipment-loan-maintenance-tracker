package com.equipmenttracker.equipment.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}