package com.pm.mediaservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Configuration properties for video uploads
 * Converted to immutable record for Spring Boot 4/Spring 7 compliance.
 */
@ConfigurationProperties(prefix = "video.upload")
public record VideoUploadProperties(
        @DefaultValue("524288000") long maxFileSize, // 500 MB
        @DefaultValue("1") int minDuration,
        @DefaultValue("300") int maxDuration,
        @DefaultValue( {
                "mp4", "mov", "avi", "webm", "mkv" }) List<String> allowedFormats,
        @DefaultValue({
                "video/mp4",
                "video/quicktime",
                "video/x-msvideo",
                "video/webm",
                "video/x-matroska"
        }) List<String> allowedMimeTypes){
}
