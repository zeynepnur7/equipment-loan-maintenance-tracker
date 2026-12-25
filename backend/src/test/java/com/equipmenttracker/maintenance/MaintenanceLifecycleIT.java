package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.LoanException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;
import java.util.concurrent.*;
import com.equipmenttracker.equipment.service.EquipmentRetirementService;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MaintenanceLifecycleIT {

    @Autowired
    private MaintenanceService service;

    @Autowired
    private EquipmentRetirementService retirementService;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private String equipmentId;
    private String maintenanceId;

    @BeforeEach
    void setUp() {
        equipmentId = UUID.randomUUID().toString();

        Equipment equipment = new Equipment(
                equipmentId, "Test Equipment",
                "Laboratory", "Lab-1");

        equipmentRepository.saveAndFlush(equipment);

        MaintenanceRecord record = service.createManualMaintenance(
                equipmentId, "Inspection required", "TECHNICIAN");

        maintenanceId = record.getMaintenanceId();
    }

    @AfterEach
    void cleanUp() {
        if (equipmentId != null) {
            maintenanceRepository.deleteAll(
                    maintenanceRepository
                            .findByEquipmentIdOrderByCreatedAtDesc(equipmentId));

            equipmentRepository.deleteById(equipmentId);
        }
    }

    private MaintenanceRecord reloadRecord() {
        return maintenanceRepository.findById(maintenanceId)
                .orElseThrow();
    }

    private EquipmentStatus equipmentStatus() {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow().getStatus();
    }

    private void startMaintenance() {
        service.startMaintenance(
                maintenanceId, "TECHNICIAN-1", "TECHNICIAN");
    }

    @Test
    void shouldPersistMaintenanceStart() {
        startMaintenance();

        MaintenanceRecord record = reloadRecord();

        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
        assertNotNull(record.getStartDate());
        assertEquals("TECHNICIAN-1", record.getTechnicianId());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentStatus());
    }

    @Test
    void shouldPersistUpdatedMaintenanceDetails() {
        startMaintenance();

        service.updateMaintenance(
                maintenanceId, "Repair completed",
                "Component replaced", "TECHNICIAN");

        MaintenanceRecord record = reloadRecord();

        assertEquals("Repair completed", record.getDescription());
        assertEquals("Component replaced", record.getNotes());
        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentStatus());
    }

    @Test
    void shouldCompleteMaintenanceAndReleaseEquipment() {
        startMaintenance();

        service.completeMaintenance(maintenanceId, "TECHNICIAN");

        MaintenanceRecord record = reloadRecord();

        assertEquals(MaintenanceStatus.COMPLETED, record.getStatus());
        assertNotNull(record.getCompletionDate());
        assertFalse(record.getCompletionDate()
                .isBefore(record.getStartDate()));

        assertEquals(EquipmentStatus.AVAILABLE, equipmentStatus());
    }

    @Test
    void shouldRollbackCompletionAndEquipmentStatus() {
        startMaintenance();

        assertThrows(IllegalStateException.class, () ->
                transactionTemplate.executeWithoutResult(status -> {
                    service.completeMaintenance(
                            maintenanceId, "TECHNICIAN");

                    throw new IllegalStateException("Simulated failure");
                }));

        MaintenanceRecord record = reloadRecord();

        assertEquals(MaintenanceStatus.IN_PROGRESS, record.getStatus());
        assertNull(record.getCompletionDate());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentStatus());
    }

    @Test
    void shouldRejectCompletionWithoutStarting() {
        assertThrows(LoanException.class,
                () -> service.completeMaintenance(
                        maintenanceId, "TECHNICIAN"));

        assertEquals(MaintenanceStatus.OPEN, reloadRecord().getStatus());
        assertNull(reloadRecord().getCompletionDate());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentStatus());
    }

    @Test
    void shouldRejectUnauthorizedCompletionWithoutChanges() {
        startMaintenance();

        assertThrows(LoanException.class,
                () -> service.completeMaintenance(
                        maintenanceId, "LAB_MANAGER"));

        assertEquals(MaintenanceStatus.IN_PROGRESS,
                reloadRecord().getStatus());

        assertNull(reloadRecord().getCompletionDate());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentStatus());
    }

    private boolean attemptCompletion() {
        try {
            service.completeMaintenance(maintenanceId, "TECHNICIAN");
            return true;
        } catch (LoanException ex) {
            assertEquals(HttpStatus.CONFLICT, ex.getStatus());
            return false;
        }
    }

    @Test
    void shouldAllowOnlyOneConcurrentCompletion() throws Exception {
        startMaintenance();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Future<Boolean> first = executor.submit(() -> {
                latch.await();
                return attemptCompletion();
            });

            Future<Boolean> second = executor.submit(() -> {
                latch.await();
                return attemptCompletion();
            });

            latch.countDown();

            assertNotEquals(
                    first.get(10, TimeUnit.SECONDS),
                    second.get(10, TimeUnit.SECONDS));

            assertEquals(MaintenanceStatus.COMPLETED,
                    reloadRecord().getStatus());
            assertNotNull(reloadRecord().getCompletionDate());
            assertEquals(EquipmentStatus.AVAILABLE, equipmentStatus());

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldPreserveConsistencyDuringCompletionAndRetirement()
            throws Exception {

        startMaintenance();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Future<Boolean> completion = executor.submit(() -> {
                latch.await();
                return attemptCompletion();
            });

            Future<?> retirement = executor.submit(() -> {
                latch.await();
                return retirementService.retire(
                        equipmentId, "LAB_MANAGER");
            });

            latch.countDown();

            boolean completed = completion.get(10, TimeUnit.SECONDS);
            retirement.get(10, TimeUnit.SECONDS);

            MaintenanceRecord record = reloadRecord();

            assertEquals(EquipmentStatus.RETIRED, equipmentStatus());
            assertNotNull(record.getStartDate());
            assertNotNull(record.getCompletionDate());

            if (completed) {
                assertEquals(MaintenanceStatus.COMPLETED,
                        record.getStatus());
            } else {
                assertEquals(MaintenanceStatus.CLOSED_RETIRED,
                        record.getStatus());
            }

        } finally {
            executor.shutdownNow();
        }
    }
}
