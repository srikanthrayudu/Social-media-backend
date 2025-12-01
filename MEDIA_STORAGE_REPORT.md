# Media Storage Analysis Report

**Date:** December 5, 2025  
**System:** Social Media Backend - Media Service

---

## 🔍 Executive Summary

**Finding:** MinIO is **NOT being used** for storing media files. The media-service is using **local filesystem storage** inside the container without persistent volumes.

### ⚠️ Critical Issues

1. **MinIO is Empty** - No buckets created, no files stored
2. **No Persistent Storage** - Media files stored in container filesystem (lost on restart)
3. **Configuration Mismatch** - Docker config says use MinIO, but it's not working

---

## 📊 Current State

### Database Status ✅
- **PostgreSQL Media DB**: Running and healthy
- **Total Reels**: 11 reels uploaded (IDs 6-11 based on content-generator logs)
- **Data Stored**: Metadata (titles, descriptions, paths) stored correctly

### MinIO Status ❌
- **Container**: Running (healthy)
- **Port**: 9000 (API), 9001 (Console)
- **Credentials**: minioadmin / minioadmin
- **Buckets**: **NONE** (empty!)
- **Files**: **0 files**
- **Volume**: `/var/lib/docker/volumes/social-media-backend_minio-data/_data`
- **Actual Content**: Only `.minio.sys` directory (system files)

### Media-Service Storage Status ⚠️
- **Storage Type**: LocalStorageServiceImpl (filesystem)
- **Storage Path**: `/data/media/`
- **Volume Mount**: **NONE** (no persistent volume!)
- **Data Persistence**: **FILES LOST ON CONTAINER RESTART**

---

## 🔧 Configuration Analysis

### What SHOULD Happen (Docker Config)

According to `application-docker.properties`:
```properties
media.s3.simulate=false          # ✅ Correct - should use real S3/MinIO
media.s3.endpoint=http://minio:9000
media.s3.access-key=minioadmin
media.s3.secret-key=minioadmin
media.s3.bucket-name=media-files
```

### What IS Happening (Actual Behavior)

The service is using `LocalStorageServiceImpl`:
```java
private final Path baseDir = Paths.get("/data/media");
```

**Storage Location**: `/data/media/` inside the media-service container

**Evidence from Upload Logs:**
```
2025-12-05T10:58:48 - Uploaded reel id=10 title=Fitness Music Travel #692
2025-12-05T10:58:54 - Uploaded reel id=11 title=Life Art Music #940
```

### Database URLs Stored

From the reels table, the media_url format is:
```
/data/media/media/6/53d68e95-8046-4691-a7d4-171eaa8f9547-upload-...mp4
/data/media/media/7/7cbab8f6-efbe-4fe5-969e-780d0a8cdb84-upload-...mp4
```

These are **local filesystem paths**, not S3/MinIO URLs!

---

## 🚨 Why MinIO is Not Being Used

### Possible Causes

1. **No S3 Implementation Active**
   - The `S3StorageServiceImpl.java` file exists but appears to be empty or not being used
   - Spring Boot is defaulting to `LocalStorageServiceImpl` (@Component annotation)

2. **Missing Conditional Configuration**
   - No `@ConditionalOnProperty` to switch between Local and S3 storage
   - Both implementations are @Component, causing conflict or wrong one selected

3. **Bucket Not Created**
   - MinIO doesn't have the `media-files` bucket
   - Application may fail to create bucket and fall back to local storage

4. **No Volume Mount for Local Storage**
   - Even if using local storage, there's no volume in docker-compose.yml
   - Files stored in container ephemeral storage

---

## 📋 What's in the Database

### Reel Records (11 total)

| ID | Title | Status | Location |
|----|-------|--------|----------|
| 6 | Hacks Entertainment Food #425 | READY | /data/media/media/6/... |
| 7 | Food Sports Hacks #534 | READY | /data/media/media/7/... |
| 8 | Gaming Gaming Adventure #639 | READY | /data/media/media/8/... |
| 9 | Fitness Food Travel #361 | READY | /data/media/media/9/... |
| 10 | Fitness Music Travel #692 | READY | /data/media/media/10/... |
| 11 | Life Art Music #940 | READY | /data/media/media/11/... |

### Additional Tables

- `reel_hashtags` - Hashtag associations
- `reel_tags` - Tag associations  
- `reel_category_boxes` - Category associations
- `posts` - Post content (if any)
- `post_hashtags`, `post_tags`, `post_categories`, `post_images`

---

## 🎯 Solutions

### Option 1: Fix MinIO Integration (Recommended)

**Benefits:**
- Scalable object storage
- Separate storage from application
- CDN-ready
- S3-compatible API

**Steps Required:**

