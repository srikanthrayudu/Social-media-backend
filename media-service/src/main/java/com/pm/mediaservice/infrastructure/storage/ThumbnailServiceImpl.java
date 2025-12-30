package com.pm.mediaservice.infrastructure.storage;

import com.pm.mediaservice.config.MediaServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Infrastructure Service - Thumbnail generation implementation
 */
@Service
public class ThumbnailServiceImpl implements IThumbnailService {

    private static final Logger log = LoggerFactory.getLogger(ThumbnailServiceImpl.class);

    private final String ffmpegPath;
    private final String ffprobePath;

    public ThumbnailServiceImpl(MediaServiceProperties properties) {
        MediaServiceProperties.FfmpegConfig ffmpegConfig = properties.ffmpeg();
        this.ffmpegPath = ffmpegConfig.ffmpegPath();
        this.ffprobePath = ffmpegConfig.ffprobePath();
    }

    @Override
    public long probeDurationSeconds(Path video) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
                ffprobePath,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=nw=1:nk=1",
                video.toAbsolutePath().toString()
        );
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes());
        String err = new String(p.getErrorStream().readAllBytes());
        int code = p.waitFor();

        if (code != 0) {
            log.warn("ffprobe failed code={}, err={}", code, err);
            throw new RuntimeException("ffprobe failed: " + err);
        }

        try {
            double seconds = Double.parseDouble(out.trim());
            return (long) Math.max(0, Math.round(seconds));
        } catch (NumberFormatException nfe) {
            log.warn("Unable to parse ffprobe output: {}", out);
            return 0L;
        }
    }

    @Override
    public Path generateThumbnail(Path video, long atSecond) throws Exception {
        Path tmp = Files.createTempFile("thumb-", ".jpg");

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-y",
                "-ss", String.valueOf(Math.max(0, atSecond)),
                "-i", video.toAbsolutePath().toString(),
                "-frames:v", "1",
                "-q:v", "2",
                tmp.toAbsolutePath().toString()
        );
        Process p = pb.start();
        String err = new String(p.getErrorStream().readAllBytes());
        int code = p.waitFor();

        if (code != 0 || !Files.exists(tmp) || Files.size(tmp) == 0) {
            log.warn("ffmpeg failed code={}, err={}", code, err);
            throw new RuntimeException("ffmpeg thumbnail generation failed: " + err);
        }

        return tmp;
    }

    @Override
    public boolean isFfmpegAvailable() {
        return checkBinary(ffmpegPath);
    }

    @Override
    public boolean isFfprobeAvailable() {
        return checkBinary(ffprobePath);
    }

    private boolean checkBinary(String binary) {
        try {
            Process p = new ProcessBuilder(binary, "-version").start();
            int code = p.waitFor();
            return code == 0;
        } catch (Exception e) {
            log.warn("Binary check failed for {}: {}", binary, e.getMessage());
            return false;
        }
    }
}

