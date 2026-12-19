package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WaitingRequestService {

    private static final Set<LoanStatus> OPEN_LOAN_STATUSES =
            EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED);

    private final WaitingRequestRepository waitingRequestRepository;
    private final LoanRepository loanRepository;
    private final EquipmentGateway equipmentGateway;

    public WaitingRequestService(
            WaitingRequestRepository waitingRequestRepository,
            LoanRepository loanRepository,
            EquipmentGateway equipmentGateway) {
        this.waitingRequestRepository = waitingRequestRepository;
        this.loanRepository = loanRepository;
        this.equipmentGateway = equipmentGateway;
    }

    @Transactional
    public WaitingRequestResponse createWaitingRequest(
            String borrowerId,
            String userRole,
            CreateWaitingRequest request) {
        if (!"BORROWER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Borrowers are authorized to create waiting requests.");
        }

        if (request == null || request.equipmentId() == null || request.equipmentId().isBlank()) {
            throw new LoanException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_EQUIPMENT_ID",
                    "Equipment ID is required.");
        }

        String equipmentId = request.equipmentId();

        EquipmentStatus status = equipmentGateway.findStatusById(equipmentId)
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "EQUIPMENT_NOT_FOUND",
                        "Equipment not found: " + equipmentId));

        if (status != EquipmentStatus.LOANED) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "EQUIPMENT_NOT_LOANED",
                    "Waiting requests can only be created for LOANED equipment (current status: " + status + ").");
        }

        if (loanRepository.existsByEquipmentIdAndBorrowerIdAndStatusIn(
                equipmentId, borrowerId, OPEN_LOAN_STATUSES)) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "CANNOT_WAIT_FOR_OWN_LOAN",
                    "Borrowers cannot create a waiting request for equipment they currently have on loan.");
        }

        if (waitingRequestRepository.existsByEquipmentIdAndBorrowerIdAndStatus(
                equipmentId, borrowerId, WaitingRequestStatus.OPEN)) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "WAITING_REQUEST_ALREADY_EXISTS",
                    "An open waiting request already exists for this equipment and borrower.");
        }

        try {
            WaitingRequest saved = waitingRequestRepository.saveAndFlush(
                    new WaitingRequest(equipmentId, borrowerId));
            return WaitingRequestResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            if (isDuplicateOpenRequestViolation(ex)) {
                throw new LoanException(
                        HttpStatus.CONFLICT,
                        "WAITING_REQUEST_ALREADY_EXISTS",
                        "An open waiting request already exists for this equipment and borrower.");
            }
            throw ex;
        }
    }

    private boolean isDuplicateOpenRequestViolation(DataIntegrityViolationException ex) {
        Throwable current = ex;
        while (current != null) {
            if (current.getMessage() != null
                    && current.getMessage().contains("uq_open_waiting_request_per_user_equipment")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}