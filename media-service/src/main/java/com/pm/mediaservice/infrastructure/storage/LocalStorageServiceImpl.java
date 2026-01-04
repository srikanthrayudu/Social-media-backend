package com.pm.mediaservice.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/**
 * Local filesystem storage implementation
 * Activated when media.s3.simulate=true (or not set)
 */
@Service
@ConditionalOnProperty(name = "media.s3.simulate", havingValue = "true", matchIfMissing = true)
public class LocalStorageServiceImpl implements IStorageService {
    private static final Logger log = LoggerFactory.getLogger(LocalStorageServiceImpl.class);
    private final Path baseDir;
    private final Path postsDir;

    public LocalStorageServiceImpl() {
        // Use system temp directory for local development to avoid permission issues
        Path tempRoot = Paths.get(System.getProperty("java.io.tmpdir"), "media-service");
        this.baseDir = tempRoot.resolve("media");
        this.postsDir = tempRoot.resolve("posts");

        try {
            Files.createDirectories(baseDir);
            Files.createDirectories(postsDir);
            log.info("Local storage initialized at: {}", tempRoot);
        } catch (IOException e) {
            log.warn("Could not create base storage dirs: {}", e.getMessage());
        }
    }

    @Override
    public String uploadBytes(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception {
        String id = UUID.randomUUID().toString();
        Path dir = baseDir.resolve(keyPrefix == null ? "" : keyPrefix);
        Files.createDirectories(dir);
        Path p = dir.resolve(id + "-" + filename);
        Files.write(p, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        log.info("Stored file {} ({} bytes) at {}", filename, bytes.length, p);
        return p.toAbsolutePath().toString();
    }

    @Override
    public String uploadFile(String keyPrefix, Path path, String contentType) throws Exception {
        String id = UUID.randomUUID().toString();
        Path dir = baseDir.resolve(keyPrefix == null ? "" : keyPrefix);
        Files.createDirectories(dir);
        Path dest = dir.resolve(id + "-" + path.getFileName().toString());
        Files.copy(path, dest);
        log.info("Copied file {} to {}", path, dest);
        return dest.toAbsolutePath().toString();
    }

    @Override
    public String uploadBytesToPostsBucket(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception {
        String id = UUID.randomUUID().toString();
        Path dir = postsDir.resolve(keyPrefix == null ? "" : keyPrefix);
        Files.createDirectories(dir);
        Path p = dir.resolve(id + "-" + filename);
        Files.write(p, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        log.info("Stored post file {} ({} bytes) at {}", filename, bytes.length, p);
        return p.toAbsolutePath().toString();
    }

    @Override
    public String uploadFileToPostsBucket(String keyPrefix, Path path, String contentType) throws Exception {
        String id = UUID.randomUUID().toString();
        Path dir = postsDir.resolve(keyPrefix == null ? "" : keyPrefix);
        Files.createDirectories(dir);
        Path dest = dir.resolve(id + "-" + path.getFileName().toString());
        Files.copy(path, dest);
        log.info("Copied post file {} to {}", path, dest);
        return dest.toAbsolutePath().toString();
    }

    @Override
    public boolean isBucketReachable() {
        try {
            return Files.exists(baseDir) && Files.isDirectory(baseDir) && Files.isWritable(baseDir);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getPostsBucketName() {
        return "post-files";
    }

    @Override
    public String generatePresignedUrl(String objectUrl, int expirationMinutes) {
        // For local storage, just return the same URL (no presigning needed for file paths)
        return objectUrl;
    }

    @Override
    public String generatePresignedUrl(String bucketName, String objectKey, int expirationMinutes) {
        // For local storage, construct a simple path
        return baseDir.resolve(objectKey).toAbsolutePath().toString();
    }
}

