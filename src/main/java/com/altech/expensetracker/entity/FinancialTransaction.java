package com.altech.expensetracker.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "financial_transactions", indexes = {
    @Index(name = "idx_transaction_user_date", columnList = "user_id, transaction_date")
})
public class FinancialTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 150)
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() { return id; }

    public TransactionType getType() { return type; }

    public BigDecimal getAmount() { return amount; }

    public String getDescription() { return description; }

    public LocalDate getTransactionDate() { return transactionDate; }

    public Category getCategory() { return category; }

    public User getUser() { return user; }

    public void setType(TransactionType type) { this.type = type; }

    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public void setDescription(String description) { this.description = description; }

    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public void setCategory(Category category) { this.category = category; }

    public void setUser(User user) { this.user = user; }
}
