package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.util.Optional;

public interface EquipmentGateway {
    Optional<EquipmentStatus> findStatusById(String equipmentId);
    void updateStatus(String equipmentId, EquipmentStatus newStatus);
}