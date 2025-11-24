package com.pm.mediaservice.infrastructure.validation;

import com.pm.mediaservice.config.VideoUploadProperties;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * Video Validation Service
 * Validates video files before processing
 */
@Service
public class VideoValidationService {

    private static final Logger log = LoggerFactory.getLogger(VideoValidationService.class);
    private final VideoUploadProperties uploadProperties;
    private final Tika tika;

    public VideoValidationService(VideoUploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
        this.tika = new Tika();
    }

    /**
     * Validate video file
     * @throws VideoValidationException if validation fails
     */
    public void validateVideo(MultipartFile file) {
        validateFileExists(file);
        validateFileSize(file);
        validateFileType(file);
        validateFileName(file);
    }

    private void validateFileExists(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new VideoValidationException("Video file is required");
        }
    }

    private void validateFileSize(MultipartFile file) {
        long size = file.getSize();
        if (size == 0) {
            throw new VideoValidationException("Video file is empty");
        }
        if (size > uploadProperties.getMaxFileSize()) {
            long maxSizeMB = uploadProperties.getMaxFileSize() / (1024 * 1024);
            throw new VideoValidationException(
                    String.format("Video file size exceeds maximum allowed size of %d MB", maxSizeMB)
            );
        }
    }

    private void validateFileType(MultipartFile file) {
        // Validate MIME type
        String contentType = file.getContentType();
        if (contentType == null || !uploadProperties.getAllowedMimeTypes().contains(contentType)) {
            // Double check with Tika
            try (InputStream is = file.getInputStream()) {
                String detectedType = tika.detect(is);
                if (!uploadProperties.getAllowedMimeTypes().contains(detectedType)) {
                    throw new VideoValidationException(
                            "Invalid video format. Allowed formats: " + uploadProperties.getAllowedFormats()
                    );
                }
            } catch (IOException e) {
                log.warn("Failed to detect file type with Tika", e);
                throw new VideoValidationException("Unable to validate video file type");
            }
        }
    }

    private void validateFileName(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new VideoValidationException("Invalid file name");
        }

        // Check file extension
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!uploadProperties.getAllowedFormats().contains(extension)) {
            throw new VideoValidationException(
                    "Invalid video format. Allowed formats: " + uploadProperties.getAllowedFormats()
            );
        }

        // Check for dangerous characters
        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new VideoValidationException("Invalid file name contains illegal characters");
        }
    }

    public void validateDuration(long durationSeconds) {
        if (durationSeconds < uploadProperties.getMinDuration()) {
            throw new VideoValidationException(
                    String.format("Video duration must be at least %d seconds", uploadProperties.getMinDuration())
            );
        }
        if (durationSeconds > uploadProperties.getMaxDuration()) {
            throw new VideoValidationException(
                    String.format("Video duration exceeds maximum allowed duration of %d seconds", uploadProperties.getMaxDuration())
            );
        }
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }

    public static class VideoValidationException extends RuntimeException {
        public VideoValidationException(String message) {
            super(message);
        }
    }
}

