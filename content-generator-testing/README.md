# Content Generator Testing

A Spring Boot utility for bulk-uploading test reels to the **media-service** through the **API Gateway** with JWT authentication.

## 🎬 NEW: 1-Minute Video Generation

**Now generates 1-minute (60-second) test videos!**

- ✅ **Configurable duration** (default: 60 seconds)
- ✅ **FFmpeg support** for real MP4 videos with timer overlays (1920x1080 @ 30 FPS)
- ✅ **Automatic fallback** to dummy files if FFmpeg not available
- ✅ **Easy configuration**: `contentgen.video-duration-seconds=60`

📖 See [VIDEO_GENERATION.md](VIDEO_GENERATION.md) for complete documentation.

## 🐳 Docker Support

**Full Docker support with FFmpeg included!**

```bash
# Build image
./build-podman.sh

# Run (5 videos, 60 seconds each)
./run-docker.sh 5 60
```

📖 See [DOCKER_README.md](DOCKER_README.md) for complete Docker guide.

## Overview

This tool generates random video content with metadata and uploads it to test the media-service. It supports all fields including:
- `creatorId`, `title`, `description`
- `hashtags`, `tags`, `categoryBoxes`
- **`language`** (e.g., en, es, fr, de, hi, ja)
- **`visibility`** (PUBLIC, PRIVATE, UNLISTED)
- **`location`** (e.g., "New York, USA", "Tokyo, Japan")

## Features

- ✅ **Generates 1-minute test videos** (configurable duration)
- ✅ Generates random realistic reel metadata
- ✅ Supports all media-service fields (including language, visibility, location)
- ✅ Routes through API Gateway with JWT authentication
- ✅ Automatic authentication with demo credentials
- ✅ Configurable concurrent uploads
- ✅ Configurable delay between uploads
- ✅ Support for real video files or FFmpeg-generated videos

## Authentication

The service automatically authenticates with auth-service using demo credentials:

```properties
contentgen.authenticate-first=true
contentgen.auth-username=demotest
contentgen.auth-password=Demo@test1
```

**Authentication Flow:**
1. Service starts and calls auth-service: `POST /api/v1/auth/login` (through API Gateway)
2. Sends demo credentials (auto-created by auth-service when `auth.dev.enabled=true`)
3. Receives JWT token
4. Uses JWT token for all uploads via API Gateway

The demo user is automatically created by auth-service. No manual setup required!

## Quick Start

### 1. Using API Gateway (Recommended)

```bash
# Make sure API Gateway and media-service are running
# Start Eureka (optional but recommended)
cd eureka-server
mvnw spring-boot:run

# Start API Gateway
cd api-gateway
mvnw spring-boot:run  # Port 8080

# Start media-service
cd media-service
mvnw spring-boot:run  # Port 8082

# Run content generator (routes through API Gateway)
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

### 2. Direct to Media Service

### Prerequisites

You need these services running:

1. **Auth Service** (port 8084) - Creates demo user and issues JWT tokens
2. **API Gateway** (port 8080) - Validates JWT and routes requests
3. **Media Service** (port 8082) - Processes uploads

### Running
# Start media-service only
cd media-service
# 1. Start Auth Service (creates demo user automatically)
cd auth-service
cd content-generator-testing
# Look for: "✓ Demo user created successfully: Username: demo"
mvnw spring-boot:run -Dspring.profiles.active=direct -Dspring-boot.run.arguments="--contentgen.enabled=true"
# 2. Start API Gateway

mvnw spring-boot:run
# Routes through API Gateway (RECOMMENDED)
# 3. Start Media Service
### Configuration Options

| Property | Default | Description |
# 4. Run Content Generator (authenticates automatically!)
| `contentgen.enabled` | false | Enable auto-run on startup |
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

### Expected Output

```
INFO : Content generator starting: count=5, concurrent=1, delay=500ms
INFO : Using API Gateway: http://localhost:8080
INFO : Authenticating with auth-service...
INFO : Logging in with credentials: username=demo
INFO : ✅ Authentication successful! JWT token obtained.
INFO : Uploaded reel id=1 title=Adventure Coding...
INFO : Uploaded reel id=2 title=Music Travel...
INFO : Content generator finished
```

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `contentgen.enabled` | false | Enable content generation on startup |
| `contentgen.use-gateway` | true | Always routes through API Gateway |
| `contentgen.gateway-base-url` | http://localhost:8080 | API Gateway URL |
| `contentgen.authenticate-first` | true | Authenticate with auth-service |
| `contentgen.auth-service-url` | http://localhost:8080 | Auth service URL (through gateway) |
| `contentgen.auth-username` | demotest | Demo user credentials |
| `contentgen.auth-password` | Demo@test1 | Demo user credentials |
| `contentgen.path` | /api/v1/media/reels | Upload endpoint path |
| `contentgen.count` | 5 | Number of reels to generate |
| `contentgen.concurrent` | 1 | Number of parallel uploads |
| `contentgen.delay-millis` | 500 | Delay between uploads (ms) |
| `contentgen.sample-file` | null | Path to real video file |

## Usage Examples

### Example 1: Generate 10 reels

```bash
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=10"
```

### Example 2: Generate 20 reels with 3 concurrent threads

```bash
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=20 --contentgen.concurrent=3 --contentgen.delay-millis=1000"
```

### Example 3: Use real video file

```bash
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.sample-file=C:/videos/sample.mp4"
```

### Example 4: Direct to media-service (bypass gateway)

```bash
mvnw spring-boot:run -Dspring.profiles.active=direct -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

