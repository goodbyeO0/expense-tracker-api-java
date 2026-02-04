package com.expensetracker.api.controller;

import com.expensetracker.api.dto.BudgetDto;
import com.expensetracker.api.entity.Budget;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestMapping("/api/budgets")
@RestController
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    /**
     * Get current user from security context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Create a new budget
     * POST /api/budgets
     */
    @PostMapping
    public ResponseEntity<Budget> createBudget(@Valid @RequestBody BudgetDto budgetDto) {
        User currentUser = getCurrentUser();
        log.info("POST /api/budgets - Creating budget for user: {}", currentUser.getId());

        Budget budget = budgetService.createBudget(currentUser.getId(), budgetDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(budget);
    }

    /**
     * Get all budgets for current user
     * GET /api/budgets
     */
    @GetMapping
    public ResponseEntity<List<Budget>> getBudgets() {
        User currentUser = getCurrentUser();
        log.info("GET /api/budgets - Fetching budgets for user: {}", currentUser.getId());

        List<Budget> budgets = budgetService.getBudgetsByUserId(currentUser.getId());
        return ResponseEntity.ok(budgets);
    }

    /**
     * Get active budgets at a specific date
     * GET /api/budgets/active?date=2026-02-04
     */
    @GetMapping("/active")
    public ResponseEntity<List<Budget>> getActiveBudgets(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User currentUser = getCurrentUser();
        LocalDate queryDate = date != null ? date : LocalDate.now();
        log.info("GET /api/budgets/active - Fetching active budgets for user: {} at date: {}",
                currentUser.getId(), queryDate);

        List<Budget> budgets = budgetService.getActiveBudgetsByDate(currentUser.getId(), queryDate);
        return ResponseEntity.ok(budgets);
    }

    /**
     * Get budgets by category
     * GET /api/budgets/by-category/{categoryId}
     */
    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<Budget>> getBudgetsByCategory(@PathVariable Long categoryId) {
        User currentUser = getCurrentUser();
        log.info("GET /api/budgets/by-category/{} - Fetching budgets for user: {}", categoryId, currentUser.getId());

        List<Budget> budgets = budgetService.getBudgetsByCategory(currentUser.getId(), categoryId);
        return ResponseEntity.ok(budgets);
    }

    /**
     * Get a specific budget by id
     * GET /api/budgets/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Budget> getBudget(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("GET /api/budgets/{} - Fetching budget for user: {}", id, currentUser.getId());

        Budget budget = budgetService.getBudgetById(id, currentUser.getId());
        return ResponseEntity.ok(budget);
    }

    /**
     * Update a budget
     * PUT /api/budgets/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Budget> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetDto budgetDto) {
        User currentUser = getCurrentUser();
        log.info("PUT /api/budgets/{} - Updating budget for user: {}", id, currentUser.getId());

        Budget budget = budgetService.updateBudget(id, currentUser.getId(), budgetDto);
        return ResponseEntity.ok(budget);
    }

    /**
     * Delete a budget
     * DELETE /api/budgets/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("DELETE /api/budgets/{} - Deleting budget for user: {}", id, currentUser.getId());

        budgetService.deleteBudget(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
