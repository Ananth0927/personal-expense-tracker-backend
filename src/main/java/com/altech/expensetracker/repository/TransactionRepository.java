package com.altech.expensetracker.repository;

import com.altech.expensetracker.entity.FinancialTransaction;
import com.altech.expensetracker.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    List<FinancialTransaction> findAllByUserIdOrderByTransactionDateDesc(Long userId);
    List<FinancialTransaction> findAllByUserIdAndTransactionDateBetween(Long userId, LocalDate start, LocalDate end);
    List<FinancialTransaction> findAllByUserIdAndTypeAndTransactionDateBetween(Long userId, TransactionType type, LocalDate start, LocalDate end);
    boolean existsByCategoryIdAndUserId(Long categoryId, Long userId);
}
