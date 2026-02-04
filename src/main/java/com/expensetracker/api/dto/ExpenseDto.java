package com.expensetracker.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDto {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @Size(max = 100, message = "Reference ID must not exceed 100 characters")
    private String referenceId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Size(max = 50, message = "Payment method must not exceed 50 characters")
    private String paymentMethod;

    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    private String bankName;

    private LocalDate expenseDate;

    private LocalTime expenseTime;

    private String latitude;

    private String longitude;

    @Size(max = 500, message = "Location address must not exceed 500 characters")
    private String locationAddress;

    @Size(max = 500, message = "Receipt file path must not exceed 500 characters")
    private String receiptFilePath;
}
