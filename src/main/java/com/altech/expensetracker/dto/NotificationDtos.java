package com.altech.expensetracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public final class NotificationDtos {
    private NotificationDtos() {}

    public record MonthlySummaryRequest(
        @NotNull @Positive Long userId,
        @NotBlank @Email String emailId,
        @NotNull @DecimalMin("0.00") BigDecimal totalSalary,
        @NotNull @DecimalMin("0.00") BigDecimal totalExpense,
        @NotNull @DecimalMin("0.00") BigDecimal totalBudget
    ) {}

    public record NotificationResponse(String message) {}
}
