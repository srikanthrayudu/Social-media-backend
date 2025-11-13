# Quick Start: 1-Minute Video Generation

## 🚀 Instant Setup

### Step 1: Start Required Services
```bash
# Option A: Using Docker (Recommended)
docker-compose up -d

# Option B: Manual Start
# Terminal 1: Auth Service
cd auth-service && mvn spring-boot:run

# Terminal 2: API Gateway  
cd api-gateway && mvn spring-boot:run

# Terminal 3: Media Service
cd media-service && mvn spring-boot:run
```

### Step 2: Run Video Generator
```bash
cd content-generator-testing
mvn spring-boot:run
```

**That's it!** The generator will:
- ✅ Create 5 videos (1 minute each)
- ✅ Authenticate automatically
- ✅ Upload via API Gateway
- ✅ Log progress to console

---

## 📺 Expected Output

```
INFO  - Authenticating with auth-service...
INFO  - ✓ Authentication successful
INFO  - Starting upload of 5 reels...
INFO  - Generating 60s (1.0 minute) test video
INFO  - Generated 60s test video at: /tmp/test-video-12345.mp4
INFO  - [1/5] ✓ Uploaded reel: video-1699999999999.mp4
INFO  - Generating 60s (1.0 minute) test video
INFO  - [2/5] ✓ Uploaded reel: video-1700000000000.mp4
...
INFO  - ✓ All 5 reels uploaded successfully!
```

---

## ⚙️ Customization

### Change Video Duration
Edit `application.properties`:
```properties
# 30-second videos
contentgen.video-duration-seconds=30

# 2-minute videos  
contentgen.video-duration-seconds=120
```

### Change Upload Count
```properties
contentgen.count=10  # Upload 10 videos instead of 5
```

### Add Delay Between Uploads
```properties
contentgen.delay-millis=1000  # 1 second delay
```

### Use Your Own Video File
```properties
contentgen.sample-file=/path/to/your/video.mp4
```

---

## 🎥 Install FFmpeg (Optional)

For **real videos** with timer overlays:

```bash
# Ubuntu/Debian
sudo apt-get install ffmpeg

# macOS
brew install ffmpeg

# Verify
ffmpeg -version
```

Without FFmpeg, the generator creates dummy video files (still works fine!).

---

## 🔧 Troubleshooting

### Videos not uploading?
**Check services are running:**
```bash
# Check Auth Service (port 8084)
curl http://localhost:8084/actuator/health

# Check API Gateway (port 8080)
curl http://localhost:8080/actuator/health

# Check Media Service (port 8082)
curl http://localhost:8082/actuator/health
```

### FFmpeg not found?
**No problem!** The generator will automatically use dummy files. Install FFmpeg later if you want real videos.

### Uploads timing out?
**Reduce concurrent uploads:**
```properties
contentgen.concurrent=1
contentgen.delay-millis=1000
```

---

## 📚 More Information

- **Full Documentation**: [VIDEO_GENERATION.md](VIDEO_GENERATION.md)
- **Implementation Details**: [VIDEO_IMPLEMENTATION_SUMMARY.md](VIDEO_IMPLEMENTATION_SUMMARY.md)
- **Authentication Guide**: [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md)
- **Gateway Mode**: [GATEWAY_MODE_ONLY.md](GATEWAY_MODE_ONLY.md)

---

## 🎯 Quick Examples

### Generate 10 x 15-second videos
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=10,--contentgen.video-duration-seconds=15"
```

### Generate 3 x 2-minute videos with delays
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=3,--contentgen.video-duration-seconds=120,--contentgen.delay-millis=2000"
```

### Test with single video
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=1"
```

---

**Ready to test? Run the generator now!** 🚀