1. **Fix S3StorageServiceImpl**
   ```java
   @Service
   @ConditionalOnProperty(name = "media.s3.simulate", havingValue = "false")
   public class S3StorageServiceImpl implements IStorageService {
       // Implement S3 client with MinIO endpoint
   }
   ```

2. **Update LocalStorageServiceImpl**
   ```java
   @Service
   @ConditionalOnProperty(name = "media.s3.simulate", havingValue = "true", matchIfMissing = true)
   public class LocalStorageServiceImpl implements IStorageService {
       // Keep existing implementation
   }
   ```

3. **Create MinIO Bucket on Startup**
   ```java
   @PostConstruct
   public void initializeBucket() {
       if (!s3Client.doesBucketExistV2(bucketName)) {
           s3Client.createBucket(bucketName);
       }
   }
   ```

4. **Add AWS SDK Dependencies** (if not present)
   ```xml
   <dependency>
       <groupId>com.amazonaws</groupId>
       <artifactId>aws-java-sdk-s3</artifactId>
   </dependency>
   ```

### Option 2: Add Persistent Volume for Local Storage

**Quick Fix** - Add to docker-compose.yml:

```yaml
media-service:
  volumes:
    - media-files:/data/media
    
volumes:
  media-files:
```

**Pros:** Simple, works immediately  
**Cons:** Not scalable, files stored on single host

### Option 3: Hybrid Approach

- Use local storage for development
- Use MinIO for production (when simulate=false)
- Add proper volume mounts for both scenarios

---

## 🧪 Testing MinIO Manually

### Create a Bucket Manually

```bash
# Access MinIO container
docker exec -it minio sh

# Create bucket using mc (MinIO client)
mc alias set local http://localhost:9000 minioadmin minioadmin
mc mb local/media-files
mc ls local/
```

### Access MinIO Console

**URL:** http://localhost:9001  
**Username:** minioadmin  
**Password:** minioadmin

From the console you can:
- Create buckets manually
- Upload test files
- View storage statistics
- Configure access policies

---

## 📈 Data Statistics

### Current Storage Usage

- **Database Records**: 11 reels with full metadata ✅
- **Video Files**: Stored in container (location unknown) ⚠️
- **Thumbnails**: Stored in container (location unknown) ⚠️
- **MinIO Storage**: 0 bytes (empty) ❌
- **Total Uploaded**: ~12 MB (2 reels × 60 seconds each from recent test)

### File Paths Pattern

```
/data/media/media/{reel_id}/{uuid}-upload-{random}-video-{timestamp}.mp4
/data/media/thumbs/{reel_id}/{uuid}-thumb-{random}.jpg
```

---

## ⚡ Quick Action Items

### Immediate (To Check Current Files)

```bash
# Check if files actually exist in media-service
docker exec media-service ls -lah /data/media/media/ 2>&1
docker exec media-service du -sh /data/media/ 2>&1

# Count total files
docker exec media-service find /data/media -type f | wc -l
```

### Short-term (Fix Storage)

1. Decide: MinIO vs Local Storage
2. Implement proper S3StorageService if using MinIO
3. Add volume mounts if using local storage
4. Test file uploads
5. Verify persistence after container restart

### Long-term (Production Ready)

1. Implement proper S3/MinIO integration
2. Add CDN layer (CloudFront, CloudFlare)
3. Implement media transcoding pipeline
4. Add backup strategy
5. Monitor storage usage

---

## 🔗 Related Files

- **Storage Config**: `media-service/src/main/resources/application-docker.properties`
- **Local Storage**: `media-service/src/main/java/.../LocalStorageServiceImpl.java`
- **S3 Storage**: `media-service/src/main/java/.../S3StorageServiceImpl.java`
- **Docker Compose**: `docker-compose.yml`
- **Database**: postgres-media container (port 5433)

---

## 📝 Recommendations

### Priority 1: Fix Storage Persistence

**Without persistent volumes, all uploaded media is LOST when container restarts!**

Add this to `docker-compose.yml`:
```yaml
media-service:
  volumes:
    - media-service-files:/data/media
```

### Priority 2: Implement MinIO Properly

The infrastructure is there, but the code isn't using it. Implement a proper S3StorageServiceImpl with AWS SDK.

### Priority 3: Add Migration Tool

If you decide to switch storage backends, you'll need a tool to migrate existing files from local to MinIO.

---

## ✅ Verification Checklist

- [x] Database has reel records (11 reels)
- [ ] MinIO has buckets created
- [ ] MinIO has actual video files
- [ ] Files persist after container restart
- [ ] S3StorageService is implemented and active
- [ ] CDN URLs are accessible
- [ ] Storage health check passes

---

**Status:** 🔴 **CRITICAL** - Media files have no persistence  
**Next Step:** Add volume mount OR implement MinIO integration  
**Impact:** High - All uploaded media lost on restart

---

*Report generated: December 5, 2025*

