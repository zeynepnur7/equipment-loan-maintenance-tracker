package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class WaitingRequestServiceTest {

    private static final EnumSet<LoanStatus> OPEN_LOAN_STATUSES =
            EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED);

    @Mock
    private WaitingRequestRepository waitingRequestRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EquipmentGateway equipmentGateway;

    private WaitingRequestService service;

    @BeforeEach
    void setUp() {
        service = new WaitingRequestService(
                waitingRequestRepository, loanRepository, equipmentGateway);
    }

    @Test
    void createWaitingRequest_succeedsForLoanedItemHeldByAnotherBorrower() {
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.existsByEquipmentIdAndBorrowerIdAndStatusIn(
                "EQ-1", "BORROWER-2", OPEN_LOAN_STATUSES)).thenReturn(false);
        when(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdAndStatus(
                "EQ-1", "BORROWER-2", WaitingRequestStatus.OPEN)).thenReturn(false);
        when(waitingRequestRepository.saveAndFlush(any(WaitingRequest.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        WaitingRequestResponse response = service.createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-1"));

        assertThat(response.equipmentId()).isEqualTo("EQ-1");
        assertThat(response.borrowerId()).isEqualTo("BORROWER-2");
        assertThat(response.status()).isEqualTo(WaitingRequestStatus.OPEN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"LAB_MANAGER", "TECHNICIAN", "ADMIN"})
    void createWaitingRequest_rejectsNonBorrowerWith403(String role) {
        assertThatThrownBy(() -> service.createWaitingRequest(
                "USER-1", role, new CreateWaitingRequest("EQ-1")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verifyNoInteractions(equipmentGateway, loanRepository, waitingRequestRepository);
    }

    @Test
    void createWaitingRequest_rejectsUnknownEquipmentWith404() {
        when(equipmentGateway.findStatusById("EQ-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-404")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(loanEx.getCode()).isEqualTo("EQUIPMENT_NOT_FOUND");
                });

        verify(waitingRequestRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @EnumSource(value = EquipmentStatus.class, names = {"AVAILABLE", "MAINTENANCE", "RETIRED"})
    void createWaitingRequest_rejectsNonLoanedEquipmentWith409(EquipmentStatus status) {
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(status));

        assertThatThrownBy(() -> service.createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-1")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("EQUIPMENT_NOT_LOANED");
                });

        verify(waitingRequestRepository, never()).saveAndFlush(any());
    }

    @Test
    void createWaitingRequest_rejectsBorrowerWaitingForOwnLoan() {
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.existsByEquipmentIdAndBorrowerIdAndStatusIn(
                "EQ-1", "BORROWER-1", OPEN_LOAN_STATUSES)).thenReturn(true);

        assertThatThrownBy(() -> service.createWaitingRequest(
                "BORROWER-1", "BORROWER", new CreateWaitingRequest("EQ-1")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("CANNOT_WAIT_FOR_OWN_LOAN");
                });

        verify(waitingRequestRepository, never()).saveAndFlush(any());
    }

    @Test
    void createWaitingRequest_rejectsDuplicateOpenRequest() {
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.existsByEquipmentIdAndBorrowerIdAndStatusIn(
                "EQ-1", "BORROWER-2", OPEN_LOAN_STATUSES)).thenReturn(false);
        when(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdAndStatus(
                "EQ-1", "BORROWER-2", WaitingRequestStatus.OPEN)).thenReturn(true);

        assertThatThrownBy(() -> service.createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-1")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("WAITING_REQUEST_ALREADY_EXISTS");
                });

        verify(waitingRequestRepository, never()).saveAndFlush(any());
    }

    @Test
    void createWaitingRequest_mapsUniqueConstraintViolationToAlreadyExists() {
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.existsByEquipmentIdAndBorrowerIdAndStatusIn(
                eq("EQ-1"), eq("BORROWER-2"), eq(OPEN_LOAN_STATUSES))).thenReturn(false);
        when(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdAndStatus(
                "EQ-1", "BORROWER-2", WaitingRequestStatus.OPEN)).thenReturn(false);
        when(waitingRequestRepository.saveAndFlush(any(WaitingRequest.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "uq_open_waiting_request_per_user_equipment"));

        assertThatThrownBy(() -> service.createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-1")))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("WAITING_REQUEST_ALREADY_EXISTS");
                });
    }
}