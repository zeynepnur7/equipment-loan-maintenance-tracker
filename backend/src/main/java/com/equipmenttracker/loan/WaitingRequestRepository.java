package com.equipmenttracker.loan;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitingRequestRepository extends JpaRepository<WaitingRequest, String> {

    boolean existsByEquipmentIdAndBorrowerIdAndStatus(
            String equipmentId,
            String borrowerId,
            WaitingRequestStatus status);

    boolean existsByEquipmentIdAndBorrowerIdNotAndStatus(
            String equipmentId,
            String borrowerId,
            WaitingRequestStatus status);
}