package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final Set<LoanStatus> ACTIVE_LOAN_STATUSES =
            EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED);

    private final LoanRepository loanRepository;
    private final EquipmentGateway equipmentGateway;

    public LoanService(LoanRepository loanRepository, EquipmentGateway equipmentGateway) {
        this.loanRepository = loanRepository;
        this.equipmentGateway = equipmentGateway;
    }

    @Transactional
    public LoanResponse createLoan(String borrowerId, String userRole, CreateLoanRequest request) {
        return createLoan(borrowerId, userRole, UserCategory.STUDENT, request);
    }

    @Transactional
    public LoanResponse createLoan(
            String borrowerId,
            String userRole,
            UserCategory userCategory,
            CreateLoanRequest request) {
        validateBorrowerRole(userRole);
        LocalDate today = LocalDate.now();
        validateDueDate(today, request.dueDate(), userCategory);
        validateBorrowingLimit(borrowerId, userCategory);

        EquipmentStatus currentStatus = equipmentGateway.findStatusById(request.equipmentId())
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "EQUIPMENT_NOT_FOUND",
                        "Equipment not found: " + request.equipmentId()));

        if (currentStatus != EquipmentStatus.AVAILABLE) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "EQUIPMENT_UNAVAILABLE",
                    "Equipment is not available for borrowing (current status: " + currentStatus + ").");
        }

        EquipmentStatusTransitions.validate(currentStatus, EquipmentStatus.LOANED);

        Loan loan = new Loan(
                request.equipmentId(),
                borrowerId,
                today,
                request.dueDate());

        Loan saved;
        try {
            saved = loanRepository.saveAndFlush(loan);
        } catch (DataIntegrityViolationException ex) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "ALREADY_LOANED",
                    "Equipment already has an active loan.");
        }

        equipmentGateway.updateStatus(request.equipmentId(), EquipmentStatus.LOANED);
        return LoanResponse.from(saved);
    }

    private void validateBorrowerRole(String userRole) {
        if (!"BORROWER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Borrowers are authorized to create loans.");
        }
    }

    private void validateDueDate(LocalDate loanDate, LocalDate dueDate, UserCategory category) {
        if (dueDate == null || !dueDate.isAfter(loanDate)) {
            throw new LoanException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_DUE_DATE",
                    "Due date must be after the loan date.");
        }
        LocalDate maxDueDate = loanDate.plusDays(category.getMaxLoanDays());
        if (dueDate.isAfter(maxDueDate)) {
            throw new LoanException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_DUE_DATE",
                    "Due date exceeds maximum allowed duration of " + category.getMaxLoanDays()
                            + " days for " + category + ".");
        }
    }

    private void validateBorrowingLimit(String borrowerId, UserCategory category) {
        long activeCount = loanRepository.countByBorrowerIdAndStatusIn(borrowerId, ACTIVE_LOAN_STATUSES);
        if (activeCount >= category.getMaxActiveLoans()) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "LIMIT_REACHED",
                    "Borrower has reached the maximum active loan limit of "
                            + category.getMaxActiveLoans() + " for " + category + ".");
        }
    }
}