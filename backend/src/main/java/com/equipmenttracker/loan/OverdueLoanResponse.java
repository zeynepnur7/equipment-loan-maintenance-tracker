package com.equipmenttracker.loan;

import java.time.LocalDate;

public record OverdueLoanResponse(
        String loanId,
        String equipmentId,
        String equipmentName,
        String borrowerId,
        LocalDate loanDate,
        LocalDate dueDate,
        LoanStatus status,
        long daysOverdue) {
}
