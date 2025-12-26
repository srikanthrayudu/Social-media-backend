# ✅ MinIO Configuration Complete

## 📝 Summary

MinIO has been configured in your application properties with credentials:
- **Access Key:** `minioadmin`
- **Secret Key:** `minioadmin`
- **Endpoint:** `http://localhost:9000`
- **Console:** `http://localhost:9001`

---

## 🔧 Media Service Configuration

**File:** `media-service/src/main/resources/application.properties`

```properties
# Storage Configuration - MinIO (S3-compatible)
media.s3.simulate=false                          # Use real MinIO (not simulation)
media.s3.endpoint=http://localhost:9000          # MinIO server endpoint
media.s3.access-key=minioadmin                   # MinIO access key
media.s3.secret-key=minioadmin                   # MinIO secret key
media.s3.bucket-name=reels                       # Bucket for video reels
media.s3.posts-bucket-name=posts                 # Bucket for image posts
media.s3.region=us-east-1                        # S3 region (required)
media.cdn.base-url=http://localhost:9000         # CDN base URL
```

**Status:** ✅ Configured correctly with minioadmin/minioadmin

---

## 🪣 Required Buckets

The media service uses 2 buckets in MinIO:

1. **reels** - Video content storage (reels/short videos and their thumbnails)
2. **posts** - Image post storage (public read enabled)

---

## 🚀 Setup Instructions

### Option 1: Verify Existing MinIO Installation

If MinIO is already running:

```bash
# Make script executable
chmod +x verify-minio.sh

# Run verification and setup
./verify-minio.sh
```

This will:
- ✅ Check if MinIO is running
- ✅ Configure MinIO client (mc)
- ✅ Create required buckets
- ✅ Set public read policies where needed
- ✅ Display configuration summary

### Option 2: Install and Setup MinIO (if not installed)

```bash
# Make script executable
chmod +x setup-minio.sh

# Run installation and setup
./setup-minio.sh
```

This will:
- ✅ Download and install MinIO server
- ✅ Download and install MinIO client (mc)
- ✅ Create systemd service
- ✅ Start MinIO service
- ✅ Create required buckets
- ✅ Configure policies

---

## 🧪 Testing MinIO Connection

### Check if MinIO is Running

```bash
# Check service status
systemctl status minio

# Or check health endpoint
curl http://localhost:9000/minio/health/live
```

### Access MinIO Console

Open in browser: http://localhost:9001

Login with:
- Username: `minioadmin`
- Password: `minioadmin`

### Test with MinIO Client

```bash
# Configure alias
mc alias set local http://localhost:9000 minioadmin minioadmin

# List buckets
mc ls local/

# Upload a test file
echo "test" > test.txt
mc cp test.txt local/media-uploads/
mc ls local/media-uploads/
```

---

## 🔍 Verification Checklist

- [ ] MinIO server is running on port 9000
- [ ] MinIO console is accessible on port 9001
- [ ] MinIO client (mc) is installed
- [ ] Connection credentials are minioadmin/minioadmin
- [ ] Required buckets are created
- [ ] Public read policies set for user-avatars and thumbnails
- [ ] Application properties configured correctly

Run the verification script to check all items:
```bash
./verify-minio.sh
```

---

## 📊 Service Integration

### Media Service

The Media Service uses MinIO for:
- **Reels (videos)** → `reels` bucket (stores video files and thumbnails)
- **Posts (images)** → `posts` bucket (stores image files, public readable)

### Bucket Usage Details

**reels bucket:**
- Stores uploaded video files (`media/{reelId}/...`)
- Stores generated thumbnails (`thumbs/{reelId}/...`)
- Used by ReelApplicationService for reel uploads

**posts bucket:**
- Stores uploaded images (`posts/{postId}/image-{n}`)
- Public read access enabled for direct browser viewing
- Used by PostApplicationService for post uploads

---

You can override MinIO configuration with environment variables:

```bash
export MEDIA_S3_SIMULATE=false
export MEDIA_S3_ENDPOINT=http://localhost:9000
export MEDIA_S3_ACCESS_KEY=minioadmin
export MEDIA_S3_SECRET_KEY=minioadmin
export MEDIA_S3_BUCKET_NAME=reels
export MEDIA_S3_POSTS_BUCKET_NAME=posts
```

---

## 🔧 MinIO Service Management

### Start/Stop MinIO

```bash
# Start
sudo systemctl start minio

# Stop
sudo systemctl stop minio

# Restart
sudo systemctl restart minio

# Status
sudo systemctl status minio

# Enable on boot
sudo systemctl enable minio
```

### View Logs

```bash
# Follow logs
sudo journalctl -u minio -f

# Last 50 lines
sudo journalctl -u minio -n 50
```

---

## 🎯 Quick Start

After MinIO is running:

```bash
# 1. Verify MinIO and create buckets
./verify-minio.sh

# 2. Build media service
cd media-service
mvn clean install -DskipTests

# 3. Run media service
mvn spring-boot:run

# 4. Test upload endpoint
curl -X POST http://localhost:8082/api/media/upload \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@test-video.mp4"
```

---

## ✅ What's Configured

1. ✅ **media-service/src/main/resources/application.properties**
   - MinIO endpoint: http://localhost:9000
   - Access credentials: minioadmin/minioadmin
   - Buckets: media-uploads, videos
   - Simulation mode: disabled (uses real MinIO)

2. ✅ **Setup Scripts Created**
   - `setup-minio.sh` - Full installation and setup
   - `verify-minio.sh` - Verification and bucket creation

3. ✅ **Documentation Updated**
   - `APPLICATION_PROPERTIES_VERIFIED.md` - Complete configuration
   - `CONNECTIONS_READY.txt` - Quick reference
   - `verify-connections.sh` - Infrastructure verification

---

## 🎉 You're Ready!

MinIO is now configured with **minioadmin/minioadmin** credentials.

**Next Steps:**
1. Run `./verify-minio.sh` to setup buckets
2. Start your services: `./run-all-native.sh`
3. Access MinIO Console: http://localhost:9001

**Access Details:**
- Server: http://localhost:9000
- Console: http://localhost:9001  
- Credentials: minioadmin / minioadmin

