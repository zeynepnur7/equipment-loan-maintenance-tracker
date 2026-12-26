package com.equipmenttracker.loan;

import jakarta.validation.constraints.Size;

public record ConfirmReturnRequest(
        String condition,
        @Size(max = 1000, message = "Description must be at most 1000 characters.")
        String description
) {
    public ConfirmReturnRequest(String condition) {
        this(condition, null);
    }
}