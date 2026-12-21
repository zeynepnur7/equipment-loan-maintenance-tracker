package com.equipmenttracker.equipment.service;

import org.springframework.stereotype.Service;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRepository;

@Service
public class EquipmentRetirementService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRepository maintenanceRepository;

    public EquipmentRetirementService(
            EquipmentRepository equipmentRepository,
            MaintenanceRepository maintenanceRepository) {
        this.equipmentRepository = equipmentRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public Equipment retire(String equipmentId, String userRole) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}