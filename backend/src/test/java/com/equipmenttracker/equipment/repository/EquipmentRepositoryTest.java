package com.equipmenttracker.equipment.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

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
}