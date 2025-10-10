package com.smartcard.digitalbusinesscard.service;

import com.smartcard.digitalbusinesscard.config.FileUploadConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Service class for file upload operations
 */
@Service
public class FileUploadService {

    private static final Logger log = LoggerFactory.getLogger(FileUploadService.class);

    private final FileUploadConfig fileUploadConfig;

    public FileUploadService(FileUploadConfig fileUploadConfig) {
        this.fileUploadConfig = fileUploadConfig;
    }

    /**
     * Save uploaded file
     */
    public String saveFile(MultipartFile file, String directory) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Cannot upload empty file");
        }

        // Validate file size
        if (file.getSize() > fileUploadConfig.getMaxFileSize()) {
            throw new IOException("File size exceeds maximum allowed size");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !fileUploadConfig.getAllowedTypes().contains(contentType)) {
            throw new IOException("File type not allowed: " + contentType);
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(fileUploadConfig.getUploadDir(), directory);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + extension;

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path
        return directory + "/" + filename;
    }

    /**
     * Delete file
     */
    public void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        Path path = Paths.get(fileUploadConfig.getUploadDir(), filePath);
        if (Files.exists(path)) {
            Files.delete(path);
        }
    }

    /**
     * Save profile picture
     */
    public String saveProfilePicture(MultipartFile file) throws IOException {
        return saveFile(file, "profiles");
    }

    /**
     * Save company logo
     */
    public String saveCompanyLogo(MultipartFile file) throws IOException {
        return saveFile(file, "logos");
    }

    /**
     * Validate image file
     */
    public boolean isValidImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }

        return contentType.equals("image/jpeg")
                || contentType.equals("image/png")
                || contentType.equals("image/gif");
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }

        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }

        return filename.substring(lastDotIndex);
    }

    /**
     * Validate file size
     */
    public boolean isValidFileSize(MultipartFile file) {
        return file != null && file.getSize() <= fileUploadConfig.getMaxFileSize();
    }
}
