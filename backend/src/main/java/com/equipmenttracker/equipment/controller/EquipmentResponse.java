package com.equipmenttracker.equipment.controller;

import java.time.Instant;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;

public record EquipmentResponse(
        String equipmentId,
        String name,
        String category,
        String description,
        EquipmentStatus status,
        String location,
        String serialNumber,
        Instant createdAt,
        Instant updatedAt) {

    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getEquipmentId(),
                equipment.getName(),
                equipment.getCategory(),
                equipment.getDescription(),
                equipment.getStatus(),
                equipment.getLocation(),
                equipment.getSerialNumber(),
                equipment.getCreatedAt(),
                equipment.getUpdatedAt());
    }
}