package com.equipmenttracker.equipment.service;

public class InvalidEquipmentException extends RuntimeException {

    public InvalidEquipmentException(String message) {
        super(message);
    }
}