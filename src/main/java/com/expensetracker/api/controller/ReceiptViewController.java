package com.expensetracker.api.controller;

import com.expensetracker.api.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@RequestMapping("/api/receipts")
@RestController
@RequiredArgsConstructor
public class ReceiptViewController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    /**
     * Get current user from security context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * View receipt PDF file
     * GET /api/receipts/view?filePath=1/20260204_115300.pdf
     */
    @GetMapping("/view")
    public ResponseEntity<Resource> viewReceipt(@RequestParam String filePath) {
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        log.info("GET /api/receipts/view - User {} accessing file: {}", userId, filePath);

        // Validate filePath format to prevent directory traversal
        if (filePath.contains("..") || filePath.contains("/") && !filePath.matches("^\\d+/.*")) {
            log.warn("Invalid file path attempted: {}", filePath);
            return ResponseEntity.badRequest().build();
        }

        // Extract user_id from path and validate it matches current user
        String userIdStr = filePath.split("/")[0];
        if (!userIdStr.equals(userId.toString())) {
            log.warn("User {} attempted to access file from user {}: {}", userId, userIdStr, filePath);
            return ResponseEntity.status(403).build();
        }

        try {
            Path fullPath = Paths.get(uploadDir, filePath);
            File file = fullPath.toFile();

            if (!file.exists() || !file.isFile()) {
                log.warn("File not found: {}", fullPath);
                return ResponseEntity.notFound().build();
            }

            // Validate it's a PDF file
            String contentType = Files.probeContentType(fullPath);
            if (contentType == null || !contentType.equals("application/pdf")) {
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    log.warn("File is not a PDF: {}", fullPath);
                    return ResponseEntity.badRequest().build();
                }
                contentType = "application/pdf";
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (IOException e) {
            log.error("Error serving file: {}", filePath, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Download receipt PDF file
     * GET /api/receipts/download?filePath=1/20260204_115300.pdf
     */
    @GetMapping("/download")
    public ResponseEntity<Resource> downloadReceipt(@RequestParam String filePath) {
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        log.info("GET /api/receipts/download - User {} downloading file: {}", userId, filePath);

        // Validate filePath format to prevent directory traversal
        if (filePath.contains("..") || filePath.contains("/") && !filePath.matches("^\\d+/.*")) {
            log.warn("Invalid file path attempted: {}", filePath);
            return ResponseEntity.badRequest().build();
        }

        // Extract user_id from path and validate it matches current user
        String userIdStr = filePath.split("/")[0];
        if (!userIdStr.equals(userId.toString())) {
            log.warn("User {} attempted to download file from user {}: {}", userId, userIdStr, filePath);
            return ResponseEntity.status(403).build();
        }

        try {
            Path fullPath = Paths.get(uploadDir, filePath);
            File file = fullPath.toFile();

            if (!file.exists() || !file.isFile()) {
                log.warn("File not found: {}", fullPath);
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (Exception e) {
            log.error("Error downloading file: {}", filePath, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
