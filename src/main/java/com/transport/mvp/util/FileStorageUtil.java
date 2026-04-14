package com.transport.mvp.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/**
 * Utility for storing driver license files on the local filesystem.
 * Files are stored in ./uploads/licenses/ and served at /uploads/licenses/**
 *
 * <p>Only allows: JPEG, PNG, and PDF files (max 5MB enforced via Spring config).
 */
@Component
@Slf4j
public class FileStorageUtil {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "application/pdf"
    );

    @Value("${app.upload.dir:./uploads/licenses}")
    private String uploadDir;

    /**
     * Stores a license file and returns the saved filename.
     *
     * @param file     the uploaded MultipartFile
     * @param driverId the driver ID (used in filename for traceability)
     * @return the saved filename (not full path)
     * @throws IllegalArgumentException if file type is not allowed
     */
    public String storeFile(MultipartFile file, Long driverId) {
        // Validate content type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Invalid file type. Only JPEG, PNG, and PDF files are allowed.");
        }

        // Derive extension from original filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // Generate unique filename: driver-{id}-{uuid}.{ext}
        String filename = "driver-" + driverId + "-" + UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(uploadDir);
            // Create directories if they don't exist
            Files.createDirectories(uploadPath);

            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("License file stored: {}", filename);
            return filename;

        } catch (IOException e) {
            log.error("Failed to store file: {}", e.getMessage());
            throw new RuntimeException("Could not store file. Please try again.", e);
        }
    }

    /**
     * Deletes a previously stored license file.
     *
     * @param filename the filename (not full path) to delete
     */
    public void deleteFile(String filename) {
        if (filename == null || filename.isBlank()) return;
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename);
            Files.deleteIfExists(filePath);
            log.info("License file deleted: {}", filename);
        } catch (IOException e) {
            log.warn("Could not delete file {}: {}", filename, e.getMessage());
        }
    }
}
