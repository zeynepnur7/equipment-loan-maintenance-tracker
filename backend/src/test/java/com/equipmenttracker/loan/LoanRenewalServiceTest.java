package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.equipmenttracker.maintenance.MaintenanceRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LoanRenewalServiceTest {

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
    void renewLoan_extendsDueDateByOriginalDurationAndMarksRenewed() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), TODAY.plusDays(3));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER");

        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(10));
        assertThat(response.renewed()).isTrue();
        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void renewLoan_onExactDueDate_isNotOverdueAndSucceeds() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(7), TODAY);
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER");

        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(7));
        assertThat(response.renewed()).isTrue();
    }

    @Test
    void renewLoan_whenOverdueByOneDay_rejectsWithNotRenewable() {
        LocalDate originalDueDate = TODAY.minusDays(1);
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(8), originalDueDate);
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("NOT_RENEWABLE");
                });

        assertThat(loan.getDueDate()).isEqualTo(originalDueDate);
        assertThat(loan.isRenewed()).isFalse();
        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void renewLoan_whenAlreadyRenewed_rejectsWithNotRenewable() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), TODAY.plusDays(3));
        loan.renew(TODAY.plusDays(10));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("NOT_RENEWABLE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void renewLoan_whenReturnRequested_rejectsWithNotRenewable() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), TODAY.plusDays(3));
        loan.markReturnRequested();
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("NOT_RENEWABLE");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"LAB_MANAGER", "TECHNICIAN", "ADMIN"})
    void renewLoan_rejectsNonBorrowerWith403(String role) {
        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "USER-1", role))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).findById(any());
    }

    @Test
    void renewLoan_rejectsDifferentBorrowerWith403() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), TODAY.plusDays(3));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "BORROWER-2", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(loanEx.getCode()).isEqualTo("FORBIDDEN");
                });

        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void renewLoan_whenAnotherBorrowerHasOpenWaitingRequest_rejectsWithWaitingRequestExists() {
        LocalDate originalDueDate = TODAY.plusDays(3);
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), originalDueDate);
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdNotAndStatus(
                "EQ-1", "BORROWER-1", WaitingRequestStatus.OPEN)).thenReturn(true);

        assertThatThrownBy(() -> loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("WAITING_REQUEST_EXISTS");
                });

        assertThat(loan.getDueDate()).isEqualTo(originalDueDate);
        assertThat(loan.isRenewed()).isFalse();
        verify(loanRepository, never()).saveAndFlush(any());
    }

    @Test
    void renewLoan_whenNoOtherBorrowerHasOpenWaitingRequest_checksOnlyOtherBorrowersOpenRequestsAndSucceeds() {
        Loan loan = new Loan("EQ-1", "BORROWER-1", TODAY.minusDays(4), TODAY.plusDays(3));
        when(loanRepository.findById("LN-1")).thenReturn(Optional.of(loan));
        when(waitingRequestRepository.existsByEquipmentIdAndBorrowerIdNotAndStatus(
                "EQ-1", "BORROWER-1", WaitingRequestStatus.OPEN)).thenReturn(false);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER");

        assertThat(response.dueDate()).isEqualTo(TODAY.plusDays(10));
        assertThat(response.renewed()).isTrue();
        verify(waitingRequestRepository).existsByEquipmentIdAndBorrowerIdNotAndStatus(
                "EQ-1", "BORROWER-1", WaitingRequestStatus.OPEN);
    }

    @Test
    void renewLoan_rejectsUnknownLoanWith404() {
        when(loanRepository.findById("LN-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.renewLoan("LN-404", "BORROWER-1", "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(loanEx.getCode()).isEqualTo("LOAN_NOT_FOUND");
                });
    }
}