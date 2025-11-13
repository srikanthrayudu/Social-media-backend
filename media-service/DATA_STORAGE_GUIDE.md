# Media Service Data Storage Analysis

## Overview
When content-generator-testing uploads content, the media-service stores data in **two locations**:

## 1. Database Storage (PostgreSQL)

### Database: `mediadb` (Docker) or `H2` (Local)

#### Tables Created:
```sql
- reels                  -- Main reel metadata table
- reel_hashtags          -- Many-to-many: reels → hashtags
- reel_tags              -- Many-to-many: reels → user tags
- reel_category_boxes    -- Many-to-many: reels → category boxes
```

#### Main Table Structure: `reels`
Based on the ReelAggregate entity, the table contains:

```sql
CREATE TABLE reels (
    id BIGSERIAL PRIMARY KEY,
    creator_id VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    language VARCHAR(50),
    visibility VARCHAR(50),
    location VARCHAR(255),
    media_url TEXT,
    thumbnail_url TEXT,
    duration BIGINT,
    status VARCHAR(50),
    upload_timestamp TIMESTAMP,
    view_count BIGINT DEFAULT 0,
    like_count BIGINT DEFAULT 0,
    share_count BIGINT DEFAULT 0,
    version BIGINT
);
```

### Docker Configuration:
- **Host**: postgres-media container
- **Port**: 5433 (external), 5432 (internal)
- **Database**: mediadb
- **User**: postgres
- **Password**: postgres

### Local Development Configuration:
- **Database**: H2 in-memory
- **URL**: jdbc:h2:mem:mediadb
- **Console**: http://localhost:8082/h2-console

## 2. File Storage

### Two Storage Implementations:

#### A. Local Storage (LocalStorageServiceImpl)
Used when `media.s3.simulate=true` or in local development.

**Storage Location:**
```
/data/media/
├── media/{reel_id}/
│   └── {uuid}-{filename}.mp4
└── thumbs/{reel_id}/
    └── {uuid}-{filename}.jpg
```

**Example paths:**
```
/data/media/media/1/a3c2d4e5-6789-4abc-def0-123456789abc-video.mp4
/data/media/thumbs/1/b4d3e5f6-7890-5bcd-ef01-234567890bcd-thumbnail.jpg
```

#### B. S3/MinIO Storage (S3StorageServiceImpl)
Used in Docker with `media.s3.simulate=false`

**Storage Configuration:**
```properties
media.s3.endpoint=http://minio:9000
media.s3.access-key=minioadmin
media.s3.secret-key=minioadmin
media.s3.bucket-name=media-files
```

**Storage Structure in MinIO:**
```
media-files/
├── media/{reel_id}/{uuid}-{filename}.mp4
└── thumbs/{reel_id}/{uuid}-{filename}.jpg
```

**Access URLs:**
```
http://localhost:9000/media-files/media/1/a3c2d4e5-video.mp4
http://localhost:9000/media-files/thumbs/1/b4d3e5f6-thumbnail.jpg
```

## Data Flow Diagram

```
Content Generator
       │
       ▼
POST /api/media/reels (MultipartFile + metadata)
       │
       ▼
MediaController.upload()
       │
       ▼
ReelApplicationService.uploadReel()
       │
       ├──────────────────────────────────────┐
       │                                      │
       ▼                                      ▼
1. Create ReelAggregate                  2. Process Video File
   - Set metadata                           - Save to temp file
   - Save to database                       - Probe duration
   - Get generated ID                       - Generate thumbnail
       │                                      │
       │                                      ▼
       │                              3. Upload to Storage
       │                                 (S3 or Local)
       │                                      │
       │                                      ▼
       │                              4. Get URLs
       │                                 - mediaUrl
       │                                 - thumbnailUrl
       │                                      │
       └──────────────────────────────────────┘
                      │
                      ▼
               5. Update Reel
                  - Set URLs
                  - Set duration
                  - Mark as READY
                  - Save to DB
                      │
                      ▼
               Return ReelResponse
```

## Checking Stored Data

### 1. Check Database (Docker)

```bash
# Connect to PostgreSQL
docker exec -it postgres-media psql -U postgres -d mediadb

# List all reels
SELECT id, creator_id, title, status, upload_timestamp FROM reels;

# Get reel details
SELECT * FROM reels WHERE id = 1;

# Check hashtags for a reel
SELECT r.title, h.hashtags 
FROM reels r 
JOIN reel_hashtags h ON r.id = h.reel_id 
WHERE r.id = 1;

# Count total reels
SELECT COUNT(*) FROM reels;
```

