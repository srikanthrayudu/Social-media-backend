# ✅ YES - MinIO URLs Are Stored in the Database

## Quick Answer

**YES!** The URLs returned by MinIO are stored in the PostgreSQL `mediadb` database in the `reels` table.

---

## 📊 What Gets Stored

### In MinIO (Object Storage)
- **Actual video file**: `media/10/{uuid}-video.mp4`
- **Actual thumbnail file**: `thumbs/10/{uuid}-thumb.jpg`

### In PostgreSQL Database
- **Video URL**: `http://minio:9000/media-files/media/10/{uuid}-video.mp4`
- **Thumbnail URL**: `http://minio:9000/media-files/thumbs/10/{uuid}-thumb.jpg`
- Plus all metadata (title, description, etc.)

---

## 🗄️ Database Schema

### Table: `reels`

```sql
CREATE TABLE reels (
    id BIGSERIAL PRIMARY KEY,
    
    -- Creator Info
    creator_id VARCHAR(255) NOT NULL,
    
    -- Media URLs (stored as strings) ← URLs FROM MINIO STORED HERE!
    media_url TEXT,              -- ✅ MinIO video URL stored here
    thumbnail_url TEXT,          -- ✅ MinIO thumbnail URL stored here
    
    -- Metadata
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(50),
    language VARCHAR(10),
    visibility VARCHAR(20),
    location VARCHAR(255),
    
    -- Duration
    duration BIGINT,
    duration_unit VARCHAR(20),
    
    -- Status
    status VARCHAR(50) NOT NULL,
    upload_timestamp TIMESTAMP NOT NULL,
    
    -- Interaction Stats
    likes INTEGER DEFAULT 0,
    views INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    score INTEGER DEFAULT 0
);
```

---

## 🔄 How URLs Are Saved - Step by Step

### Code Flow (from ReelApplicationService.java)

```java
// Step 1: Upload video to MinIO
String mediaUrl = storageService.uploadFile(
    "media/" + reel.getId(), 
    tmpVideo, 
    contentType
);
// Returns: "http://minio:9000/media-files/media/10/{uuid}-video.mp4"

// Step 2: Upload thumbnail to MinIO  
String thumbUrl = storageService.uploadFile(
    "thumbs/" + reel.getId(), 
    thumb, 
    MediaType.IMAGE_JPEG_VALUE
);
// Returns: "http://minio:9000/media-files/thumbs/10/{uuid}-thumb.jpg"

// Step 3: Save URLs to database
reel.markAsReady(mediaUrl, thumbUrl, duration);
reel = reelRepository.save(reel);  // ← SAVES TO DATABASE!
```

### What `markAsReady()` Does (from ReelAggregate.java)

```java
public void markAsReady(String mediaUrl, String thumbnailUrl, long durationSeconds) {
    if (this.status != ProcessingStatus.UPLOADING) {
        throw new IllegalStateException("Can only mark UPLOADING reels as READY");
    }
    // Creates MediaUrls object with the URLs
    this.mediaUrls = new MediaUrls(mediaUrl, thumbnailUrl);
    this.metadata.setDuration(durationSeconds);
    this.status = ProcessingStatus.READY;
}
```

### MediaUrls Value Object (from MediaUrls.java)

```java
@Embeddable  // ← This means it's embedded into the reels table
public class MediaUrls {
    
    private String mediaUrl;      // ← Maps to media_url column
    private String thumbnailUrl;  // ← Maps to thumbnail_url column
    
    public MediaUrls(String mediaUrl, String thumbnailUrl) {
        this.mediaUrl = mediaUrl;
        this.thumbnailUrl = thumbnailUrl;
    }
    // getters and setters...
}
```

---

## 📋 Example Database Record

### After Uploading Reel ID 10

```sql
SELECT id, title, media_url, thumbnail_url, status, duration 
FROM reels 
WHERE id = 10;
```

**Result:**
```
| id | title           | media_url                                                                           | thumbnail_url                                                                         | status | duration |
|----|-----------------|-------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------|--------|----------|
| 10 | Amazing Sunset  | http://minio:9000/media-files/media/10/7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-video.mp4 | http://minio:9000/media-files/thumbs/10/3c4d5e6f-7g8h-9i0j-1k2l-3m4n5o6p7q8r-thumb.jpg | READY  | 60       |
```

---

## 🎯 Why URLs Are Stored in Database

### 1. **Separation of Concerns**
- **MinIO**: Stores the actual binary files (videos, images)
- **PostgreSQL**: Stores metadata and references (URLs, titles, stats)

### 2. **Fast Queries**
```sql
-- Get all reels by creator (fast - no need to query MinIO)
SELECT id, title, media_url, thumbnail_url 
FROM reels 
WHERE creator_id = 'user123';
```

### 3. **URL Flexibility**
- Can change storage backend without touching database
- Can add CDN layer by updating URLs
- Can migrate between storage providers

### 4. **Application Access**
```java
// Application gets the URL from database
ReelAggregate reel = reelRepository.findById(10);
String videoUrl = reel.getMediaUrl();  
// Returns: "http://minio:9000/media-files/media/10/{uuid}-video.mp4"

// Frontend can directly access the file
// <video src="http://minio:9000/media-files/media/10/{uuid}-video.mp4" />
```

