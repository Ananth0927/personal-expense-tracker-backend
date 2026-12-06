package com.altech.expensetracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "budgets")
public class Budget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountLimit;

    @Column(nullable = false, length = 7)
    private String month; // YYYY-MM

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category; // null means overall monthly budget

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() { return id; }
    public BigDecimal getAmountLimit() { return amountLimit; }
    public void setAmountLimit(BigDecimal amountLimit) { this.amountLimit = amountLimit; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public Category getCategory() { return category; }
    public void setCategory(Category category)
    { this.category = category; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
