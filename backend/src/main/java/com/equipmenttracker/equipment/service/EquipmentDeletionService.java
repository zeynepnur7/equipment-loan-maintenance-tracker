package com.equipmenttracker.equipment.service;

import org.springframework.stereotype.Service;

import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRepository;

@Service
public class EquipmentDeletionService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRepository maintenanceRepository;

    public EquipmentDeletionService(
            EquipmentRepository equipmentRepository,
            MaintenanceRepository maintenanceRepository) {
        this.equipmentRepository = equipmentRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public void delete(String equipmentId) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}