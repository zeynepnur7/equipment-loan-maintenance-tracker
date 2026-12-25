package com.equipmenttracker.loan;

public record ConfirmReturnRequest(
        String condition,
        String description
) {
    public ConfirmReturnRequest(String condition) {
        this(condition, null);
    }
}