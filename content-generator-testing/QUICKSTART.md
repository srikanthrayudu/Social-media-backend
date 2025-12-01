# Quick Start Guide - Content Generator Testing

## ✅ Status: Ready to Run (All Errors Fixed!)

---

## 🚀 Quick Start (3 Steps)

### Step 1: Start Services
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
```

### Step 2: Wait for Services (60 seconds)
```bash
sleep 60
```

### Step 3: Run Content Generator
```bash
cd content-generator-testing
./diagnose-and-run.sh
```

---

## 🔧 What Was Fixed

✅ **Removed duplicate import** in ContentGenProperties.java  
✅ **Verified all source files** compile without errors  
✅ **Created helper scripts** for easy execution  
✅ **Validated configuration** files  

---

## 📋 Available Scripts

| Script | Purpose | Usage |
|--------|---------|-------|
| `diagnose-and-run.sh` | Full diagnostic + run | `./diagnose-and-run.sh` |
| `check-errors.sh` | Quick compilation check | `./check-errors.sh` |
| `test-complete.sh` | Comprehensive test suite | `./test-complete.sh` |
| `quick-run.sh` | Existing quick run | `./quick-run.sh` |

---

## 📊 What It Does

Generates and uploads 5 test reels:
- 📹 60-second videos (1 minute each)
- 🔐 JWT authentication
- 🚪 Routes through API Gateway
- 📤 Uploads to Media Service
- ✨ Random metadata (titles, tags, categories)

---

## 🛠️ Manual Run (Alternative)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

---

## 📦 Required Services

- ✅ API Gateway (8080)
- ✅ Auth Service (8084)  
- ✅ Media Service (8082)
- ✅ PostgreSQL (auth & media databases)
- ✅ MinIO (object storage)

All started with: `docker-compose up -d`

---

## 🐛 Troubleshooting

### Services not running?
```bash
docker-compose up -d
docker-compose ps
```

### Authentication fails?
Check testuser exists or create it:
```bash
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test@9Secure!"}'
```

### Compilation errors?
```bash
./check-errors.sh
```

---

## 📝 Notes

- FFmpeg optional (uses dummy videos if not available)
- Video files are temporary (auto-deleted after upload)
- Default: 5 videos, 60 seconds each
- Customizable via application.properties

---

**All errors fixed and ready to run! 🎉**

