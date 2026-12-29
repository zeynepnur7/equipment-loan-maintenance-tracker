package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EquipmentGateway equipmentGateway;

    @Mock
    private UserCategoryGateway userCategoryGateway;

    @Mock
    private WaitingRequestRepository waitingRequestRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Spy
    private Clock clock = Clock.systemDefaultZone();

    @InjectMocks
    private LoanService loanService;

    @Test
    void createLoan_succeedsForBorrowerWithAvailableEquipment() {
        String equipmentId = "EQ-001";
        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, dueDate);

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("USER-1"))
                .thenReturn(UserCategory.STUDENT);
        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = loanService.createLoan("USER-1", "BORROWER", request);

        assertThat(response.equipmentId()).isEqualTo(equipmentId);
        assertThat(response.borrowerId()).isEqualTo("USER-1");
        assertThat(response.dueDate()).isEqualTo(dueDate);
        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        verify(equipmentGateway).updateStatus(equipmentId, EquipmentStatus.LOANED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"LAB_MANAGER", "MAINTENANCE_TECHNICIAN", "ADMIN"})
    void createLoan_rejectsNonBorrowerWith403(String role) {
        CreateLoanRequest request = new CreateLoanRequest("EQ-001", LocalDate.now().plusDays(7));

        assertThatThrownBy(() -> loanService.createLoan("USER-2", role, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = EquipmentStatus.class, names = {"LOANED", "MAINTENANCE", "RETIRED"})
    void createLoan_rejectsUnavailableEquipmentWith409(EquipmentStatus status) {
        String equipmentId = "EQ-002";
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(7));

        when(equipmentGateway.findStatusById(equipmentId)).thenReturn(Optional.of(status));

        assertThatThrownBy(() -> loanService.createLoan("USER-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("EQUIPMENT_UNAVAILABLE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void createLoan_mapsUniqueConstraintViolationToAlreadyLoaned() {
        String equipmentId = "EQ-003";
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(7));

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("USER-1"))
                .thenReturn(UserCategory.STUDENT);
        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenThrow(new DataIntegrityViolationException("uq_active_loan_per_equipment"));

        assertThatThrownBy(() -> loanService.createLoan("USER-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("ALREADY_LOANED");
                });

        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void createLoan_rethrowsUnrelatedDataIntegrityViolation() {
        String equipmentId = "EQ-004";
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, LocalDate.now().plusDays(7));

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("USER-1"))
                .thenReturn(UserCategory.STUDENT);
        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenThrow(new DataIntegrityViolationException("null value in column due_date"));

        assertThatThrownBy(() -> loanService.createLoan("USER-1", "BORROWER", request))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void createLoan_closesExistingOpenWaitingRequestForBorrower() {
        String equipmentId = "EQ-005";
        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, dueDate);
        WaitingRequest openRequest = new WaitingRequest(equipmentId, "USER-1");

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("USER-1"))
                .thenReturn(UserCategory.STUDENT);
        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(waitingRequestRepository.findByEquipmentIdAndBorrowerIdAndStatus(
                equipmentId, "USER-1", WaitingRequestStatus.OPEN))
                .thenReturn(Optional.of(openRequest));

        loanService.createLoan("USER-1", "BORROWER", request);

        assertThat(openRequest.getStatus()).isEqualTo(WaitingRequestStatus.CLOSED);
        verify(waitingRequestRepository).saveAndFlush(openRequest);
    }

    @Test
    void createLoan_doesNotSaveWaitingRequestWhenNoneExists() {
        String equipmentId = "EQ-006";
        LocalDate dueDate = LocalDate.now().plusDays(7);
        CreateLoanRequest request = new CreateLoanRequest(equipmentId, dueDate);

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("USER-1"))
                .thenReturn(UserCategory.STUDENT);
        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(waitingRequestRepository.findByEquipmentIdAndBorrowerIdAndStatus(
                equipmentId, "USER-1", WaitingRequestStatus.OPEN))
                .thenReturn(Optional.empty());

        loanService.createLoan("USER-1", "BORROWER", request);

        verify(waitingRequestRepository, never()).saveAndFlush(any());
    }
}