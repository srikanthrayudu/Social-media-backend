# Content Generator Testing - Docker Setup

## 🐳 Docker Image with FFmpeg Support

This Dockerfile creates a containerized version of the content-generator-testing service **with FFmpeg support** for generating real 1-minute MP4 videos.

## 📦 What's Included

- **Eclipse Temurin JDK 25** - Java runtime
- **FFmpeg** - For video generation (H.264, 1920x1080 @ 30 FPS)
- **Maven 3.9.9** - Build tool (build stage only)
- **curl** - For health checks

## 🏗️ Building the Docker Image

### Build the image:
```bash
cd /home/srikanth/startup/social-backend/content-generator-testing
docker build -t content-generator-testing:latest .
```

### Build with custom tag:
```bash
docker build -t content-generator-testing:v1.0 .
```

## 🚀 Running the Container

### Basic run (standalone):
```bash
docker run -d \
  --name content-generator \
  -p 8091:8091 \
  -e SPRING_PROFILES_ACTIVE=gateway \
  content-generator-testing:latest
```

### Run with custom configuration:
```bash
docker run -d \
  --name content-generator \
  -p 8091:8091 \
  -e SPRING_PROFILES_ACTIVE=gateway \
  -e CONTENTGEN_COUNT=10 \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=30 \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  content-generator-testing:latest
```

### Run with network (connect to other services):
```bash
docker run -d \
  --name content-generator \
  --network social-backend_default \
  -e SPRING_PROFILES_ACTIVE=gateway \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  -e CONTENTGEN_AUTH_SERVICE_URL=http://auth-service:8084 \
  content-generator-testing:latest
```

## 🔧 Environment Variables

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `SPRING_PROFILES_ACTIVE` | Spring profile | - | `gateway` |
| `CONTENTGEN_COUNT` | Number of videos | 5 | `10` |
| `CONTENTGEN_VIDEO_DURATION_SECONDS` | Video length | 60 | `30`, `120` |
| `CONTENTGEN_CONCURRENT` | Concurrent uploads | 1 | `2` |
| `CONTENTGEN_DELAY_MILLIS` | Delay between uploads | 500 | `1000` |
| `CONTENTGEN_GATEWAY_BASE_URL` | API Gateway URL | `http://localhost:8080` | `http://api-gateway:8080` |
| `CONTENTGEN_AUTH_SERVICE_URL` | Auth service URL | `http://localhost:8084` | `http://auth-service:8084` |
| `CONTENTGEN_AUTH_USERNAME` | Auth username | `demo` | `testuser` |
| `CONTENTGEN_AUTH_PASSWORD` | Auth password | `demo` | `password` |

## 📊 Image Details

### Image Layers:
1. **Base**: Eclipse Temurin JDK 25
2. **FFmpeg**: Full installation with all codecs
3. **Application**: content-generator-testing JAR

### Image Size:
- Approximate size: **600-700 MB** (includes JDK 25 + FFmpeg + all codecs)

### FFmpeg Capabilities:
- H.264/H.265 encoding
- VP9, AV1 support
- 1920x1080 @ 30 FPS
- Timer overlays and filters
- Hardware acceleration (Intel VA-API)

## 🧪 Testing the Image

### Test FFmpeg inside container:
```bash
docker run --rm content-generator-testing:latest ffmpeg -version
```

### Test video generation:
```bash
docker run --rm content-generator-testing:latest \
  ffmpeg -f lavfi -i "color=c=blue:s=1920x1080:d=5" \
  -r 30 -c:v libx264 -preset ultrafast \
  /tmp/test.mp4
```

### Check Java version:
```bash
docker run --rm content-generator-testing:latest java -version
```

## 🔍 Viewing Logs

### Follow logs:
```bash
docker logs -f content-generator
```

### View last 100 lines:
```bash
docker logs --tail 100 content-generator
```

## 🛑 Stopping and Managing

### Stop container:
```bash
docker stop content-generator
```

### Remove container:
```bash
docker rm content-generator
```

