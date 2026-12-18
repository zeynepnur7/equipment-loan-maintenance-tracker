package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.loan.LoanService;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.CreateLoanRequest;
import com.equipmenttracker.loan.LoanStatus;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MaintenanceServiceIT {

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private final String equipmentId = "EQ-" + UUID.randomUUID();

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @AfterEach
    void cleanUp() {
        maintenanceRepository.deleteAll(
            maintenanceRepository
                    .findByEquipmentIdOrderByCreatedAtDesc(equipmentId));

        loanRepository.deleteAll(
            loanRepository.findAll().stream()
                    .filter(loan -> equipmentId.equals(loan.getEquipmentId()))
                    .toList());

        equipmentRepository.deleteById(equipmentId);
    }

    private void createAvailableEquipment() {
        equipmentRepository.saveAndFlush(
                new Equipment(
                        equipmentId,
                        "Test Equipment",
                        "Electronics",
                        "Test Laboratory"));
    }

    @Test
    void shouldPersistManualMaintenanceAndUpdateEquipmentStatus() {

        createAvailableEquipment();

        MaintenanceRecord created =
                maintenanceService.createManualMaintenance(
                        equipmentId,
                        "Requires inspection",
                        "TECHNICIAN");

        MaintenanceRecord persisted =
                maintenanceRepository.findById(
                        created.getMaintenanceId()).orElseThrow();

        Equipment equipment =
                equipmentRepository.findById(equipmentId).orElseThrow();

        assertThat(persisted.getEquipmentId()).isEqualTo(equipmentId);
        assertThat(persisted.getDescription()).isEqualTo("Requires inspection");
        assertThat(persisted.getStatus()).isEqualTo(MaintenanceStatus.OPEN);
        assertThat(persisted.getOrigin()).isEqualTo(MaintenanceOrigin.MANUAL);
        assertThat(persisted.getLoan()).isNull();

        assertThat(equipment.getStatus())
                .isEqualTo(EquipmentStatus.MAINTENANCE);
    }
    @Test
    void shouldRollbackMaintenanceAndEquipmentStatusOnFailure() {

    createAvailableEquipment();

    TransactionTemplate transactionTemplate =
            new TransactionTemplate(transactionManager);

    assertThatThrownBy(() ->
            transactionTemplate.executeWithoutResult(status -> {

                maintenanceService.createManualMaintenance(
                        equipmentId,
                        "Requires inspection",
                        "TECHNICIAN");

                throw new IllegalStateException("Simulated failure");
            }))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Simulated failure");

    assertThat(maintenanceRepository
            .findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
            .isEmpty();

    Equipment equipment =
            equipmentRepository.findById(equipmentId).orElseThrow();

    assertThat(equipment.getStatus())
            .isEqualTo(EquipmentStatus.AVAILABLE);
    }

    @Test
    void shouldAllowOnlyOneConcurrentMaintenanceRequest() throws Exception {

    createAvailableEquipment();

    CountDownLatch startLatch = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
        Future<Boolean> first = executor.submit(() -> {
            startLatch.await();
            return attemptMaintenance();
        });

        Future<Boolean> second = executor.submit(() -> {
            startLatch.await();
            return attemptMaintenance();
        });

        startLatch.countDown();

        boolean firstResult = first.get(10, TimeUnit.SECONDS);
        boolean secondResult = second.get(10, TimeUnit.SECONDS);

        assertThat(firstResult).isNotEqualTo(secondResult);

        assertThat(maintenanceRepository
                .findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
                .hasSize(1);

        assertThat(equipmentRepository.findById(equipmentId)
                .orElseThrow().getStatus())
                .isEqualTo(EquipmentStatus.MAINTENANCE);

    } finally {
        executor.shutdownNow();
    }
}

private boolean attemptMaintenance() {
    try {
        maintenanceService.createManualMaintenance(
                equipmentId,
                "Concurrent inspection",
                "TECHNICIAN");

        return true;

    } catch (LoanException ex) {
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        return false;
    }
}

@Test
void shouldPreventConcurrentLoanAndMaintenance() throws Exception {

    createAvailableEquipment();

    String borrowerId = "BORROWER-" + UUID.randomUUID();

    CountDownLatch startLatch = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
        Future<Boolean> maintenance = executor.submit(() -> {
            startLatch.await();
            return attemptMaintenance();
        });

        Future<Boolean> loan = executor.submit(() -> {
            startLatch.await();

            try {
                loanService.createLoan(
                        borrowerId,
                        "BORROWER",
                        new CreateLoanRequest(
                                equipmentId,
                                LocalDate.now().plusDays(7)));

                return true;

            } catch (LoanException ex) {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.CONFLICT);
                return false;
            }
        });

        startLatch.countDown();

        boolean maintenanceSuccess =
                maintenance.get(10, TimeUnit.SECONDS);

        boolean loanSuccess =
                loan.get(10, TimeUnit.SECONDS);

        assertThat(maintenanceSuccess).isNotEqualTo(loanSuccess);

        Equipment equipment =
                equipmentRepository.findById(equipmentId).orElseThrow();

        var maintenanceRecords = maintenanceRepository
                .findByEquipmentIdOrderByCreatedAtDesc(equipmentId);

        var loans = loanRepository.findAll().stream()
                .filter(l -> equipmentId.equals(l.getEquipmentId()))
                .toList();

        if (maintenanceSuccess) {
            assertThat(equipment.getStatus())
                    .isEqualTo(EquipmentStatus.MAINTENANCE);

            assertThat(maintenanceRecords).hasSize(1);
            assertThat(loans).isEmpty();

        } else {
            assertThat(equipment.getStatus())
                    .isEqualTo(EquipmentStatus.LOANED);

            assertThat(maintenanceRecords).isEmpty();
            assertThat(loans).hasSize(1);
            assertThat(loans.get(0).getStatus())
                    .isEqualTo(LoanStatus.ACTIVE);
        }

    } finally {
        executor.shutdownNow();
    }
}
}
