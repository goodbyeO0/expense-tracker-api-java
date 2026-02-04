package com.expensetracker.api.controller;

import com.expensetracker.api.entity.Expense;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.service.FileStorageService;
import com.expensetracker.api.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Path;

@Slf4j
@RequestMapping("/api/receipts")
@RestController
@RequiredArgsConstructor
public class ReceiptController {

    private final FileStorageService fileStorageService;
    private final OpenAiService openAiService;

    /**
     * Get current user from security context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Upload receipt PDF and extract expense data
     * POST /api/receipts/upload
     *
     * @param file PDF file
     * @return Extracted receipt data
     */
    @PostMapping("/upload")
    public ResponseEntity<ReceiptUploadResponse> uploadReceipt(@RequestParam("file") MultipartFile file) {
        User currentUser = getCurrentUser();
        log.info("POST /api/receipts/upload - Uploading receipt for user: {}", currentUser.getId());

        try {
            // Validate file type
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ReceiptUploadResponse("File is empty", null));
            }

            String fileName = file.getOriginalFilename();
            if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest()
                        .body(new ReceiptUploadResponse("Only PDF files are allowed", null));
            }

            // Store file
            String relativePath = fileStorageService.storeFile(currentUser.getId(), file);
            Path fullPath = fileStorageService.getFullPath(relativePath);

            // Extract data using OpenAI
            OpenAiService.ReceiptData receiptData = openAiService.extractFromPdf(fullPath);

            // Parse amount (remove currency symbols if present)
            String amountStr = receiptData.getAmount();
            if (amountStr != null && !amountStr.equals("N/A")) {
                amountStr = amountStr.replaceAll("[^0-9.]", "");
            }

            ReceiptUploadResponse response = new ReceiptUploadResponse(
                    "Receipt processed successfully",
                    new ReceiptDataResponse(
                            amountStr != null && !amountStr.equals("N/A") ? new BigDecimal(amountStr) : null,
                            receiptData.getRecipientName(),
                            receiptData.getBankName(),
                            receiptData.getDate(),
                            receiptData.getTime(),
                            receiptData.getReferenceId(),
                            relativePath
                    )
            );

            log.info("Receipt processed successfully for user: {}", currentUser.getId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to process receipt for user: {}", currentUser.getId(), e);
            return ResponseEntity.internalServerError()
                    .body(new ReceiptUploadResponse("Failed to process receipt: " + e.getMessage(), null));
        }
    }

    /**
     * Response DTO for receipt upload
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class ReceiptUploadResponse {
        private String message;
        private ReceiptDataResponse data;
    }

    /**
     * Data DTO for extracted receipt information
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    @lombok.Builder
    public static class ReceiptDataResponse {
        private java.math.BigDecimal amount;
        private String recipientName;
        private String bankName;
        private String date;
        private String time;
        private String referenceId;
        private String filePath;
    }
}
