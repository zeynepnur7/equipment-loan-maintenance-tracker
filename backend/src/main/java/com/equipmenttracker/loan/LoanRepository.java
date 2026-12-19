package com.equipmenttracker.loan;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, String> {

    boolean existsByEquipmentIdAndStatusIn(
            String equipmentId, Collection<LoanStatus> statuses);

    long countByBorrowerIdAndStatusIn(
            String borrowerId, Collection<LoanStatus> statuses);

    List<Loan> findByDueDateBeforeAndStatusIn(
            LocalDate date, Collection<LoanStatus> statuses);

    boolean existsByEquipmentIdAndBorrowerIdAndStatusIn(
            String equipmentId,
            String borrowerId,
            Collection<LoanStatus> statuses);
}
