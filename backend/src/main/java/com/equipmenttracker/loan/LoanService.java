package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final String ACTIVE_LOAN_INDEX = "uq_active_loan_per_equipment";

    private final LoanRepository loanRepository;
    private final EquipmentGateway equipmentGateway;
    private final Clock clock;

    public LoanService(
            LoanRepository loanRepository,
            EquipmentGateway equipmentGateway,
            Clock clock) {
        this.loanRepository = loanRepository;
        this.equipmentGateway = equipmentGateway;
        this.clock = clock;
    }

    @Transactional
    public LoanResponse createLoan(String borrowerId, String userRole, CreateLoanRequest request) {
        if (!"BORROWER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Borrowers are authorized to create loans.");
        }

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
                LocalDate.now(clock),
                request.dueDate());

        Loan saved;
        try {
            saved = loanRepository.saveAndFlush(loan);
        } catch (DataIntegrityViolationException ex) {
            if (isActiveLoanConstraintViolation(ex)) {
                throw new LoanException(
                        HttpStatus.CONFLICT,
                        "ALREADY_LOANED",
                        "Equipment already has an active loan.");
            }
            throw ex;
        }

        equipmentGateway.updateStatus(request.equipmentId(), EquipmentStatus.LOANED);
        return LoanResponse.from(saved);
    }

    private boolean isActiveLoanConstraintViolation(DataIntegrityViolationException ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause.getMessage() != null && cause.getMessage().contains(ACTIVE_LOAN_INDEX)) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}