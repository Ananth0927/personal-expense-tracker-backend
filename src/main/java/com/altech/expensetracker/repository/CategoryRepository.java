package com.altech.expensetracker.repository;

import com.altech.expensetracker.entity.Category;
import com.altech.expensetracker.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByUserId(Long userId);
    Optional<Category> findByIdAndUserId(Long id, Long userId);
    boolean existsByNameIgnoreCaseAndTypeAndUserId(String name, TransactionType type, Long userId);
}
