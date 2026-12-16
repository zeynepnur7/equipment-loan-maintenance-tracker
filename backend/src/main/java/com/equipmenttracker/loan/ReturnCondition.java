package com.equipmenttracker.loan;

public enum ReturnCondition {
    GOOD,
    DAMAGED;

    public static ReturnCondition fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ReturnCondition.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}