# ✅ MinIO + Media Service Local Setup - Complete

## 📋 What Was Created

Your media service is now ready to connect to MinIO locally! Here's what was set up:

### 1. Setup Script ✨
**File**: `setup-minio-local.sh`

One-click script that:
- ✅ Starts MinIO container (Docker/Podman)
- ✅ Creates required buckets (reels, posts, media-files, post-files)
- ✅ Verifies connection
- ✅ Displays configuration

**Usage**:
```bash
./setup-minio-local.sh
```

### 2. Media Service Startup Script 🚀
**File**: `start-media-service-local.sh`

Automated startup that:
- ✅ Checks MinIO is running
- ✅ Checks PostgreSQL is running
- ✅ Sets environment variables
- ✅ Starts Media Service with proper configuration

**Usage**:
```bash
./start-media-service-local.sh
```

### 3. Connection Test Script 🧪
**File**: `test-minio-connection.sh`

Diagnostic tool that verifies:
- ✅ MinIO API endpoint
- ✅ MinIO Console accessibility
- ✅ Bucket existence
- ✅ Media Service status
- ✅ Environment configuration

**Usage**:
```bash
./test-minio-connection.sh
```

### 4. Comprehensive Documentation 📚
**File**: `MINIO_LOCAL_SETUP.md`

Complete guide covering:
- ✅ Architecture overview
- ✅ Quick start (one command)
- ✅ Manual setup instructions
- ✅ Configuration details
- ✅ Testing procedures
- ✅ Troubleshooting guide
- ✅ Best practices

## 🎯 How to Use

### Quick Start (Recommended)

```bash
# Step 1: Setup MinIO
./setup-minio-local.sh

# Step 2: Start Media Service
./start-media-service-local.sh
```

That's it! 🎉

### Verify Everything Works

```bash
./test-minio-connection.sh
```

## 🏗️ Architecture

```
┌──────────────────┐
│  Media Service   │
│  Port: 8082      │
│                  │
│  - Upload API    │
│  - Storage mgmt  │
│  - Thumbnails    │
└────────┬─────────┘
         │
         │ S3 API (AWS SDK)
         │
         ▼
┌──────────────────┐
│     MinIO        │
│  Port: 9000      │  ← S3-compatible API
│  Port: 9001      │  ← Web Console
│                  │
│  Credentials:    │
│  minioadmin/     │
│  minioadmin      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  Object Storage  │
│                  │
│  📁 reels/       │  ← Video files
│  📁 posts/       │  ← Post media
│  📁 media-files/ │  ← General media
│  📁 post-files/  │  ← Post files
└──────────────────┘
```

## 🔧 Configuration

### MinIO Settings

| Property | Value | Description |
|----------|-------|-------------|
| **Endpoint** | http://localhost:9000 | S3 API endpoint |
| **Console** | http://localhost:9001 | Web console |
| **Access Key** | minioadmin | Default credentials |
| **Secret Key** | minioadmin | Default credentials |
| **Region** | us-east-1 | S3 region |

### Environment Variables

The startup script automatically sets these:

```bash
MEDIA_S3_SIMULATE=false                    # Use real MinIO
MEDIA_S3_ENDPOINT=http://localhost:9000    # MinIO endpoint
MEDIA_S3_ACCESS_KEY=minioadmin             # Access key
MEDIA_S3_SECRET_KEY=minioadmin             # Secret key
MEDIA_S3_BUCKET_NAME=reels                 # Video bucket
MEDIA_S3_POSTS_BUCKET_NAME=posts           # Posts bucket
MEDIA_S3_REGION=us-east-1                  # S3 region
```

## 📊 Access Points

After running the setup:

| Service | URL | Credentials |
|---------|-----|-------------|
| **MinIO Console** | http://localhost:9001 | minioadmin / minioadmin |
| **MinIO API** | http://localhost:9000 | (S3 API) |
| **Media Service** | http://localhost:8082 | (Requires JWT) |
| **Health Check** | http://localhost:8082/actuator/health | - |
| **Swagger UI** | http://localhost:8082/swagger-ui.html | (Requires JWT) |

## 🧪 Testing

### 1. Test MinIO Health
```bash
curl http://localhost:9000/minio/health/live
```

### 2. Test Media Service Health
```bash
curl http://localhost:8082/actuator/health
```

### 3. Open MinIO Console
```bash
# Linux
xdg-open http://localhost:9001

# Or just open in browser:
# http://localhost:9001
# Login: minioadmin / minioadmin
```

### 4. Upload a Test File

First, get a JWT token from auth-service:
```bash
# Register/Login
TOKEN=$(curl -s -X POST http://localhost:8084/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo_user","password":"demo123"}' \
  | jq -r '.token')

# Upload video
curl -X POST http://localhost:8082/media/reels \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test-video.mp4" \
  -F "title=Test Video" \
  -F "description=Testing MinIO" \
  -F "category=TECH"
```

