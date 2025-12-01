# MinIO Storage Structure - Complete Guide

## 📦 What MinIO Stores

**YES** - MinIO stores BOTH video files AND thumbnails!

---

## 🗂️ Storage Structure

### Bucket Name
```
media-files
```

### Directory Structure
```
media-files/                    (Bucket)
├── media/                      (Video files)
│   ├── {reel_id}/              (Organized by reel ID)
│   │   └── {uuid}-{filename}.mp4
│   ├── 1/
│   │   └── 7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-upload-video.mp4
│   ├── 2/
│   │   └── 8g9h0i3d-4e5f-6g7h-8i9j-0k1l2m3n4o5p-reel-video.mp4
│   └── 3/
│       └── 9h0i1j4e-5f6g-7h8i-9j0k-1l2m3n4o5p6q-content.mp4
│
└── thumbs/                     (Thumbnail images)
    ├── {reel_id}/              (Organized by reel ID)
    │   └── {uuid}-{filename}.jpg
    ├── 1/
    │   └── 3c4d5e6f-7g8h-9i0j-1k2l-3m4n5o6p7q8r-thumb.jpg
    ├── 2/
    │   └── 4d5e6f7g-8h9i-0j1k-2l3m-4n5o6p7q8r9s-thumb.jpg
    └── 3/
        └── 5e6f7g8h-9i0j-1k2l-3m4n-5o6p7q8r9s0t-thumb.jpg
```

---

## 🎬 How Files Are Uploaded

### 1. Upload Flow (from ReelApplicationService.java)

```java
// Step 1: Create reel metadata in database
ReelAggregate reel = ReelAggregate.createNew(...);
reel = reelRepository.save(reel);  // Gets ID assigned

// Step 2: Upload VIDEO to MinIO
String mediaUrl = storageService.uploadFile(
    "media/" + reel.getId(),     // keyPrefix: "media/1"
    tmpVideo,                     // Path to video file
    contentType                   // "video/mp4"
);
// Returns: "http://minio:9000/media-files/media/1/{uuid}-video.mp4"

// Step 3: Upload THUMBNAIL to MinIO
String thumbUrl = storageService.uploadFile(
    "thumbs/" + reel.getId(),    // keyPrefix: "thumbs/1"
    thumb,                        // Path to thumbnail file
    "image/jpeg"                  // Content type
);
// Returns: "http://minio:9000/media-files/thumbs/1/{uuid}-thumb.jpg"

// Step 4: Update reel with URLs
reel.markAsReady(mediaUrl, thumbUrl, duration);
reel = reelRepository.save(reel);
```

---

## 🔑 Key/Path Generation (from S3StorageServiceImpl.java)

### buildKey() Method
```java
private String buildKey(String keyPrefix, String filename) {
    String uuid = UUID.randomUUID().toString();
    String prefix = (keyPrefix == null || keyPrefix.isEmpty()) ? "" : keyPrefix + "/";
    return prefix + uuid + "-" + filename;
}
```

### Example Keys Generated:

**For Video (reel ID = 5):**
- keyPrefix: `"media/5"`
- filename: `"upload-12345-video-1234567890.mp4"`
- **Final Key**: `media/5/a1b2c3d4-e5f6-7890-abcd-ef1234567890-upload-12345-video-1234567890.mp4`

**For Thumbnail (reel ID = 5):**
- keyPrefix: `"thumbs/5"`
- filename: `"thumb-67890.jpg"`
- **Final Key**: `thumbs/5/f9g8h7i6-j5k4-3210-lmno-pq9876543210-thumb-67890.jpg`

---

## 🌐 URL Structure (from S3StorageServiceImpl.java)

### buildUrl() Method
```java
private String buildUrl(String key) {
    return endpoint + "/" + bucketName + "/" + key;
}
```

### Example URLs Returned:

**Video URL:**
```
http://minio:9000/media-files/media/5/a1b2c3d4-e5f6-7890-abcd-ef1234567890-upload-12345-video.mp4
```

