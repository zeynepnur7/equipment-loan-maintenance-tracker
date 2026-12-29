package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.EquipmentGateway;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class MaintenanceRollbackIT {

    @Autowired
    private MaintenanceService service;

    @Autowired
    private MaintenanceRepository repository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @MockitoSpyBean
    private EquipmentGateway equipmentGateway;

    private String equipmentId;

    @AfterEach
    void cleanUp() {
        reset(equipmentGateway);

        if (equipmentId != null) {
            repository.deleteAll(
                    repository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId));
            equipmentRepository.deleteById(equipmentId);
        }
    }

    @RepeatedTest(10)
    void shouldRollbackCompletionWhenEquipmentUpdateFails() {
        equipmentId = UUID.randomUUID().toString();

        equipmentRepository.saveAndFlush(new Equipment(
                equipmentId, "Test Equipment", "Laboratory", "Lab-1"));

        String maintenanceId = service.createManualMaintenance(
                equipmentId, "Inspection required", "TECHNICIAN")
                .getMaintenanceId();

        service.startMaintenance(
                maintenanceId, "TECHNICIAN-1", "TECHNICIAN");

        doThrow(new RuntimeException("Simulated equipment update failure"))
                .when(equipmentGateway)
                .updateStatus(equipmentId, EquipmentStatus.AVAILABLE);

        assertThatThrownBy(() ->
                service.completeMaintenance(maintenanceId, "TECHNICIAN"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Simulated equipment update failure");

        verify(equipmentGateway)
                .updateStatus(equipmentId, EquipmentStatus.AVAILABLE);

        MaintenanceRecord persisted = repository
                .findById(maintenanceId).orElseThrow();

        assertThat(persisted.getStatus())
                .isEqualTo(MaintenanceStatus.IN_PROGRESS);

        assertThat(persisted.getCompletionDate()).isNull();
        assertThat(persisted.getStartDate()).isNotNull();

        assertThat(equipmentRepository.findById(equipmentId)
                .orElseThrow().getStatus())
                .isEqualTo(EquipmentStatus.MAINTENANCE);
    }
}
