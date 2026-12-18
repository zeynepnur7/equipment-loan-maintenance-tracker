package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
class LoanConcurrencyIT {

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:postgresql://localhost:5432/equipment_tracker_test");
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private InMemoryEquipmentGateway equipmentGateway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM loans");
        equipmentGateway.clear();
    }



    @Test
    void partialUniqueIndex_rejectsSecondActiveLoanRowDirectly() {
        String equipmentId = "EQ-INDEX-TEST";
        LocalDate today = LocalDate.now();
        Loan first = new Loan(equipmentId, "BORROWER-1", today, today.plusDays(7));
        Loan second = new Loan(equipmentId, "BORROWER-2", today, today.plusDays(7));

        loanRepository.saveAndFlush(first);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> loanRepository.saveAndFlush(second))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class)
                .hasStackTraceContaining("uq_active_loan_per_equipment");
    }

    @Test
    void simultaneousLoanRequests_createExactlyOneActiveLoan() throws InterruptedException {
        String equipmentId = "EQ-CONCURRENT-1";
        equipmentGateway.register(equipmentId, EquipmentStatus.AVAILABLE);

        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, dueDate);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Runnable task1 = createBorrowerTask("BORROWER-A", request, readyLatch, startLatch, doneLatch,
                    successCount, conflictCount);
            Runnable task2 = createBorrowerTask("BORROWER-B", request, readyLatch, startLatch, doneLatch,
                    successCount, conflictCount);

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
        assertThat(loanRepository.count()).isEqualTo(1);
        assertThat(equipmentGateway.findStatusById(equipmentId))
                .contains(EquipmentStatus.LOANED);
    }

    @org.junit.jupiter.api.RepeatedTest(10)
    void nfr02_twentyConcurrentRequests_createExactlyOneActiveLoan()
            throws InterruptedException {

        int requestCount = 20;
        String equipmentId = "EQ-NFR02";

        equipmentGateway.register(equipmentId, EquipmentStatus.AVAILABLE);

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
                        "BORROWER-NFR02-" + i,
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

        assertThat(loanRepository.count()).isEqualTo(1);

        assertThat(loanRepository.findAll())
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
                loanService.createLoan(borrowerId, "BORROWER", request);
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
        Loan active = new Loan("EQ-CNT-1", "BORROWER-CNT", today, today.plusDays(7));
        Loan returnReq = new Loan("EQ-CNT-2", "BORROWER-CNT", today, today.plusDays(7));
        returnReq.setStatus(LoanStatus.RETURN_REQUESTED);
        Loan returned = new Loan("EQ-CNT-3", "BORROWER-CNT", today, today.plusDays(7));
        returned.setStatus(LoanStatus.RETURNED);

        loanRepository.saveAndFlush(active);
        loanRepository.saveAndFlush(returnReq);
        loanRepository.saveAndFlush(returned);

        long count = loanRepository.countByBorrowerIdAndStatusIn(
                "BORROWER-CNT",
                java.util.EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED));

        assertThat(count).isEqualTo(2L);
    }
}