### Remove image:
```bash
docker rmi content-generator-testing:latest
```

## 🏃 Complete Workflow Example

### 1. Build the image:
```bash
cd content-generator-testing
docker build -t content-generator-testing:latest .
```

### 2. Ensure other services are running:
```bash
# Start main services via docker-compose
cd /home/srikanth/startup/social-backend
docker-compose up -d
```

### 3. Run content generator (connects to services):
```bash
docker run -d \
  --name content-generator \
  --network social-backend_default \
  -e SPRING_PROFILES_ACTIVE=gateway \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  -e CONTENTGEN_AUTH_SERVICE_URL=http://auth-service:8084 \
  -e CONTENTGEN_COUNT=5 \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=60 \
  content-generator-testing:latest
```

### 4. Watch the magic happen:
```bash
docker logs -f content-generator
```

Expected output:
```
INFO  - Authenticating with auth-service...
INFO  - ✓ Authentication successful
INFO  - Starting upload of 5 reels...
INFO  - Generating 60s (1.0 minute) test video
INFO  - Generated 60s test video at: /tmp/test-video-12345.mp4
INFO  - [1/5] ✓ Uploaded reel: video-1699999999999.mp4
...
```

### 5. Stop when done:
```bash
docker stop content-generator
docker rm content-generator
```

## 🎯 Use Cases

### 1. One-time bulk upload:
```bash
docker run --rm \
  --network social-backend_default \
  -e CONTENTGEN_COUNT=50 \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  content-generator-testing:latest
```

### 2. Short video testing:
```bash
docker run --rm \
  --network social-backend_default \
  -e CONTENTGEN_COUNT=10 \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=15 \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  content-generator-testing:latest
```

### 3. Long video testing:
```bash
docker run --rm \
  --network social-backend_default \
  -e CONTENTGEN_COUNT=3 \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=180 \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  content-generator-testing:latest
```

## 🔒 Why Not in docker-compose?

The content-generator-testing is **intentionally NOT included** in docker-compose.yml because:

1. **On-demand tool**: Run only when needed for testing
2. **Resource intensive**: Generating videos consumes CPU
3. **One-time execution**: Not a long-running service
4. **Flexible usage**: Different scenarios need different configs
5. **Independent lifecycle**: Doesn't need to run with main services

## 📝 Troubleshooting

### Issue: Container exits immediately
**Solution**: Check logs to see if authentication failed or services are unreachable
```bash
docker logs content-generator
```

### Issue: FFmpeg not found
**Solution**: Rebuild the image to ensure FFmpeg is installed
```bash
docker build --no-cache -t content-generator-testing:latest .
```

### Issue: Cannot connect to services
**Solution**: Ensure using correct network and service URLs
```bash
# Check which network docker-compose created
docker network ls | grep social

# Use that network name
docker run --network social-backend_default ...
```

### Issue: Videos not uploading
**Solution**: Check API Gateway and Auth Service are accessible
```bash
# Test from inside container
docker run --rm --network social-backend_default content-generator-testing:latest \
  curl http://api-gateway:8080/actuator/health
```

## 🎬 Video Generation Inside Container

The container uses FFmpeg to generate real MP4 videos:
- **Quality**: 1920x1080 @ 30 FPS
- **Codec**: H.264 (libx264)
- **Size**: ~2MB per 60 seconds
- **Features**: Colorful backgrounds + timer overlays

All temporary video files are automatically cleaned up after upload.

## 📚 Related Documentation

- [VIDEO_GENERATION.md](VIDEO_GENERATION.md) - Video generation details
- [QUICK_START_VIDEO.md](QUICK_START_VIDEO.md) - Quick start guide
- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Authentication setup
- [GATEWAY_MODE_ONLY.md](GATEWAY_MODE_ONLY.md) - Gateway configuration

---

**Created:** November 11, 2025  
**Docker Image:** content-generator-testing:latest  
**Base Image:** eclipse-temurin:25-jdk  
**FFmpeg Version:** 7:6.1.1 (included)

