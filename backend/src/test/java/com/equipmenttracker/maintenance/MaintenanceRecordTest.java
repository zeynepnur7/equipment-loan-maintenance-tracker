package com.equipmenttracker.maintenance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaintenanceRecordTest {

    @Test
    void newManualRecordShouldHaveOpenStatus() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001",
                "Equipment requires inspection"
        );

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertEquals(MaintenanceOrigin.MANUAL, record.getOrigin());
    }

    @Test
    void newRecordShouldHaveUniqueId() {
        MaintenanceRecord first = new MaintenanceRecord(
                "EQ-001", "Inspection"
        );

        MaintenanceRecord second = new MaintenanceRecord(
                "EQ-002", "Repair"
        );

        assertNotNull(first.getMaintenanceId());
        assertNotNull(second.getMaintenanceId());
        assertNotEquals(
                first.getMaintenanceId(),
                second.getMaintenanceId()
        );
    }

    @Test
    void newRecordShouldHaveNoStartOrCompletionDate() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Inspection"
        );

        assertNull(record.getStartDate());
        assertNull(record.getCompletionDate());
    }

        @Test
    void shouldRejectNullEquipmentId() {
        assertThrows(IllegalArgumentException.class,
                () -> new MaintenanceRecord(null, "Inspection"));
    }

    @Test
    void shouldRejectBlankEquipmentId() {
        assertThrows(IllegalArgumentException.class,
                () -> new MaintenanceRecord(" ", "Inspection"));
    }

    @Test
    void shouldRejectNullDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new MaintenanceRecord("EQ-001", null));
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new MaintenanceRecord("EQ-001", " "));
    }

        @Test
    void manualRecordShouldHaveNoRelatedLoan() {
        MaintenanceRecord record =
                new MaintenanceRecord("EQ-001", "Inspection");

        assertNull(record.getLoan());
    }

    @Test
    void shouldPreserveEquipmentIdAndDescription() {
        MaintenanceRecord record =
                new MaintenanceRecord("EQ-001", "Inspection");

        assertEquals("EQ-001", record.getEquipmentId());
        assertEquals("Inspection", record.getDescription());
    }

    @Test
    void shouldInitializeTimestampsOnPersist() {
        MaintenanceRecord record =
                new MaintenanceRecord("EQ-001", "Inspection");

        record.onCreate();

        assertNotNull(record.getCreatedAt());
        assertNotNull(record.getUpdatedAt());
        assertEquals(record.getCreatedAt(), record.getUpdatedAt());
    }

        @Test
    void damagedReturnShouldCreateOpenMaintenanceRecord() {
        com.equipmenttracker.loan.Loan loan =
                new com.equipmenttracker.loan.Loan(
                        "EQ-001",
                        "USER-001",
                        java.time.LocalDate.now(),
                        java.time.LocalDate.now().plusDays(7));

        loan.setStatus(
                com.equipmenttracker.loan.LoanStatus.RETURNED);

        MaintenanceRecord record =
                MaintenanceRecord.fromDamagedReturn(
                        loan, "Equipment returned damaged");

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertEquals(MaintenanceOrigin.DAMAGED_RETURN, record.getOrigin());
        assertEquals("EQ-001", record.getEquipmentId());
        assertEquals(loan, record.getLoan());
    }
        @Test
    void damagedReturnShouldRejectNullLoan() {
        assertThrows(IllegalArgumentException.class,
                () -> MaintenanceRecord.fromDamagedReturn(
                        null, "Damaged equipment"));
    }

    @Test
    void damagedReturnShouldRejectActiveLoan() {
        com.equipmenttracker.loan.Loan loan =
                new com.equipmenttracker.loan.Loan(
                        "EQ-001",
                        "USER-001",
                        java.time.LocalDate.now(),
                        java.time.LocalDate.now().plusDays(7));

        assertThrows(IllegalArgumentException.class,
                () -> MaintenanceRecord.fromDamagedReturn(
                        loan, "Damaged equipment"));
    }
}