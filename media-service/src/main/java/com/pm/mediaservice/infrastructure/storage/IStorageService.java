package com.pm.mediaservice.infrastructure.storage;

import java.nio.file.Path;

/**
 * Domain interface for storage operations
 */
public interface IStorageService {

    String uploadBytes(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception;

    String uploadFile(String keyPrefix, Path path, String contentType) throws Exception;

    boolean isBucketReachable();
}

