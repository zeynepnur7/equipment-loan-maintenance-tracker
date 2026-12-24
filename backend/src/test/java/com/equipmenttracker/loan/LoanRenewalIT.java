package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;

@SpringBootTest
@Import(LoanRenewalIT.FixedClockConfig.class)
class LoanRenewalIT {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return FIXED_CLOCK;
        }
    }

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private WaitingRequestService waitingRequestService;

    @Autowired
    private WaitingRequestRepository waitingRequestRepository;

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
        if (createdEquipmentIds.isEmpty()) {
            return;
        }
        waitingRequestRepository.deleteAll(
                waitingRequestRepository.findAll().stream()
                        .filter(wr -> createdEquipmentIds.contains(wr.getEquipmentId()))
                        .toList());
        loanRepository.deleteAll(
                loanRepository.findAll().stream()
                        .filter(loan -> createdEquipmentIds.contains(loan.getEquipmentId()))
                        .toList());
        equipmentRepository.deleteAllById(createdEquipmentIds);
        createdEquipmentIds.clear();
    }

    @Test
    void borrowerCanRenewActiveLoanOnceAndSecondRenewalIsRejected() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        LocalDate initialDueDate = TODAY.plusDays(7);

        createAvailableEquipment(equipmentId);
        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(equipmentId, initialDueDate));

        LoanResponse renewed = loanService.renewLoan(created.loanId(), borrowerId, "BORROWER");

        assertThat(renewed.dueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(renewed.renewed()).isTrue();

        Loan reloadedAfterRenew = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(reloadedAfterRenew.getDueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(reloadedAfterRenew.isRenewed()).isTrue();

        assertThatThrownBy(() -> loanService.renewLoan(created.loanId(), borrowerId, "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("NOT_RENEWABLE");
                });

        Loan reloadedAfterReject = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(reloadedAfterReject.getDueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(reloadedAfterReject.isRenewed()).isTrue();
    }

    // CHG-01 (v2): replaces v1_borrowerCanRenewEvenWhenAnotherBorrowerHasOpenWaitingRequest (SC-04 / §12 change trail).
    @Test
    void chg01_borrowerCannotRenewWhenAnotherBorrowerHasOpenWaitingRequest() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        String waiterId = "WAITER-" + UUID.randomUUID();
        LocalDate initialDueDate = TODAY.plusDays(7);

        createAvailableEquipment(equipmentId);
        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        userCategoryGateway.register(waiterId, UserCategory.STUDENT);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(equipmentId, initialDueDate));

        WaitingRequestResponse waitingRequest = waitingRequestService.createWaitingRequest(
                waiterId, "BORROWER", new CreateWaitingRequest(equipmentId));
        assertThat(waitingRequest.status()).isEqualTo(WaitingRequestStatus.OPEN);

        assertThatThrownBy(() -> loanService.renewLoan(created.loanId(), borrowerId, "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("WAITING_REQUEST_EXISTS");
                });

        Loan reloadedLoan = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(reloadedLoan.getDueDate()).isEqualTo(initialDueDate);
        assertThat(reloadedLoan.isRenewed()).isFalse();

        WaitingRequest reloadedWait = waitingRequestRepository
                .findById(waitingRequest.waitingRequestId())
                .orElseThrow();
        assertThat(reloadedWait.getStatus()).isEqualTo(WaitingRequestStatus.OPEN);
    }

    @Test
    void borrowerCanRenewWhenOtherBorrowersWaitingRequestIsClosed() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        String waiterId = "WAITER-" + UUID.randomUUID();
        LocalDate initialDueDate = TODAY.plusDays(7);

        createAvailableEquipment(equipmentId);
        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        userCategoryGateway.register(waiterId, UserCategory.STUDENT);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(equipmentId, initialDueDate));

        WaitingRequestResponse waitingRequest = waitingRequestService.createWaitingRequest(
                waiterId, "BORROWER", new CreateWaitingRequest(equipmentId));
        WaitingRequest storedRequest = waitingRequestRepository
                .findById(waitingRequest.waitingRequestId())
                .orElseThrow();
        storedRequest.close();
        waitingRequestRepository.saveAndFlush(storedRequest);

        LoanResponse renewed = loanService.renewLoan(created.loanId(), borrowerId, "BORROWER");
        assertThat(renewed.dueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(renewed.renewed()).isTrue();

        Loan reloadedLoan = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(reloadedLoan.getDueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(reloadedLoan.isRenewed()).isTrue();
    }

    @Test
    void borrowerCanRenewWhenOnlyOwnOpenWaitingRequestExists() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        LocalDate initialDueDate = TODAY.plusDays(7);

        createAvailableEquipment(equipmentId);
        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(equipmentId, initialDueDate));

        // Seed directly to bypass WaitingRequestService's own-loan guard and exercise BorrowerIdNot in PostgreSQL.
        waitingRequestRepository.saveAndFlush(new WaitingRequest(equipmentId, borrowerId));

        LoanResponse renewed = loanService.renewLoan(created.loanId(), borrowerId, "BORROWER");
        assertThat(renewed.dueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(renewed.renewed()).isTrue();

        Loan reloadedLoan = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(reloadedLoan.getDueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(reloadedLoan.isRenewed()).isTrue();
    }
}