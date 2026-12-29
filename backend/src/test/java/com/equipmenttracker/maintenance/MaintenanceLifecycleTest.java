package com.equipmenttracker.maintenance;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MaintenanceLifecycleTest {

    private final LocalDateTime start =
            LocalDateTime.of(2026, 12, 26, 10, 0);

    private final LocalDateTime end = start.plusHours(2);

    private MaintenanceRecord newRecord() {
        return new MaintenanceRecord("EQ-001", "Inspection required");
    }

    @Test
    void shouldStartOpenMaintenance() {
        MaintenanceRecord record = newRecord();

        record.start(start, "TECHNICIAN-1");

        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
        assertEquals(start, record.getStartDate());
        assertEquals("TECHNICIAN-1", record.getTechnicianId());
        assertNull(record.getCompletionDate());
    }

    @Test
    void shouldUpdateMaintenanceDetails() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");

        record.updateDetails("Repair performed", "Component replaced");

        assertEquals("Repair performed", record.getDescription());
        assertEquals("Component replaced", record.getNotes());
        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
    }

    @Test
    void shouldCompleteInProgressMaintenance() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");

        record.complete(end);

        assertEquals(MaintenanceStatus.COMPLETED, record.getStatus());
        assertEquals(start, record.getStartDate());
        assertEquals(end, record.getCompletionDate());
    }

    @Test
    void shouldRejectDirectCompletionFromOpen() {
        MaintenanceRecord record = newRecord();

        assertThrows(IllegalStateException.class,
                () -> record.complete(end));

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertNull(record.getCompletionDate());
    }

    @Test
    void shouldRejectRepeatedStart() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");

        assertThrows(IllegalStateException.class,
                () -> record.start(end, "TECHNICIAN-2"));

        assertEquals(start, record.getStartDate());
        assertEquals("TECHNICIAN-1", record.getTechnicianId());
    }

    @Test
    void shouldRejectUpdatesAfterCompletion() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");
        record.complete(end);

        assertThrows(IllegalStateException.class,
                () -> record.updateDetails("Changed", "Changed"));

        assertEquals("Inspection required", record.getDescription());
    }

    @Test
    void shouldRejectCompletionBeforeStartDate() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");

        assertThrows(IllegalArgumentException.class,
                () -> record.complete(start.minusMinutes(1)));

        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
        assertNull(record.getCompletionDate());
    }

    @Test
    void shouldRejectStartingRetiredMaintenance() {
        MaintenanceRecord record = newRecord();
        record.closeAsRetired(end);

        assertThrows(IllegalStateException.class,
                () -> record.start(start, "TECHNICIAN-1"));

        assertEquals(MaintenanceStatus.CLOSED_RETIRED, record.getStatus());
    }

    @Test
    void shouldRejectBlankDescription() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");

        assertThrows(IllegalArgumentException.class,
                () -> record.updateDetails(" ", "Notes"));

        assertEquals("Inspection required", record.getDescription());
    }

    @Test
    void shouldRejectMissingTechnician() {
        MaintenanceRecord record = newRecord();

        assertThrows(IllegalArgumentException.class,
                () -> record.start(start, null));

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertNull(record.getStartDate());
    }

    @Test
    void shouldRejectRepeatedCompletion() {
        MaintenanceRecord record = newRecord();
        record.start(start, "TECHNICIAN-1");
        record.complete(end);

        assertThrows(IllegalStateException.class,
                () -> record.complete(end.plusHours(1)));

        assertEquals(end, record.getCompletionDate());
    }
}
