package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.maintenance.MaintenanceOrigin;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LoanReturnServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-05T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 5);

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

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService(
                loanRepository,
                equipmentGateway,
                userCategoryGateway,
                FIXED_CLOCK,
                waitingRequestRepository,
                maintenanceRepository);
    }

    @Test
    void requestReturn_transitionsActiveLoanToReturnRequested_andKeepsEquipmentLoaned() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.requestReturn("LN-1", "BORROWER-1", "BORROWER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURN_REQUESTED);
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void requestReturn_rejectsDifferentBorrowerWith403() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.requestReturn("LN-1", "BORROWER-2", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void confirmReturn_fromReturnRequested_setsReturnedAndEquipmentAvailable() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        loan.markReturnRequested();
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(response.returnCondition()).isEqualTo(ReturnCondition.GOOD);
        assertThat(loan.getReturnDate()).isEqualTo(TODAY);
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.AVAILABLE);
    }

    @Test
    void confirmReturn_fromActiveDirectly_setsReturnedAndEquipmentAvailable() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(response.returnCondition()).isEqualTo(ReturnCondition.GOOD);
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.AVAILABLE);
    }

    @Test
    void confirmReturn_rejectsAlreadyReturnedLoanWithLoanNotOpen() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(5), TODAY.minusDays(1));
        loan.markReturned(TODAY.minusDays(1), ReturnCondition.GOOD);
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LOAN_NOT_OPEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsNonManagerWith403() {
        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    // --- requestReturn missing cases ---

    @Test
    void requestReturn_rejectsNonBorrowerWith403() {
        assertThatThrownBy(() -> loanService.requestReturn("LN-1", "MGR-1", "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> assertThat(((LoanException) ex).getStatus()).isEqualTo(HttpStatus.FORBIDDEN));

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void requestReturn_rejectsUnknownLoanWith404() {
        when(loanRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.requestReturn("UNKNOWN", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(loanEx.getCode()).isEqualTo("LOAN_NOT_FOUND");
                });
    }

    @Test
    void requestReturn_rejectsAlreadyReturnRequestedWith409() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        loan.markReturnRequested();
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.requestReturn("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("ALREADY_RETURN_REQUESTED");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void requestReturn_rejectsAlreadyReturnedWith409() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(5), TODAY.minusDays(1));
        loan.markReturned(TODAY.minusDays(1), ReturnCondition.GOOD);
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.requestReturn("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LOAN_NOT_OPEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    // --- confirmReturn missing cases (DT-02) ---

    @Test
    void confirmReturn_rejectsTechnicianWith403() {
        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "TECHNICIAN"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> assertThat(((LoanException) ex).getStatus()).isEqualTo(HttpStatus.FORBIDDEN));

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void confirmReturn_rejectsUnknownLoanWith404() {
        when(loanRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.confirmReturn(
                "UNKNOWN", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(loanEx.getCode()).isEqualTo("LOAN_NOT_FOUND");
                });
    }

    @Test
    void confirmReturn_rejectsInvalidConditionWith400() {
        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("BROKEN"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_CONDITION");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_damagedFromReturnRequested_marksReturnedCreatesOpenMaintenanceAndSetsEquipmentMaintenance() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        loan.markReturnRequested();
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(maintenanceRepository.existsByEquipmentIdAndStatusIn(
                "EQ-1", EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS)))
                .thenReturn(false);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(maintenanceRepository.saveAndFlush(any(MaintenanceRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED"), "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(response.returnCondition()).isEqualTo(ReturnCondition.DAMAGED);
        assertThat(loan.getReturnDate()).isEqualTo(TODAY);

        ArgumentCaptor<MaintenanceRecord> captor = ArgumentCaptor.forClass(MaintenanceRecord.class);
        verify(maintenanceRepository).saveAndFlush(captor.capture());
        MaintenanceRecord record = captor.getValue();
        assertThat(record.getEquipmentId()).isEqualTo("EQ-1");
        assertThat(record.getStatus()).isEqualTo(MaintenanceStatus.OPEN);
        assertThat(record.getOrigin()).isEqualTo(MaintenanceOrigin.DAMAGED_RETURN);
        assertThat(record.getLoan()).isSameAs(loan);
        assertThat(record.getStartDate()).isNull();
        assertThat(record.getCompletionDate()).isNull();
        assertThat(record.getDescription()).contains(loan.getLoanId());

        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.MAINTENANCE);
    }

    @Test
    void confirmReturn_damagedFromActiveDirectly_usesTrimmedCustomDescription() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(maintenanceRepository.existsByEquipmentIdAndStatusIn(
                "EQ-1", EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS)))
                .thenReturn(false);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(maintenanceRepository.saveAndFlush(any(MaintenanceRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED", "  Cracked display  "), "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(response.returnCondition()).isEqualTo(ReturnCondition.DAMAGED);

        ArgumentCaptor<MaintenanceRecord> captor = ArgumentCaptor.forClass(MaintenanceRecord.class);
        verify(maintenanceRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getDescription()).isEqualTo("Cracked display");
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.MAINTENANCE);
    }

    @Test
    void confirmReturn_damagedWithBlankDescription_usesDefaultDescription() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(maintenanceRepository.existsByEquipmentIdAndStatusIn(
                "EQ-1", EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS)))
                .thenReturn(false);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(maintenanceRepository.saveAndFlush(any(MaintenanceRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED", "   "), "LAB_MANAGER");

        ArgumentCaptor<MaintenanceRecord> captor = ArgumentCaptor.forClass(MaintenanceRecord.class);
        verify(maintenanceRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getDescription()).isNotBlank().contains(loan.getLoanId());
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.MAINTENANCE);
    }

    @Test
    void confirmReturn_damagedWhenEquipmentIsAvailable_rejectsWithInvalidEquipmentTransitionAndSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1"))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_EQUIPMENT_TRANSITION");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_damagedWhenEquipmentIsInMaintenance_rejectsWithInvalidEquipmentTransitionAndSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1"))
                .thenReturn(Optional.of(EquipmentStatus.MAINTENANCE));

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_EQUIPMENT_TRANSITION");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_damagedWhenOngoingMaintenanceExists_rejectsWith409AndSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1"))
                .thenReturn(Optional.of(EquipmentStatus.LOANED));
        when(maintenanceRepository.existsByEquipmentIdAndStatusIn(
                "EQ-1", EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS)))
                .thenReturn(true);

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("ONGOING_MAINTENANCE_EXISTS");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_damagedWhenEquipmentNotFound_rejectsWith404AndSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(loanEx.getCode()).isEqualTo("EQUIPMENT_NOT_FOUND");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(maintenanceRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsWhenEquipmentIsNotLoaned_andSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1"))
                .thenReturn(Optional.of(EquipmentStatus.RETIRED));

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_EQUIPMENT_TRANSITION");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsWhenEquipmentIsInMaintenance_andSavesNothing() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(equipmentGateway.findStatusById("EQ-1"))
                .thenReturn(Optional.of(EquipmentStatus.MAINTENANCE));

        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_EQUIPMENT_TRANSITION");
                });

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsNullRequestWith400() {
        assertThatThrownBy(() -> loanService.confirmReturn("LN-1", null, "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_CONDITION");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsNullConditionWith400() {
        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest(null), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_CONDITION");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }

    @Test
    void confirmReturn_rejectsBlankConditionWith400() {
        assertThatThrownBy(() -> loanService.confirmReturn(
                "LN-1", new ConfirmReturnRequest("   "), "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_CONDITION");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }
}