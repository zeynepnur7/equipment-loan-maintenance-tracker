package com.equipmenttracker.loan;

import java.util.Optional;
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

    Optional<WaitingRequest> findByEquipmentIdAndBorrowerIdAndStatus(
            String equipmentId,
            String borrowerId,
            WaitingRequestStatus status);
}