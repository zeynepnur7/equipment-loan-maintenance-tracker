package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceService;
import com.equipmenttracker.maintenance.MaintenanceStatus;

/**
 * EQ-13: retirement against the real schema (AC-EQ-18, SR-EQ-27, atomicity).
 */
@SpringBootTest
class EquipmentRetirementServiceIT {

    @Autowired
    private EquipmentRetirementService retirementService;

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private final String equipmentId = "EQ-" + UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        maintenanceRepository.deleteAll(
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId));
        equipmentRepository.deleteById(equipmentId);
    }

    private void createEquipmentUnderMaintenance() {
        equipmentRepository.saveAndFlush(
                new Equipment(equipmentId, "Test Equipment", "Electronics", "Test Laboratory"));
        maintenanceService.createManualMaintenance(equipmentId, "Broken display", "TECHNICIAN");
    }

    @Test
    void retireFromMaintenanceRetiresEquipmentAndClosesTheRecord() {
        createEquipmentUnderMaintenance();

        retirementService.retire(equipmentId, "LAB_MANAGER");

        Equipment equipment = equipmentRepository.findById(equipmentId).orElseThrow();
        List<MaintenanceRecord> records =
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId);
        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.RETIRED);
        assertThat(records).hasSize(1);
        assertThat(records.get(0).getStatus()).isEqualTo(MaintenanceStatus.CLOSED_RETIRED);
        assertThat(records.get(0).getCompletionDate()).isNotNull();
    }

    @Test
    void retireFromInProgressMaintenancePreservesStartDate() { // AC-MT-17
        createEquipmentUnderMaintenance();
        MaintenanceRecord record =
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId).get(0);
        ReflectionTestUtils.setField(record, "status", MaintenanceStatus.IN_PROGRESS);
        ReflectionTestUtils.setField(record, "startDate", LocalDateTime.now().minusHours(2));
        maintenanceRepository.saveAndFlush(record);
        LocalDateTime storedStartDate =
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId)
                        .get(0).getStartDate();

        retirementService.retire(equipmentId, "LAB_MANAGER");

        MaintenanceRecord closed =
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId).get(0);
        assertThat(closed.getStatus()).isEqualTo(MaintenanceStatus.CLOSED_RETIRED);
        assertThat(closed.getStartDate()).isEqualTo(storedStartDate);
        assertThat(closed.getCompletionDate()).isNotNull();
    }   

    @Test
    void failureAfterRetirementRollsBackEquipmentAndRecord() {
        createEquipmentUnderMaintenance();
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            retirementService.retire(equipmentId, "LAB_MANAGER");
            throw new IllegalStateException("Simulated failure");
        })).isInstanceOf(IllegalStateException.class).hasMessage("Simulated failure");

        Equipment equipment = equipmentRepository.findById(equipmentId).orElseThrow();
        List<MaintenanceRecord> records =
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId);
        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.MAINTENANCE);
        assertThat(records).hasSize(1);
        assertThat(records.get(0).getStatus()).isEqualTo(MaintenanceStatus.OPEN);
        assertThat(records.get(0).getCompletionDate()).isNull();
    }
}