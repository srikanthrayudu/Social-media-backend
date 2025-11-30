# ✅ Content Generator Testing - Ready to Run!

## 🔧 Fixes Applied

I've fixed the following issues in your content-generator-testing project:

### 1. Fixed Encoding Error
- **File**: `application-reuse-video.properties`
- **Issue**: Malformed character (×) causing build failure
- **Fix**: Replaced with standard 'x' character

### 2. Fixed Port Conflict
- **File**: `application.properties`
- **Issue**: Port 8091 already in use
- **Fix**: Changed to port 8092

## ✅ Services Status

All required services are running and healthy:
- ✅ API Gateway (8080)
- ✅ Auth Service (8084)  
- ✅ Media Service (8082)
- ✅ Eureka Server (8761)

## 🚀 How to Run Now

### Simple Run Command

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

This will:
1. Build the project (if needed)
2. Start the application on port 8092
3. Authenticate with testuser/Test@9Secure! credentials
4. Generate 5 test videos (60 seconds each)
5. Upload them to Media Service via API Gateway

### Alternative: Run in Background

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
nohup ./mvnw spring-boot:run > content-gen.log 2>&1 &
```

Then monitor the logs:
```bash
tail -f content-gen.log
```

### Quick Test (3 videos)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=3"
```

## 📊 Expected Output

When running, you should see:

```
Started ContentGeneratorTestingApplication
Content generator starting: count=5, concurrent=1
Using API Gateway: http://localhost:8080
Authenticating with auth-service...
Logging in with credentials: username=demo
✅ Authentication successful! JWT token obtained.
📹 Generating video 1/5...
✅ Video created
📤 Uploading video...
✅ Upload successful!
```

## 🎬 What Will Happen

The generator will:
1. **Authenticate**: Login with testuser/Test@9Secure! → Get JWT token
2. **Generate**: Create 5 random video files (60 seconds, 1920x1080)
3. **Upload**: POST to API Gateway → Routed to Media Service
4. **Store**: Videos saved in PostgreSQL + MinIO

## 📁 Where to Find Results

### 1. Check Logs
```bash
# View recent uploads
docker logs media-service | tail -50

# Check database
docker exec postgres-media psql -U postgres -d mediadb -c "SELECT id, title, creator_id FROM reels ORDER BY upload_timestamp DESC LIMIT 10;"
```

### 2. Check MinIO Console
Open http://localhost:9001 (admin/password)
- Navigate to buckets
- Find uploaded videos

### 3. Query API
```bash
# Get all reels
curl http://localhost:8080/api/media/reels | jq '.'

# Get specific reel
curl http://localhost:8080/api/media/reels/1 | jq '.'
```

## ⚙️ Configuration

Current settings in `application.properties`:

```properties
contentgen.enabled=true           # Auto-run on startup
contentgen.count=5                # Generate 5 videos
contentgen.concurrent=1           # Upload 1 at a time
contentgen.delay-millis=500       # Wait 500ms between uploads
contentgen.video-duration-seconds=60  # 60-second videos

# Gateway
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080

# Auth
contentgen.auth-username=testuser
contentgen.auth-password=Test@9Secure!
```

### To Change Settings

Edit `src/main/resources/application.properties` or pass via command line:

```bash
./mvnw spring-boot:run \
  -Dspring-boot.run.arguments="--contentgen.count=10 --contentgen.video-duration-seconds=30"
```

## 🐛 Troubleshooting

### If Build Fails

```bash
./mvnw clean
./mvnw compile
./mvnw package -DskipTests
```

### If Authentication Fails

Check auth service:
```bash
docker logs auth-service | tail -20

# Test manually
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"testuser","password":"Test@9Secure!"}'
```

### If Upload Fails

Check media service:
```bash
docker logs media-service | tail -20

# Check MinIO
docker logs minio | tail -20
```

### View Full Logs

```bash
./mvnw spring-boot:run > generator.log 2>&1
tail -f generator.log
```

## 🎯 Quick Commands Reference

```bash
# Run with default settings (5 videos)
./mvnw spring-boot:run

# Run with custom count
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=10"

# Run in background
nohup ./mvnw spring-boot:run > content-gen.log 2>&1 &

# Check if running
ps aux | grep content-generator

# Kill if needed
pkill -f content-generator-testing

# Clean build
./mvnw clean package -DskipTests
```

## ✅ Summary

**Status**: ✅ Ready to run  
**Issues Fixed**: 2 (encoding error, port conflict)  
**Services**: All required services running  
**Configuration**: Enabled and configured for 5 videos  

**To start generating content, simply run:**

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

The application will start, authenticate, and begin generating and uploading test videos to your Media Service!

---

**Last Updated**: December 1, 2025  
**Port**: 8092  
**Default Videos**: 5  
**Duration**: 60 seconds each

