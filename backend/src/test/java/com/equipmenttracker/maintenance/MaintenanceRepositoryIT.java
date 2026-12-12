package com.equipmenttracker.maintenance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Transactional
class MaintenanceRepositoryIT {

    @Autowired
    private MaintenanceRepository maintenanceRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldSaveAndFindMaintenanceRecord() {
        String equipmentId = UUID.randomUUID().toString();

        MaintenanceRecord record =
                new MaintenanceRecord(equipmentId, "Inspection");

        MaintenanceRecord saved =
                maintenanceRepository.saveAndFlush(record);

        assertThat(maintenanceRepository.findById(
                saved.getMaintenanceId())).isPresent();

        assertThat(saved.getStatus())
                .isEqualTo(MaintenanceStatus.OPEN);

        assertThat(saved.getOrigin())
                .isEqualTo(MaintenanceOrigin.MANUAL);
    }

    @Test
    void shouldDetectOngoingMaintenance() {
        String equipmentId = UUID.randomUUID().toString();

        maintenanceRepository.saveAndFlush(
                new MaintenanceRecord(equipmentId, "Repair"));

        assertThat(
                maintenanceRepository.existsByEquipmentIdAndStatusIn(
                        equipmentId,
                        EnumSet.of(
                                MaintenanceStatus.OPEN,
                                MaintenanceStatus.IN_PROGRESS)))
                .isTrue();
    }

    @Test
    void shouldReturnFalseWhenNoOngoingMaintenanceExists() {
        assertThat(
                maintenanceRepository.existsByEquipmentIdAndStatusIn(
                        UUID.randomUUID().toString(),
                        EnumSet.of(
                                MaintenanceStatus.OPEN,
                                MaintenanceStatus.IN_PROGRESS)))
                .isFalse();
    }

    @Test
    void shouldRejectSecondOngoingMaintenanceRecord() {
        String equipmentId = UUID.randomUUID().toString();

        maintenanceRepository.saveAndFlush(
                new MaintenanceRecord(equipmentId, "Inspection"));

        assertThatThrownBy(() ->
                maintenanceRepository.saveAndFlush(
                        new MaintenanceRecord(equipmentId, "Repair")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasStackTraceContaining(
                        "uq_maintenance_ongoing_equipment");
    }
    @Test
void shouldFindMaintenanceHistoryByEquipmentId() {
    String equipmentId = UUID.randomUUID().toString();

    MaintenanceRecord saved =
            maintenanceRepository.saveAndFlush(
                    new MaintenanceRecord(equipmentId, "Inspection"));

    maintenanceRepository.saveAndFlush(
            new MaintenanceRecord(
                    UUID.randomUUID().toString(), "Other repair"));

    assertThat(maintenanceRepository
            .findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
            .extracting(MaintenanceRecord::getMaintenanceId)
            .containsExactly(saved.getMaintenanceId());
}

@Test
void shouldFilterMaintenanceRecordsByStatus() {
    MaintenanceRecord saved =
            maintenanceRepository.saveAndFlush(
                    new MaintenanceRecord(
                            UUID.randomUUID().toString(), "Repair"));

    assertThat(maintenanceRepository.findByStatusIn(
            EnumSet.of(MaintenanceStatus.OPEN)))
            .extracting(MaintenanceRecord::getMaintenanceId)
            .contains(saved.getMaintenanceId());

    assertThat(maintenanceRepository.findByStatusIn(
            EnumSet.of(MaintenanceStatus.COMPLETED)))
            .extracting(MaintenanceRecord::getMaintenanceId)
            .doesNotContain(saved.getMaintenanceId());
}
@Test
void shouldRejectCompletedRecordWithoutDates() {
    assertThatThrownBy(() -> jdbcTemplate.update(
            """
            INSERT INTO maintenance_records
            (maintenance_id, equipment_id, description,
             status, origin, created_at, updated_at)
            VALUES (?, ?, 'Repair', 'COMPLETED',
                    'MANUAL', NOW(), NOW())
            """,
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString()))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasStackTraceContaining(
                    "chk_maintenance_status_dates");
}

@Test
void shouldRejectDamagedReturnWithoutLoan() {
    assertThatThrownBy(() -> jdbcTemplate.update(
            """
            INSERT INTO maintenance_records
            (maintenance_id, equipment_id, description,
             status, origin, created_at, updated_at)
            VALUES (?, ?, 'Damaged equipment', 'OPEN',
                    'DAMAGED_RETURN', NOW(), NOW())
            """,
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString()))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasStackTraceContaining(
                    "chk_maintenance_origin_loan");
}
@Test
void shouldAllowNewMaintenanceAfterCompletedRecord() {
    String equipmentId = UUID.randomUUID().toString();
    String oldRecordId = UUID.randomUUID().toString();

    jdbcTemplate.update(
            """
            INSERT INTO maintenance_records
            (maintenance_id, equipment_id, description,
             status, origin, start_date, completion_date,
             created_at, updated_at)
            VALUES (?, ?, 'Previous repair', 'COMPLETED',
                    'MANUAL', NOW() - INTERVAL '2 days',
                    NOW() - INTERVAL '1 day',
                    NOW() - INTERVAL '2 days',
                    NOW() - INTERVAL '1 day')
            """,
            oldRecordId, equipmentId);

    MaintenanceRecord newRecord =
            maintenanceRepository.saveAndFlush(
                    new MaintenanceRecord(
                            equipmentId, "New inspection"));

    assertThat(maintenanceRepository
            .findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
            .extracting(MaintenanceRecord::getMaintenanceId)
            .containsExactly(
                    newRecord.getMaintenanceId(), oldRecordId);
}
}