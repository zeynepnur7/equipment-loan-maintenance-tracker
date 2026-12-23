package com.equipmenttracker.equipment.service;

public record UpdateEquipmentRequest(
        String name,
        String category,
        String location,
        String description,
        String serialNumber) {
}