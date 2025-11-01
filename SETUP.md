# 🚀 Setup Guide - Social Backend

Complete guide to set up and run the social-backend microservices.

## Table of Contents
- [Prerequisites](#prerequisites)
- [Quick Start (Docker)](#quick-start-docker)
- [Manual Setup (Local Development)](#manual-setup-local-development)
- [Verification](#verification)
- [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software

#### All Services
- **JDK 25** (or compatible version)
- **Maven** (or use included Maven Wrapper)
- **Docker Desktop** (for containerized deployment)

#### Media Service
- **PostgreSQL** (version 12+)
- **MinIO** or AWS S3
- **ffmpeg** and **ffprobe** (for video thumbnailing)

#### ML Model Service
- **Python 3.12**
- **PyTorch CPU**
- **FastAPI/uvicorn**

### System Requirements
- **RAM:** Minimum 8GB (16GB recommended)
- **Disk Space:** At least 20GB free
- **CPU:** 4 cores recommended
- **OS:** Windows (with cmd.exe or PowerShell), Linux, or macOS

---

## Quick Start (Docker)

**Recommended for quick testing and demonstration.**

### Step 1: Verify Docker is Running

```cmd
docker --version
docker ps
```

### Step 2: Start All Services

```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend
start-docker.bat
```

This automated script will:
- ✅ Stop any running containers
- ✅ Build all service images (5-10 minutes first time)
- ✅ Start all services with proper networking
- ✅ Initialize PostgreSQL and MinIO
- ✅ Run health checks

**Alternative (manual):**
```cmd
docker compose down
docker compose build
docker compose up -d
```

### Step 3: Wait for Services to Initialize

```cmd
timeout /t 30
```

### Step 4: Verify All Services

```cmd
verify-communication.bat
```

Or manually check:
```cmd
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Media Service
curl http://localhost:8083/actuator/health  # Feed Service
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:5000/health           # ML Model
```

### Step 5: Run End-to-End Test

```cmd
test-e2e-gateway.bat
```

---

## Manual Setup (Local Development)

**For active development and debugging.**

### 1. Setup PostgreSQL

Create database:
```sql
CREATE DATABASE social_media;
CREATE USER social_user WITH PASSWORD 'social_pass';
GRANT ALL PRIVILEGES ON DATABASE social_media TO social_user;
```

### 2. Setup MinIO (or AWS S3)

**Option A: MinIO (Local S3-compatible storage)**
```cmd
docker run -d ^
  -p 9000:9000 -p 9001:9001 ^
  --name minio ^
  -e "MINIO_ROOT_USER=minioadmin" ^
  -e "MINIO_ROOT_PASSWORD=minioadmin" ^
  quay.io/minio/minio server /data --console-address ":9001"
```

Access MinIO Console: http://localhost:9001

Create bucket:
1. Login with credentials (minioadmin/minioadmin)
2. Create bucket named `social-media-videos`

**Option B: AWS S3**
- Configure AWS credentials
- Create S3 bucket
- Update application.properties with AWS settings

### 3. Install ffmpeg

**Windows:**
- Download from https://ffmpeg.org/download.html
- Add to PATH environment variable

**Verify:**
```cmd
ffmpeg -version
ffprobe -version
```

### 4. Setup ML Model Service

```cmd
cd ml-model
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python main.py
```

The ML service will start on http://localhost:5000

### 5. Start Java Microservices

Open separate terminal windows for each service:

**Terminal 1 - API Gateway:**
```cmd
cd api-gateway
mvnw.cmd spring-boot:run
```

**Terminal 2 - Auth Service:**
```cmd
cd auth-service
mvnw.cmd spring-boot:run
```

**Terminal 3 - User Service:**
```cmd
cd user-service
mvnw.cmd spring-boot:run
```

**Terminal 4 - Media Service:**
```cmd
cd media-service
mvnw.cmd spring-boot:run
```

**Terminal 5 - Feed Service:**
```cmd
cd feed-service
mvnw.cmd spring-boot:run
```

---

## Verification

### Service URLs

| Service | URL | Health Check |
|---------|-----|--------------|
| API Gateway | http://localhost:8080 | /actuator/health |
| Auth Service | http://localhost:8084 | /actuator/health |
| User Service | http://localhost:8081 | /actuator/health |
| Media Service | http://localhost:8082 | /actuator/health |
| Feed Service | http://localhost:8083 | /actuator/health |
| ML Model | http://localhost:5000 | /health |
| PostgreSQL | localhost:5432 | - |
| MinIO Console | http://localhost:9001 | - |

### Test Commands

**Generate Test Content:**
```cmd
test-generator-gateway.bat
```

**View Content:**
```cmd
test-viewer-gateway.bat
```

**Full End-to-End Test:**
```cmd
test-e2e-gateway.bat
```

### Manual API Testing

**1. Register User:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"alice\",\"email\":\"alice@test.com\",\"password\":\"Pass123!\"}"
```

**2. Login:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"alice\",\"password\":\"Pass123!\"}"
```

**3. Upload Media:**
```bash
curl -X POST http://localhost:8080/media/reels \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@video.mp4" \
  -F "title=My First Reel" \
  -F "description=Test upload" \
  -F "category=ENTERTAINMENT"
```

**4. Get Feed:**
```bash
curl http://localhost:8080/feed?userId=1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Troubleshooting

### Docker Issues

**Problem:** "Docker daemon is not running"
```cmd
# Start Docker Desktop manually
# Wait for icon in system tray to show "Running"
docker info
```

**Problem:** "Port already in use"
```cmd
# Stop all containers
docker compose down

# Check what's using the port
netstat -ano | findstr :8080

# Kill the process if needed
taskkill /PID <process_id> /F
```

**Problem:** Services won't start / keep restarting
```cmd
# Check logs
docker compose logs -f <service-name>

# Rebuild specific service
docker compose build <service-name>
docker compose up -d <service-name>
```

### Java Service Issues

**Problem:** "Port 8080 already in use"
- Check if another service is running on that port
- Stop the service or change port in application.properties

**Problem:** Maven build fails
```cmd
# Clean and rebuild
mvnw.cmd clean install -DskipTests

# If Maven Wrapper fails, use system Maven
mvn clean install -DskipTests
```

**Problem:** Database connection fails
- Verify PostgreSQL is running
- Check credentials in application.properties
- Ensure database exists

### ML Model Issues

**Problem:** Python dependencies fail
```cmd
# Update pip
python -m pip install --upgrade pip

# Install with specific versions
pip install -r requirements.txt --upgrade
```

**Problem:** PyTorch installation fails
```cmd
# Install CPU version explicitly
pip install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cpu
```

### ffmpeg Issues

**Problem:** "ffmpeg not found"
- Verify ffmpeg is in PATH: `echo %PATH%`
- Restart terminal after adding to PATH
- Try absolute path in configuration

---

## Environment Configuration

### Service Communication Matrix

| From Service | To Service | Purpose | Environment Variable |
|-------------|-----------|---------|---------------------|
| API Gateway | All Services | Routing | Configured in application-docker.yml |
| Feed Service | User Service | Get user preferences | FEED_USER_BASE_URL |
| Feed Service | Media Service | Fetch media content | FEED_MEDIA_BASE_URL |
| Feed Service | ML Model | Rank feed items | FEED_ML_BASE_URL |
| User Service | Feed Service | Notify preference changes | FEED_BASE_URL |
| Media Service | MinIO | Store/retrieve media | S3_ENDPOINT, S3_ACCESS_KEY, S3_SECRET_KEY |

### Docker Environment Variables

All environment variables are configured in `docker-compose.yml`. Key variables:

**Database:**
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

**S3/MinIO:**
- `S3_ENDPOINT`
- `S3_ACCESS_KEY`
- `S3_SECRET_KEY`
- `S3_BUCKET_NAME`

**Service URLs:**
- `FEED_USER_BASE_URL=http://user-service:8081`
- `FEED_MEDIA_BASE_URL=http://media-service:8082`
- `FEED_ML_BASE_URL=http://ml-model:5000`
- `FEED_BASE_URL=http://feed-service:8083`

---

## Next Steps

- ✅ **Testing:** See [TESTING_SERVICES_GATEWAY_GUIDE.md](docs/TESTING_SERVICES_GATEWAY_GUIDE.md)
- 📚 **API Documentation:** Import Postman collections from each service's `postman/` folder
- 🎨 **Frontend:** Check [frontend-docs/](frontend-docs/) for React/FSD integration
- 🔮 **Future Features:** Review [TODO_ROADMAP.md](TODO_ROADMAP.md)
- 🎓 **Demo Prep:** See [MVP_COLLEGE_PROJECT.md](MVP_COLLEGE_PROJECT.md)

---

## Quick Reference

**Start Everything:**
```cmd
start-docker.bat
```

**Stop Everything:**
```cmd
docker compose down
```

**Rebuild Everything:**
```cmd
rebuild-and-start.bat
```

**View Logs:**
```cmd
docker compose logs -f
```

**Test Everything:**
```cmd
test-e2e-gateway.bat
```

