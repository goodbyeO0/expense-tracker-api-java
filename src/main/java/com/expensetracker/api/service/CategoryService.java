package com.expensetracker.api.service;

import com.expensetracker.api.entity.Category;
import com.expensetracker.api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Create a new category for a user
     */
    @Transactional
    public Category createCategory(Long userId, String name) {
        log.debug("Creating category '{}' for user: {}", name, userId);

        // Check if category already exists for this user
        if (categoryRepository.existsByNameAndUserId(name, userId)) {
            throw new IllegalArgumentException("Category '" + name + "' already exists for user");
        }

        Category category = Category.builder()
                .userId(userId)
                .name(name)
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Created category '{}' with id: {} for user: {}", name, savedCategory.getId(), userId);
        return savedCategory;
    }

    /**
     * Get all categories for a user
     */
    @Transactional(readOnly = true)
    public List<Category> getCategoriesByUserId(Long userId) {
        log.debug("Fetching categories for user: {}", userId);
        List<Category> categories = categoryRepository.findByUserId(userId);
        log.info("Found {} categories for user: {}", categories.size(), userId);
        return categories;
    }

    /**
     * Get a specific category by id and user id
     */
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id, Long userId) {
        log.debug("Fetching category with id: {} for user: {}", id, userId);
        return categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Category with id: {} not found for user: {}", id, userId);
                    return new IllegalArgumentException("Category not found");
                });
    }

    /**
     * Update a category
     */
    @Transactional
    public Category updateCategory(Long id, Long userId, String name) {
        log.debug("Updating category with id: {} for user: {}", id, userId);

        Category category = getCategoryById(id, userId);

        // Check if new name already exists for another category
        if (!category.getName().equals(name) && categoryRepository.existsByNameAndUserId(name, userId)) {
            throw new IllegalArgumentException("Category '" + name + "' already exists");
        }

        category.setName(name);
        Category updatedCategory = categoryRepository.save(category);
        log.info("Updated category '{}' with id: {} for user: {}", name, id, userId);
        return updatedCategory;
    }

    /**
     * Delete a category
     */
    @Transactional
    public void deleteCategory(Long id, Long userId) {
        log.debug("Deleting category with id: {} for user: {}", id, userId);

        Category category = getCategoryById(id, userId);
        categoryRepository.delete(category);
        log.info("Deleted category '{}' with id: {} for user: {}", category.getName(), id, userId);
    }

    /**
     * Initialize default categories for a new user
     */
    @Transactional
    public void initializeDefaultCategories(Long userId) {
        log.info("Initializing default categories for new user: {}", userId);

        String[] defaultCategories = {"eat", "shopping", "clothes"};

        for (String categoryName : defaultCategories) {
            if (!categoryRepository.existsByNameAndUserId(categoryName, userId)) {
                Category category = Category.builder()
                        .userId(userId)
                        .name(categoryName)
                        .build();
                categoryRepository.save(category);
                log.debug("Created default category '{}' for user: {}", categoryName, userId);
            }
        }

        log.info("Default categories initialized for user: {}", userId);
    }
}
