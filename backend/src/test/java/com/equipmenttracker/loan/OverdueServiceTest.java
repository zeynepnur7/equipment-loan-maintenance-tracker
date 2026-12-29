package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.repository.EquipmentRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class OverdueServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    private OverdueService overdueService;

    private static final LocalDate TODAY =
            LocalDate.of(2026, 12, 16);

    private static final Set<LoanStatus> OPEN_STATUSES =
            EnumSet.of(
                    LoanStatus.ACTIVE,
                    LoanStatus.RETURN_REQUESTED);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-16T10:00:00Z"),
                ZoneOffset.UTC);

        overdueService = new OverdueService(
                loanRepository, clock, equipmentRepository);
    }

    @Test
    void shouldReturnOverdueLoansForLabManager() {
        Loan activeLoan = new Loan(
                "EQ-001",
                "USER-001",
                TODAY.minusDays(8),
                TODAY.minusDays(1));

        Loan returnRequestedLoan = new Loan(
                "EQ-002",
                "USER-002",
                TODAY.minusDays(9),
                TODAY.minusDays(2));

        returnRequestedLoan.markReturnRequested();

        when(loanRepository.findByDueDateBeforeAndStatusIn(
                TODAY, OPEN_STATUSES))
                .thenReturn(List.of(activeLoan, returnRequestedLoan));

        List<LoanResponse> result =
                overdueService.getOverdueLoans("LAB_MANAGER");

        assertThat(result).containsExactly(
                LoanResponse.from(activeLoan),
                LoanResponse.from(returnRequestedLoan));

        verify(loanRepository)
                .findByDueDateBeforeAndStatusIn(
                        TODAY, OPEN_STATUSES);
    }

    @Test
    void shouldReturnEmptyListWhenNoOverdueLoansExist() {
        when(loanRepository.findByDueDateBeforeAndStatusIn(
                TODAY, OPEN_STATUSES))
                .thenReturn(List.of());

        assertThat(overdueService.getOverdueLoans("LAB_MANAGER"))
                .isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "BORROWER",
            "MAINTENANCE_TECHNICIAN",
            "ADMIN",
            ""
    })
    void shouldRejectUnauthorizedRoles(String role) {
        assertThatThrownBy(
                () -> overdueService.getOverdueLoans(role))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;

                    assertThat(loanEx.getStatus())
                            .isEqualTo(HttpStatus.FORBIDDEN);

                    assertThat(loanEx.getCode())
                            .isEqualTo("FORBIDDEN");
                });

        verifyNoInteractions(loanRepository);
    }

    @Test
    void shouldRejectNullRole() {
        assertThatThrownBy(
                () -> overdueService.getOverdueLoans(null))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;

                    assertThat(loanEx.getStatus())
                            .isEqualTo(HttpStatus.FORBIDDEN);

                    assertThat(loanEx.getCode())
                            .isEqualTo("FORBIDDEN");
                });

        verifyNoInteractions(loanRepository);
    }

    @Test
    void shouldNotModifyLoanStatusWhenTrackingOverdueLoans() {
        Loan loan = new Loan(
                "EQ-003",
                "USER-003",
                TODAY.minusDays(8),
                TODAY.minusDays(1));

        when(loanRepository.findByDueDateBeforeAndStatusIn(
                TODAY, OPEN_STATUSES))
                .thenReturn(List.of(loan));

        overdueService.getOverdueLoans("LAB_MANAGER");

        assertThat(loan.getStatus())
                .isEqualTo(LoanStatus.ACTIVE);

        assertThat(loan.getDueDate())
                .isEqualTo(TODAY.minusDays(1));

        verify(loanRepository)
                .findByDueDateBeforeAndStatusIn(
                        TODAY, OPEN_STATUSES);

        verifyNoMoreInteractions(loanRepository);
    }
}
