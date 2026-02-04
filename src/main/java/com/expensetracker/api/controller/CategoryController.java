package com.expensetracker.api.controller;

import com.expensetracker.api.dto.CategoryDto;
import com.expensetracker.api.entity.Category;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/api/categories")
@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Get current user from security context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Create a new category
     * POST /api/categories
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        User currentUser = getCurrentUser();
        log.info("POST /api/categories - Creating category '{}' for user: {}",
                categoryDto.getName(), currentUser.getId());

        Category category = categoryService.createCategory(currentUser.getId(), categoryDto.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    /**
     * Get all categories for current user
     * GET /api/categories
     */
    @GetMapping
    public ResponseEntity<List<Category>> getCategories() {
        User currentUser = getCurrentUser();
        log.info("GET /api/categories - Fetching categories for user: {}", currentUser.getId());

        List<Category> categories = categoryService.getCategoriesByUserId(currentUser.getId());
        return ResponseEntity.ok(categories);
    }

    /**
     * Get a specific category by id
     * GET /api/categories/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategory(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("GET /api/categories/{} - Fetching category for user: {}", id, currentUser.getId());

        Category category = categoryService.getCategoryById(id, currentUser.getId());
        return ResponseEntity.ok(category);
    }

    /**
     * Update a category
     * PUT /api/categories/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDto categoryDto) {
        User currentUser = getCurrentUser();
        log.info("PUT /api/categories/{} - Updating category to '{}' for user: {}",
                id, categoryDto.getName(), currentUser.getId());

        Category category = categoryService.updateCategory(id, currentUser.getId(), categoryDto.getName());
        return ResponseEntity.ok(category);
    }

    /**
     * Delete a category
     * DELETE /api/categories/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("DELETE /api/categories/{} - Deleting category for user: {}", id, currentUser.getId());

        categoryService.deleteCategory(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
