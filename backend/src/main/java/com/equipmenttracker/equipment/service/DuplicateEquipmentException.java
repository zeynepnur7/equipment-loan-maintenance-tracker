package com.equipmenttracker.equipment.service;

public class DuplicateEquipmentException extends RuntimeException {

    public DuplicateEquipmentException(String message) {
        super(message);
    }
    
    public DuplicateEquipmentException(String message, Throwable cause) {
        super(message, cause);
    }
}