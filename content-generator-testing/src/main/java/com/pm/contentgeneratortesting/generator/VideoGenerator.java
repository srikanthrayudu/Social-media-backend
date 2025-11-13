package com.pm.contentgeneratortesting.generator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Random;

/**
 * Generates sample video files using FFmpeg.
 * Creates colorful test videos with a timer overlay.
 */
@Component
public class VideoGenerator {

    private static final Logger log = LoggerFactory.getLogger(VideoGenerator.class);
    private final Random random = new Random();

    /**
     * Generates a test video of specified duration.
     *
     * @param durationSeconds Duration in seconds (e.g., 60 for 1 minute)
     * @return Path to the generated video file
     * @throws IOException if video generation fails
     */
    public Path generateTestVideo(int durationSeconds) throws IOException {
        // Check if FFmpeg is available
        if (!isFFmpegAvailable()) {
            log.warn("FFmpeg not available, generating dummy video file");
            return generateDummyVideo(durationSeconds);
        }

        // Create temp file
        Path outputPath = Files.createTempFile("test-video-", ".mp4");

        // Generate random color for the video
        String color = generateRandomColor();

        try {
            // Build FFmpeg command to create a test video with timer
            ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-f", "lavfi",
                "-i", String.format("color=c=%s:s=1920x1080:d=%d,format=yuv420p", color, durationSeconds),
                "-vf", String.format("drawtext=fontsize=120:fontcolor=white:x=(w-text_w)/2:y=(h-text_h)/2:text='%%{pts\\:gmtime\\:0\\:%%M\\\\:%%S}'"),
                "-r", "30",
                "-c:v", "libx264",
                "-preset", "ultrafast",
                "-y",
                outputPath.toString()
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Read output
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("FFmpeg: {}", line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("FFmpeg failed with exit code: {}", exitCode);
                Files.deleteIfExists(outputPath);
                return generateDummyVideo(durationSeconds);
            }

            log.info("Generated {}s test video at: {}", durationSeconds, outputPath);
            return outputPath;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Video generation interrupted", e);
            Files.deleteIfExists(outputPath);
            return generateDummyVideo(durationSeconds);
        } catch (Exception e) {
            log.error("Failed to generate video with FFmpeg", e);
            Files.deleteIfExists(outputPath);
            return generateDummyVideo(durationSeconds);
        }
    }

    /**
     * Checks if FFmpeg is available on the system.
     */
    private boolean isFFmpegAvailable() {
        try {
            Process process = new ProcessBuilder("ffmpeg", "-version")
                    .redirectErrorStream(true)
                    .start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    /**
     * Generates a dummy video file when FFmpeg is not available.
     * Creates a file with approximate size for the duration.
     */
    private Path generateDummyVideo(int durationSeconds) throws IOException {
        Path outputPath = Files.createTempFile("dummy-video-", ".mp4");

        // Approximate size: ~100KB per second for reasonable file size
        int fileSize = durationSeconds * 100 * 1024;

        // Create a minimal valid MP4 file with random data
        byte[] header = createMinimalMp4Header(durationSeconds);
        byte[] data = new byte[fileSize - header.length];
        random.nextBytes(data);

        Files.write(outputPath, header, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.write(outputPath, data, StandardOpenOption.APPEND);

        log.info("Generated dummy {}s video file ({} bytes) at: {}", durationSeconds, fileSize, outputPath);
        return outputPath;
    }

    /**
     * Creates a minimal MP4 file header.
     */
    private byte[] createMinimalMp4Header(int durationSeconds) {
        // Basic MP4 file type box (ftyp)
        return new byte[] {
            0x00, 0x00, 0x00, 0x20, 'f', 't', 'y', 'p',
            'i', 's', 'o', 'm', 0x00, 0x00, 0x02, 0x00,
            'i', 's', 'o', 'm', 'i', 's', 'o', '2',
            'a', 'v', 'c', '1', 'm', 'p', '4', '1',
            // Movie data box (mdat) marker
            0x00, 0x00, 0x00, 0x08, 'm', 'd', 'a', 't'
        };
    }

    /**
     * Generates a random color in hex format.
     */
    private String generateRandomColor() {
        String[] colors = {
            "0x4A90E2", // Blue
            "0xE24A4A", // Red
            "0x4AE290", // Green
            "0xE2904A", // Orange
            "0x904AE2", // Purple
            "0xE2E24A"  // Yellow
        };
        return colors[random.nextInt(colors.length)];
    }
}

