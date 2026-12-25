package com.equipmenttracker.equipment.service;

public class EquipmentDeletionNotAllowedException extends RuntimeException {

    public EquipmentDeletionNotAllowedException(String message) {
        super(message);
    }
}