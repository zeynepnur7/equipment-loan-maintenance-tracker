package com.equipmenttracker.loan;

import jakarta.validation.constraints.NotBlank;

public record CreateWaitingRequest(
        @NotBlank(message = "Equipment ID is required.")
        String equipmentId
) {
}