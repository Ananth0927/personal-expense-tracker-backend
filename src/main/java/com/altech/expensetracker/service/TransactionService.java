package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.TransactionDtos.*;
import com.altech.expensetracker.entity.*;
import com.altech.expensetracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactions;
    private final CategoryRepository categories;
    private final CurrentUserService currentUser;


    public TransactionService(TransactionRepository transactions, CategoryRepository categories, CurrentUserService currentUser) {
        this.transactions = transactions; this.categories = categories; this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list() {
        return transactions.findAllByUserIdOrderByTransactionDateDesc(currentUser.get().getId()).stream().map(this::toResponse).toList();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        FinancialTransaction tx = new FinancialTransaction();
        apply(tx, request);
        tx.setUser(currentUser.get());
        return toResponse(transactions.save(tx));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        FinancialTransaction tx = findOwned(id);
        apply(tx, request);
        return toResponse(transactions.save(tx));
    }

    public void delete(Long id) {
        transactions.delete(findOwned(id));
    }

    private FinancialTransaction findOwned(Long id) {
        FinancialTransaction tx = transactions.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (!tx.getUser().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found");
        }
        return tx;
    }

    private void apply(FinancialTransaction tx, TransactionRequest request) {
        tx.setType(request.type());
        tx.setAmount(request.amount());
        tx.setDescription(request.description().trim());
        tx.setTransactionDate(request.transactionDate());
        if (request.categoryId() == null) {
            tx.setCategory(null);
        } else {
            Category category = categories.findByIdAndUserId(request.categoryId(), currentUser.get().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"));
            if (category.getType() != request.type()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category type must match transaction type");
            }
            tx.setCategory(category);
        }
    }

    private TransactionResponse toResponse(FinancialTransaction tx) {
        return new TransactionResponse(tx.getId(), tx.getType(), tx.getAmount(), tx.getDescription(),
            tx.getTransactionDate(), tx.getCategory() == null ? null : tx.getCategory().getId(),
            tx.getCategory() == null ? null : tx.getCategory().getName());
    }
}
