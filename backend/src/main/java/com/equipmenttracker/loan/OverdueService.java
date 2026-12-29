package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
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
    private final EquipmentRepository equipmentRepository;

    public OverdueService(
            LoanRepository loanRepository,
            Clock clock,
            EquipmentRepository equipmentRepository) {
        this.loanRepository = loanRepository;
        this.clock = clock;
        this.equipmentRepository = equipmentRepository;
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

    @Transactional(readOnly = true)
    public List<OverdueLoanResponse> getOverdueLoanDetails(
            String userRole) {

        validateLabManagerRole(userRole);

        LocalDate today = LocalDate.now(clock);

        List<Loan> loans = loanRepository
                .findByDueDateBeforeAndStatusIn(today, OPEN_STATUSES);

        if (loans.isEmpty()) {
            return List.of();
        }

        List<String> equipmentIds = loans.stream()
                .map(Loan::getEquipmentId)
                .distinct()
                .toList();

        Map<String, String> equipmentNames = equipmentRepository
                .findAllById(equipmentIds)
                .stream()
                .collect(Collectors.toMap(
                        Equipment::getEquipmentId,
                        Equipment::getName));

        return loans.stream()
                .sorted(Comparator.comparing(Loan::getDueDate)
                        .thenComparing(Loan::getLoanId))
                .map(loan -> new OverdueLoanResponse(
                        loan.getLoanId(),
                        loan.getEquipmentId(),
                        equipmentNames.get(loan.getEquipmentId()),
                        loan.getBorrowerId(),
                        loan.getLoanDate(),
                        loan.getDueDate(),
                        loan.getStatus(),
                        ChronoUnit.DAYS.between(
                                loan.getDueDate(), today)))
                .toList();
    }

}
