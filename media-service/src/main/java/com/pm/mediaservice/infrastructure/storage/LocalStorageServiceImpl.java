package com.pm.mediaservice.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
public class LocalStorageServiceImpl implements IStorageService {
    private static final Logger log = LoggerFactory.getLogger(LocalStorageServiceImpl.class);
    private final Path baseDir = Paths.get("/data/media");

    public LocalStorageServiceImpl() {
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            log.warn("Could not create base storage dir {}: {}", baseDir, e.getMessage());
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
    public boolean isBucketReachable() {
        try {
            return Files.exists(baseDir) && Files.isDirectory(baseDir) && Files.isWritable(baseDir);
        } catch (Exception e) {
            return false;
        }
    }
}

