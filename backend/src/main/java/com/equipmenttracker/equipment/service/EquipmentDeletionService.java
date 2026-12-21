package com.equipmenttracker.equipment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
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

    @Transactional
    public void delete(String equipmentId) {
        Equipment equipment = equipmentRepository.findByIdForUpdate(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Equipment not found: " + equipmentId));

        if (equipment.getStatus() == EquipmentStatus.RETIRED) {
            throw new EquipmentDeletionNotAllowedException(
                    "Retired equipment cannot be permanently deleted: " + equipmentId);
        }

        if (!maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId).isEmpty()) {
            throw new EquipmentDeletionNotAllowedException(
                    "Equipment with maintenance history cannot be permanently deleted: "
                            + equipmentId);
        }

        equipmentRepository.delete(equipment);
    }
}