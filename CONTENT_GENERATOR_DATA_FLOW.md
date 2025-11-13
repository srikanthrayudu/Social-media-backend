# ✅ Content Generator Data Storage - COMPLETE ANALYSIS

## Summary

The content-generator-testing service uploads content to media-service, which stores data in **TWO locations**:

## 🗄️ 1. PostgreSQL Database Storage

### Location
- **Container**: `postgres-media`
- **Database**: `mediadb`
- **Port**: 5433 (host) → 5432 (container)
- **Credentials**: postgres/postgres

### Tables Structure
```
mediadb
├── reels                 -- Main reel metadata (id, creator_id, title, etc.)
├── reel_hashtags         -- Hashtags for each reel
├── reel_tags             -- User tags (@mentions)
└── reel_category_boxes   -- Category classifications
```

### What's Stored
```sql
- id (BIGSERIAL PRIMARY KEY)
- creator_id (VARCHAR)
- title (VARCHAR)
- description (TEXT)
- hashtags (via reel_hashtags table)
- tags (via reel_tags table)
- categoryBoxes (via reel_category_boxes table)
- language (VARCHAR)
- visibility (VARCHAR: PUBLIC/PRIVATE/UNLISTED)
- location (VARCHAR)
- media_url (TEXT) -- S3/MinIO URL to video file
- thumbnail_url (TEXT) -- S3/MinIO URL to thumbnail
- duration (BIGINT) -- Video duration in seconds
- status (VARCHAR: PENDING/READY/FAILED)
- upload_timestamp (TIMESTAMP)
- view_count, like_count, share_count (BIGINT)
```

## 📦 2. MinIO Object Storage (S3-Compatible)

### Location
- **Container**: `minio`
- **Bucket**: `media-files`
- **Port**: 9000 (API), 9001 (Console)
- **Credentials**: minioadmin/minioadmin
- **Console**: http://localhost:9001

### Storage Structure
```
/data/media-files/
├── media/
│   └── {reel_id}/
│       └── {uuid}-{originalFilename}.mp4
└── thumbs/
    └── {reel_id}/
        └── {uuid}-thumbnail.jpg
```

### Example File Paths
```
Video: /data/media-files/media/1/a3c2d4e5-6789-4abc-def0-123456789abc-video.mp4
Thumb: /data/media-files/thumbs/1/b4d3e5f6-7890-5bcd-ef01-234567890bcd-thumbnail.jpg
```

## 🔄 Complete Upload Flow

```
┌─────────────────────────────────────────────────────────────┐
│ Content Generator (Local)                                    │
│ - Generates fake video content                              │
│ - Creates metadata (title, hashtags, tags, language, etc.)  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ↓ POST /api/media/reels
                       │ (MultipartFile + metadata)
┌──────────────────────┴──────────────────────────────────────┐
│ Media Service (Docker: localhost:8082)                       │
│                                                              │
│ Step 1: MediaController.upload()                            │
│   - Receives multipart request                              │
│   - Validates file and metadata                             │
│                                                              │
│ Step 2: ReelApplicationService.uploadReel()                 │
│   ┌─────────────────────┬─────────────────────┐            │
│   │                     │                     │            │
│   ↓ A. Database         ↓ B. File Processing │            │
│   │                     │                     │            │
│   • Create ReelAggregate • Save to temp file  │            │
│   • Set all metadata    • Probe duration      │            │
│   • Save to PostgreSQL  • Generate thumbnail  │            │
│   • Get reel.id         │                     │            │
│   │                     ↓ C. Upload to MinIO  │            │
│   │                     • Upload video        │            │
│   │                     • Upload thumbnail    │            │
│   │                     • Get URLs            │            │
│   │                     │                     │            │
│   ←─────────────────────┴─────────────────────┘            │
│   │                                                         │
│   ↓ Step 3: Update ReelAggregate                           │
│   • reel.markAsReady(mediaUrl, thumbUrl, duration)         │
│   • Save to database with URLs and READY status            │
│   │                                                         │
│   ↓ Step 4: Return ReelResponse                            │
│   • Contains all metadata + URLs                           │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ↓ JSON Response
┌─────────────────────────┴───────────────────────────────────┐
│ Response to Content Generator:                              │
│ {                                                            │
│   "id": 1,                                                   │
│   "creatorId": "user-1234",                                  │
│   "title": "Gaming Tutorial 42",                            │
│   "mediaUrl": "http://localhost:9000/media-files/...",      │
│   "thumbnailUrl": "http://localhost:9000/media-files/...",  │
│   "status": "READY",                                         │
│   ...                                                        │
│ }                                                            │
└──────────────────────────────────────────────────────────────┘

DATA IS NOW STORED IN:
✓ PostgreSQL: Reel metadata with URLs
✓ MinIO: Actual video and thumbnail files
```

## 📍 Physical Storage Locations

