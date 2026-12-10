package com.equipmenttracker.loan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateLoanRequest(
        @NotBlank(message = "equipmentId is required") String equipmentId,
        @NotNull(message = "dueDate is required") LocalDate dueDate
) {
}