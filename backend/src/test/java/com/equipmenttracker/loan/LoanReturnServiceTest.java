package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService(loanRepository, equipmentGateway, userCategoryGateway, FIXED_CLOCK);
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
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn("LN-1", "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getReturnDate()).isEqualTo(TODAY);
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.AVAILABLE);
    }

    @Test
    void confirmReturn_fromActiveDirectly_setsReturnedAndEquipmentAvailable() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(2), TODAY.plusDays(5));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.confirmReturn("LN-1", "LAB_MANAGER");

        assertThat(response.status()).isEqualTo(LoanStatus.RETURNED);
        verify(equipmentGateway).updateStatus("EQ-1", EquipmentStatus.AVAILABLE);
    }

    @Test
    void confirmReturn_rejectsAlreadyReturnedLoanWithLoanNotOpen() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(5), TODAY.minusDays(1));
        loan.markReturned(TODAY.minusDays(1));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.confirmReturn("LN-1", "LAB_MANAGER"))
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
        assertThatThrownBy(() -> loanService.confirmReturn("LN-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
        verify(equipmentGateway, never()).updateStatus(any(), any());
    }
}