## Profiles

### `default` - API Gateway Mode
Routes requests through API Gateway (port 8080) to media-service.
```bash
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

### `gateway` - API Gateway Mode (Explicit)
Same as default, explicitly uses gateway.
```bash
mvnw spring-boot:run -Dspring.profiles.active=gateway -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

### `direct` - Direct to Media Service
Bypasses API Gateway, calls media-service directly (port 8082).
```bash
mvnw spring-boot:run -Dspring.profiles.active=direct -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

## Generated Data

### Random Fields

The generator creates realistic random data:

**Languages**: `en`, `es`, `fr`, `de`, `hi`, `ja`, `zh`, `ar`, `pt`, `ru`

**Visibilities**: `PUBLIC` (most common), `PRIVATE`, `UNLISTED`

**Locations**: 
- New York, USA
- Los Angeles, USA
- London, UK
- Paris, France
- Tokyo, Japan
- Mumbai, India
- Berlin, Germany
- Sydney, Australia
- Toronto, Canada
- Dubai, UAE
- Singapore
- Seoul, South Korea
- São Paulo, Brazil
- Mexico City, Mexico
- Bangkok, Thailand

**Other Fields**:
- Random creator IDs: `user-1000` to `user-9999`
- Titles: Combination of random words
- Hashtags: 0-5 random hashtags
- Tags: 0-3 random tags
- Categories: 0-2 random categories

## Sample Output

```
2025-11-08 14:00:00.123  INFO : Content generator starting: count=5, concurrent=1, delay=500ms -> http://localhost:8080/media/reels
2025-11-08 14:00:00.124  INFO : Using API Gateway: http://localhost:8080
2025-11-08 14:00:01.456  INFO : Uploaded reel id=1 title=Adventure Coding 42 language=en visibility=PUBLIC location=New York, USA
2025-11-08 14:00:02.789  INFO : Uploaded reel id=2 title=Music Travel 73 language=es visibility=PUBLIC location=Paris, France
2025-11-08 14:00:03.012  INFO : Uploaded reel id=3 title=Gaming Sunset 15 language=ja visibility=PRIVATE location=Tokyo, Japan
2025-11-08 14:00:04.234  INFO : Uploaded reel id=4 title=Coffee Nature 88 language=fr visibility=PUBLIC location=London, UK
2025-11-08 14:00:05.567  INFO : Uploaded reel id=5 title=Fitness Dance 29 language=hi visibility=UNLISTED location=Mumbai, India
2025-11-08 14:00:05.568  INFO : Content generator finished
```

## Architecture

```
Content Generator
       │
       ├─ RandomReelGenerator (generates data)
       │   └─ Creates: language, visibility, location + all other fields
       │
       ├─ MediaServiceClient (HTTP client)
       │   └─ Sends multipart/form-data with all fields
       │
       └─ GeneratorRunner (orchestration)
           └─ Manages concurrent uploads

Routes to:
    ↓
API Gateway (port 8080)
    ↓
Media Service (port 8082)
    ↓
