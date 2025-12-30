package com.pm.mediaservice.infrastructure.storage;

import com.pm.mediaservice.config.MediaServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

/**
 * S3/MinIO storage implementation using AWS SDK v2
 * Activated when media.s3.simulate=false
 */
@Service
@ConditionalOnProperty(name = "media.s3.simulate", havingValue = "false")
public class S3StorageServiceImpl implements IStorageService {
    private static final Logger log = LoggerFactory.getLogger(S3StorageServiceImpl.class);

    private final String endpoint;
    private final String accessKey;
    private final String secretKey;
    private final String bucketName;
    private final String postsBucketName;
    private final String region;

    private S3Client s3Client;
    private S3Presigner s3Presigner;

    public S3StorageServiceImpl(MediaServiceProperties properties) {
        MediaServiceProperties.S3Config s3Config = properties.s3();
        this.endpoint = s3Config.endpoint();
        this.accessKey = s3Config.accessKey();
        this.secretKey = s3Config.secretKey();
        this.bucketName = s3Config.bucketName();
        this.postsBucketName = s3Config.postsBucketName();
        this.region = s3Config.region();
    }

    @PostConstruct
    public void init() {
        try {
            log.info("Initializing S3 client for MinIO at endpoint: {}", endpoint);

            AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

            s3Client = S3Client.builder()
                    .endpointOverride(URI.create(endpoint))
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .forcePathStyle(true) // Required for MinIO
                    .build();

            // Initialize presigner for generating signed URLs
            s3Presigner = S3Presigner.builder()
                    .endpointOverride(URI.create(endpoint))
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .build();

            // Create buckets if they don't exist
            createBucketIfNotExists(bucketName);
            createBucketIfNotExists(postsBucketName);

            log.info("S3 client initialized successfully. Buckets: {}, {}", bucketName, postsBucketName);
        } catch (Exception e) {
            log.error("Failed to initialize S3 client: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize S3 storage", e);
        }
    }

    private void createBucketIfNotExists(String bucket) {
        try {
            // Check if bucket exists
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(bucket)
                    .build();

            s3Client.headBucket(headBucketRequest);
            log.info("Bucket '{}' already exists", bucket);
        } catch (NoSuchBucketException e) {
            // Bucket doesn't exist, create it
            log.info("Bucket '{}' does not exist. Creating...", bucket);
            try {
                CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                        .bucket(bucket)
                        .build();

                s3Client.createBucket(createBucketRequest);
                log.info("Bucket '{}' created successfully", bucket);
            } catch (Exception createException) {
                log.error("Failed to create bucket '{}': {}", bucket, createException.getMessage(), createException);
                throw new RuntimeException("Failed to create S3 bucket: " + bucket, createException);
            }
        } catch (Exception e) {
            log.warn("Could not verify bucket existence for '{}': {}", bucket, e.getMessage());
        }
    }

