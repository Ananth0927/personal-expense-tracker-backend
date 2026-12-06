package com.altech.expensetracker.dto;

import java.math.BigDecimal;
import java.util.Map;

public final class DashboardDtos {
    private DashboardDtos() {}
    public record SummaryResponse(String month, BigDecimal totalIncome, BigDecimal totalExpenses,
                                  BigDecimal remainingBalance, Map<String, BigDecimal> expensesByCategory) {}
}
