package com.pm.mediaservice.application.dto;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Chunked Upload Session Manager
 * Manages multi-part chunked uploads for large video files
 */
public class ChunkedUploadSession {

    private final String uploadId;
    private final String creatorId;
    private final String fileName;
    private final long totalSize;
    private final int totalChunks;
    private final ConcurrentMap<Integer, ChunkInfo> chunks;
    private long uploadedSize;
    private UploadStatus status;
    private String tempFilePath;

    public ChunkedUploadSession(String uploadId, String creatorId, String fileName,
                                long totalSize, int totalChunks) {
        this.uploadId = uploadId;
        this.creatorId = creatorId;
        this.fileName = fileName;
        this.totalSize = totalSize;
        this.totalChunks = totalChunks;
        this.chunks = new ConcurrentHashMap<>();
        this.uploadedSize = 0;
        this.status = UploadStatus.IN_PROGRESS;
    }

    public synchronized void addChunk(int chunkNumber, long chunkSize, String etag) {
        ChunkInfo info = new ChunkInfo(chunkNumber, chunkSize, etag);
        chunks.put(chunkNumber, info);
        uploadedSize += chunkSize;

        if (chunks.size() == totalChunks) {
            status = UploadStatus.COMPLETED;
        }
    }

    public boolean isComplete() {
        return chunks.size() == totalChunks;
    }

    public int getProgress() {
        return (int) ((uploadedSize * 100) / totalSize);
    }

    // Getters
    public String getUploadId() {
        return uploadId;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public String getFileName() {
        return fileName;
    }

    public long getTotalSize() {
        return totalSize;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public ConcurrentMap<Integer, ChunkInfo> getChunks() {
        return chunks;
    }

    public long getUploadedSize() {
        return uploadedSize;
    }

    public UploadStatus getStatus() {
        return status;
    }

    public void setStatus(UploadStatus status) {
        this.status = status;
    }

    public String getTempFilePath() {
        return tempFilePath;
    }

    public void setTempFilePath(String tempFilePath) {
        this.tempFilePath = tempFilePath;
    }

    public static class ChunkInfo {
        private final int chunkNumber;
        private final long size;
        private final String etag;

        public ChunkInfo(int chunkNumber, long size, String etag) {
            this.chunkNumber = chunkNumber;
            this.size = size;
            this.etag = etag;
        }

        public int getChunkNumber() {
            return chunkNumber;
        }

        public long getSize() {
            return size;
        }

        public String getEtag() {
            return etag;
        }
    }

    public enum UploadStatus {
        IN_PROGRESS,
        COMPLETED,
        FAILED,
        CANCELLED
    }
}

