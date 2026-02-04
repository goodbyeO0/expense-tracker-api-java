package com.expensetracker.api.service;

import com.expensetracker.api.dto.ExpenseDto;
import com.expensetracker.api.entity.Category;
import com.expensetracker.api.entity.Expense;
import com.expensetracker.api.entity.Receipt;
import com.expensetracker.api.repository.ExpenseRepository;
import com.expensetracker.api.repository.ReceiptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ReceiptRepository receiptRepository;
    private final CategoryService categoryService;

    /**
     * Create a new expense manually
     */
    @Transactional
    public Expense createExpense(Long userId, ExpenseDto expenseDto) {
        log.debug("Creating expense for user: {}", userId);

        // Validate category exists and belongs to user
        Category category = categoryService.getCategoryById(expenseDto.getCategoryId(), userId);

        Expense expense = buildExpense(userId, expenseDto, category);

        Expense savedExpense = expenseRepository.save(expense);

        // Create receipt record if receiptFilePath is provided
        if (expenseDto.getReceiptFilePath() != null && !expenseDto.getReceiptFilePath().isEmpty()) {
            Receipt receipt = Receipt.builder()
                    .expense(savedExpense)
                    .filePath(expenseDto.getReceiptFilePath())
                    .fileName(extractFileName(expenseDto.getReceiptFilePath()))
                    .build();
            receiptRepository.save(receipt);
            log.info("Created receipt for expense: {} for user: {}", savedExpense.getId(), userId);
        }

        log.info("Created expense with id: {} for user: {}", savedExpense.getId(), userId);
        return savedExpense;
    }

    /**
     * Create expense from PDF receipt data
     */
    @Transactional
    public Expense createExpenseFromReceipt(
            Long userId,
            BigDecimal amount,
            String recipientName,
            String bankName,
            String date,
            String time,
            String referenceId,
            String receiptFilePath) {
        log.debug("Creating expense from receipt for user: {}", userId);

        // Parse date and time
        LocalDate expenseDate = parseDate(date);
        LocalTime expenseTime = parseTime(time);

        // Find or create "eat" category as default
        Category category = categoryService.getCategoriesByUserId(userId).stream()
                .filter(c -> c.getName().equalsIgnoreCase("eat"))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Default category not found"));

        ExpenseDto expenseDto = ExpenseDto.builder()
                .categoryId(category.getId())
                .amount(amount)
                .referenceId(referenceId)
                .description(recipientName)
                .bankName(bankName)
                .expenseDate(expenseDate)
                .expenseTime(expenseTime)
                .build();

        Expense expense = buildExpense(userId, expenseDto, category);
        Expense savedExpense = expenseRepository.save(expense);

        // Create receipt record
        Receipt receipt = Receipt.builder()
                .expense(savedExpense)
                .filePath(receiptFilePath)
                .fileName(extractFileName(receiptFilePath))
                .build();

        receiptRepository.save(receipt);
        log.info("Created expense from receipt with id: {} for user: {}", savedExpense.getId(), userId);
        return savedExpense;
    }

    /**
     * Get all expenses for a user
     */
    @Transactional(readOnly = true)
    public List<Expense> getExpensesByUserId(Long userId) {
        log.debug("Fetching expenses for user: {}", userId);
        List<Expense> expenses = expenseRepository.findByUserIdOrderByExpenseDateDesc(userId);
        log.info("Found {} expenses for user: {}", expenses.size(), userId);
        return expenses;
    }

    /**
     * Get expenses by category
     */
    @Transactional(readOnly = true)
    public List<Expense> getExpensesByCategory(Long userId, Long categoryId) {
        log.debug("Fetching expenses for user: {} and category: {}", userId, categoryId);
        return expenseRepository.findByUserIdAndCategoryId(userId, categoryId);
    }

    /**
     * Get expenses by date range
     */
    @Transactional(readOnly = true)
    public List<Expense> getExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching expenses for user: {} between {} and {}", userId, startDate, endDate);
        return expenseRepository.findByUserIdAndExpenseDateBetween(userId, startDate, endDate);
    }

    /**
     * Get a specific expense by id
     */
    @Transactional(readOnly = true)
    public Expense getExpenseById(Long id, Long userId) {
        log.debug("Fetching expense with id: {} for user: {}", id, userId);
        return expenseRepository.findById(id)
                .filter(expense -> expense.getUserId().equals(userId))
                .orElseThrow(() -> {
                    log.warn("Expense with id: {} not found for user: {}", id, userId);
                    return new IllegalArgumentException("Expense not found");
                });
    }

    /**
     * Delete an expense
     */
    @Transactional
    public void deleteExpense(Long id, Long userId) {
        log.debug("Deleting expense with id: {} for user: {}", id, userId);

        Expense expense = getExpenseById(id, userId);
        expenseRepository.delete(expense);
        log.info("Deleted expense with id: {} for user: {}", id, userId);
    }

    /**
     * Build expense entity from DTO
     */
    private Expense buildExpense(Long userId, ExpenseDto dto, Category category) {
        return Expense.builder()
                .userId(userId)
                .category(category)
                .referenceId(dto.getReferenceId())
                .amount(dto.getAmount())
                .description(dto.getDescription())
                .paymentMethod(dto.getPaymentMethod())
                .bankName(dto.getBankName())
                .expenseDate(dto.getExpenseDate() != null ? dto.getExpenseDate() : LocalDate.now())
                .expenseTime(dto.getExpenseTime() != null ? dto.getExpenseTime() : LocalTime.now())
                .latitude(dto.getLatitude() != null ? new BigDecimal(dto.getLatitude()) : null)
                .longitude(dto.getLongitude() != null ? new BigDecimal(dto.getLongitude()) : null)
                .locationAddress(dto.getLocationAddress())
                .build();
    }

    /**
     * Parse date from string (handles various formats)
     */
    private LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.equals("N/A")) {
            return LocalDate.now();
        }

        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("d/M/yyyy"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );

        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(dateString, formatter);
            } catch (Exception e) {
                // Try next formatter
            }
        }

        log.warn("Could not parse date: {}, using today", dateString);
        return LocalDate.now();
    }

    /**
     * Parse time from string (handles various formats)
     */
    private LocalTime parseTime(String timeString) {
        if (timeString == null || timeString.equals("N/A")) {
            return LocalTime.now();
        }

        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("HH:mm"),
                DateTimeFormatter.ofPattern("H:mm"),
                DateTimeFormatter.ofPattern("HH:mm:ss")
        );

        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalTime.parse(timeString, formatter);
            } catch (Exception e) {
                // Try next formatter
            }
        }

        log.warn("Could not parse time: {}, using now", timeString);
        return LocalTime.now();
    }

    /**
     * Extract file name from file path
     */
    private String extractFileName(String filePath) {
        if (filePath == null) {
            return null;
        }
        return filePath.substring(filePath.lastIndexOf(java.io.File.separatorChar) + 1);
    }
}