---

## 🔍 Verification - Complete Data Flow

### Upload Request
```bash
POST /api/media/reels
Content-Type: multipart/form-data

file: video.mp4
creatorId: user123
title: Amazing Sunset
```

### Processing Flow

**1. Database - Create Record**
```sql
INSERT INTO reels (creator_id, title, status, upload_timestamp)
VALUES ('user123', 'Amazing Sunset', 'UPLOADING', NOW())
RETURNING id;  -- Returns: 10
```

**2. MinIO - Upload Video**
```
PUT /media-files/media/10/7f8a9b2c-...-video.mp4
→ Stored in MinIO
→ Returns URL: http://minio:9000/media-files/media/10/7f8a9b2c-...-video.mp4
```

**3. MinIO - Upload Thumbnail**
```
PUT /media-files/thumbs/10/3c4d5e6f-...-thumb.jpg
→ Stored in MinIO
→ Returns URL: http://minio:9000/media-files/thumbs/10/3c4d5e6f-...-thumb.jpg
```

**4. Database - Update with URLs**
```sql
UPDATE reels 
SET 
    media_url = 'http://minio:9000/media-files/media/10/7f8a9b2c-...-video.mp4',
    thumbnail_url = 'http://minio:9000/media-files/thumbs/10/3c4d5e6f-...-thumb.jpg',
    duration = 60,
    status = 'READY'
WHERE id = 10;
```

**5. Response**
```json
{
  "id": 10,
  "title": "Amazing Sunset",
  "mediaUrl": "http://minio:9000/media-files/media/10/7f8a9b2c-...-video.mp4",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/10/3c4d5e6f-...-thumb.jpg",
  "status": "READY",
  "duration": 60
}
```

---

## 📊 Storage Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Upload Request                        │
│                   (video.mp4 file)                       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│               Media Service                              │
│  1. Create DB record (get ID)                           │
│  2. Upload to MinIO (get URLs)                          │
│  3. Update DB with URLs                                 │
└─────┬──────────────────────────────────────────┬────────┘
      │                                           │
      │                                           │
      ▼                                           ▼
┌──────────────────────┐              ┌─────────────────────┐
│  PostgreSQL (mediadb)│              │   MinIO Storage     │
├──────────────────────┤              ├─────────────────────┤
│ Table: reels         │              │ Bucket: media-files │
│                      │              │                     │
│ id: 10               │              │ media/10/           │
│ title: "..."         │              │   ├─ {uuid}-video   │
│ media_url: "http..." │──────────────┤   └─ .mp4 (2MB)    │
│ thumbnail_url: "..." │──────────────┤                     │
│ status: READY        │              │ thumbs/10/          │
│ duration: 60         │              │   └─ {uuid}-thumb   │
│                      │              │      .jpg (50KB)    │
└──────────────────────┘              └─────────────────────┘
       │                                         │
       │                                         │
       └─────────────────┬───────────────────────┘
                         │
                         ▼
            ┌────────────────────────────┐
            │      API Response          │
            │  {                         │
            │    "id": 10,               │
            │    "mediaUrl": "http://... │
            │    "thumbnailUrl": "..."   │
            │  }                         │
            └────────────────────────────┘
```

---

## 🎬 Frontend Usage

### Accessing the Video

```javascript
// Frontend fetches reel data
const response = await fetch('/api/media/reels/10');
const reel = await response.json();

// Use the URLs from database
console.log(reel.mediaUrl);
// → "http://minio:9000/media-files/media/10/{uuid}-video.mp4"

console.log(reel.thumbnailUrl);
// → "http://minio:9000/media-files/thumbs/10/{uuid}-thumb.jpg"

// Display in HTML
<video src={reel.mediaUrl} poster={reel.thumbnailUrl} controls />
```

---

## ✅ Summary

### Question: "Will the URL from MinIO be stored in the media db?"

**Answer: YES!**

| Component | What It Stores |
|-----------|----------------|
| **MinIO** | Actual video & thumbnail **files** |
| **PostgreSQL** | Video & thumbnail **URLs** (plus metadata) |

### The URLs Are:
✅ Generated by `S3StorageServiceImpl.buildUrl()`  
✅ Returned after uploading to MinIO  
✅ Saved to database in `media_url` and `thumbnail_url` columns  
✅ Retrieved when querying reels  
✅ Used by frontend to access files  

### Database Columns:
- `media_url` → Full MinIO URL to video file
- `thumbnail_url` → Full MinIO URL to thumbnail file

### Example URLs Stored:
```
media_url: "http://minio:9000/media-files/media/10/7f8a9b2c-3d4e-5f6a-7b8c-9d0e1f2a3b4c-video.mp4"
thumbnail_url: "http://minio:9000/media-files/thumbs/10/3c4d5e6f-7g8h-9i0j-1k2l-3m4n5o6p7q8r-thumb.jpg"
```

---

*This ensures the application can always find and serve the media files stored in MinIO!*

---

**Generated: December 5, 2025**

