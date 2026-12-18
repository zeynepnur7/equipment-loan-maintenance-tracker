package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class WaitingRequestIT {

    @Autowired
    private WaitingRequestService waitingRequestService;

    @Autowired
    private WaitingRequestRepository waitingRequestRepository;

    @Autowired
    private LoanService loanService;

    @Autowired
    private InMemoryEquipmentGateway equipmentGateway;

    @Autowired
    private InMemoryUserCategoryGateway userCategoryGateway;

    @Test
    void borrowerCanCreateOneOpenWaitingRequestForLoanedItemAndDuplicateIsRejected() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String ownerId = "BORROWER-A-" + UUID.randomUUID();
        String waiterId = "BORROWER-B-" + UUID.randomUUID();

        equipmentGateway.register(equipmentId, EquipmentStatus.AVAILABLE);
        userCategoryGateway.register(ownerId, UserCategory.STUDENT);
        loanService.createLoan(
                ownerId, "BORROWER", new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(5)));

        WaitingRequestResponse created = waitingRequestService.createWaitingRequest(
                waiterId, "BORROWER", new CreateWaitingRequest(equipmentId));

        assertThat(created.status()).isEqualTo(WaitingRequestStatus.OPEN);
        assertThat(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdNotAndStatus(
                equipmentId, ownerId, WaitingRequestStatus.OPEN)).isTrue();

        assertThatThrownBy(() -> waitingRequestService.createWaitingRequest(
                waiterId, "BORROWER", new CreateWaitingRequest(equipmentId)))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("WAITING_REQUEST_ALREADY_EXISTS");
                });
    }

    @Test
    void borrowerCannotCreateWaitingRequestForOwnLoan() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String ownerId = "BORROWER-A-" + UUID.randomUUID();

        equipmentGateway.register(equipmentId, EquipmentStatus.AVAILABLE);
        userCategoryGateway.register(ownerId, UserCategory.STUDENT);
        loanService.createLoan(
                ownerId, "BORROWER", new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(5)));

        assertThatThrownBy(() -> waitingRequestService.createWaitingRequest(
                ownerId, "BORROWER", new CreateWaitingRequest(equipmentId)))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("CANNOT_WAIT_FOR_OWN_LOAN");
                });
    }
}