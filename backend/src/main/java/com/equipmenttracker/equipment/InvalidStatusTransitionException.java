package com.equipmenttracker.equipment;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(EquipmentStatus from, EquipmentStatus to) {
        super("Invalid equipment status transition: " + from + " to " + to);
    }
}