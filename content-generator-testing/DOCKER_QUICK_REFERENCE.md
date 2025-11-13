# Content Generator Testing - Docker Quick Reference

## 🚀 Quick Commands

### Build Image
```bash
cd content-generator-testing
./build-docker.sh
```

### Run (5 videos, 60 seconds each)
```bash
./run-docker.sh 5 60
```

### Run (10 videos, 30 seconds each)
```bash
./run-docker.sh 10 30
```

## 📋 Manual Commands

### Build
```bash
docker build -t content-generator-testing:latest .
```

### Run
```bash
docker run -d --name content-generator \
  --network social-backend_default \
  -e CONTENTGEN_COUNT=5 \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=60 \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  content-generator-testing:latest
```

### View Logs
```bash
docker logs -f content-generator
```

### Stop & Remove
```bash
docker stop content-generator && docker rm content-generator
```

## 🔧 Key Environment Variables

| Variable | Default | Example |
|----------|---------|---------|
| `CONTENTGEN_COUNT` | 5 | 10 |
| `CONTENTGEN_VIDEO_DURATION_SECONDS` | 60 | 30, 120 |
| `CONTENTGEN_GATEWAY_BASE_URL` | localhost:8080 | http://api-gateway:8080 |

## ✅ Status

- **FFmpeg**: ✅ Included (v7.6.1.1)
- **Video Generation**: ✅ 1920x1080 @ 30 FPS
- **docker-compose**: ✅ NOT included (by design)

## 📚 Documentation

- [DOCKER_README.md](DOCKER_README.md) - Complete guide
- [VIDEO_GENERATION.md](VIDEO_GENERATION.md) - Video details
- [QUICK_START_VIDEO.md](QUICK_START_VIDEO.md) - Quick start

