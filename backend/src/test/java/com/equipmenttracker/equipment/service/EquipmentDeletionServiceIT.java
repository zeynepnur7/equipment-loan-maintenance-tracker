package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceService;

/**
 * EQ-13: deletion restrictions against the real schema (SR-EQ-25, SR-EQ-28, BR-EQ-03).
 */
@SpringBootTest
class EquipmentDeletionServiceIT {

    @Autowired
    private EquipmentDeletionService deletionService;

    @Autowired
    private EquipmentRetirementService retirementService;

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    private final String equipmentId = "EQ-" + UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        maintenanceRepository.deleteAll(
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId));
        equipmentRepository.deleteById(equipmentId);
    }

    private void createAvailableEquipment() {
        equipmentRepository.saveAndFlush(
                new Equipment(equipmentId, "Test Equipment", "Electronics", "Test Laboratory"));
    }

    @Test
    void deleteRemovesEquipmentWithoutAnyHistory() {
        createAvailableEquipment();

        deletionService.delete(equipmentId);

        assertThat(equipmentRepository.findById(equipmentId)).isEmpty();
    }

    @Test
    void deleteIsRejectedForEquipmentWithMaintenanceHistoryAndRecordIsPreserved() {
        createAvailableEquipment();
        maintenanceService.createManualMaintenance(equipmentId, "Broken display", "TECHNICIAN");

        assertThatThrownBy(() -> deletionService.delete(equipmentId))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class);

        assertThat(equipmentRepository.findById(equipmentId)).isPresent();
        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
                .hasSize(1);
    }

    @Test
    void deleteIsRejectedForRetiredEquipmentAndClosedRecordIsPreserved() {
        createAvailableEquipment();
        maintenanceService.createManualMaintenance(equipmentId, "Broken display", "TECHNICIAN");
        retirementService.retire(equipmentId, "LAB_MANAGER");

        assertThatThrownBy(() -> deletionService.delete(equipmentId))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class);

        assertThat(equipmentRepository.findById(equipmentId)).isPresent();
        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
                .hasSize(1);
    }
}