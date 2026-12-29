package com.equipmenttracker.maintenance;

import java.time.LocalDateTime;

public record MaintenanceResponse(
        String maintenanceId,
        String equipmentId,
        String description,
        MaintenanceStatus status,
        MaintenanceOrigin origin,
        String loanId,
        String technicianId,
        LocalDateTime startDate,
        LocalDateTime completionDate,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static MaintenanceResponse from(MaintenanceRecord record) {
        return new MaintenanceResponse(
                record.getMaintenanceId(),
                record.getEquipmentId(),
                record.getDescription(),
                record.getStatus(),
                record.getOrigin(),
                record.getLoan() == null
                        ? null : record.getLoan().getLoanId(),
                record.getTechnicianId(),
                record.getStartDate(),
                record.getCompletionDate(),
                record.getNotes(),
                record.getCreatedAt(),
                record.getUpdatedAt());
    }
}
