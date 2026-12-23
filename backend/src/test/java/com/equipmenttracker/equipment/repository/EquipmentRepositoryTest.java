package com.equipmenttracker.equipment.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;

/**
 * EQ-09: Equipment persistence against the real PostgreSQL schema (Flyway).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EquipmentRepositoryTest {

    @Autowired
    private EquipmentRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Equipment newEquipment(String id, String serial) {
        Equipment equipment = new Equipment(id, "Arduino Uno Kit", "Electronics", "Laboratory 2");
        equipment.setSerialNumber(serial);
        return equipment;
    }

    @Test
    void savedEquipmentCanBeFoundWithDefaults() {
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));

        Equipment found = repository.findById("EQ-001").orElseThrow();

        assertThat(found.getName()).isEqualTo("Arduino Uno Kit");
        assertThat(found.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void duplicateSerialNumberIsRejected() {
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));

        assertThatThrownBy(() -> repository.saveAndFlush(newEquipment("EQ-002", "SN-001")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }



    @Test
    void findByStatusReturnsOnlyMatchingEquipment() { // AC-EQ-06
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));
        repository.saveAndFlush(newEquipment("EQ-002", "SN-002"));
        jdbcTemplate.update("update equipment set status = 'MAINTENANCE' where equipment_id = 'EQ-002'");

        assertThat(repository.findByStatus(EquipmentStatus.AVAILABLE))
                .extracting(Equipment::getEquipmentId).containsExactly("EQ-001");
        assertThat(repository.findByStatus(EquipmentStatus.MAINTENANCE))
                .extracting(Equipment::getEquipmentId).containsExactly("EQ-002");
    }

    @Test
    void searchMatchesNameOrIdIgnoringCase() { // AC-EQ-07
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));
        repository.saveAndFlush(
                new Equipment("EQ-002", "Oscilloscope", "Measurement Instruments", "Laboratory 1"));

        assertThat(repository.findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase("ARDUINO", "ARDUINO"))
                .extracting(Equipment::getEquipmentId).containsExactly("EQ-001");
        assertThat(repository.findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase("eq-002", "eq-002"))
                .extracting(Equipment::getEquipmentId).containsExactly("EQ-002");
    }

    @Test
    void filterQueriesIgnoreCaseAndCombineStatusWithCategory() { // AC-EQ-08
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));
        repository.saveAndFlush(
                new Equipment("EQ-002", "Oscilloscope", "Measurement Instruments", "Laboratory 1"));
        repository.saveAndFlush(newEquipment("EQ-003", "SN-003"));
        jdbcTemplate.update("update equipment set status = 'MAINTENANCE' where equipment_id = 'EQ-003'");

        assertThat(repository.findByCategoryIgnoreCase("electronics"))
                .extracting(Equipment::getEquipmentId).containsExactlyInAnyOrder("EQ-001", "EQ-003");
        assertThat(repository.findByStatusAndCategoryIgnoreCase(EquipmentStatus.AVAILABLE, "ELECTRONICS"))
                .extracting(Equipment::getEquipmentId).containsExactly("EQ-001");
    }

    @Test
    void serialNumberCheckIgnoresTheEquipmentItself() { // SR-EQ-24
        repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));
        repository.saveAndFlush(newEquipment("EQ-002", "SN-002"));

        assertThat(repository.existsBySerialNumberAndEquipmentIdNot("SN-001", "EQ-001")).isFalse();
        assertThat(repository.existsBySerialNumberAndEquipmentIdNot("SN-001", "EQ-002")).isTrue();
    }

    @Test
    void updateDetailsPersistsAllChangesKeepsStatusAndRefreshesUpdatedAt()
            throws InterruptedException { // AC-EQ-09, SR-EQ-16
        Equipment saved = repository.saveAndFlush(newEquipment("EQ-001", "SN-001"));
        saved.changeStatus(EquipmentStatus.MAINTENANCE);
        repository.saveAndFlush(saved);
        entityManager.clear();

        Equipment reloaded = repository.findById("EQ-001").orElseThrow();
        Instant createdAt = reloaded.getCreatedAt();
        Instant updatedAtBefore = reloaded.getUpdatedAt();

        Thread.sleep(5);
        reloaded.updateDetails("Arduino Mega Kit", "Computing", "Laboratory 3", "Extended kit", "SN-002");
        repository.saveAndFlush(reloaded);
        entityManager.clear();

        Equipment found = repository.findById("EQ-001").orElseThrow();
        assertThat(found.getEquipmentId()).isEqualTo("EQ-001");
        assertThat(found.getName()).isEqualTo("Arduino Mega Kit");
        assertThat(found.getCategory()).isEqualTo("Computing");
        assertThat(found.getLocation()).isEqualTo("Laboratory 3");
        assertThat(found.getDescription()).isEqualTo("Extended kit");
        assertThat(found.getSerialNumber()).isEqualTo("SN-002");
        assertThat(found.getStatus()).isEqualTo(EquipmentStatus.MAINTENANCE);
        assertThat(found.getCreatedAt()).isEqualTo(createdAt);
        assertThat(found.getUpdatedAt()).isAfter(updatedAtBefore);
    }

    @Test
    void findByIdForUpdateReturnsExistingEquipment() {
        repository.saveAndFlush(newEquipment("EQ-LOCK-001", "SN-LOCK-001"));

        Equipment found = repository.findByIdForUpdate("EQ-LOCK-001").orElseThrow();

        assertThat(found.getEquipmentId()).isEqualTo("EQ-LOCK-001");
        assertThat(found.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
    }

    @Test
    void findByIdForUpdateReturnsEmptyForMissingEquipment() {
        assertThat(repository.findByIdForUpdate("EQ-NOT-FOUND")).isEmpty();
    }
}