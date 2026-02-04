package com.expensetracker.api.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    /**
     * Store uploaded PDF file with user_id folder structure
     * File will be renamed to: yyyyMMdd_HHmmss.pdf
     *
     * @param userId  User ID
     * @param file    Uploaded file
     * @return Relative file path from uploads directory
     */
    public String storeFile(Long userId, MultipartFile file) throws IOException {
        log.debug("Storing file for user: {}", userId);

        // Create user directory if not exists
        Path userDir = Paths.get(uploadDir, String.valueOf(userId));
        if (!Files.exists(userDir)) {
            Files.createDirectories(userDir);
            log.debug("Created directory: {}", userDir);
        }

        // Generate filename based on current date and time
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".pdf";
        String newFilename = timestamp + extension;

        // Store file
        Path targetPath = userDir.resolve(newFilename);
        Files.copy(file.getInputStream(), targetPath);

        String relativePath = String.format("%s/%s", userId, newFilename);
        log.info("Stored file: {} for user: {}", relativePath, userId);
        return relativePath;
    }

    /**
     * Delete file by path
     */
    public void deleteFile(String relativePath) throws IOException {
        Path filePath = Paths.get(uploadDir, relativePath);
        if (Files.exists(filePath)) {
            Files.delete(filePath);
            log.info("Deleted file: {}", relativePath);
        }
    }

    /**
     * Get full file path
     */
    public Path getFullPath(String relativePath) {
        return Paths.get(uploadDir, relativePath);
    }
}
