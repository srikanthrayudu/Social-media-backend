# 1-Minute Video Generation

## Overview

The content generator has been updated to generate 1-minute (60-second) test videos instead of small dummy files.

## What Changed

### 1. New VideoGenerator Component
- **File**: `VideoGenerator.java`
- Creates test videos using FFmpeg (if available)
- Falls back to dummy video files if FFmpeg is not installed
- Generates colorful videos with timer overlays
- Configurable duration support

### 2. Updated RandomReelGenerator
- Now uses `VideoGenerator` to create actual video files
- Generates videos based on configured duration (default: 60 seconds)
- Logs video generation progress
- Cleans up temporary files after use

### 3. New Configuration Property
- **Property**: `contentgen.video-duration-seconds=60`
- Default: 60 seconds (1 minute)
- Can be changed to any duration (e.g., 30 for 30 seconds, 120 for 2 minutes)

## Configuration

### application.properties
```properties
# Video duration in seconds (default: 60 = 1 minute)
contentgen.video-duration-seconds=60
```

### Customizing Duration

To generate videos of different lengths:

**30-second videos:**
```properties
contentgen.video-duration-seconds=30
```

**2-minute videos:**
```properties
contentgen.video-duration-seconds=120
```

**15-second videos (for short clips):**
```properties
contentgen.video-duration-seconds=15
```

## Video Generation Methods

### 1. With FFmpeg (Recommended)
If FFmpeg is installed on your system:
- Generates actual MP4 videos with H.264 encoding
- 1920x1080 resolution at 30 FPS
- Colorful background with timer overlay
- Professional quality test videos

**Install FFmpeg:**
```bash
# Ubuntu/Debian
sudo apt-get install ffmpeg

# macOS
brew install ffmpeg

# Windows
# Download from https://ffmpeg.org/download.html
```

### 2. Without FFmpeg (Fallback)
If FFmpeg is not available:
- Generates dummy MP4 files with valid headers
- Approximate file size: ~100KB per second
- Files are recognized as video files by media services
- Suitable for testing upload functionality

## Testing

### Run the Generator
```bash
cd content-generator-testing
mvn spring-boot:run
```

### Expected Behavior
- Generates configured number of videos (default: 5)
- Each video is 1 minute long (60 seconds)
- Videos are uploaded to the media service
- Progress is logged to console

### Example Log Output
```
INFO  - Generating 60s (1.0 minute) test video
INFO  - Generated 60s test video at: /tmp/test-video-12345.mp4
INFO  - Uploaded reel: video-1699999999999.mp4
```

## File Sizes

Approximate sizes for generated videos:

| Duration | FFmpeg (H.264) | Dummy Files |
|----------|----------------|-------------|
| 15s      | ~500KB         | ~1.5MB      |
| 30s      | ~1MB           | ~3MB        |
| 60s      | ~2MB           | ~6MB        |
| 120s     | ~4MB           | ~12MB       |

## Benefits

1. **Realistic Testing**: Actual video files instead of tiny dummy data
2. **Flexible Duration**: Configure any video length needed
3. **Professional Quality**: FFmpeg-generated videos with timer overlays
4. **Fallback Support**: Works even without FFmpeg installed
5. **Resource Efficient**: Automatic cleanup of temporary files

## Troubleshooting

### Issue: Videos too large
**Solution**: Reduce `contentgen.video-duration-seconds` value

### Issue: FFmpeg errors
**Solution**: 
- Check FFmpeg installation: `ffmpeg -version`
- Generator will fallback to dummy files automatically

### Issue: Upload timeouts
**Solution**: 
- Reduce video duration
- Increase delay between uploads: `contentgen.delay-millis=1000`
- Reduce concurrent uploads: `contentgen.concurrent=1`

## Advanced Usage

### Use Your Own Video File
```properties
contentgen.sample-file=/path/to/your/video.mp4
```
This bypasses video generation and uses your provided file.

### Batch Generate Different Durations
Create profile-specific properties:

**application-short.properties:**
```properties
contentgen.video-duration-seconds=15
contentgen.count=10
```

**application-long.properties:**
```properties
contentgen.video-duration-seconds=300
contentgen.count=2
```

Run with: `mvn spring-boot:run -Dspring-boot.run.profiles=short`

## Implementation Details

### VideoGenerator Features
- Random colorful backgrounds (6 colors)
- Timer overlay showing elapsed time (MM:SS format)
- 30 FPS, 1920x1080 resolution
- H.264 encoding with ultrafast preset
- Automatic error handling and fallback

### Cleanup
- Temporary files are automatically deleted after reading
- No manual cleanup required
- Memory-efficient streaming approach

## Next Steps

To further enhance the video generator:
1. Add audio track generation
2. Support different resolutions (4K, 720p, etc.)
3. Add watermarks or logos
4. Generate videos with actual content (scenes, transitions)
5. Support different video formats (WebM, AVI, etc.)

