package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import com.equipmenttracker.loan.EquipmentGateway;
import com.equipmenttracker.loan.LoanException;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;

import java.util.EnumSet;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final EquipmentGateway equipmentGateway;

    public MaintenanceService(
            MaintenanceRepository maintenanceRepository,
            EquipmentGateway equipmentGateway) {
        this.maintenanceRepository = maintenanceRepository;
        this.equipmentGateway = equipmentGateway;
    }

    @Transactional
    public MaintenanceRecord createManualMaintenance(
            String equipmentId,
            String description,
            String userRole) {

if (!"TECHNICIAN".equalsIgnoreCase(userRole)) {
      throw new LoanException(
            HttpStatus.FORBIDDEN,
            "FORBIDDEN",
            "Only Maintenance Technicians are authorized to create maintenance records.");
}
if (equipmentId == null || equipmentId.isBlank()) {
    throw new LoanException(
            HttpStatus.BAD_REQUEST,
            "INVALID_EQUIPMENT_ID",
            "Equipment ID must not be blank.");
}

if (description == null || description.isBlank()) {
    throw new LoanException(
            HttpStatus.BAD_REQUEST,
            "INVALID_DESCRIPTION",
            "Maintenance description must not be blank.");
}

        EquipmentStatus currentStatus = equipmentGateway
        .findStatusById(equipmentId)
        .orElseThrow(() -> new LoanException(
                HttpStatus.NOT_FOUND,
                "EQUIPMENT_NOT_FOUND",
                "Equipment not found."));

if (currentStatus != EquipmentStatus.AVAILABLE) {
      throw new LoanException(
            HttpStatus.CONFLICT,
            "EQUIPMENT_NOT_AVAILABLE",
            "Only available equipment can be scheduled for manual maintenance.");
}

        EquipmentStatusTransitions.validate(
                currentStatus, EquipmentStatus.MAINTENANCE);

if (maintenanceRepository.existsByEquipmentIdAndStatusIn(
        equipmentId,
        EnumSet.of(
                MaintenanceStatus.OPEN,
                MaintenanceStatus.IN_PROGRESS))) {

    throw new LoanException(
            HttpStatus.CONFLICT,
            "ONGOING_MAINTENANCE_EXISTS",
            "Equipment already has an ongoing maintenance record.");
}

        MaintenanceRecord record =
                new MaintenanceRecord(equipmentId, description);

        MaintenanceRecord saved =
                maintenanceRepository.saveAndFlush(record);

        equipmentGateway.updateStatus(
                equipmentId, EquipmentStatus.MAINTENANCE);

        return saved;
    }
}
