package com.equipmenttracker.equipment.service;

import java.time.LocalDateTime;
import java.util.EnumSet;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceStatus;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.LoanStatus;

@Service
public class EquipmentRetirementService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final LoanRepository loanRepository;

    public EquipmentRetirementService(
            EquipmentRepository equipmentRepository,
            MaintenanceRepository maintenanceRepository,
            LoanRepository loanRepository) {
        this.equipmentRepository = equipmentRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public Equipment retire(String equipmentId, String userRole) {
        if (!"LAB_MANAGER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Laboratory Managers are authorized to retire equipment.");
        }

        Equipment equipment = equipmentRepository.findByIdForUpdate(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Equipment not found: " + equipmentId));

        EquipmentStatus previousStatus = equipment.getStatus();
        
        if (loanRepository.existsByEquipmentIdAndStatusIn(
                equipmentId, EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED))) {
            throw new LoanException(HttpStatus.CONFLICT, "EQUIPMENT_HAS_ACTIVE_LOAN",
                    "Equipment with an active loan cannot be retired.");
        }
        
        equipment.changeStatus(EquipmentStatus.RETIRED);

        if (previousStatus == EquipmentStatus.MAINTENANCE) {
            maintenanceRepository
                    .findByEquipmentIdAndStatusIn(
                            equipmentId,
                            EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS))
                    .ifPresent(record -> {
                        record.closeAsRetired(LocalDateTime.now());
                        maintenanceRepository.saveAndFlush(record);
                    });
        }

        return equipmentRepository.saveAndFlush(equipment);
    }
}