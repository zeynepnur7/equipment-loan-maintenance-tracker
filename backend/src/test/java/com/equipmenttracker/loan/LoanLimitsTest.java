package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LoanLimitsTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EquipmentGateway equipmentGateway;

    @InjectMocks
    private LoanService loanService;

    @Test
    void studentAtMaxLimit_isRejectedWithLimitReached() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-10", LocalDate.now().plusDays(7));
        when(loanRepository.countByBorrowerIdAndStatusIn(
                eq("STU-1"), eq(EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED))))
                .thenReturn(2L);

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", UserCategory.STUDENT, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LIMIT_REACHED");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void studentOneBelowLimit_isAllowed() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-11", LocalDate.now().plusDays(7));
        when(loanRepository.countByBorrowerIdAndStatusIn(
                eq("STU-1"), eq(EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED))))
                .thenReturn(1L);
        when(equipmentGateway.findStatusById("EQ-11")).thenReturn(Optional.of(EquipmentStatus.AVAILABLE));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.createLoan("STU-1", "BORROWER", UserCategory.STUDENT, request);

        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void staffAtMaxLimit_isRejectedWithLimitReached() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-12", LocalDate.now().plusDays(14));
        when(loanRepository.countByBorrowerIdAndStatusIn(
                eq("STAFF-1"), eq(EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED))))
                .thenReturn(5L);

        assertThatThrownBy(() -> loanService.createLoan("STAFF-1", "BORROWER", UserCategory.STAFF, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("LIMIT_REACHED");
                });
    }

    @Test
    void dueDateTodayOrPast_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-13", LocalDate.now());

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", UserCategory.STUDENT, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });
    }

    @Test
    void dueDateExceedingStudentMaxDuration_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-14", LocalDate.now().plusDays(8));

        assertThatThrownBy(() -> loanService.createLoan("STU-1", "BORROWER", UserCategory.STUDENT, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });
    }

    @Test
    void dueDateExceedingStaffMaxDuration_isRejectedWithInvalidDueDate() {
        CreateLoanRequest request = new CreateLoanRequest("EQ-15", LocalDate.now().plusDays(15));

        assertThatThrownBy(() -> loanService.createLoan("STAFF-1", "BORROWER", UserCategory.STAFF, request))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(loanEx.getCode()).isEqualTo("INVALID_DUE_DATE");
                });
    }
}