**Thumbnail URL:**
```
http://minio:9000/media-files/thumbs/5/f9g8h7i6-j5k4-3210-lmno-pq9876543210-thumb-67890.jpg
```

---

## 📊 Database vs MinIO Storage

### Database (PostgreSQL - `mediadb`)
Stores **metadata** only:
```sql
reels table:
- id: 5
- title: "My Amazing Reel"
- media_url: "http://minio:9000/media-files/media/5/{uuid}-video.mp4"
- thumbnail_url: "http://minio:9000/media-files/thumbs/5/{uuid}-thumb.jpg"
- duration: 60
- status: "READY"
- creator_id: "user123"
- etc...
```

### MinIO (Object Storage)
Stores **actual files**:
```
media-files/media/5/{uuid}-video.mp4      (60 seconds, ~2MB)
media-files/thumbs/5/{uuid}-thumb.jpg     (640x360, ~50KB)
```

---

## 🎯 Complete Example - Reel Upload

### User Uploads Video

**Input:**
- Video file: `my-video.mp4` (60 seconds, 2.5MB)
- Reel metadata: title, description, tags, etc.

**Processing:**

1. **Database Record Created:**
   ```
   INSERT INTO reels (creator_id, title, description, ...)
   VALUES ('user123', 'Amazing Sunset', '...', ...)
   RETURNING id;  -- Returns: 10
   ```

2. **Video Uploaded to MinIO:**
   ```
   Key: media/10/7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-my-video.mp4
   Bucket: media-files
   Size: 2.5MB
   ContentType: video/mp4
   ```
   
   **Stored at:**
   ```
   minio:9000/media-files/media/10/7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-my-video.mp4
   ```

3. **Thumbnail Generated & Uploaded:**
   ```
   Key: thumbs/10/8g9h0i3d-4e5f-6g7h-8i9j-0k1l2m3n4o5p-thumb.jpg
   Bucket: media-files
   Size: 52KB
   ContentType: image/jpeg
   ```
   
   **Stored at:**
   ```
   minio:9000/media-files/thumbs/10/8g9h0i3d-4e5f-6g7h-8i9j-0k1l2m3n4o5p-thumb.jpg
   ```

4. **Database Record Updated:**
   ```sql
   UPDATE reels 
   SET media_url = 'http://minio:9000/media-files/media/10/7f8a9b2c-...-my-video.mp4',
       thumbnail_url = 'http://minio:9000/media-files/thumbs/10/8g9h0i3d-...-thumb.jpg',
       duration = 60,
       status = 'READY'
   WHERE id = 10;
   ```

---

## 🔍 How to Access Files

### Via MinIO API (Direct Download)
```bash
# Video
curl http://localhost:9000/media-files/media/10/{uuid}-my-video.mp4

# Thumbnail
curl http://localhost:9000/media-files/thumbs/10/{uuid}-thumb.jpg
```

### Via MinIO Console (Web UI)
```
http://localhost:9001
Login: minioadmin / minioadmin

Navigate to: Buckets → media-files → media/10/
```

### Via Application API
```bash
# Get reel metadata (includes URLs)
curl http://localhost:8080/api/media/reels/10

Response:
{
  "id": 10,
  "title": "Amazing Sunset",
  "mediaUrl": "http://minio:9000/media-files/media/10/{uuid}-my-video.mp4",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/10/{uuid}-thumb.jpg",
  ...
}
```

---

## 📁 File Naming Convention

### Pattern
```
{uuid}-{original-filename}
```

### UUID Purpose
- **Uniqueness**: Prevents filename collisions
- **Security**: Obscures original filenames
- **Organization**: Easy to track and manage

### Examples
```
Video files:
- 7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-upload-12345-video-1234567890.mp4
- a1b2c3d4-e5f6-7890-abcd-ef1234567890-my-awesome-reel.mp4

Thumbnail files:
- f9g8h7i6-j5k4-3210-lmno-pq9876543210-thumb-67890.jpg
- 8g9h0i3d-4e5f-6g7h-8i9j-0k1l2m3n4o5p-thumbnail.jpg
```