    @Override
    public String uploadBytes(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception {
        String key = buildKey(keyPrefix, filename);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .contentLength((long) bytes.length)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(bytes));

            String url = buildUrl(key);
            log.info("Uploaded {} ({} bytes) to S3: {}", filename, bytes.length, url);
            return url;
        } catch (Exception e) {
            log.error("Failed to upload bytes to S3: {}", e.getMessage(), e);
            throw new Exception("Failed to upload file to S3: " + e.getMessage(), e);
        }
    }

    @Override
    public String uploadFile(String keyPrefix, Path path, String contentType) throws Exception {
        String key = buildKey(keyPrefix, path.getFileName().toString());

        try {
            long fileSize = Files.size(path);

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .contentLength(fileSize)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(path));

            String url = buildUrl(key);
            log.info("Uploaded file {} ({} bytes) to S3: {}", path.getFileName(), fileSize, url);
            return url;
        } catch (IOException e) {
            log.error("Failed to read file: {}", e.getMessage(), e);
            throw new Exception("Failed to read file: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to upload file to S3: {}", e.getMessage(), e);
            throw new Exception("Failed to upload file to S3: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isBucketReachable() {
        try {
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build();

            s3Client.headBucket(headBucketRequest);
            return true;
        } catch (Exception e) {
            log.warn("Bucket is not reachable: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String uploadBytesToPostsBucket(String keyPrefix, String filename, byte[] bytes, String contentType) throws Exception {
        String key = buildKey(keyPrefix, filename);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(postsBucketName)
                    .key(key)
                    .contentType(contentType)
                    .contentLength((long) bytes.length)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(bytes));

            String url = buildUrlForBucket(postsBucketName, key);
            log.info("Uploaded {} ({} bytes) to posts bucket: {}", filename, bytes.length, url);
            return url;
        } catch (Exception e) {
            log.error("Failed to upload bytes to posts bucket: {}", e.getMessage(), e);
            throw new Exception("Failed to upload file to posts bucket: " + e.getMessage(), e);
        }
    }

    @Override
    public String uploadFileToPostsBucket(String keyPrefix, Path path, String contentType) throws Exception {
        String key = buildKey(keyPrefix, path.getFileName().toString());

        try {
            long fileSize = Files.size(path);

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(postsBucketName)
                    .key(key)
                    .contentType(contentType)
                    .contentLength(fileSize)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(path));

            String url = buildUrlForBucket(postsBucketName, key);
            log.info("Uploaded file {} ({} bytes) to posts bucket: {}", path.getFileName(), fileSize, url);
            return url;
        } catch (IOException e) {
            log.error("Failed to read file: {}", e.getMessage(), e);
            throw new Exception("Failed to read file: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to upload file to posts bucket: {}", e.getMessage(), e);
            throw new Exception("Failed to upload file to posts bucket: " + e.getMessage(), e);
        }
    }

    @Override
    public String getPostsBucketName() {
        return postsBucketName;
    }

    private String buildKey(String keyPrefix, String filename) {
        String uuid = UUID.randomUUID().toString();
        String prefix = (keyPrefix == null || keyPrefix.isEmpty()) ? "" : keyPrefix + "/";
        return prefix + uuid + "-" + filename;
    }

    private String buildUrl(String key) {
        // For MinIO, return the path-style URL
        // Format: http://minio:9000/bucket-name/key
        return endpoint + "/" + bucketName + "/" + key;
    }

    private String buildUrlForBucket(String bucket, String key) {
        // For MinIO, return the path-style URL for a specific bucket
        // Format: http://minio:9000/bucket-name/key
        return endpoint + "/" + bucket + "/" + key;
    }

    @Override
    public String generatePresignedUrl(String objectUrl, int expirationMinutes) {
        try {
            // Parse the object URL to extract bucket and key
            // Format: http://minio:9000/bucket-name/key/path
            String urlWithoutEndpoint = objectUrl.replace(endpoint + "/", "");
            int firstSlash = urlWithoutEndpoint.indexOf('/');

            if (firstSlash == -1) {
                log.error("Invalid object URL format: {}", objectUrl);
                return objectUrl; // Return original URL as fallback
            }

            String bucket = urlWithoutEndpoint.substring(0, firstSlash);
            String key = urlWithoutEndpoint.substring(firstSlash + 1);

            return generatePresignedUrl(bucket, key, expirationMinutes);
        } catch (Exception e) {
            log.error("Failed to generate presigned URL for {}: {}", objectUrl, e.getMessage());
            return objectUrl; // Return original URL as fallback
        }
    }

    @Override
    public String generatePresignedUrl(String bucketName, String objectKey, int expirationMinutes) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expirationMinutes))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
            String presignedUrl = presignedRequest.url().toString();

            log.debug("Generated presigned URL for bucket={}, key={}, valid for {} minutes",
                    bucketName, objectKey, expirationMinutes);

            return presignedUrl;
        } catch (Exception e) {
            log.error("Failed to generate presigned URL for bucket={}, key={}: {}",
                    bucketName, objectKey, e.getMessage());
            // Return a fallback URL
            return endpoint + "/" + bucketName + "/" + objectKey;
        }
    }

    @PreDestroy
    public void cleanup() {
        if (s3Presigner != null) {
            log.info("Closing S3 presigner");
            s3Presigner.close();
        }
        if (s3Client != null) {
            log.info("Closing S3 client");
            s3Client.close();
        }
    }
}

