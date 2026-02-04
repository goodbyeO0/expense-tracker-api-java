package com.expensetracker.api.controller;

import com.expensetracker.api.dto.ExpenseDto;
import com.expensetracker.api.entity.Expense;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.service.ExpenseService;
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
@RequestMapping("/api/expenses")
@RestController
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * Get current user from security context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Create a new expense (manual entry)
     * POST /api/expenses
     */
    @PostMapping
    public ResponseEntity<Expense> createExpense(@Valid @RequestBody ExpenseDto expenseDto) {
        User currentUser = getCurrentUser();
        log.info("POST /api/expenses - Creating expense for user: {}", currentUser.getId());

        Expense expense = expenseService.createExpense(currentUser.getId(), expenseDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(expense);
    }

    /**
     * Get all expenses for current user
     * GET /api/expenses
     */
    @GetMapping
    public ResponseEntity<List<Expense>> getExpenses() {
        User currentUser = getCurrentUser();
        log.info("GET /api/expenses - Fetching expenses for user: {}", currentUser.getId());

        List<Expense> expenses = expenseService.getExpensesByUserId(currentUser.getId());
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expenses by date range
     * GET /api/expenses/by-date-range?startDate=2024-01-01&endDate=2024-12-31
     */
    @GetMapping("/by-date-range")
    public ResponseEntity<List<Expense>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User currentUser = getCurrentUser();
        log.info("GET /api/expenses/by-date-range - Fetching expenses for user: {} from {} to {}",
                currentUser.getId(), startDate, endDate);

        List<Expense> expenses = expenseService.getExpensesByDateRange(currentUser.getId(), startDate, endDate);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expenses by category
     * GET /api/expenses/by-category/{categoryId}
     */
    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<Expense>> getExpensesByCategory(@PathVariable Long categoryId) {
        User currentUser = getCurrentUser();
        log.info("GET /api/expenses/by-category/{} - Fetching expenses for user: {}", categoryId, currentUser.getId());

        List<Expense> expenses = expenseService.getExpensesByCategory(currentUser.getId(), categoryId);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get a specific expense by id
     * GET /api/expenses/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpense(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("GET /api/expenses/{} - Fetching expense for user: {}", id, currentUser.getId());

        Expense expense = expenseService.getExpenseById(id, currentUser.getId());
        return ResponseEntity.ok(expense);
    }

    /**
     * Delete an expense
     * DELETE /api/expenses/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        log.info("DELETE /api/expenses/{} - Deleting expense for user: {}", id, currentUser.getId());

        expenseService.deleteExpense(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
