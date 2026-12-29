package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceStatus;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.time.temporal.ChronoUnit;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final String ACTIVE_LOAN_INDEX = "uq_active_loan_per_equipment";
    private static final Set<LoanStatus> ACTIVE_LOAN_STATUSES =
            EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED);
    private static final Set<MaintenanceStatus> ONGOING_MAINTENANCE_STATUSES =
            EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS);

    private final LoanRepository loanRepository;
    private final EquipmentGateway equipmentGateway;
    private final UserCategoryGateway userCategoryGateway;
    private final Clock clock;
    private final WaitingRequestRepository waitingRequestRepository;
    private final MaintenanceRepository maintenanceRepository;

    public LoanService(
            LoanRepository loanRepository,
            EquipmentGateway equipmentGateway,
            UserCategoryGateway userCategoryGateway,
            Clock clock,
            WaitingRequestRepository waitingRequestRepository,
            MaintenanceRepository maintenanceRepository) {
        this.loanRepository = loanRepository;
        this.equipmentGateway = equipmentGateway;
        this.userCategoryGateway = userCategoryGateway;
        this.clock = clock;
        this.waitingRequestRepository = waitingRequestRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Transactional
    public LoanResponse createLoan(String borrowerId, String userRole, CreateLoanRequest request) {
        // DT-01 Step 1: Role
        validateBorrowerRole(userRole);

        // DT-01 Step 2: Equipment lookup & availability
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

        // DT-01 Step 3: Borrowing limit (category resolved server-side)
        UserCategory userCategory = userCategoryGateway.findCategoryByUserId(borrowerId);
        validateBorrowingLimit(borrowerId, userCategory);

        // DT-01 Step 4: Due date
        LocalDate today = LocalDate.now(clock);
        validateDueDate(today, request.dueDate(), userCategory);

        Loan loan = new Loan(
                request.equipmentId(),
                borrowerId,
                today,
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

        waitingRequestRepository
                .findByEquipmentIdAndBorrowerIdAndStatus(
                        request.equipmentId(), borrowerId, WaitingRequestStatus.OPEN)
                .ifPresent(waitingRequest -> {
                    waitingRequest.close();
                    waitingRequestRepository.saveAndFlush(waitingRequest);
                });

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

    @Transactional
    public LoanResponse requestReturn(String loanId, String userId, String userRole) {
        validateBorrowerRole(userRole);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "LOAN_NOT_FOUND",
                        "Loan not found: " + loanId));

        if (!loan.getBorrowerId().equals(userId)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only the borrower who owns this loan can request a return.");
        }

        if (loan.getStatus() == LoanStatus.RETURN_REQUESTED) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "ALREADY_RETURN_REQUESTED",
                    "Return has already been requested for this loan.");
        }

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "LOAN_NOT_OPEN",
                    "Only ACTIVE loans can be requested for return (current status: " + loan.getStatus() + ").");
        }

        loan.markReturnRequested();
        Loan saved = loanRepository.saveAndFlush(loan);
        // Equipment remains LOANED until Laboratory Manager confirms return (SR-07, SR-08, BR-10, BR-14)
        return LoanResponse.from(saved);
    }

    @Transactional
    public LoanResponse confirmReturn(
            String loanId,
            ConfirmReturnRequest request,
            String userRole) {
        validateLabManagerRole(userRole);

        // BR-10, SR-07, FS-02, DT-02: Manager must supply GOOD or DAMAGED
        ReturnCondition condition = request == null
                ? null
                : ReturnCondition.fromString(request.condition());

        if (condition == null) {
            throw new LoanException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CONDITION",
                    "Return condition must be GOOD or DAMAGED.");
        }

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "LOAN_NOT_FOUND",
                        "Loan not found: " + loanId));

        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.RETURN_REQUESTED) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "LOAN_NOT_OPEN",
                    "Loan is not open for return confirmation (current status: " + loan.getStatus() + ").");
        }

        EquipmentStatus currentEquipmentStatus = equipmentGateway.findStatusById(loan.getEquipmentId())
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "EQUIPMENT_NOT_FOUND",
                        "Equipment not found: " + loan.getEquipmentId()));

        EquipmentStatus targetEquipmentStatus = condition == ReturnCondition.DAMAGED
                ? EquipmentStatus.MAINTENANCE
                : EquipmentStatus.AVAILABLE;

        if (currentEquipmentStatus != EquipmentStatus.LOANED) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "INVALID_EQUIPMENT_TRANSITION",
                    "Equipment must be LOANED to confirm return (current status: " + currentEquipmentStatus + ").");
        }
        EquipmentStatusTransitions.validate(currentEquipmentStatus, targetEquipmentStatus);

        if (condition == ReturnCondition.DAMAGED
                && maintenanceRepository.existsByEquipmentIdAndStatusIn(
                        loan.getEquipmentId(), ONGOING_MAINTENANCE_STATUSES)) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "ONGOING_MAINTENANCE_EXISTS",
                    "Equipment already has an ongoing maintenance record.");
        }

        loan.markReturned(LocalDate.now(clock), condition);
        Loan saved = loanRepository.saveAndFlush(loan);

        if (condition == ReturnCondition.DAMAGED) {
            String description = resolveDamageDescription(request, saved.getLoanId());
            MaintenanceRecord maintenanceRecord = MaintenanceRecord.fromDamagedReturn(saved, description);
            maintenanceRepository.saveAndFlush(maintenanceRecord);
        }

        equipmentGateway.updateStatus(loan.getEquipmentId(), targetEquipmentStatus);

        return LoanResponse.from(saved);
    }

    private String resolveDamageDescription(ConfirmReturnRequest request, String loanId) {
        if (request.description() != null && !request.description().isBlank()) {
            return request.description().trim();
        }
        return "Damaged return confirmed for loan " + loanId;
    }

    private void validateLabManagerRole(String userRole) {
        if (!"LAB_MANAGER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Laboratory Managers are authorized to confirm returns.");
        }
    }

    @Transactional
    public LoanResponse renewLoan(String loanId, String borrowerId, String userRole) {
        if (!"BORROWER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Borrowers are authorized to renew loans.");
        }

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "LOAN_NOT_FOUND",
                        "Loan not found: " + loanId));

        if (!loan.getBorrowerId().equals(borrowerId)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Borrowers can only renew their own loans.");
        }

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "NOT_RENEWABLE",
                    "Only ACTIVE loans can be renewed (current status: " + loan.getStatus() + ").");
        }

        if (loan.isRenewed()) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "NOT_RENEWABLE",
                    "Loan has already been renewed once.");
        }

        LocalDate today = LocalDate.now(clock);
        if (today.isAfter(loan.getDueDate())) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "NOT_RENEWABLE",
                    "Overdue loans cannot be renewed.");
        }

        if (waitingRequestRepository.existsByEquipmentIdAndBorrowerIdNotAndStatus(
                loan.getEquipmentId(), borrowerId, WaitingRequestStatus.OPEN)) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "WAITING_REQUEST_EXISTS",
                    "Loan cannot be renewed while another borrower has an open waiting request for this equipment.");
        }

        long originalDurationDays = ChronoUnit.DAYS.between(loan.getLoanDate(), loan.getDueDate());
        LocalDate newDueDate = loan.getDueDate().plusDays(originalDurationDays);

        loan.renew(newDueDate);
        Loan saved = loanRepository.saveAndFlush(loan);
        return LoanResponse.from(saved);
    }
}