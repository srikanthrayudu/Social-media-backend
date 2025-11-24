package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.ChunkedUploadSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Chunked Upload Service
 * Manages large file uploads by splitting them into chunks
 */
@Service
public class ChunkedUploadService {

    private static final Logger log = LoggerFactory.getLogger(ChunkedUploadService.class);
    private static final String UPLOAD_TEMP_DIR = System.getProperty("java.io.tmpdir") + "/media-uploads";

    private final ConcurrentMap<String, ChunkedUploadSession> activeSessions = new ConcurrentHashMap<>();

    public ChunkedUploadService() {
        try {
            Files.createDirectories(Paths.get(UPLOAD_TEMP_DIR));
        } catch (IOException e) {
            log.error("Failed to create upload temp directory", e);
        }
    }

    /**
     * Initialize a new chunked upload session
     */
    public String initializeUpload(String creatorId, String fileName, long totalSize, int totalChunks) {
        String uploadId = UUID.randomUUID().toString();
        ChunkedUploadSession session = new ChunkedUploadSession(
                uploadId, creatorId, fileName, totalSize, totalChunks
        );

        // Create temp file
        String tempFilePath = UPLOAD_TEMP_DIR + "/" + uploadId + "_" + fileName;
        session.setTempFilePath(tempFilePath);

        activeSessions.put(uploadId, session);
        log.info("Initialized chunked upload session: uploadId={}, fileName={}, totalSize={}, totalChunks={}",
                uploadId, fileName, totalSize, totalChunks);

        return uploadId;
    }

    /**
     * Upload a single chunk
     */
    public void uploadChunk(String uploadId, int chunkNumber, MultipartFile chunkFile) throws IOException {
        ChunkedUploadSession session = activeSessions.get(uploadId);
        if (session == null) {
            throw new IllegalArgumentException("Upload session not found: " + uploadId);
        }

        if (session.getStatus() != ChunkedUploadSession.UploadStatus.IN_PROGRESS) {
            throw new IllegalStateException("Upload session is not in progress");
        }

        // Write chunk to temp file
        Path tempFile = Paths.get(session.getTempFilePath());
        long offset = (long) (chunkNumber - 1) * (session.getTotalSize() / session.getTotalChunks());

        try (RandomAccessFile raf = new RandomAccessFile(tempFile.toFile(), "rw")) {
            raf.seek(offset);
            raf.write(chunkFile.getBytes());
        }

        // Record chunk
        String etag = UUID.randomUUID().toString(); // Simplified, use MD5 in production
        session.addChunk(chunkNumber, chunkFile.getSize(), etag);

        log.info("Uploaded chunk {}/{} for uploadId={}, progress={}%",
                chunkNumber, session.getTotalChunks(), uploadId, session.getProgress());
    }

    /**
     * Complete the upload and return the assembled file path
     */
    public Path completeUpload(String uploadId) {
        ChunkedUploadSession session = activeSessions.get(uploadId);
        if (session == null) {
            throw new IllegalArgumentException("Upload session not found: " + uploadId);
        }

        if (!session.isComplete()) {
            throw new IllegalStateException("Not all chunks have been uploaded");
        }

        session.setStatus(ChunkedUploadSession.UploadStatus.COMPLETED);
        log.info("Completed chunked upload: uploadId={}, fileName={}", uploadId, session.getFileName());

        return Paths.get(session.getTempFilePath());
    }

    /**
     * Get upload progress
     */
    public ChunkedUploadSession getSession(String uploadId) {
        return activeSessions.get(uploadId);
    }

    /**
     * Cancel upload and cleanup
     */
    public void cancelUpload(String uploadId) {
        ChunkedUploadSession session = activeSessions.remove(uploadId);
        if (session != null) {
            session.setStatus(ChunkedUploadSession.UploadStatus.CANCELLED);
            cleanupTempFile(session.getTempFilePath());
            log.info("Cancelled upload: uploadId={}", uploadId);
        }
    }

    /**
     * Cleanup completed session
     */
    public void cleanupSession(String uploadId) {
        ChunkedUploadSession session = activeSessions.remove(uploadId);
        if (session != null) {
            cleanupTempFile(session.getTempFilePath());
        }
    }

    private void cleanupTempFile(String filePath) {
        try {
            if (filePath != null) {
                Files.deleteIfExists(Paths.get(filePath));
            }
        } catch (IOException e) {
            log.warn("Failed to cleanup temp file: {}", filePath, e);
        }
    }

    /**
     * Cleanup old sessions (should be called periodically)
     */
    public void cleanupOldSessions() {
        // In production, implement TTL-based cleanup
        log.debug("Active upload sessions: {}", activeSessions.size());
    }
}