---

## 🔐 Configuration (from application-docker.properties)

```properties
# MinIO Configuration
media.s3.simulate=false                    # Use real S3/MinIO (not local filesystem)
media.s3.endpoint=http://minio:9000        # MinIO server endpoint
media.s3.access-key=minioadmin             # Access credentials
media.s3.secret-key=minioadmin             # Secret credentials
media.s3.bucket-name=media-files           # Bucket name (auto-created)
media.s3.region=us-east-1                  # AWS region (required by SDK)
```

### Environment Variables (docker-compose.yml)
```yaml
environment:
  - MEDIA_S3_SIMULATE=false
  - MEDIA_S3_ENDPOINT=http://minio:9000
  - MEDIA_S3_ACCESS_KEY=minioadmin
  - MEDIA_S3_SECRET_KEY=minioadmin
  - MEDIA_S3_BUCKET_NAME=media-files
  - MEDIA_S3_REGION=us-east-1
```

---

## 🎨 Storage Types Comparison

### When `media.s3.simulate=false` (MinIO - ACTIVE)
```java
@Service
@ConditionalOnProperty(name = "media.s3.simulate", havingValue = "false")
public class S3StorageServiceImpl implements IStorageService {
    // Uploads to MinIO/S3
}
```

**Storage:**
- ✅ Files stored in MinIO object storage
- ✅ Bucket: `media-files`
- ✅ Persistent across container restarts
- ✅ Scalable and distributed
- ✅ S3-compatible API

### When `media.s3.simulate=true` (Local - INACTIVE)
```java
@Service
@ConditionalOnProperty(name = "media.s3.simulate", havingValue = "true", matchIfMissing = true)
public class LocalStorageServiceImpl implements IStorageService {
    // Uploads to local filesystem
}
```

**Storage:**
- Files stored in `/data/media/` directory
- Volume: `media-service-data` (if mounted)
- Local filesystem only

---

## 📊 Storage Statistics (Example)

### For 100 Reels

**MinIO Structure:**
```
media-files/
├── media/        (100 video files, ~250MB total)
│   ├── 1/ ... 100/
└── thumbs/       (100 thumbnails, ~5MB total)
    ├── 1/ ... 100/

Total: ~255MB in MinIO
```

**Database:**
```
reels table: 100 rows (~50KB metadata)
reel_hashtags: ~300 rows
reel_tags: ~200 rows
reel_category_boxes: ~150 rows

Total: ~100KB in PostgreSQL
```

---

## 🔄 File Lifecycle

1. **Upload** → Temporary file created in container
2. **Process** → FFmpeg generates thumbnail
3. **Upload to MinIO** → Both video and thumbnail uploaded
4. **Database Update** → URLs saved to PostgreSQL
5. **Cleanup** → Temporary files deleted from container
6. **Storage** → Permanent storage in MinIO

---

## ✅ Summary

### What MinIO Stores:
| Type | Location | Example |
|------|----------|---------|
| **Video Files** | `media/{reel_id}/` | `media/10/{uuid}-video.mp4` |
| **Thumbnails** | `thumbs/{reel_id}/` | `thumbs/10/{uuid}-thumb.jpg` |

### What Database Stores:
- Metadata (title, description, creator, etc.)
- **URLs pointing to MinIO** (not the files themselves)
- Engagement metrics (likes, views, shares)
- Hashtags, tags, categories

### Key Points:
✅ **YES** - MinIO stores BOTH videos AND thumbnails  
✅ **Organized** - By reel ID (media/1/, media/2/, etc.)  
✅ **Unique** - UUID prefix prevents collisions  
✅ **Accessible** - Via HTTP URLs  
✅ **Persistent** - Survives container restarts  
✅ **Scalable** - S3-compatible object storage  

---

*Generated: December 5, 2025*

