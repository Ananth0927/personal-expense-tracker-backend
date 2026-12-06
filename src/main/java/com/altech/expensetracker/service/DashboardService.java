package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.DashboardDtos.SummaryResponse;
import com.altech.expensetracker.entity.*;
import com.altech.expensetracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class DashboardService {
    private static final Logger LOGGER = Logger.getLogger(DashboardService.class.getName());

    private final TransactionRepository transactions;
    private final CurrentUserService currentUser;
    public DashboardService(TransactionRepository transactions, CurrentUserService currentUser) {
        this.transactions = transactions; this.currentUser = currentUser;
    }
    @Transactional(readOnly = true)
    public SummaryResponse summary(String month) {
        YearMonth ym = YearMonth.parse(month);
       LOGGER.info("Fetching dashboard summary for month: " + ym.atDay(1) + " to " + ym.atEndOfMonth());
        var rows = transactions.findAllByUserIdAndTransactionDateBetween(
            currentUser.get().getId(), ym.atDay(1), ym.atEndOfMonth());
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();
        LOGGER.info("Found " + rows.size() + " transactions for the specified period.");
        for (FinancialTransaction tx : rows) {
            if (tx.getType() == TransactionType.INCOME) {
                income = income.add(tx.getAmount());
            } else {
                expenses = expenses.add(tx.getAmount());
                String category = tx.getCategory() == null ? "Uncategorized" : tx.getCategory().getName();
                byCategory.merge(category, tx.getAmount(), BigDecimal::add);
            }
        }
        return new SummaryResponse(month, income, expenses, income.subtract(expenses), byCategory);
    }
}
