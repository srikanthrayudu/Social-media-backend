# ✅ FFmpeg Installation for Content-Generator-Testing

**Date:** December 4, 2025  
**Issue:** FFmpeg not available for local testing  
**Solution:** Install FFmpeg on local system  

---

## 🐛 Problem

When running `content-generator-testing` **locally** (not in Docker), you're getting errors because FFmpeg is not installed on your local machine.

The content-generator-testing uses FFmpeg to generate test videos for upload testing.

---

## ✅ Solution

Install FFmpeg on your local Ubuntu system.

### Quick Install (Run this command):

```bash
sudo apt-get update && sudo apt-get install -y ffmpeg
```

### Or use the install script:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
chmod +x install-ffmpeg.sh
./install-ffmpeg.sh
```

---

## 📋 Manual Installation Steps

If you prefer to install manually:

```bash
# 1. Update package list
sudo apt-get update

# 2. Install FFmpeg
sudo apt-get install -y ffmpeg

# 3. Verify installation
ffmpeg -version

# Expected output:
# ffmpeg version 4.4.x (or higher)
# built with gcc...
```

---

## ✅ Verification

After installation, verify FFmpeg is available:

```bash
# Check if ffmpeg command exists
which ffmpeg
# Output: /usr/bin/ffmpeg

# Check version
ffmpeg -version | head -3
# Should show version info
```

---

## 🎯 Why FFmpeg is Needed

The content-generator-testing service uses FFmpeg to:

1. **Generate test videos** - Creates MP4 videos with timers for testing
2. **Set video duration** - Configurable duration (default: 60 seconds)
3. **Create realistic content** - 1920x1080 @ 30 FPS videos
4. **Test upload functionality** - Real video files for end-to-end testing

### Code Reference:

`content-generator-testing/src/main/java/com/pm/contentgeneratortesting/generator/VideoGenerator.java`

```java
public class VideoGenerator {
    // Uses ffmpeg to generate test videos
    ProcessBuilder pb = new ProcessBuilder(
        "ffmpeg",
        "-f", "lavfi",
        "-i", "color=c=blue:s=1920x1080:d=" + durationSeconds,
        // ... more ffmpeg options
    );
}
```

---

## 🐳 Docker vs Local

### Running in Docker:
- ✅ **FFmpeg already included** in Dockerfile
- ✅ No installation needed
- ✅ Works out of the box

### Running Locally (mvn spring-boot:run):
- ❌ **FFmpeg NOT included** by default
- ✅ **Need to install** on local system
- ✅ **This guide** helps you install it

---

## 🚀 After Installation

Once FFmpeg is installed, you can run the content-generator-testing:

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

# Test with 2 reels (will generate 60-second videos)
mvn spring-boot:run -Dspring-boot.run.arguments="\
  --contentgen.enabled=true \
  --contentgen.count=2"
```

**What happens:**
1. ✅ Authenticates with auth-service
2. ✅ Generates 60-second test video using FFmpeg
3. ✅ Uploads video to media-service
4. ✅ Verifies upload success

---

## 📊 Configuration

You can configure video generation in `application.properties`:

```properties
# Video duration in seconds (default: 60)
contentgen.video-duration-seconds=60

# Number of videos to generate
contentgen.count=5

# Use sample file instead of generating (if you don't want to use FFmpeg)
contentgen.sample-file=/path/to/sample.mp4
```

---

## 🔧 Alternative: Use Sample File

If you **don't want to install FFmpeg**, you can use a pre-existing video file:

```bash
# Download a sample video or use your own
# Then configure:
mvn spring-boot:run -Dspring-boot.run.arguments="\
  --contentgen.enabled=true \
  --contentgen.count=2 \
  --contentgen.sample-file=/path/to/your/video.mp4"
```

This will use your sample file instead of generating videos with FFmpeg.

---

## ✅ Verification Commands

### Check if FFmpeg is working:

```bash
# Test FFmpeg installation
ffmpeg -version

# Generate a test video (5 seconds)
ffmpeg -f lavfi -i testsrc=duration=5:size=1280x720:rate=30 \
  -pix_fmt yuv420p test-video.mp4

# Check the generated file
ls -lh test-video.mp4

# Clean up
rm test-video.mp4
```

---

## 🎯 Troubleshooting

### Error: "ffmpeg: command not found"
**Solution:** Install FFmpeg using the commands above

### Error: "Permission denied"
**Solution:** Use `sudo` for installation commands

### Error: "Package not found"
**Solution:** Update package list first: `sudo apt-get update`

### Don't want to install FFmpeg?
**Solution:** Use `contentgen.sample-file` option with a pre-existing video

---

## 📝 Summary

**To fix the FFmpeg issue:**

1. **Install FFmpeg:**
   ```bash
   ./install-ffmpeg.sh
   ```

2. **Verify installation:**
   ```bash
   ffmpeg -version
   ```

3. **Run content-generator:**
   ```bash
   cd content-generator-testing
   mvn spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=2"
   ```

4. **Success!** ✅
   - Videos will be generated with FFmpeg
   - Uploads will work properly
   - No more FFmpeg errors

---

## 🎉 Status

Once FFmpeg is installed:
- ✅ Content-generator can generate test videos
- ✅ Realistic 60-second MP4 videos
- ✅ Full upload testing capability
- ✅ No manual video creation needed

---

**Next Step:** Run `./install-ffmpeg.sh` to install FFmpeg! 🚀