Database (H2/PostgreSQL)
```

## Response Fields

After upload, the media-service returns all fields:

```json
{
  "id": 1,
  "creatorId": "user-1234",
  "title": "Adventure Coding 42",
  "description": "Auto-upload at 2025-11-08T14:00:00Z",
  "type": "reel",
  "mediaUrl": "http://cdn.example.com/media/1",
  "thumbnailUrl": "http://cdn.example.com/thumbnails/1",
  "hashtags": ["#adventure", "#coding"],
  "tags": ["@motivation"],
  "categoryBoxes": ["cat-tech"],
  "uploadTimestamp": "2025-11-08T14:00:00Z",
  "duration": 0,
  "durationUnit": "seconds",
  "language": "en",
  "visibility": "PUBLIC",
  "location": "New York, USA",
  "views": 0,
  "likes": 0,
  "shares": 0,
  "score": 0.0,
  "status": "READY"
}
```

## Troubleshooting

### API Gateway not found
```
Error: Connection refused: http://localhost:8080
```
**Solution**: Make sure API Gateway is running on port 8080

### Media Service not found
```
Error: Connection refused: http://localhost:8082
```
**Solution**: Make sure media-service is running on port 8082

### Uploads failing
```
Error: 400 Bad Request
```
**Solution**: Check that all required fields (creatorId, title) are present

### Slow uploads
**Solution**: Increase `contentgen.concurrent` for parallel uploads:
```bash
--contentgen.concurrent=5
```

## Testing

```bash
# Run tests
mvnw test

# Run specific test
mvnw test -Dtest=MediaServiceClientTest
```

## Dependencies

- Spring Boot 3.5.6
- Spring Web (RestTemplate)
- Spring Boot Configuration Processor

## Notes

- The generator uses placeholder video data by default (512 random bytes)
- For realistic testing, provide a real video file with `contentgen.sample-file`
- API Gateway routing is recommended for production-like testing
- Direct mode is useful for debugging media-service in isolation

## Next Steps

1. Start all services (Eureka, API Gateway, Media Service)
2. Run the generator with desired count
3. Check media-service H2 console to see uploaded data: `http://localhost:8082/h2-console`

---

## 📚 Documentation

### Core Documentation
- **[README.md](README.md)** - This file, main project documentation
- **[VIDEO_GENERATION.md](VIDEO_GENERATION.md)** - Complete video generation guide
- **[QUICK_START_VIDEO.md](QUICK_START_VIDEO.md)** - Quick start for video generation

### Docker Documentation
- **[DOCKER_README.md](DOCKER_README.md)** - Complete Docker guide
- **[DOCKER_QUICK_REFERENCE.md](DOCKER_QUICK_REFERENCE.md)** - Quick command reference
- **[DOCKER_SETUP_COMPLETE.md](DOCKER_SETUP_COMPLETE.md)** - Docker setup summary

### Implementation & Planning
- **[VIDEO_IMPLEMENTATION_SUMMARY.md](VIDEO_IMPLEMENTATION_SUMMARY.md)** - Video feature implementation
- **[FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md)** - 🚀 Future features and roadmap

### Authentication & Configuration
- **[AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md)** - Authentication setup
- **[GATEWAY_MODE_ONLY.md](GATEWAY_MODE_ONLY.md)** - Gateway configuration
- **[RUNNING_LOCALLY.md](RUNNING_LOCALLY.md)** - Local development guide

---

## 🔮 Future Enhancements

Want to see what's coming next? Check out our comprehensive roadmap:

**[FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md)** - Detailed future implementation plan including:
- 🎬 Enhanced video generation (multiple formats, resolutions, audio tracks)
- 🔧 Advanced configuration (templates, batch processing, rate limiting)
- 📊 Data & analytics (statistics, profiling, reporting)
- 🧪 Testing & validation (load testing, error injection)
- 🌐 Integration & extensibility (webhooks, plugins, REST API)
- 🔐 Security & compliance (OAuth, encryption, audit logging)
- 🚀 DevOps & operations (Kubernetes, CI/CD, monitoring)

See the [full roadmap](FUTURE_IMPLEMENTATION.md) for details, priorities, and timelines.
4. Verify data includes language, visibility, and location fields

---

**Status**: ✅ Updated with new fields  
**Last Updated**: November 8, 2025  
**Version**: Enhanced with language, visibility, location support

