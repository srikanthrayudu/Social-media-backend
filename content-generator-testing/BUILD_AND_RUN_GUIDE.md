# Content Generator Testing - Build & Run Guide

## ⚠️ Before You Start

### Quick Build Test
```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./test-build.sh
```

This script will test the build and report any errors.

### Common Build Issues

**Java Version**: Ensure you have Java 25
```bash
java -version  # Should show version 25
```

**Maven Wrapper**: The project uses Maven Wrapper (./mvnw)
```bash
./mvnw --version  # Should work without installing Maven
```

**Build Errors**: If you see errors, try:
```bash
./mvnw clean  # Clean previous builds
./mvnw compile  # Compile only
./mvnw package -DskipTests  # Full build without tests
```

## Quick Start

### Option 1: Using the Build Script (Recommended)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
chmod +x build-and-run-local.sh
./build-and-run-local.sh
```

### Option 2: Manual Build and Run

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

# Build
./mvnw clean package -DskipTests

# Run
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar
```

### Option 3: Using Maven Spring Boot Plugin

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

# Run directly (builds automatically)
./mvnw spring-boot:run
```

## Prerequisites

Before running, make sure these services are running:

1. **API Gateway** (Port 8080)
2. **Auth Service** (Port 8084)  
3. **Media Service** (Port 8082)
4. **Eureka Server** (Port 8761)

You can start all services with Docker:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker compose up -d
```

## Configuration

The application uses these default settings (can be configured in `application.yml`):

```yaml
contentgen:
  gateway-url: http://localhost:8080
  auth-username: user@example.com
  auth-password: password123
  video-duration-seconds: 60
  concurrent-uploads: 5
  delay-between-uploads-ms: 1000
```

## Usage

### Generate Test Videos

The application will:
1. Authenticate with the Auth Service via API Gateway
2. Generate random reel metadata (title, description, hashtags, etc.)
3. Create test video files (60 seconds by default)
4. Upload to Media Service through API Gateway

### Command Line Arguments

You can pass arguments when running:

```bash
# Generate 10 videos
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar --reels.count=10

# Use different video duration
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar --contentgen.video-duration-seconds=30

# Change concurrent uploads
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar --contentgen.concurrent-uploads=3
```

### Using the Generate Script

There's also a convenience script:

```bash
# Generate 5 videos, 60 seconds each
./generate-reels-reuse-video.sh 5 60

# Generate 10 videos, 30 seconds each
./generate-reels-reuse-video.sh 10 30
```

## Docker Mode

If you prefer to run in Docker:

```bash
# Build Docker image
./build-docker.sh

# Run (5 videos, 60 seconds)
./run-docker.sh 5 60
```

## Video Generation

The application can generate videos in two ways:

### 1. FFmpeg (Recommended)

If FFmpeg is installed, generates real MP4 videos with:
- Resolution: 1920x1080
- Frame rate: 30 FPS
- Timer overlay showing elapsed time
- Configurable duration

### 2. Dummy Files (Fallback)

If FFmpeg is not available, creates dummy video files:
- Still valid for testing upload functionality
- No actual video content

## Troubleshooting

### Build Fails

**Issue**: Maven build fails

**Solution**:
```bash
# Clean and rebuild
./mvnw clean
./mvnw package -DskipTests

# If still fails, check Java version
java -version  # Should be Java 25
```

### Cannot Connect to Services

**Issue**: Application can't reach API Gateway or Auth Service

**Solution**:
```bash
# Check if services are running
docker compose ps

# Or check specific ports
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:8082/actuator/health  # Media Service

# If not running, start them
docker compose up -d
```

### Authentication Fails

**Issue**: JWT authentication fails

**Solution**:
1. Check that Auth Service is running
2. Verify credentials in `application.yml`
3. Check logs for error messages

### Upload Fails

**Issue**: Video upload fails

**Solution**:
1. Check Media Service is running
2. Check MinIO is running (for object storage)
3. Verify file size limits in Media Service
4. Check logs for specific error

## Logs

The application logs will show:

```
✅ Authenticated successfully
📹 Generating video 1/5...
✅ Video created: test-video-abc123.mp4
📤 Uploading video...
✅ Upload successful! Video ID: 12345
```

## Environment Variables

You can also use environment variables:

```bash
export GATEWAY_URL=http://localhost:8080
export AUTH_USERNAME=user@example.com
export AUTH_PASSWORD=password123
export VIDEO_DURATION=60
export CONCURRENT_UPLOADS=5

java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar
```

## Integration with Media Service

The generated videos include:

- **Video file**: MP4 format (60 seconds by default)
- **Metadata**:
  - Title (randomly generated)
  - Description
  - Hashtags (#shorts, #trending, etc.)
  - Tags
  - Category boxes
  - Language (en, es, fr, etc.)
  - Visibility (PUBLIC, PRIVATE, UNLISTED)
  - Location (random cities)

## Performance

- **Concurrent uploads**: Default 5 (configurable)
- **Delay between uploads**: 1 second (configurable)
- **Video size**: ~1-2 MB per 60-second video
- **Upload time**: ~1-2 seconds per video (depends on network)

## Summary

**To build and run locally:**

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

**Or use the script:**

```bash
./build-and-run-local.sh
```

**Generate specific number of videos:**

```bash
./generate-reels-reuse-video.sh 10 60
```

## Next Steps

1. Ensure all backend services are running
2. Run the content generator
3. Check Media Service to see uploaded videos
4. Verify videos appear in the database

---

**Documentation**: See README.md for more details  
**Docker Guide**: See DOCKER_README.md for Docker usage  
**Video Generation**: See VIDEO_GENERATION.md for video details

