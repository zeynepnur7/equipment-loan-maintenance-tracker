package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class LoanTest {

    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 6, 1);
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 6, 8);
    private static final LocalDate RETURN_DATE = LocalDate.of(2026, 6, 5);

    @Test
    void constructor_initializesActiveUnreturnedLoanWithNullVersion() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        assertThat(loan.getLoanId()).isNotBlank();
        assertThat(loan.getEquipmentId()).isEqualTo("EQ-1");
        assertThat(loan.getBorrowerId()).isEqualTo("BORROWER-1");
        assertThat(loan.getLoanDate()).isEqualTo(LOAN_DATE);
        assertThat(loan.getDueDate()).isEqualTo(DUE_DATE);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.isRenewed()).isFalse();
        assertThat(loan.getReturnDate()).isNull();
        assertThat(loan.getReturnCondition()).isNull();
        assertThat(loan.getVersion()).isNull();
    }

    @Test
    void markReturnRequested_fromActive_transitionsToReturnRequested() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        loan.markReturnRequested();

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURN_REQUESTED);
    }

    @Test
    void markReturnRequested_whenAlreadyReturnRequested_throwsIllegalStateException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.markReturnRequested();

        assertThatThrownBy(loan::markReturnRequested)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RETURN_REQUESTED");
    }

    @Test
    void markReturnRequested_whenAlreadyReturned_throwsIllegalStateException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.markReturned(RETURN_DATE, ReturnCondition.GOOD);

        assertThatThrownBy(loan::markReturnRequested)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RETURNED");
    }

    @Test
    void markReturned_fromActive_setsReturnedDateAndCondition() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        loan.markReturned(RETURN_DATE, ReturnCondition.GOOD);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getReturnDate()).isEqualTo(RETURN_DATE);
        assertThat(loan.getReturnCondition()).isEqualTo(ReturnCondition.GOOD);
    }

    @Test
    void markReturned_fromReturnRequested_setsReturnedDateAndCondition() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.markReturnRequested();

        loan.markReturned(RETURN_DATE, ReturnCondition.DAMAGED);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getReturnDate()).isEqualTo(RETURN_DATE);
        assertThat(loan.getReturnCondition()).isEqualTo(ReturnCondition.DAMAGED);
    }

    @Test
    void markReturned_whenAlreadyReturned_throwsIllegalStateException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.markReturned(RETURN_DATE, ReturnCondition.GOOD);

        assertThatThrownBy(() -> loan.markReturned(RETURN_DATE, ReturnCondition.GOOD))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RETURNED");
    }

    @Test
    void markReturned_withNullReturnDate_throwsIllegalArgumentExceptionAndLeavesStateUnchanged() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        assertThatThrownBy(() -> loan.markReturned(null, ReturnCondition.GOOD))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.getReturnCondition()).isNull();
    }

    @Test
    void markReturned_withNullCondition_throwsIllegalArgumentExceptionAndLeavesStateUnchanged() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        assertThatThrownBy(() -> loan.markReturned(RETURN_DATE, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.getReturnDate()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"GOOD", "good", "  Good  "})
    void returnCondition_fromString_parsesGoodCaseInsensitively(String input) {
        assertThat(ReturnCondition.fromString(input)).isEqualTo(ReturnCondition.GOOD);
    }

    @ParameterizedTest
    @ValueSource(strings = {"DAMAGED", "damaged", "  Damaged  "})
    void returnCondition_fromString_parsesDamagedCaseInsensitively(String input) {
        assertThat(ReturnCondition.fromString(input)).isEqualTo(ReturnCondition.DAMAGED);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "BROKEN", "OK"})
    void returnCondition_fromString_returnsNullForInvalidValues(String input) {
        assertThat(ReturnCondition.fromString(input)).isNull();
    }

    @Test
    void renew_fromActiveUnrenewedLoan_extendsDueDateAndSetsRenewed() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        LocalDate extended = DUE_DATE.plusDays(7);

        loan.renew(extended);

        assertThat(loan.getDueDate()).isEqualTo(extended);
        assertThat(loan.isRenewed()).isTrue();
    }

    @Test
    void renew_whenAlreadyRenewed_throwsIllegalStateException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.renew(DUE_DATE.plusDays(7));

        assertThatThrownBy(() -> loan.renew(DUE_DATE.plusDays(14)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void renew_whenNotActive_throwsIllegalStateException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);
        loan.markReturnRequested();

        assertThatThrownBy(() -> loan.renew(DUE_DATE.plusDays(7)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void renew_withInvalidNewDueDate_throwsIllegalArgumentException() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", LOAN_DATE, DUE_DATE);

        assertThatThrownBy(() -> loan.renew(DUE_DATE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(loan.isRenewed()).isFalse();
    }
}