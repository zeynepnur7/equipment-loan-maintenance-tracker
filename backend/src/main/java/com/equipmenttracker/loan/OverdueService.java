
package com.equipmenttracker.loan;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OverdueService {

    private static final Set<LoanStatus> OPEN_STATUSES =
            EnumSet.of(
                    LoanStatus.ACTIVE,
                    LoanStatus.RETURN_REQUESTED);

    private final LoanRepository loanRepository;
    private final Clock clock;

    public OverdueService(
            LoanRepository loanRepository,
            Clock clock) {
        this.loanRepository = loanRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getOverdueLoans(String userRole) {
        validateLabManagerRole(userRole);

        LocalDate today = LocalDate.now(clock);

        return loanRepository
                .findByDueDateBeforeAndStatusIn(today, OPEN_STATUSES)
                .stream()
                .map(LoanResponse::from)
                .toList();
    }

    private void validateLabManagerRole(String userRole) {
        if (!"LAB_MANAGER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Laboratory Managers are authorized to view overdue loans.");
        }
    }
}
