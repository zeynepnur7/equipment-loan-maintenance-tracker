package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@SpringBootTest
class LoanConcurrencyIT {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EquipmentGateway equipmentGateway;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private final List<String> createdEquipmentIds = new ArrayList<>();

    private String newEquipmentId() {
        String id = "EQ-" + UUID.randomUUID();
        createdEquipmentIds.add(id);
        return id;
    }

    private String createAvailableEquipment() {
        String equipmentId = newEquipmentId();

        equipmentRepository.saveAndFlush(
                new Equipment(
                        equipmentId,
                        "Test Equipment",
                        "Electronics",
                        "Test Laboratory"));

        return equipmentId;
    }

    @AfterEach
    void cleanUp() {
        loanRepository.deleteAll(
                loanRepository.findAll().stream()
                        .filter(loan -> createdEquipmentIds
                                .contains(loan.getEquipmentId()))
                        .toList());

        equipmentRepository.deleteAllById(createdEquipmentIds);
    }

    @Test
    void partialUniqueIndex_rejectsSecondActiveLoanRowDirectly() {

        String equipmentId = createAvailableEquipment();
        LocalDate today = LocalDate.now();

        Loan first = new Loan(
                equipmentId,
                "BORROWER-" + UUID.randomUUID(),
                today,
                today.plusDays(7));

        Loan second = new Loan(
                equipmentId,
                "BORROWER-" + UUID.randomUUID(),
                today,
                today.plusDays(7));

        loanRepository.saveAndFlush(first);

        assertThatThrownBy(() -> loanRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasStackTraceContaining("uq_active_loan_per_equipment");
    }

    @Test
    void simultaneousLoanRequests_createExactlyOneActiveLoan()
            throws InterruptedException {

        String equipmentId = createAvailableEquipment();

        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request =
                new CreateLoanRequest(equipmentId, dueDate);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Runnable task1 = createBorrowerTask(
                    "BORROWER-A-" + UUID.randomUUID(),
                    request,
                    readyLatch,
                    startLatch,
                    doneLatch,
                    successCount,
                    conflictCount);

            Runnable task2 = createBorrowerTask(
                    "BORROWER-B-" + UUID.randomUUID(),
                    request,
                    readyLatch,
                    startLatch,
                    doneLatch,
                    successCount,
                    conflictCount);

            executor.submit(task1);
            executor.submit(task2);

            assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();

            startLatch.countDown();

            assertThat(doneLatch.await(10, TimeUnit.SECONDS)).isTrue();

        } finally {
            executor.shutdownNow();
        }

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(conflictCount.get()).isEqualTo(1);

        assertThat(loanRepository.findAll().stream()
                .filter(loan -> equipmentId.equals(loan.getEquipmentId()))
                .count()).isEqualTo(1L);

        assertThat(equipmentGateway.findStatusById(equipmentId))
                .contains(EquipmentStatus.LOANED);
    }

    @org.junit.jupiter.api.RepeatedTest(10)
    void nfr02_twentyConcurrentRequests_createExactlyOneActiveLoan()
            throws InterruptedException {

        int requestCount = 20;
        String equipmentId = createAvailableEquipment();

        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, dueDate);

        CountDownLatch readyLatch = new CountDownLatch(requestCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(requestCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        ExecutorService executor =
                Executors.newFixedThreadPool(requestCount);

        try {
            for (int i = 0; i < requestCount; i++) {
                executor.submit(createBorrowerTask(
                        "BORROWER-NFR02-" + UUID.randomUUID(),
                        request,
                        readyLatch,
                        startLatch,
                        doneLatch,
                        successCount,
                        conflictCount));
            }

            assertThat(readyLatch.await(10, TimeUnit.SECONDS))
                    .isTrue();

            startLatch.countDown();

            assertThat(doneLatch.await(60, TimeUnit.SECONDS))
                    .isTrue();

        } finally {
            executor.shutdownNow();
            assertThat(executor.awaitTermination(10, TimeUnit.SECONDS))
                    .isTrue();
        }

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(conflictCount.get()).isEqualTo(19);

        assertThat(loanRepository.findAll().stream()
                .filter(loan -> equipmentId.equals(loan.getEquipmentId()))
                .toList())
                .singleElement()
                .satisfies(loan ->
                        assertThat(loan.getStatus())
                                .isEqualTo(LoanStatus.ACTIVE));

        assertThat(equipmentGateway.findStatusById(equipmentId))
                .contains(EquipmentStatus.LOANED);
    }


    private Runnable createBorrowerTask(
            String borrowerId,
            CreateLoanRequest request,
            CountDownLatch readyLatch,
            CountDownLatch startLatch,
            CountDownLatch doneLatch,
            AtomicInteger successCount,
            AtomicInteger conflictCount) {

        return () -> {
            readyLatch.countDown();

            try {
                startLatch.await();

                loanService.createLoan(
                        borrowerId,
                        "BORROWER",
                        request);

                successCount.incrementAndGet();

            } catch (LoanException ex) {
                if (ex.getStatus() == HttpStatus.CONFLICT) {
                    conflictCount.incrementAndGet();
                }

            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();

            } finally {
                doneLatch.countDown();
            }
        };
    }

    @Test
    void countByBorrowerIdAndStatusIn_countsActiveAndReturnRequestedOnly() {

        LocalDate today = LocalDate.now();
        String borrowerId = "BORROWER-" + UUID.randomUUID();

        Loan active = new Loan(
                createAvailableEquipment(),
                borrowerId,
                today,
                today.plusDays(7));

        Loan returnReq = new Loan(
                createAvailableEquipment(),
                borrowerId,
                today,
                today.plusDays(7));

        returnReq.markReturnRequested();

        Loan returned = new Loan(
                createAvailableEquipment(),
                borrowerId,
                today,
                today.plusDays(7));

        returned.markReturned(today, ReturnCondition.GOOD);

        loanRepository.saveAndFlush(active);
        loanRepository.saveAndFlush(returnReq);
        loanRepository.saveAndFlush(returned);

        long count = loanRepository.countByBorrowerIdAndStatusIn(
                borrowerId,
                EnumSet.of(
                        LoanStatus.ACTIVE,
                        LoanStatus.RETURN_REQUESTED));

        assertThat(count).isEqualTo(2L);
    }
}
