package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.TransactionDtos.*;
import com.altech.expensetracker.entity.*;
import com.altech.expensetracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class BudgetService {
    private final BudgetRepository budgets;
    private final CategoryRepository categories;
    private final CurrentUserService currentUser;
    public BudgetService(BudgetRepository budgets, CategoryRepository categories, CurrentUserService currentUser) {
        this.budgets = budgets; this.categories = categories; this.currentUser = currentUser;
    }
    public List<BudgetResponse> list(String month) {
        return budgets.findAllByUserIdAndMonth(currentUser.get().getId(), month).stream().map(this::map).toList();
    }
    public BudgetResponse create(BudgetRequest request) {
        User user = currentUser.get();
        Budget b = new Budget();
        b.setAmountLimit(request.amountLimit());
        b.setMonth(request.month());
        b.setUser(user);
        if (request.categoryId() != null) {
            Category c = categories.findByIdAndUserId(request.categoryId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"));
            b.setCategory(c);
        }
        return map(budgets.save(b));
    }
    public void delete(Long id) {
        Budget b = budgets.findByIdAndUserId(id, currentUser.get().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
        budgets.delete(b);
    }
    private BudgetResponse map(Budget b) {
        return new BudgetResponse(b.getId(), b.getAmountLimit(), b.getMonth(),
            b.getCategory() == null ? null : b.getCategory().getId(),
            b.getCategory() == null ? null : b.getCategory().getName());
    }
}
