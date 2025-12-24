# 🎯 MinIO + Media Service - Quick Reference Card

## ⚡ Quick Start (2 Commands)

```bash
./setup-minio-local.sh              # Setup MinIO
./start-media-service-local.sh      # Start media service
```

## 🌐 Access URLs

| Service | URL | Credentials |
|---------|-----|-------------|
| MinIO Console | http://localhost:9001 | minioadmin / minioadmin |
| MinIO API | http://localhost:9000 | - |
| Media Service | http://localhost:8082 | JWT required |
| Health Check | http://localhost:8082/actuator/health | - |

## 🧪 Test Commands

```bash
# Test MinIO
curl http://localhost:9000/minio/health/live

# Test Media Service
curl http://localhost:8082/actuator/health

# Run all tests
./test-minio-connection.sh
```

## 🔧 Environment Variables

```bash
export MEDIA_S3_SIMULATE=false
export MEDIA_S3_ENDPOINT=http://localhost:9000
export MEDIA_S3_ACCESS_KEY=minioadmin
export MEDIA_S3_SECRET_KEY=minioadmin
export MEDIA_S3_BUCKET_NAME=reels
export MEDIA_S3_POSTS_BUCKET_NAME=posts
```

## 📁 Buckets

- `reels` - Video files
- `posts` - Post media
- `media-files` - General media
- `post-files` - Post files

## 🐛 Troubleshooting

```bash
# Start MinIO
docker-compose up -d minio

# Start PostgreSQL
docker-compose up -d postgres-media

# Restart media service
cd media-service && mvn spring-boot:run

# View logs
docker-compose logs -f minio
```

## 📚 Documentation

- [MINIO_LOCAL_SETUP.md](MINIO_LOCAL_SETUP.md) - Complete guide
- [MINIO_SETUP_COMPLETE.md](MINIO_SETUP_COMPLETE.md) - Summary
- [HOW_TO_RUN_SERVICES.md](HOW_TO_RUN_SERVICES.md) - All services

---

**Need help?** Run: `./test-minio-connection.sh`

