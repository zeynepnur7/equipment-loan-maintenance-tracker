package com.equipmenttracker.equipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

/**
 * EQ-09: Equipment entity defaults (SR-EQ-04, SR-EQ-16).
 */
class EquipmentTest {

    private Equipment newEquipment() {
        return new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
    }

    @Test
    void newEquipmentHasAvailableStatus() {
        Equipment equipment = newEquipment();
        equipment.onCreate();

        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
    }

    @Test
    void onCreateSetsCreatedAtAndUpdatedAt() {
        Instant before = Instant.now();
        Equipment equipment = newEquipment();
        equipment.onCreate();

        assertThat(equipment.getCreatedAt()).isNotNull().isAfterOrEqualTo(before);
        assertThat(equipment.getUpdatedAt()).isEqualTo(equipment.getCreatedAt());
    }

    @Test
    void onUpdateChangesUpdatedAtButNotCreatedAt() throws InterruptedException {
        Equipment equipment = newEquipment();
        equipment.onCreate();
        Instant createdAt = equipment.getCreatedAt();
        Instant firstUpdatedAt = equipment.getUpdatedAt();

        Thread.sleep(5);
        equipment.onUpdate();

        assertThat(equipment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(equipment.getUpdatedAt()).isAfter(firstUpdatedAt);
    }
}