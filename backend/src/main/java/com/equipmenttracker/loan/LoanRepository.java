package com.equipmenttracker.loan;

import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, String> {

    boolean existsByEquipmentIdAndStatusIn(String equipmentId, Collection<LoanStatus> statuses);

    long countByBorrowerIdAndStatusIn(String borrowerId, Collection<LoanStatus> statuses);
}