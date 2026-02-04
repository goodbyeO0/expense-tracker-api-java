package com.expensetracker.api.service;

import com.expensetracker.api.dto.BudgetDto;
import com.expensetracker.api.entity.Budget;
import com.expensetracker.api.entity.Category;
import com.expensetracker.api.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;

    /**
     * Create a new budget
     */
    @Transactional
    public Budget createBudget(Long userId, BudgetDto budgetDto) {
        log.debug("Creating budget for user: {}", userId);

        // Validate category exists and belongs to user
        Category category = categoryService.getCategoryById(budgetDto.getCategoryId(), userId);

        // Set default dates if not provided
        LocalDate startDate = budgetDto.getStartDate() != null ? budgetDto.getStartDate() : LocalDate.now();
        LocalDate endDate = budgetDto.getEndDate();

        // If period is monthly and no end date, set to end of month
        if ("monthly".equalsIgnoreCase(budgetDto.getPeriod()) && endDate == null) {
            endDate = startDate.plusMonths(1);
        }

        Budget budget = Budget.builder()
                .userId(userId)
                .category(category)
                .amount(budgetDto.getAmount())
                .period(budgetDto.getPeriod())
                .startDate(startDate)
                .endDate(endDate)
                .alertThreshold(budgetDto.getAlertThreshold() != null
                        ? budgetDto.getAlertThreshold()
                        : budgetDto.getAmount().multiply(BigDecimal.valueOf(0.8))) // Default 80%
                .build();

        Budget savedBudget = budgetRepository.save(budget);
        log.info("Created budget with id: {} for user: {}", savedBudget.getId(), userId);
        return savedBudget;
    }

    /**
     * Get all budgets for a user
     */
    @Transactional(readOnly = true)
    public List<Budget> getBudgetsByUserId(Long userId) {
        log.debug("Fetching budgets for user: {}", userId);
        List<Budget> budgets = budgetRepository.findByUserId(userId);
        log.info("Found {} budgets for user: {}", budgets.size(), userId);
        return budgets;
    }

    /**
     * Get active budgets for a user at a specific date
     */
    @Transactional(readOnly = true)
    public List<Budget> getActiveBudgetsByDate(Long userId, LocalDate date) {
        log.debug("Fetching active budgets for user: {} at date: {}", userId, date);
        return budgetRepository.findActiveBudgetsByUserIdAndDate(userId, date);
    }

    /**
     * Get budgets by category
     */
    @Transactional(readOnly = true)
    public List<Budget> getBudgetsByCategory(Long userId, Long categoryId) {
        log.debug("Fetching budgets for user: {} and category: {}", userId, categoryId);
        return budgetRepository.findByUserIdAndCategoryId(userId, categoryId);
    }

    /**
     * Get a specific budget by id
     */
    @Transactional(readOnly = true)
    public Budget getBudgetById(Long id, Long userId) {
        log.debug("Fetching budget with id: {} for user: {}", id, userId);
        return budgetRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Budget with id: {} not found for user: {}", id, userId);
                    return new IllegalArgumentException("Budget not found");
                });
    }

    /**
     * Update a budget
     */
    @Transactional
    public Budget updateBudget(Long id, Long userId, BudgetDto budgetDto) {
        log.debug("Updating budget with id: {} for user: {}", id, userId);

        Budget budget = getBudgetById(id, userId);

        // Validate category if changed
        if (!budget.getCategory().getId().equals(budgetDto.getCategoryId())) {
            Category category = categoryService.getCategoryById(budgetDto.getCategoryId(), userId);
            budget.setCategory(category);
        }

        budget.setAmount(budgetDto.getAmount());
        budget.setPeriod(budgetDto.getPeriod());
        budget.setStartDate(budgetDto.getStartDate() != null ? budgetDto.getStartDate() : budget.getStartDate());
        budget.setEndDate(budgetDto.getEndDate());
        budget.setAlertThreshold(budgetDto.getAlertThreshold() != null
                ? budgetDto.getAlertThreshold()
                : budget.getAlertThreshold());

        Budget updatedBudget = budgetRepository.save(budget);
        log.info("Updated budget with id: {} for user: {}", id, userId);
        return updatedBudget;
    }

    /**
     * Delete a budget
     */
    @Transactional
    public void deleteBudget(Long id, Long userId) {
        log.debug("Deleting budget with id: {} for user: {}", id, userId);

        Budget budget = getBudgetById(id, userId);
        budgetRepository.delete(budget);
        log.info("Deleted budget with id: {} for user: {}", id, userId);
    }
}
