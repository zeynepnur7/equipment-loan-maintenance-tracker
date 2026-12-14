package com.equipmenttracker.equipment.service;

public record CreateEquipmentRequest(
        String equipmentId,
        String name,
        String category,
        String location,
        String description,
        String serialNumber) {
}