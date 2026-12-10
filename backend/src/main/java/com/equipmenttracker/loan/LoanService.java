package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final EquipmentGateway equipmentGateway;

    public LoanService(LoanRepository loanRepository, EquipmentGateway equipmentGateway) {
        this.loanRepository = loanRepository;
        this.equipmentGateway = equipmentGateway;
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
                LocalDate.now(),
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
    @Transactional
    public LoanResponse createLoan(
            String borrowerId,
            String userRole,
            UserCategory userCategory,
            CreateLoanRequest request) {
        return createLoan(borrowerId, userRole, request);
    }
}