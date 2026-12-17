
package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OverdueRepositoryIT {

    @Autowired
    private LoanRepository loanRepository;

    private static final LocalDate TODAY =
            LocalDate.of(2026, 12, 16);

    private Loan createLoan(LocalDate dueDate, LoanStatus status) {
        Loan loan = new Loan(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                dueDate.minusDays(7),
                dueDate);

        if (status == LoanStatus.RETURN_REQUESTED) {
            loan.markReturnRequested();
        } else if (status == LoanStatus.RETURNED) {
            loan.markReturned(TODAY, ReturnCondition.GOOD);
        }

        return loanRepository.saveAndFlush(loan);
    }

    private List<Loan> findOverdueLoans() {
        return loanRepository.findByDueDateBeforeAndStatusIn(
                TODAY,
                EnumSet.of(
                        LoanStatus.ACTIVE,
                        LoanStatus.RETURN_REQUESTED));
    }

    @Test
    void shouldIncludeOverdueActiveLoan() {
        Loan loan = createLoan(
                TODAY.minusDays(1), LoanStatus.ACTIVE);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .contains(loan.getLoanId());
    }

    @Test
    void shouldExcludeActiveLoanDueToday() {
        Loan loan = createLoan(TODAY, LoanStatus.ACTIVE);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .doesNotContain(loan.getLoanId());
    }

    @Test
    void shouldExcludeActiveLoanDueTomorrow() {
        Loan loan = createLoan(
                TODAY.plusDays(1), LoanStatus.ACTIVE);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .doesNotContain(loan.getLoanId());
    }

    @Test
    void shouldIncludeOverdueReturnRequestedLoan() {
        Loan loan = createLoan(
                TODAY.minusDays(1),
                LoanStatus.RETURN_REQUESTED);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .contains(loan.getLoanId());
    }

    @Test
    void shouldExcludeReturnRequestedLoanDueToday() {
        Loan loan = createLoan(
                TODAY, LoanStatus.RETURN_REQUESTED);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .doesNotContain(loan.getLoanId());
    }

    @Test
    void shouldExcludeReturnedLoanWithPastDueDate() {
        Loan loan = createLoan(
                TODAY.minusDays(1), LoanStatus.RETURNED);

        assertThat(findOverdueLoans())
                .extracting(Loan::getLoanId)
                .doesNotContain(loan.getLoanId());
    }
}
