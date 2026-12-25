package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LoanLimitsTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);
    private static final EnumSet<LoanStatus> ACTIVE_STATUSES =
            EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED);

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
    void studentAtMaxLimit_isRejectedWithLimitReached() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-10", TODAY.plusDays(7));
        when(equipmentGateway.findStatusById("EQ-10")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(2L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LIMIT_REACHED");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void studentOneBelowLimitWithExactMaxDuration_isAllowed() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-11", TODAY.plusDays(7));
        when(equipmentGateway.findStatusById("EQ-11")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(1L);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.createLoan("STU-1", "BORROWER", request);

        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(7));
    }

    @Test
    void staffAtMaxLimit_isRejectedWithLimitReached() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-12", TODAY.plusDays(14));
        when(equipmentGateway.findStatusById("EQ-12")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STAFF-1")).thenReturn(UserCategory.STAFF);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STAFF-1"), eq(ACTIVE_STATUSES))).thenReturn(5L);

        assertThatThrownBy(() -> loanService.createLoan("STAFF-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LIMIT_REACHED");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void staffOneBelowLimitWithExactMaxDuration_isAllowed() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-12B", TODAY.plusDays(14));
        when(equipmentGateway.findStatusById("EQ-12B")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STAFF-1")).thenReturn(UserCategory.STAFF);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STAFF-1"), eq(ACTIVE_STATUSES))).thenReturn(4L);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.createLoan("STAFF-1", "BORROWER", request);

        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(14));
    }

    @Test
    void dueDateToday_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-13", TODAY);
        when(equipmentGateway.findStatusById("EQ-13")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void dueDateYesterday_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-13B", TODAY.minusDays(1));
        when(equipmentGateway.findStatusById("EQ-13B")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void nullDueDate_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-13C", null);
        when(equipmentGateway.findStatusById("EQ-13C")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void dueDateExceedingStudentMaxDuration_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-14", TODAY.plusDays(8));
        when(equipmentGateway.findStatusById("EQ-14")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void dueDateExceedingStaffMaxDuration_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-15", TODAY.plusDays(15));
        when(equipmentGateway.findStatusById("EQ-15")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STAFF-1")).thenReturn(UserCategory.STAFF);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STAFF-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);

        assertThatThrownBy(() -> loanService.createLoan("STAFF-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    // DT-01 Precedence: Availability is checked before Limit
    @Test
    void studentAtLimitRequestingMaintenanceEquipment_getsEquipmentUnavailable() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-MAINT", TODAY.plusDays(7));
        when(equipmentGateway.findStatusById("EQ-MAINT")).thenReturn(Optional.of(EquipmentStatus.MAINTENANCE));

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("EQUIPMENT_UNAVAILABLE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    // DT-01 Precedence: Limit is checked before Due Date
    @Test
    void studentAtLimitWithInvalidDueDate_getsLimitReached() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-16", TODAY.plusDays(20));
        when(equipmentGateway.findStatusById("EQ-16")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(2L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LIMIT_REACHED");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void studentWithMinimumValidDueDateTomorrow_isAllowed() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-17", TODAY.plusDays(1));
        when(equipmentGateway.findStatusById("EQ-17")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STU-1")).thenReturn(UserCategory.STUDENT);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STU-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.createLoan("STU-1", "BORROWER", request);

        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(1));
    }

    @Test
    void staffWithMinimumValidDueDateTomorrow_isAllowed() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-18", TODAY.plusDays(1));
        when(equipmentGateway.findStatusById("EQ-18")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(userCategoryGateway.findCategoryByUserId("STAFF-1")).thenReturn(UserCategory.STAFF);
        when(loanRepository.countByBorrowerIdAndStatusIn(eq("STAFF-1"), eq(ACTIVE_STATUSES))).thenReturn(0L);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.createLoan("STAFF-1", "BORROWER", request);

        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(1));
    }
}