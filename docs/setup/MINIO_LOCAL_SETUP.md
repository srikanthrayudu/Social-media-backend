# 🗄️ MinIO Local Setup for Media Service

This guide explains how to connect the Media Service to MinIO locally for development.

## 📋 Overview

The Media Service uses MinIO (S3-compatible object storage) to store uploaded videos, images, and thumbnails. This guide shows you how to:
- ✅ Start MinIO locally
- ✅ Configure the Media Service to connect to MinIO
- ✅ Create required buckets
- ✅ Test the connection

## 🏗️ Architecture

```
┌─────────────────┐
│  Media Service  │
│   Port: 8082    │
└────────┬────────┘
         │
         │ S3 API
         │
         ▼
┌─────────────────┐
│     MinIO       │
│   Port: 9000    │  (API)
│   Port: 9001    │  (Console)
└─────────────────┘
         │
         ▼
┌─────────────────┐
│  Object Storage │
│   - reels/      │
│   - posts/      │
│   - media-files/│
│   - post-files/ │
└─────────────────┘
```

## 🚀 Quick Start (One Command)

### Step 1: Setup MinIO
```bash
./setup-minio-local.sh
```

This will:
- ✅ Start MinIO container
- ✅ Create required buckets (reels, posts, media-files, post-files)
- ✅ Display connection information

### Step 2: Start Media Service
```bash
./start-media-service-local.sh
```

This will:
- ✅ Check MinIO is running
- ✅ Set environment variables
- ✅ Start Media Service on port 8082

## 📝 Manual Setup

### 1. Start MinIO Container

Using Docker:
```bash
docker-compose up -d minio
```

Using Podman:
```bash
podman-compose up -d minio
```

### 2. Verify MinIO is Running

```bash
curl http://localhost:9000/minio/health/live
```

Expected response: Empty response with HTTP 200

### 3. Access MinIO Console

Open your browser:
```
http://localhost:9001
```

Login credentials:
- **Username**: minioadmin
- **Password**: minioadmin

### 4. Create Buckets (Optional - Auto-created by Media Service)

Using MinIO Console:
1. Login to http://localhost:9001
2. Click "Buckets" → "Create Bucket"
3. Create buckets: `reels`, `posts`, `media-files`, `post-files`

Using MinIO Client (mc):
```bash
# Install mc (MinIO Client)
wget https://dl.min.io/client/mc/release/linux-amd64/mc
chmod +x mc
sudo mv mc /usr/local/bin/

# Configure
mc alias set local http://localhost:9000 minioadmin minioadmin

# Create buckets
mc mb local/reels
mc mb local/posts
mc mb local/media-files
mc mb local/post-files

# Set public read policy (development only)
mc anonymous set download local/reels
mc anonymous set download local/posts
```

### 5. Configure Media Service

Set environment variables before starting:

```bash
export MEDIA_S3_SIMULATE=false
export MEDIA_S3_ENDPOINT=http://localhost:9000
export MEDIA_S3_ACCESS_KEY=minioadmin
export MEDIA_S3_SECRET_KEY=minioadmin
export MEDIA_S3_BUCKET_NAME=reels
export MEDIA_S3_POSTS_BUCKET_NAME=posts
export MEDIA_S3_REGION=us-east-1
```

### 6. Start Media Service

```bash
cd media-service
mvn spring-boot:run
```

## 🔧 Configuration Details

### MinIO Configuration

| Property | Value | Description |
|----------|-------|-------------|
| Endpoint | http://localhost:9000 | MinIO API endpoint |
| Console | http://localhost:9001 | MinIO web console |
| Access Key | minioadmin | Default access key |
| Secret Key | minioadmin | Default secret key |
| Region | us-east-1 | S3 region (can be any value) |

### Media Service Configuration

The service uses these properties (from `application.properties`):

```properties
# Storage Configuration - MinIO
media.s3.simulate=false                                # Use real MinIO
media.s3.endpoint=http://localhost:9000                # MinIO endpoint
media.s3.access-key=minioadmin                         # Access key
media.s3.secret-key=minioadmin                         # Secret key
media.s3.bucket-name=reels                             # Video bucket
media.s3.posts-bucket-name=posts                       # Posts bucket
media.s3.region=us-east-1                              # S3 region
```

### Buckets Used

| Bucket | Purpose |
|--------|---------|
| `reels` | Video files (reels/shorts) |
| `posts` | Post images and media |
| `media-files` | General media files |
| `post-files` | Post-related files |

## 🧪 Testing the Connection

### 1. Check MinIO Health

```bash
curl http://localhost:9000/minio/health/live
```

### 2. Check Media Service Health

```bash
curl http://localhost:8082/actuator/health
```

### 3. Upload a Test File

```bash
# Get JWT token first (from auth-service)
TOKEN="your-jwt-token"

# Upload a video
curl -X POST http://localhost:8082/media/reels \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test-video.mp4" \
  -F "title=Test Video" \
  -F "description=Testing MinIO upload" \
  -F "category=TECH"
```

### 4. Verify Upload in MinIO Console

1. Open http://localhost:9001
2. Login with minioadmin / minioadmin
3. Navigate to "Buckets" → "reels"
4. You should see your uploaded file

### 5. Check Media Service Logs

