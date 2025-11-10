package com.pm.mediaservice.infrastructure.storage;

import java.nio.file.Path;

/**
 * Domain interface for thumbnail operations
 */
public interface IThumbnailService {

    long probeDurationSeconds(Path video) throws Exception;

    Path generateThumbnail(Path video, long atSecond) throws Exception;

    boolean isFfmpegAvailable();

    boolean isFfprobeAvailable();
}

