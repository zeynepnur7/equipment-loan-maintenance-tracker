package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@SpringBootTest
class WaitingRequestIT {

    @Autowired
    private WaitingRequestService waitingRequestService;

    @Autowired
    private WaitingRequestRepository waitingRequestRepository;

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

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
    void borrowerCanCreateOneOpenWaitingRequestForLoanedItemAndDuplicateIsRejected() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String ownerId = "BORROWER-A-" + UUID.randomUUID();
        String waiterId = "BORROWER-B-" + UUID.randomUUID();

        createAvailableEquipment(equipmentId);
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

        createAvailableEquipment(equipmentId);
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

    @Test
    void databasePartialUniqueIndexRejectsDuplicateOpenRequests() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        createdEquipmentIds.add(equipmentId);

        waitingRequestRepository.saveAndFlush(new WaitingRequest(equipmentId, borrowerId));

        assertThatThrownBy(() -> waitingRequestRepository.saveAndFlush(
                new WaitingRequest(equipmentId, borrowerId)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasStackTraceContaining("uq_open_waiting_request_per_user_equipment");
    }

    @Test
    void creatingLoanClosesBorrowersOpenWaitingRequestInSameTransaction() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String firstBorrower = "BORROWER-A-" + UUID.randomUUID();
        String waiter = "BORROWER-B-" + UUID.randomUUID();

        createAvailableEquipment(equipmentId);
        userCategoryGateway.register(firstBorrower, UserCategory.STUDENT);
        userCategoryGateway.register(waiter, UserCategory.STUDENT);

        LoanResponse firstLoan = loanService.createLoan(
                firstBorrower, "BORROWER", new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(5)));

        WaitingRequestResponse waitingRequest = waitingRequestService.createWaitingRequest(
                waiter, "BORROWER", new CreateWaitingRequest(equipmentId));

        loanService.confirmReturn(
                firstLoan.loanId(), new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");

        loanService.createLoan(
                waiter, "BORROWER", new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(5)));

        WaitingRequest reloaded = waitingRequestRepository.findById(waitingRequest.waitingRequestId())
                .orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(WaitingRequestStatus.CLOSED);
    }
}