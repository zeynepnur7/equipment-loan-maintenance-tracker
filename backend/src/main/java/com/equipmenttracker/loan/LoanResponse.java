package com.equipmenttracker.loan;

import java.time.LocalDate;

public record LoanResponse(
        String loanId,
        String equipmentId,
        String borrowerId,
        LocalDate loanDate,
        LocalDate dueDate,
        LoanStatus status,
        ReturnCondition returnCondition,
        boolean renewed
) {
    public LoanResponse(
            String loanId,
            String equipmentId,
            String borrowerId,
            LocalDate loanDate,
            LocalDate dueDate,
            LoanStatus status,
            ReturnCondition returnCondition) {
        this(loanId, equipmentId, borrowerId, loanDate, dueDate, status, returnCondition, false);
    }

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getLoanId(),
                loan.getEquipmentId(),
                loan.getBorrowerId(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getStatus(),
                loan.getReturnCondition(),
                loan.isRenewed()
        );
    }
}