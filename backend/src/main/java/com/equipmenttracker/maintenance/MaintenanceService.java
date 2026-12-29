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
    private final java.time.Clock clock;

    public MaintenanceService(
            MaintenanceRepository maintenanceRepository,
            EquipmentGateway equipmentGateway,
            java.time.Clock clock) {
        this.maintenanceRepository = maintenanceRepository;
        this.equipmentGateway = equipmentGateway;
        this.clock = clock;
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

    @Transactional
    public MaintenanceRecord startMaintenance(
            String maintenanceId,
            String technicianId,
            String userRole) {

        requireTechnician(userRole);
        MaintenanceRecord record = loadForUpdate(maintenanceId);

        try {
            record.start(java.time.LocalDateTime.now(clock), technicianId);
        } catch (IllegalStateException ex) {
            throw invalidTransition(ex);
        } catch (IllegalArgumentException ex) {
            throw invalidInput(ex);
        }

        return maintenanceRepository.saveAndFlush(record);
    }

    @Transactional
    public MaintenanceRecord updateMaintenance(
            String maintenanceId,
            String description,
            String notes,
            String userRole) {

        requireTechnician(userRole);
        MaintenanceRecord record = loadForUpdate(maintenanceId);

        try {
            record.updateDetails(description, notes);
        } catch (IllegalStateException ex) {
            throw invalidTransition(ex);
        } catch (IllegalArgumentException ex) {
            throw invalidInput(ex);
        }

        return maintenanceRepository.saveAndFlush(record);
    }

    @Transactional
    public MaintenanceRecord completeMaintenance(
            String maintenanceId,
            String userRole) {

        requireTechnician(userRole);
        MaintenanceRecord record = loadForUpdate(maintenanceId);



        try {
            record.complete(java.time.LocalDateTime.now(clock));
        } catch (IllegalStateException ex) {
            throw invalidTransition(ex);
        } catch (IllegalArgumentException ex) {
            throw invalidInput(ex);
        }

        MaintenanceRecord saved =
                maintenanceRepository.saveAndFlush(record);

        equipmentGateway.updateStatus(
                record.getEquipmentId(),
                EquipmentStatus.AVAILABLE);

        return saved;
    }

    private MaintenanceRecord loadForUpdate(String maintenanceId) {
        if (maintenanceId == null || maintenanceId.isBlank()) {
            throw new LoanException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_MAINTENANCE_ID",
                    "Maintenance ID must not be blank.");
        }

        String equipmentId = maintenanceRepository
                .findEquipmentIdByMaintenanceId(maintenanceId)
                .orElseThrow(this::maintenanceNotFound);

        EquipmentStatus equipmentStatus = equipmentGateway
                .findStatusById(equipmentId)
                .orElseThrow(() -> new LoanException(
                        HttpStatus.NOT_FOUND,
                        "EQUIPMENT_NOT_FOUND",
                        "Equipment not found."));

        if (equipmentStatus != EquipmentStatus.MAINTENANCE) {
            throw new LoanException(
                    HttpStatus.CONFLICT,
                    "INVALID_EQUIPMENT_STATUS",
                    "Equipment must be under maintenance.");
        }

        return maintenanceRepository.findById(maintenanceId)
                .orElseThrow(this::maintenanceNotFound);
    }

    private void requireTechnician(String userRole) {
        if (!"TECHNICIAN".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "Only Maintenance Technicians can perform this operation.");
        }
    }

    private LoanException maintenanceNotFound() {
        return new LoanException(
                HttpStatus.NOT_FOUND,
                "MAINTENANCE_NOT_FOUND",
                "Maintenance record not found.");
    }

    private LoanException invalidTransition(IllegalStateException ex) {
        return new LoanException(
                HttpStatus.CONFLICT,
                "INVALID_MAINTENANCE_TRANSITION",
                ex.getMessage());
    }

    private LoanException invalidInput(IllegalArgumentException ex) {
        return new LoanException(
                HttpStatus.BAD_REQUEST,
                "INVALID_MAINTENANCE_INPUT",
                ex.getMessage());
    }


    @Transactional(readOnly = true)
    public java.util.List<MaintenanceResponse> getMaintenanceRecords(
            String equipmentId, String userRole) {

        if (!"TECHNICIAN".equalsIgnoreCase(userRole)
                && !"LAB_MANAGER".equalsIgnoreCase(userRole)) {
            throw new LoanException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN",
                    "You are not authorized to view maintenance records.");
        }

        java.util.List<MaintenanceRecord> records;

        if (equipmentId == null || equipmentId.isBlank()) {
            records = maintenanceRepository.findAll(
                    org.springframework.data.domain.Sort.by(
                            org.springframework.data.domain.Sort.Direction.DESC,
                            "createdAt"));
        } else {
            records = maintenanceRepository
                    .findByEquipmentIdOrderByCreatedAtDesc(equipmentId);
        }

        return records.stream()
                .map(MaintenanceResponse::from)
                .toList();
    }


    @Transactional
    public MaintenanceResponse startMaintenanceResponse(
            String maintenanceId, String technicianId, String userRole) {
        return MaintenanceResponse.from(
                startMaintenance(maintenanceId, technicianId, userRole));
    }

    @Transactional
    public MaintenanceResponse updateMaintenanceResponse(
            String maintenanceId, String description,
            String notes, String userRole) {
        return MaintenanceResponse.from(
                updateMaintenance(maintenanceId, description, notes, userRole));
    }

    @Transactional
    public MaintenanceResponse completeMaintenanceResponse(
            String maintenanceId, String userRole) {
        return MaintenanceResponse.from(
                completeMaintenance(maintenanceId, userRole));
    }

}