### 5. View Uploaded Files

1. Open http://localhost:9001
2. Login with minioadmin / minioadmin
3. Click "Buckets" → "reels"
4. See your uploaded files!

## 🐛 Troubleshooting

### MinIO Not Starting

```bash
# Check if MinIO container is running
docker ps | grep minio
# or
podman ps | grep minio

# If not running, start it
docker-compose up -d minio
# or
podman-compose up -d minio
```

### Media Service Can't Connect

```bash
# Check environment variables
env | grep MEDIA_S3

# Should show:
# MEDIA_S3_ENDPOINT=http://localhost:9000
# MEDIA_S3_ACCESS_KEY=minioadmin
# etc.

# If not set, run the startup script
./start-media-service-local.sh
```

### Buckets Don't Exist

```bash
# Buckets are auto-created by the media service
# But you can create them manually:

# Using mc (MinIO Client)
mc alias set local http://localhost:9000 minioadmin minioadmin
mc mb local/reels
mc mb local/posts
mc mb local/media-files
mc mb local/post-files
```

### Port Already in Use

```bash
# If port 9000 or 9001 is already in use
# Stop the conflicting service or change MinIO ports in docker-compose.yml
```

## 📝 Files Created

```
social-media-backend/
├── setup-minio-local.sh           # MinIO setup script
├── start-media-service-local.sh   # Media service startup
├── test-minio-connection.sh       # Connection test
├── MINIO_LOCAL_SETUP.md          # Complete guide
└── README.md                      # Updated with MinIO info
```

## 🎯 Quick Commands Reference

```bash
# Setup MinIO
./setup-minio-local.sh

# Start Media Service
./start-media-service-local.sh

# Test Connection
./test-minio-connection.sh

# Check MinIO status
curl http://localhost:9000/minio/health/live

# Open MinIO Console
open http://localhost:9001

# Check media service
curl http://localhost:8082/actuator/health

# View MinIO logs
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

# Clear MinIO data and restart
docker-compose down -v minio
docker-compose up -d minio
```

## ✅ Success Indicators

When everything is working, you'll see:

### MinIO Setup Output
```
✓ MinIO is running
✓ Bucket 'reels' created
✓ Bucket 'posts' created
✓ MinIO Setup Complete!
```

### Media Service Startup
```
✓ MinIO is running
✓ PostgreSQL is running
✓ Environment variables set
Starting Media Service...
```

### Media Service Logs
```
Initializing MinIO client
MinIO endpoint: http://localhost:9000
Bucket 'reels' exists or created
Bucket 'posts' exists or created
Storage service initialized successfully
```

### Connection Test
```
✓ MinIO API is accessible
✓ MinIO Console is accessible
✓ All buckets exist
✓ Media Service is running
✓ MinIO is ready for use!
```

## 🔍 Understanding the Setup

### Why MinIO?

| Feature | Local Files | MinIO |
|---------|------------|-------|
| Scalability | Limited | Unlimited |
| S3 Compatible | ❌ | ✅ |
| Production Ready | ❌ | ✅ |
| CDN Integration | ❌ | ✅ |
| Cost | Free | Free (self-hosted) |
| Development | ✅ | ✅ |

### Storage Flow

```
1. User uploads video
         ↓
2. Media Service receives file
         ↓
3. Media Service validates file
         ↓
4. Media Service uploads to MinIO
         ↓
5. MinIO stores in 'reels' bucket
         ↓
6. Media Service returns URL
         ↓
7. URL: http://localhost:9000/reels/user-123/video-456.mp4
```

## 📚 Additional Resources

- **[MINIO_LOCAL_SETUP.md](MINIO_LOCAL_SETUP.md)** - Complete setup guide
- **[HOW_TO_RUN_SERVICES.md](HOW_TO_RUN_SERVICES.md)** - All service types
- **[Media Service README](media-service/README.md)** - Media service docs
- **[MinIO Documentation](https://min.io/docs)** - Official MinIO docs

## 🎉 Summary

Your media service is now fully configured to use MinIO locally!

**To start everything**:
```bash
./setup-minio-local.sh
./start-media-service-local.sh
```

**Access points**:
- MinIO Console: http://localhost:9001 (minioadmin/minioadmin)
- Media Service: http://localhost:8082
- Health Check: http://localhost:8082/actuator/health

**Test connection**:
```bash
./test-minio-connection.sh
```

🎯 **You're all set!** Upload videos and they'll be stored in MinIO.

---

**Need help?** Check [MINIO_LOCAL_SETUP.md](MINIO_LOCAL_SETUP.md) for detailed troubleshooting.

