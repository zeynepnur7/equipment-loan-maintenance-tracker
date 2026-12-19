package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

@SpringBootTest
class LoanReturnIT {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EquipmentGateway equipmentGateway;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private InMemoryUserCategoryGateway userCategoryGateway;

    private final List<String> createdEquipmentIds = new ArrayList<>();
    private void createAvailableEquipment(String equipmentId) {

    createdEquipmentIds.add(equipmentId);

    equipmentRepository.saveAndFlush(
            new Equipment(
                    equipmentId,
                    "Test Equipment",
                    "Electronics",
                    "Test Laboratory"));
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
    void afterGoodReturnConfirmation_newLoanOnSameEquipmentSucceeds_andReturnedDoesNotCountTowardLimit() {
        String borrowerId = "STUDENT-" + UUID.randomUUID();
        String eq1 = "EQ-" + UUID.randomUUID();
        String eq2 = "EQ-" + UUID.randomUUID();
        LocalDate dueDate = LocalDate.now().plusDays(3);

        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        createAvailableEquipment(eq1);
        createAvailableEquipment(eq2);

        LoanResponse loan1 = loanService.createLoan(borrowerId, "BORROWER", new CreateLoanRequest(eq1, dueDate));
        loanService.createLoan(borrowerId, "BORROWER", new CreateLoanRequest(eq2, dueDate));

        LoanResponse returned = loanService.confirmReturn(
                loan1.loanId(), new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");
        assertThat(returned.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(returned.returnCondition()).isEqualTo(ReturnCondition.GOOD);
        assertThat(equipmentGateway.findStatusById(eq1)).contains(EquipmentStatus.AVAILABLE);

        Loan persistedReturned = loanRepository.findById(loan1.loanId()).orElseThrow();
        assertThat(persistedReturned.getVersion()).isGreaterThan(0L);

        LoanResponse reloaned = loanService.createLoan(borrowerId, "BORROWER", new CreateLoanRequest(eq1, dueDate));
        assertThat(reloaned.status()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void staleUpdateToSameLoan_throwsOptimisticLockingFailureDeterministically() {
        String borrowerId = "USER-" + UUID.randomUUID();
        String eqId = "EQ-" + UUID.randomUUID();
        LocalDate dueDate = LocalDate.now().plusDays(3);

        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        createAvailableEquipment(eqId);

        LoanResponse created = loanService.createLoan(borrowerId, "BORROWER", new CreateLoanRequest(eqId, dueDate));

        // Load the same loan in two separate repository transactions (both detached at version 0)
        Loan firstCopy = loanRepository.findById(created.loanId()).orElseThrow();
        Loan secondCopy = loanRepository.findById(created.loanId()).orElseThrow();

        // First transaction commits RETURNED and increments version to 1
        firstCopy.markReturned(LocalDate.now(), ReturnCondition.GOOD);
        loanRepository.saveAndFlush(firstCopy);

        // Second transaction attempts to overwrite with stale version 0
        secondCopy.markReturnRequested();
        assertThatThrownBy(() -> loanRepository.saveAndFlush(secondCopy))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Loan persisted = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(persisted.getVersion()).isEqualTo(1L);
    }

    @Test
    void concurrentRequestReturnAndConfirmReturn_preventsLostUpdateViaOptimisticLocking() throws Exception {
        String borrowerId = "USER-" + UUID.randomUUID();
        String eqId = "EQ-" + UUID.randomUUID();
        LocalDate dueDate = LocalDate.now().plusDays(3);

        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        createAvailableEquipment(eqId);

        LoanResponse created = loanService.createLoan(borrowerId, "BORROWER", new CreateLoanRequest(eqId, dueDate));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);

            List<Future<Throwable>> futures = new ArrayList<>();
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    loanService.requestReturn(created.loanId(), borrowerId, "BORROWER");
                    return null;
                } catch (Throwable t) {
                    return t;
                }
            }));
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    loanService.confirmReturn(created.loanId(), new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");
                    return null;
                } catch (Throwable t) {
                    return t;
                }
            }));

            ready.await();
            start.countDown();

            Throwable requestResult = futures.get(0).get();
            Throwable confirmResult = futures.get(1).get();

            Loan finalLoan = loanRepository.findById(created.loanId()).orElseThrow();
            EquipmentStatus finalEquipmentStatus = equipmentGateway.findStatusById(eqId).orElseThrow();

            if (finalEquipmentStatus == EquipmentStatus.AVAILABLE) {
                assertThat(finalLoan.getStatus()).isEqualTo(LoanStatus.RETURNED);
                assertThat(confirmResult).isNull();
                if (requestResult != null) {
                    assertThat(requestResult)
                            .satisfiesAnyOf(
                                    ex -> assertThat(ex).isInstanceOf(ObjectOptimisticLockingFailureException.class),
                                    ex -> assertThat(ex)
                                            .isInstanceOf(LoanException.class)
                                            .extracting(e -> ((LoanException) e).getCode())
                                            .isEqualTo("LOAN_NOT_OPEN")
                            );
                }
            } else {
                assertThat(finalLoan.getStatus()).isEqualTo(LoanStatus.RETURN_REQUESTED);
                assertThat(requestResult).isNull();
                assertThat(confirmResult).isInstanceOf(ObjectOptimisticLockingFailureException.class);
            }
        } finally {
            pool.shutdown();
        }
    }
}