### Docker Volumes
```bash
# Database data
Volume: postgres-media-data
Location: /var/lib/docker/volumes/social-backend_postgres-media-data/_data

# MinIO data  
Volume: minio-data
Location: /var/lib/docker/volumes/social-backend_minio-data/_data

# Check volumes
docker volume ls | grep social-backend
docker volume inspect social-backend_postgres-media-data
docker volume inspect social-backend_minio-data
```

### Inside Containers
```bash
# PostgreSQL container
/var/lib/postgresql/data/
├── base/
│   └── 16384/  # mediadb
└── pg_wal/

# MinIO container
/data/
├── .minio.sys/
└── media-files/  ← OUR BUCKET
    ├── media/
    └── thumbs/
```

## 🔍 How to Verify Data Storage

### Method 1: Database Query
```bash
# Connect to database
docker exec -it postgres-media psql -U postgres -d mediadb

# View all reels
SELECT id, creator_id, title, status, upload_timestamp 
FROM reels 
ORDER BY id DESC 
LIMIT 10;

# Get full reel details
SELECT * FROM reels WHERE id = 1;

# Check hashtags
SELECT r.id, r.title, h.hashtags 
FROM reels r 
JOIN reel_hashtags h ON r.id = h.reel_id;
```

### Method 2: MinIO Console
```
1. Open: http://localhost:9001
2. Login: minioadmin / minioadmin
3. Navigate to bucket: media-files
4. Browse folders: media/ and thumbs/
5. View/download files
```

### Method 3: API Endpoint
```bash
# List all reels
curl http://localhost:8082/api/media/reels | jq '.'

# Get specific reel
curl http://localhost:8082/api/media/reels/1 | jq '.'

# Filter by creator
curl "http://localhost:8082/api/media/reels?creatorId=user-1234" | jq '.'

# Filter by category
curl "http://localhost:8082/api/media/reels?category=cat-gaming" | jq '.'
```

### Method 4: Direct File Access
```bash
# List MinIO files
docker exec minio ls -R /data/media-files/

# Check specific directories
docker exec minio ls /data/media-files/media/
docker exec minio ls /data/media-files/thumbs/

# Count files
docker exec minio sh -c "find /data/media-files -type f | wc -l"
```

## ✅ Current Status (Nov 11, 2025)

### Infrastructure
- ✅ PostgreSQL running (postgres-media container)
- ✅ Database `mediadb` created
- ✅ Tables created (reels, reel_hashtags, reel_tags, reel_category_boxes)
- ✅ MinIO running (minio container)
- ✅ Bucket `media-files` created
- ✅ Media service healthy and connected

### Content Generator
- ✅ Service configured and compiling
- ✅ Can connect to services directly
- ✅ Authentication working
- ⚠️ Uploads need testing after MinIO bucket creation

## 🎯 To Upload Content Now

```bash
cd content-generator-testing

# Upload 3 test videos
./mvnw spring-boot:run -DskipTests \
  -Dspring-boot.run.arguments="--contentgen.enabled=true \
  --contentgen.count=3 \
  --contentgen.use-gateway=false \
  --contentgen.base-url=http://localhost:8082 \
  --contentgen.path=/api/media/reels \
  --contentgen.auth-service-url=http://localhost:8084"

# Then verify:
curl http://localhost:8082/api/media/reels
docker exec postgres-media psql -U postgres -d mediadb -c "SELECT COUNT(*) FROM reels;"
docker exec minio ls -R /data/media-files/
```

## 📊 Data Retention

### Database (PostgreSQL)
- **Persistent**: Yes (docker volume)
- **Survives**: Container restarts
- **Backup**: Use `pg_dump` 
- **Location**: `postgres-media-data` volume

### Files (MinIO)
- **Persistent**: Yes (docker volume)
- **Survives**: Container restarts
- **Backup**: S3 sync or volume backup
- **Location**: `minio-data` volume

### To Clear All Data
```bash
# Stop services
docker-compose down

# Remove volumes (WARNING: destroys all data)
docker volume rm social-backend_postgres-media-data
docker volume rm social-backend_minio-data

# Restart fresh
docker-compose up -d
```

---

## 📚 Related Documentation

- `DATA_STORAGE_GUIDE.md` - Detailed storage architecture
- `RUNNING_LOCALLY.md` - How to run content generator
- `CONTENT_GENERATOR_STATUS.md` - Overall project status

---

**ANSWER TO YOUR QUESTION:**

Content-generator-testing stores data in media-service using:

1. **PostgreSQL Database** (postgres-media:5432/mediadb)
   - Stores reel metadata, hashtags, tags, categories
   - Tables: reels, reel_hashtags, reel_tags, reel_category_boxes

2. **MinIO S3 Storage** (minio:9000/media-files)
   - Stores actual video files in `/media/{reel_id}/`
   - Stores thumbnail images in `/thumbs/{reel_id}/`

Both locations use Docker volumes for persistence and survive container restarts.

