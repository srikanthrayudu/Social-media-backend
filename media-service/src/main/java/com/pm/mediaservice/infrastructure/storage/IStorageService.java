package com.pm.mediaservice.infrastructure.storage;

import java.nio.file.Path;

/**
 * Domain interface for storage operations
 */
public interface IStorageService {

    String uploadBytes(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception;

    String uploadFile(String keyPrefix, Path path, String contentType) throws Exception;

    /**
     * Upload bytes to the posts bucket
     */
    String uploadBytesToPostsBucket(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception;

    /**
     * Upload file to the posts bucket
     */
    String uploadFileToPostsBucket(String keyPrefix, Path path, String contentType) throws Exception;

    boolean isBucketReachable();

    /**
     * Get the posts bucket name
     */
    String getPostsBucketName();

    /**
     * Generate a presigned URL for secure temporary access to a media file
     * @param objectUrl The full object URL (e.g., http://minio:9000/bucket/key)
     * @param expirationMinutes How long the URL should be valid
     * @return Presigned URL
     */
    String generatePresignedUrl(String objectUrl, int expirationMinutes);

    /**
     * Generate a presigned URL for a specific bucket and key
     * @param bucketName The bucket name
     * @param objectKey The object key
     * @param expirationMinutes How long the URL should be valid
     * @return Presigned URL
     */
    String generatePresignedUrl(String bucketName, String objectKey, int expirationMinutes);
}

