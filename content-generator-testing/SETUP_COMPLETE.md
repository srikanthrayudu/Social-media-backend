# Content Generator Testing - Setup Complete

## ✅ What I've Done

I've prepared the content-generator-testing project with comprehensive build and run support:

### Files Created/Updated

1. **test-build.sh** - Tests if the project builds correctly
2. **quick-run.sh** - Simple one-command run script
3. **BUILD_AND_RUN_GUIDE.md** - Updated with troubleshooting section
4. **TROUBLESHOOTING.md** - Comprehensive troubleshooting guide
5. **application.properties** - Updated to enable generator by default

### Configuration Fixed

- ✅ Enabled content generator by default (`contentgen.enabled=true`)
- ✅ Set to generate 5 videos by default
- ✅ Configured to use API Gateway on port 8080
- ✅ Default auth credentials: demo/demo

## 🚀 How to Run

### Option 1: Simplest (Recommended)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
chmod +x quick-run.sh
./quick-run.sh
```

### Option 2: Maven Spring Boot

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

### Option 3: Build then Run

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw clean package -DskipTests
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar
```

### Option 4: Test Build First

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
chmod +x test-build.sh
./test-build.sh
```

## ⚠️ Prerequisites

**Before running, ensure these services are running:**

```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker compose up -d

# Wait for services to start
sleep 60

# Verify
docker compose ps
```

**Required services:**
- API Gateway (8080)
- Auth Service (8084)
- Media Service (8082)
- Eureka Server (8761)
- PostgreSQL (media-db)
- MinIO (9000, 9001)
- RabbitMQ (5672, 15672)

## 📋 Common Issues & Solutions

### Build Errors

**Issue**: Build fails with compilation errors

**Solution**:
1. Check Java version: `java -version` (must be Java 17+, preferably 25)
2. Clean and rebuild: `./mvnw clean package -DskipTests`
3. See TROUBLESHOOTING.md for detailed solutions

### Connection Errors

**Issue**: Cannot connect to services

**Solution**:
1. Start services: `docker compose up -d`
2. Wait 60 seconds for startup
3. Verify: `curl http://localhost:8080/actuator/health`

### Authentication Errors

**Issue**: 401 Unauthorized or authentication fails

**Solution**:
1. Check auth service: `docker logs auth-service`
2. Verify credentials in application.properties (demo/demo)
3. Test manually:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"demo"}'
```

## 🎬 What It Does

When you run the content generator, it will:

1. **Authenticate** with Auth Service using demo credentials
2. **Generate** random video metadata (titles, descriptions, hashtags, etc.)
3. **Create** test video files (60 seconds, 1920x1080, 30 FPS)
4. **Upload** to Media Service via API Gateway
5. **Report** success/failure for each video

**Output Example:**
```
✅ Authenticated successfully
📹 Generating video 1/5...
✅ Video created: test-video-abc123.mp4
📤 Uploading video...
✅ Upload successful! Video ID: 12345
```

## 📊 Configuration Options

You can customize the generator behavior:

### In application.properties:

```properties
# Number of videos to generate
contentgen.count=10

# Video duration in seconds
contentgen.video-duration-seconds=30

# Concurrent uploads
contentgen.concurrent=3

# Delay between uploads
contentgen.delay-millis=1000
```

### Via Command Line:

```bash
java -jar target/*.jar \
  --contentgen.count=10 \
  --contentgen.video-duration-seconds=30 \
  --contentgen.concurrent=3
```

### Using Scripts:

```bash
# Generate 10 videos, 60 seconds each
./generate-reels-reuse-video.sh 10 60

# Generate 5 videos, 30 seconds each
./generate-reels-reuse-video.sh 5 30
```

## 📁 Project Structure

```
content-generator-testing/
├── src/
│   └── main/
│       ├── java/com/pm/contentgeneratortesting/
│       │   ├── ContentGeneratorTestingApplication.java
│       │   ├── config/ContentGenProperties.java
│       │   ├── client/
│       │   │   ├── AuthServiceClient.java
│       │   │   └── MediaServiceClient.java
│       │   ├── generator/
│       │   │   ├── GeneratorRunner.java
│       │   │   ├── RandomReelGenerator.java
│       │   │   └── VideoGenerator.java
│       │   └── model/ReelDto.java
│       └── resources/
│           └── application.properties
├── pom.xml
├── quick-run.sh ⭐ (Run this)
├── test-build.sh ⭐ (Test build)
├── BUILD_AND_RUN_GUIDE.md ⭐ (Full guide)
├── TROUBLESHOOTING.md ⭐ (If issues)
└── README.md
```

## 🎯 Next Steps

1. **Start backend services**:
   ```bash
   cd /home/srikanth-r/Desktop/social-media-backend
   docker compose up -d
   ```

2. **Wait for services to be ready** (60 seconds)

3. **Run the content generator**:
   ```bash
   cd content-generator-testing
   ./quick-run.sh
   ```

4. **Check results**:
   - View uploaded videos in Media Service
   - Check MinIO console: http://localhost:9001
   - Query database to see stored videos

## 📚 Documentation

- **BUILD_AND_RUN_GUIDE.md** - Complete build and run instructions
- **TROUBLESHOOTING.md** - Detailed troubleshooting guide
- **README.md** - Project overview and features

## 🆘 If You Get Build Errors

Run these commands in order:

```bash
# 1. Check Java version
java -version  # Must be 17+

# 2. Clean everything
./mvnw clean

# 3. Test compilation only
./mvnw compile

# 4. If compile works, package
./mvnw package -DskipTests

# 5. If package works, run
./mvnw spring-boot:run
```

If any step fails, check **TROUBLESHOOTING.md** for specific solutions.

## ✅ Ready to Run!

The content-generator-testing project is now configured and ready to use. Simply run:

```bash
./quick-run.sh
```

Or read **BUILD_AND_RUN_GUIDE.md** for more options.

---

**Status**: ✅ Setup Complete  
**Default Videos**: 5  
**Default Duration**: 60 seconds  
**Default Credentials**: demo/demo

