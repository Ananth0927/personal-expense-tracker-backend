package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.TransactionDtos.*;
import com.altech.expensetracker.entity.*;
import com.altech.expensetracker.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final CurrentUserService currentUser;
    public CategoryService(CategoryRepository categories, CurrentUserService currentUser) {
        this.categories = categories; this.currentUser = currentUser;
    }
    public List<CategoryResponse> list() {
        return categories.findAllByUserId(currentUser.get().getId()).stream()
            .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getType())).toList();
    }
    public CategoryResponse create(CategoryRequest request) {
        User user = currentUser.get();
        if (categories.existsByNameIgnoreCaseAndTypeAndUserId(request.name().trim(), request.type(), user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        Category c = new Category();
        c.setName(request.name().trim()); c.setType(request.type()); c.setUser(user);
        c = categories.save(c);
        return new CategoryResponse(c.getId(), c.getName(), c.getType());
    }
}
