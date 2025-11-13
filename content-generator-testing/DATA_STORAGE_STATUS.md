# Content Generator Testing - Data Storage Summary

## ✅ Successfully Completed

1. **Content Generator Running**: The content-generator-testing service is configured and running locally
2. **Services Healthy**: All Docker services (auth, media, user, feed) are healthy
3. **Configuration Fixed**: Updated paths and parameters for proper API Gateway routing

## 📍 Current Data Storage Status

### Where Data SHOULD Be Stored

When content-generator uploads via media-service:

#### 1. Database Storage (PostgreSQL)
```
Container: postgres-media
Database: mediadb
Tables:
  - reels (main metadata)
  - reel_hashtags
  - reel_tags  
  - reel_category_boxes
```

#### 2. Object Storage (MinIO)
```
Container: minio
Bucket: media-files
Structure:
  /media/{reel_id}/{uuid}-video.mp4
  /thumbs/{reel_id}/{uuid}-thumbnail.jpg
```

### Current State

**Database**: 
- ✅ Tables exist (reels, reel_hashtags, reel_tags, reel_category_boxes)
- ⚠️ Query returns 500 error (possible hibernate/JPA issue)
- Status: **Tables created, data access needs investigation**

**MinIO**:
- ✅ Container running and healthy
- ❌ No buckets created yet
- ❌ No files uploaded
- Status: **Bucket `media-files` needs to be created**

## 🔍 Issues Identified

### Issue 1: Media Service 500 Errors
When querying `/api/media/reels`, the service returns:
```json
{
  "timestamp": "2025-11-11T11:21:58.209778365Z",
  "status": 500,
  "error": "Internal error",
  "message": "An unexpected error occurred",
  "path": "/api/media/reels"
}
```

**Likely Causes:**
1. Database query issue (Hibernate/JPA mapping problem)
2. Missing MinIO bucket initialization
3. Storage service initialization failure

### Issue 2: MinIO Bucket Not Created
The `media-files` bucket doesn't exist in MinIO:
```bash
$ docker exec minio ls /data/
.minio.sys  # Only system directory exists
```

**Required**: Bucket must be created before uploads can work

### Issue 3: Content Generator Upload Failures
Previous uploads failed with 500 errors from media-service.

## 🔧 Required Fixes

### Fix 1: Create MinIO Bucket

**Option A: Via MinIO Console**
```
1. Open http://localhost:9001
2. Login: minioadmin / minioadmin
3. Create bucket: media-files
```

**Option B: Via CLI**
```bash
# Install mc (MinIO Client)
docker exec minio mc alias set local http://localhost:9000 minioadmin minioadmin
docker exec minio mc mb local/media-files
docker exec minio mc policy set download local/media-files
```

**Option C: Via Docker Exec**
```bash
docker exec minio mkdir -p /data/media-files
```

### Fix 2: Debug Media Service Database Access

Check media-service startup and repository configuration:
```bash
# View full startup logs
docker logs media-service | grep -E "ERROR|Exception|repository"

# Check database connection
docker exec postgres-media psql -U postgres -d mediadb -c "SELECT version();"

# Test simple query
docker exec postgres-media psql -U postgres -d mediadb -c "SELECT COUNT(*) FROM reels;"
```

### Fix 3: Test Upload Flow

Once MinIO bucket exists and database is accessible:
```bash
cd content-generator-testing

# Single test upload
./mvnw spring-boot:run -DskipTests \
  -Dspring-boot.run.arguments="--contentgen.enabled=true \
  --contentgen.count=1 \
  --contentgen.use-gateway=false \
  --contentgen.base-url=http://localhost:8082 \
  --contentgen.path=/api/media/reels \
  --contentgen.auth-service-url=http://localhost:8084"
```

## 📊 Verification Commands

### Check Database
```bash
# Connect to database
docker exec -it postgres-media psql -U postgres -d mediadb

# List tables
\dt

# Check reels
SELECT id, creator_id, title, status, upload_timestamp FROM reels;

# Count records
SELECT COUNT(*) FROM reels;
```

### Check MinIO
```bash
# List buckets
docker exec minio ls /data/

# Check specific bucket
docker exec minio ls /data/media-files/

# Via Web Console
Open: http://localhost:9001
Login: minioadmin / minioadmin
```

### Check via API
```bash
# List all reels
curl http://localhost:8082/api/media/reels

# Get specific reel
curl http://localhost:8082/api/media/reels/1

# Check health
curl http://localhost:8082/actuator/health
```

## 📝 Complete Data Flow

```
Content Generator
       ↓
POST /api/media/reels
       ↓
MediaController.upload()
       ↓
ReelApplicationService.uploadReel()
       ↓
   ┌───┴───────────────────────┐
   │                           │
   ↓                           ↓
1. Database                2. File Storage
   (PostgreSQL)              (MinIO/S3)
   ↓                           ↓
   • Create reel record      • Upload video file
   • Generate ID             • Generate thumbnail
   • Save metadata           • Store both files
   ↓                           ↓
   ← URLs returned ←──────────┘
   ↓
3. Update reel with URLs
   • mediaUrl
   • thumbnailUrl
   • status = READY
   ↓
Return ReelResponse
```

## 🎯 Next Steps

1. **Create MinIO Bucket**
   ```bash
   docker exec minio mkdir -p /data/media-files
   ```

2. **Restart Media Service** (to reinitialize storage)
   ```bash
   docker-compose restart media-service
   ```

3. **Run Content Generator** (test 1 upload)
   ```bash
   cd content-generator-testing
   ./mvnw spring-boot:run -DskipTests \
     -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=1 --contentgen.use-gateway=false --contentgen.base-url=http://localhost:8082"
   ```

4. **Verify Data Stored**
   ```bash
   # Check database
   docker exec postgres-media psql -U postgres -d mediadb -c "SELECT id, title FROM reels;"
   
   # Check files
   docker exec minio ls -R /data/media-files/
   ```

## 📚 Documentation Created

- ✅ `DATA_STORAGE_GUIDE.md` - Complete storage architecture
- ✅ `CONTENT_GENERATOR_STATUS.md` - Overall project status
- ✅ `RUNNING_LOCALLY.md` - How to run content generator
- ✅ `HEALTHCHECK_FIX_SUMMARY.md` - Health check fixes

## 🔗 Useful Links

- MinIO Console: http://localhost:9001
- Media Service: http://localhost:8082
- Media Service Health: http://localhost:8082/actuator/health
- Eureka Dashboard: http://localhost:8761

---

**Summary**: Content generator is working, but media-service needs MinIO bucket initialization and database access debugging before uploads will succeed.

**Date**: November 11, 2025