### 2. Check File Storage (Docker with MinIO)

```bash
# List MinIO buckets
docker exec minio ls /data/

# List files in media-files bucket
docker exec minio ls /data/media-files/

# List media files
docker exec minio ls /data/media-files/media/

# List thumbnail files
docker exec minio ls /data/media-files/thumbs/
```

### 3. Check File Storage (Local)

```bash
# List local storage
ls -lR /data/media/

# Count video files
find /data/media/media/ -name "*.mp4" | wc -l

# Count thumbnail files
find /data/media/thumbs/ -name "*.jpg" | wc -l
```

### 4. Via API

```bash
# List all reels
curl http://localhost:8082/api/media/reels

# Get specific reel
curl http://localhost:8082/api/media/reels/1

# Filter by creator
curl "http://localhost:8082/api/media/reels?creatorId=user-1234"

# Filter by category
curl "http://localhost:8082/api/media/reels?category=cat-comedy"
```

## Current Storage Configuration (Docker)

Based on the Docker configuration:

### Media Service Container
- **Uses**: PostgreSQL + MinIO (S3-compatible)
- **Database**: postgres-media:5432/mediadb
- **Object Storage**: minio:9000/media-files
- **CDN Base URL**: http://localhost:9000

### Actual File Locations in Docker:

1. **Database Data**:
   ```
   Docker Volume: postgres-media-data
   Mapped to: /var/lib/postgresql/data (inside container)
   ```

2. **MinIO Data**:
   ```
   Docker Volume: minio-data
   Mapped to: /data (inside container)
   Bucket: media-files
   ```

## Sample Stored Reel Data

### Database Record:
```json
{
  "id": 1,
  "creatorId": "user-1234",
  "title": "Gaming Tutorial 42",
  "description": "Auto-upload at 2025-11-11T09:40:00.000Z",
  "hashtags": ["#gaming", "#tutorial"],
  "tags": ["@gaming", "@tech"],
  "categoryBoxes": ["cat-gaming", "cat-tutorial"],
  "language": "en",
  "visibility": "PUBLIC",
  "location": "New York, USA",
  "mediaUrl": "http://localhost:9000/media-files/media/1/uuid-video.mp4",
  "thumbnailUrl": "http://localhost:9000/media-files/thumbs/1/uuid-thumb.jpg",
  "duration": 15,
  "status": "READY",
  "uploadTimestamp": "2025-11-11T09:40:00.000Z",
  "viewCount": 0,
  "likeCount": 0,
  "shareCount": 0
}
```

### Physical Files:
```
MinIO Container:
  /data/media-files/media/1/{uuid}-video.mp4        (actual video)
  /data/media-files/thumbs/1/{uuid}-thumb.jpg       (thumbnail)

Docker Host Volume:
  minio-data volume stores these files persistently
```

## Troubleshooting Data Issues

### Issue: No data appearing in database

1. **Check service logs:**
   ```bash
   docker logs media-service --tail 50
   ```

2. **Verify database connection:**
   ```bash
   docker exec postgres-media psql -U postgres -d mediadb -c "SELECT 1;"
   ```

3. **Check if tables were created:**
   ```bash
   docker exec postgres-media psql -U postgres -d mediadb -c "\dt"
   ```

### Issue: Files not stored in MinIO

1. **Check MinIO health:**
   ```bash
   curl http://localhost:9000/minio/health/live
   ```

2. **Verify bucket exists:**
   ```bash
   docker exec minio mc ls local/media-files
   ```

3. **Check storage service logs:**
   ```bash
   docker logs media-service | grep -i "storage\|minio\|s3"
   ```

## Summary

**Storage Locations:**
1. **Metadata**: PostgreSQL database (postgres-media:5432/mediadb)
2. **Video Files**: MinIO S3-compatible storage (minio:9000/media-files/media/)
3. **Thumbnails**: MinIO S3-compatible storage (minio:9000/media-files/thumbs/)

**Docker Volumes:**
- `postgres-media-data` - Database persistence
- `minio-data` - Object storage persistence

**Access:**
- Database: Port 5433 on host → 5432 in container
- MinIO Console: http://localhost:9001
- MinIO API: http://localhost:9000
- Media Service API: http://localhost:8082

---

**Date**: November 11, 2025  
**Configuration**: Docker-based deployment with microservices architecture

