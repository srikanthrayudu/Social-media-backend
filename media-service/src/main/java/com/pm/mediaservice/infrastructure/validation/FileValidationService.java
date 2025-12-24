package com.pm.mediaservice.infrastructure.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Service
public class FileValidationService {

    private static final Logger log = LoggerFactory.getLogger(FileValidationService.class);

    // Allowed video formats
    private static final List<String> ALLOWED_VIDEO_TYPES = Arrays.asList(
            "video/mp4",
            "video/mpeg",
            "video/quicktime",
            "video/x-msvideo",
            "video/webm");

    // Allowed image formats
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "image/webp");

    // File size limits (in bytes)
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024; // 100MB
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10MB

    /**
     * Validate video file
     */
    public ValidationResult validateVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ValidationResult.error("Video file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_VIDEO_TYPES.contains(contentType.toLowerCase())) {
            return ValidationResult.error("Invalid video format. Allowed formats: MP4, MPEG, MOV, AVI, WEBM");
        }

        if (file.getSize() > MAX_VIDEO_SIZE) {
            return ValidationResult.error("Video file too large. Maximum size: 100MB");
        }

        // Check file extension matches content type
        String filename = file.getOriginalFilename();
        if (filename != null && !isValidFileExtension(filename, contentType)) {
            return ValidationResult.error("File extension doesn't match content type");
        }

        log.debug("Video file validated: {}, size: {} bytes", filename, file.getSize());
        return ValidationResult.success();
    }

    /**
     * Validate image file
     */
    public ValidationResult validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ValidationResult.error("Image file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            return ValidationResult.error("Invalid image format. Allowed formats: JPEG, PNG, GIF, WEBP");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            return ValidationResult.error("Image file too large. Maximum size: 10MB");
        }

        // Check file extension matches content type
        String filename = file.getOriginalFilename();
        if (filename != null && !isValidFileExtension(filename, contentType)) {
            return ValidationResult.error("File extension doesn't match content type");
        }

        log.debug("Image file validated: {}, size: {} bytes", filename, file.getSize());
        return ValidationResult.success();
    }

    /**
     * Validate multiple images
     */
    public ValidationResult validateImages(List<MultipartFile> files, int maxCount) {
        if (files == null || files.isEmpty()) {
            return ValidationResult.error("At least one image is required");
        }

        if (files.size() > maxCount) {
            return ValidationResult.error("Too many images. Maximum: " + maxCount);
        }

        for (MultipartFile file : files) {
            ValidationResult result = validateImage(file);
            if (!result.isValid()) {
                return result;
            }
        }

        return ValidationResult.success();
    }

    private boolean isValidFileExtension(String filename, String contentType) {
        String extension = getFileExtension(filename).toLowerCase();

        return switch (contentType.toLowerCase()) {
            case "video/mp4" -> extension.equals("mp4");
            case "video/mpeg" -> extension.equals("mpeg") || extension.equals("mpg");
            case "video/quicktime" -> extension.equals("mov");
            case "video/x-msvideo" -> extension.equals("avi");
            case "video/webm" -> extension.equals("webm");
            case "image/jpeg", "image/jpg" -> extension.equals("jpg") || extension.equals("jpeg");
            case "image/png" -> extension.equals("png");
            case "image/gif" -> extension.equals("gif");
            case "image/webp" -> extension.equals("webp");
            default -> false;
        };
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot == -1) ? "" : filename.substring(lastDot + 1);
    }

    // Validation Result class
    // Validation Result using Sealed Interface (Java 25 Domain Boundary)
    public sealed interface ValidationResult permits ValidationResult.Success, ValidationResult.Failure {

        record Success() implements ValidationResult {
        }

        record Failure(String errorMessage) implements ValidationResult {
        }

        static ValidationResult success() {
            return new Success();
        }

        static ValidationResult error(String message) {
            return new Failure(message);
        }

        default boolean isValid() {
            return this instanceof Success;
        }

        default String getErrorMessage() {
            if (this instanceof Failure(String msg)) {
                return msg;
            }
            return null;
        }
    }
}
