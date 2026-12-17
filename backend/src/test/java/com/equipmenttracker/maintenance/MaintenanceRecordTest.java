package com.equipmenttracker.maintenance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import com.equipmenttracker.loan.Loan;
import com.equipmenttracker.loan.LoanStatus;
import com.equipmenttracker.loan.ReturnCondition;

import org.junit.jupiter.api.Test;

class MaintenanceRecordTest {

    @Test
    void newManualRecordShouldHaveOpenStatus() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Equipment requires inspection");

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertEquals(MaintenanceOrigin.MANUAL, record.getOrigin());
    }

    @Test
    void newRecordShouldHaveUniqueId() {
        MaintenanceRecord first = new MaintenanceRecord(
                "EQ-001", "Inspection");

        MaintenanceRecord second = new MaintenanceRecord(
                "EQ-002", "Repair");

        assertNotNull(first.getMaintenanceId());
        assertNotNull(second.getMaintenanceId());

        assertNotEquals(
                first.getMaintenanceId(),
                second.getMaintenanceId());
    }

    @Test
    void newRecordShouldHaveNoStartOrCompletionDate() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Inspection");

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
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Inspection");

        assertNull(record.getLoan());
    }

    @Test
    void shouldPreserveEquipmentIdAndDescription() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Inspection");

        assertEquals("EQ-001", record.getEquipmentId());
        assertEquals("Inspection", record.getDescription());
    }

    @Test
    void shouldInitializeTimestampsOnPersist() {
        MaintenanceRecord record = new MaintenanceRecord(
                "EQ-001", "Inspection");

        record.onCreate();

        assertNotNull(record.getCreatedAt());
        assertNotNull(record.getUpdatedAt());
        assertEquals(record.getCreatedAt(), record.getUpdatedAt());
    }

    @Test
    void damagedReturnShouldCreateOpenMaintenanceRecord() {
        Loan loan = new Loan(
                "EQ-001",
                "USER-001",
                LocalDate.now(),
                LocalDate.now().plusDays(7));

        loan.markReturned(LocalDate.now(), ReturnCondition.DAMAGED);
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
        Loan loan = new Loan(
                "EQ-001",
                "USER-001",
                LocalDate.now(),
                LocalDate.now().plusDays(7));

        assertThrows(IllegalArgumentException.class,
                () -> MaintenanceRecord.fromDamagedReturn(
                        loan, "Damaged equipment"));
    }
}
