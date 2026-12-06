package com.altech.expensetracker.dto;

import com.altech.expensetracker.entity.TransactionType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class TransactionDtos {
    private TransactionDtos() {}
    public record TransactionRequest(
        @NotNull TransactionType type,
        @NotNull @DecimalMin("0.01") @Digits(integer=10, fraction=2) BigDecimal amount,
        @NotBlank @Size(max=150) String description,
        @NotNull LocalDate transactionDate,
        Long categoryId
    ) {}
    public record TransactionResponse(
        Long id, TransactionType type, BigDecimal amount, String description,
        LocalDate transactionDate, Long categoryId, String categoryName
    ) {}
    public record CategoryRequest(@NotBlank @Size(max=80) String name, @NotNull TransactionType type) {}
    public record CategoryResponse(Long id, String name, TransactionType type) {}
    public record BudgetRequest(
        @NotNull @DecimalMin("0.01") @Digits(integer=10, fraction=2) BigDecimal amountLimit,
        @NotBlank @Pattern(regexp="\\d{4}-\\d{2}", message="month must use YYYY-MM format") String month,
        Long categoryId
    ) {}
    public record BudgetResponse(Long id, BigDecimal amountLimit, String month, Long categoryId, String categoryName) {}
}
