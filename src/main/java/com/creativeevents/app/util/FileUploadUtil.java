package com.creativeevents.app.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FileUploadUtil {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadUtil.class);
    
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    /**
     * Save uploaded file to the upload directory
     * @param file MultipartFile to be saved
     * @return relative path of saved file
     * @throws IOException if file cannot be saved
     */
    public static String saveFile(MultipartFile file) throws IOException {
        logger.info("Saving uploaded file: {}", file.getOriginalFilename());
        
        // Validate file
        validateFile(file);
        
        // Create upload directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
            logger.info("Created upload directory: {}", UPLOAD_DIR);
        }
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + "." + extension;
        
        // Save file
        Path filePath = Paths.get(UPLOAD_DIR + uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        logger.info("File saved successfully: {}", uniqueFilename);
        
        // Return relative path for web access
        return "/uploads/" + uniqueFilename;
    }

    /**
     * Validate uploaded file
     * @param file MultipartFile to validate
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum limit of 5MB");
        }
        
        // Check file extension
        String filename = file.getOriginalFilename();
        String extension = getFileExtension(filename);
        
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(
                "Invalid file type. Allowed types: " + String.join(", ", ALLOWED_EXTENSIONS)
            );
        }
        
        // Check MIME type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file format");
        }
        
        logger.debug("File validation successful: {}", filename);
    }

    /**
     * Get file extension from filename
     * @param filename name of the file
     * @return file extension
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        
        return filename.substring(lastDotIndex + 1);
    }

    /**
     * Delete file from upload directory
     * @param filePath relative path of file to delete
     * @return true if file was deleted, false otherwise
     */
    public static boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        
        try {
            // Remove leading slash if present
            String filename = filePath.startsWith("/") ? filePath.substring(1) : filePath;
            Path path = Paths.get("src/main/resources/static/" + filename);
            
            if (Files.exists(path)) {
                Files.delete(path);
                logger.info("File deleted successfully: {}", filename);
                return true;
            } else {
                logger.warn("File not found: {}", filename);
                return false;
            }
        } catch (IOException e) {
            logger.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    /**
     * Check if file exists
     * @param filePath relative path of file
     * @return true if file exists, false otherwise
     */
    public static boolean fileExists(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        
        String filename = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        Path path = Paths.get("src/main/resources/static/" + filename);
        return Files.exists(path);
    }

    /**
     * Get file size in bytes
     * @param filePath relative path of file
     * @return file size in bytes, or -1 if file doesn't exist
     */
    public static long getFileSize(String filePath) {
        try {
            String filename = filePath.startsWith("/") ? filePath.substring(1) : filePath;
            Path path = Paths.get("src/main/resources/static/" + filename);
            
            if (Files.exists(path)) {
                return Files.size(path);
            }
        } catch (IOException e) {
            logger.error("Error getting file size: {}", filePath, e);
        }
        return -1;
    }

    /**
     * Format file size to human-readable string
     * @param bytes file size in bytes
     * @return formatted file size string
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }
}