package com.equipmenttracker.equipment.service;

import java.util.EnumSet;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.LoanStatus;

@Service
public class EquipmentDeletionService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final LoanRepository loanRepository;

    public EquipmentDeletionService(
            EquipmentRepository equipmentRepository,
            MaintenanceRepository maintenanceRepository,
            LoanRepository loanRepository) {
        this.equipmentRepository = equipmentRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public void delete(String equipmentId, String userRole) {
        if (!"LAB_MANAGER".equalsIgnoreCase(userRole)) {
            throw new LoanException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Only Laboratory Managers are authorized to delete equipment.");
        }
        
        Equipment equipment = equipmentRepository.findByIdForUpdate(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Equipment not found: " + equipmentId));

        if (equipment.getStatus() == EquipmentStatus.RETIRED) {
            throw new EquipmentDeletionNotAllowedException(
                    "Retired equipment cannot be permanently deleted: " + equipmentId);
        }

        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new EquipmentDeletionNotAllowedException(
                    "Only Available equipment can be permanently deleted: " + equipmentId);
        }
        
        if (!maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId).isEmpty()) {
            throw new EquipmentDeletionNotAllowedException(
                    "Equipment with maintenance history cannot be permanently deleted: "
                            + equipmentId);
        }


        if (loanRepository.existsByEquipmentIdAndStatusIn(
                equipmentId, EnumSet.allOf(LoanStatus.class))) {
            throw new EquipmentDeletionNotAllowedException(
                    "Equipment with loan history cannot be permanently deleted: " + equipmentId);
        }
        
        equipmentRepository.delete(equipment);
    }
}