Look for these log messages:
```
✓ MinIO connection successful
✓ Bucket 'reels' exists or created
✓ File uploaded successfully to MinIO
```

## 🐛 Troubleshooting

### Issue: "MinIO not running"

**Solution**: Start MinIO
```bash
docker-compose up -d minio
# or
podman-compose up -d minio
```

### Issue: "Connection refused to localhost:9000"

**Solution**: Check if MinIO is actually running
```bash
docker ps | grep minio
# or
podman ps | grep minio
```

### Issue: "Bucket does not exist"

**Solution**: Buckets are auto-created by the media service, but you can create them manually:
```bash
mc mb local/reels
mc mb local/posts
```

### Issue: "Access Denied"

**Solution**: Verify credentials
```bash
# Check environment variables
echo $MEDIA_S3_ACCESS_KEY
echo $MEDIA_S3_SECRET_KEY

# Should be: minioadmin / minioadmin
```

### Issue: "Simulated storage being used"

**Solution**: Make sure `MEDIA_S3_SIMULATE=false`
```bash
export MEDIA_S3_SIMULATE=false
```

Check logs for:
```
Storage mode: REAL (MinIO)
```

### Issue: "MinIO returns 404"

**Solution**: Check endpoint URL
```bash
# Should be http://localhost:9000 (no trailing slash)
export MEDIA_S3_ENDPOINT=http://localhost:9000
```

## 📊 Monitoring

### MinIO Console

Access: http://localhost:9001

Features:
- 📊 Storage usage
- 📁 Browse buckets and files
- 👥 User management
- 🔒 Access policies
- 📈 Monitoring metrics

### Media Service Metrics

```bash
# Health check
curl http://localhost:8082/actuator/health

# Metrics
curl http://localhost:8082/actuator/metrics

# Storage info
curl http://localhost:8082/actuator/info
```

## 🔐 Security Notes

### Development (Current)
- ✅ Simple credentials (minioadmin/minioadmin)
- ✅ Public read access on buckets
- ✅ No SSL/TLS
- ⚠️ **NOT for production**

### Production Recommendations
- 🔒 Change default credentials
- 🔒 Use strong access keys
- 🔒 Enable TLS/SSL
- 🔒 Set proper bucket policies
- 🔒 Use IAM roles
- 🔒 Enable versioning
- 🔒 Set up lifecycle policies

## 📚 MinIO vs AWS S3

MinIO is S3-compatible, meaning it supports the AWS S3 API:

| Feature | AWS S3 | MinIO |
|---------|--------|-------|
| API | AWS S3 API | S3-compatible API |
| Local Development | ❌ No | ✅ Yes |
| Cost | $$ | Free (self-hosted) |
| Setup | Cloud account needed | Docker/Podman |
| Performance | Cloud latency | Local (fast) |
| Production | ✅ Recommended | ✅ Supported |

## 🎯 Best Practices

### Development
```bash
# Use the helper scripts
./setup-minio-local.sh
./start-media-service-local.sh
```

### Testing
```bash
# Clear all data and restart
docker-compose down -v minio
docker-compose up -d minio
```

### Production
- Use environment-specific credentials
- Enable versioning for backups
- Set up lifecycle policies
- Configure CDN (CloudFront, etc.)
- Enable encryption at rest

## 📁 File Organization

MinIO stores files in this structure:

```
reels/
├── user-123/
│   ├── video-456.mp4
│   └── thumbnail-456.jpg
└── user-789/
    └── video-012.mp4

posts/
├── user-123/
│   └── post-image-345.jpg
└── ...
```

## 🚀 Quick Commands Reference

```bash
# Setup MinIO
./setup-minio-local.sh

# Start Media Service with MinIO
./start-media-service-local.sh

# Check MinIO status
curl http://localhost:9000/minio/health/live

# Open MinIO Console
open http://localhost:9001

# Check media service
curl http://localhost:8082/actuator/health

# View logs
docker-compose logs -f minio
# or
podman-compose logs -f minio

# Restart MinIO
docker-compose restart minio
# or
podman-compose restart minio

# Stop MinIO
docker-compose stop minio
# or
podman-compose stop minio
```

## ✅ Success Indicators

When everything is working correctly, you should see:

### Media Service Logs
```
✓ Initializing MinIO client
✓ MinIO endpoint: http://localhost:9000
✓ Bucket 'reels' is ready
✓ Bucket 'posts' is ready
✓ Storage service initialized successfully
```

### Upload Response
```json
{
  "id": "123",
  "title": "Test Video",
  "url": "http://localhost:9000/reels/user-456/video-123.mp4",
  "thumbnailUrl": "http://localhost:9000/reels/user-456/thumbnail-123.jpg",
  "status": "UPLOADED"
}
```

### MinIO Console
- Buckets created and visible
- Files appear after upload
- Storage metrics updating

---

## 🎉 Summary

Your media service is now connected to MinIO locally! 

**To start everything**:
```bash
./setup-minio-local.sh && ./start-media-service-local.sh
```

**Access points**:
- Media Service: http://localhost:8082
- MinIO Console: http://localhost:9001 (minioadmin/minioadmin)
- Health Check: http://localhost:8082/actuator/health

**Need help?** Check the troubleshooting section or logs.

