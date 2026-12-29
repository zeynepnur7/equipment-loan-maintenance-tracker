package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.loan.EquipmentGateway;
import com.equipmenttracker.loan.LoanException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceLifecycleServiceTest {

    @Mock
    private MaintenanceRepository repository;

    @Mock
    private EquipmentGateway gateway;

    private MaintenanceService service;

    private final java.time.Clock clock = java.time.Clock.fixed(
            java.time.Instant.parse("2026-12-29T10:00:00Z"),
            java.time.ZoneOffset.UTC);

    @BeforeEach
    void configureService() {
        service = new MaintenanceService(
                repository, gateway, clock);
    }

    private final MaintenanceRecord record =
            new MaintenanceRecord("EQ-001", "Inspection required");

    private void mockRecordLookup() {
        when(repository.findEquipmentIdByMaintenanceId(
                record.getMaintenanceId()))
                .thenReturn(Optional.of("EQ-001"));

        when(gateway.findStatusById("EQ-001"))
                .thenReturn(Optional.of(EquipmentStatus.MAINTENANCE));

        when(repository.findById(record.getMaintenanceId()))
                .thenReturn(Optional.of(record));
    }

    private void mockSave() {
        when(repository.saveAndFlush(record)).thenReturn(record);
    }

    @Test
    void shouldStartMaintenance() {
        mockRecordLookup();
        mockSave();

        MaintenanceRecord result = service.startMaintenance(
                record.getMaintenanceId(),
                "TECHNICIAN-1", "TECHNICIAN");

        assertEquals(MaintenanceStatus.IN_PROGRESS, result.getStatus());
        assertEquals(LocalDateTime.now(clock), result.getStartDate());
        assertEquals("TECHNICIAN-1", result.getTechnicianId());

        verify(repository).saveAndFlush(record);
        verify(gateway, never()).updateStatus(anyString(), any());
    }

    @Test
    void shouldUpdateMaintenance() {
        record.start(LocalDateTime.now(clock).minusHours(1), "TECHNICIAN-1");
        mockRecordLookup();
        mockSave();

        MaintenanceRecord result = service.updateMaintenance(
                record.getMaintenanceId(),
                "Repaired", "Component replaced", "TECHNICIAN");

        assertEquals("Repaired", result.getDescription());
        assertEquals("Component replaced", result.getNotes());
        assertEquals(MaintenanceStatus.IN_PROGRESS, result.getStatus());

        verify(gateway, never()).updateStatus(anyString(), any());
    }

    @Test
    void shouldCompleteMaintenanceAndReleaseEquipment() {
        record.start(LocalDateTime.now(clock).minusHours(1), "TECHNICIAN-1");
        mockRecordLookup();
        mockSave();

        MaintenanceRecord result = service.completeMaintenance(
                record.getMaintenanceId(), "TECHNICIAN");

        assertEquals(MaintenanceStatus.COMPLETED, result.getStatus());
        assertEquals(LocalDateTime.now(clock), result.getCompletionDate());

        verify(repository).saveAndFlush(record);
        verify(gateway).updateStatus("EQ-001", EquipmentStatus.AVAILABLE);
    }

    @Test
    void shouldRejectCompletionFromOpen() {
        mockRecordLookup();

        assertThrows(LoanException.class,
                () -> service.completeMaintenance(
                        record.getMaintenanceId(), "TECHNICIAN"));

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        assertNull(record.getCompletionDate());

        verify(repository, never()).saveAndFlush(any());
        verify(gateway, never()).updateStatus(anyString(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"BORROWER", "LAB_MANAGER", "ADMIN", ""})
    void shouldRejectUnauthorizedOperations(String role) {
        LoanException startError = assertThrows(LoanException.class,
                () -> service.startMaintenance(
                        record.getMaintenanceId(), "USER-1", role));

        LoanException updateError = assertThrows(LoanException.class,
                () -> service.updateMaintenance(
                        record.getMaintenanceId(), "Changed", "Notes", role));

        LoanException completeError = assertThrows(LoanException.class,
                () -> service.completeMaintenance(
                        record.getMaintenanceId(), role));

        assertEquals(HttpStatus.FORBIDDEN, startError.getStatus());
        assertEquals(HttpStatus.FORBIDDEN, updateError.getStatus());
        assertEquals(HttpStatus.FORBIDDEN, completeError.getStatus());

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());
        verifyNoInteractions(repository, gateway);
    }

    @Test
    void shouldRejectMissingMaintenanceRecord() {
        when(repository.findEquipmentIdByMaintenanceId("missing"))
                .thenReturn(Optional.empty());

        assertThrows(LoanException.class,
                () -> service.startMaintenance(
                        "missing", "TECHNICIAN-1", "TECHNICIAN"));

        verifyNoInteractions(gateway);
    }

    @Test
    void shouldRejectOperationOnRetiredEquipment() {
        when(repository.findEquipmentIdByMaintenanceId(
                record.getMaintenanceId()))
                .thenReturn(Optional.of("EQ-001"));

        when(gateway.findStatusById("EQ-001"))
                .thenReturn(Optional.of(EquipmentStatus.RETIRED));

        assertThrows(LoanException.class,
                () -> service.startMaintenance(
                        record.getMaintenanceId(),
                        "TECHNICIAN-1", "TECHNICIAN"));

        assertEquals(MaintenanceStatus.OPEN, record.getStatus());

        verify(repository, never()).saveAndFlush(any());
        verify(gateway, never()).updateStatus(anyString(), any());
    }

    @Test
    void shouldRejectInvalidDescription() {
        record.start(LocalDateTime.now(clock).minusHours(1), "TECHNICIAN-1");
        mockRecordLookup();

        assertThrows(LoanException.class,
                () -> service.updateMaintenance(
                        record.getMaintenanceId(), "", "Notes", "TECHNICIAN"));

        assertEquals("Inspection required", record.getDescription());
        verify(repository, never()).saveAndFlush(any());
    }
}
