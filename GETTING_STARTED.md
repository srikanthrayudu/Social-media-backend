# Getting Started Guide

Quick guide to get the social media backend running on your machine.

---

## Prerequisites

### Required Software
- ☕ **Java 25 JDK** - [Download](https://jdk.java.net/25/)
- 🐍 **Python 3.12** - [Download](https://www.python.org/downloads/)
- 🐘 **PostgreSQL 16** - [Download](https://www.postgresql.org/download/)
- 📦 **MinIO** - [Download](https://min.io/download) or use Docker
- 🎬 **FFmpeg** - [Download](https://ffmpeg.org/download.html)
- 🐳 **Docker** (Optional) - [Download](https://www.docker.com/get-started)

### Verify Installations
```bash
java -version          # Should show Java 25
python --version       # Should show Python 3.12
psql --version         # Should show PostgreSQL 16
ffmpeg -version        # Should show FFmpeg version
docker --version       # Should show Docker version
```

---

## Quick Start with Docker (Recommended)

### 1. Start Services
```bash
cd social-backend
docker-compose up -d
```

### 2. Verify Services
```bash
# Check all services are running
docker-compose ps

# Check Eureka dashboard
# Open: http://localhost:8761
```

### 3. Test the System
```bash
# Health check
curl http://localhost:8080/actuator/health

# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!"}'
```

---

## Manual Setup

### 1. Database Setup

```bash
# Start PostgreSQL
sudo systemctl start postgresql  # Linux
# or
brew services start postgresql   # macOS

# Create database
psql -U postgres
CREATE DATABASE socialdb;
\q
```

### 2. MinIO Setup

```bash
# Using Docker (easiest)
docker run -d \
  -p 9000:9000 \
  -p 9001:9001 \
  --name minio \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  minio/minio server /data --console-address ":9001"

# Create bucket
# Open http://localhost:9001
# Login: minioadmin / minioadmin
# Create bucket named "reels"
```

### 3. Start Services

**Terminal 1: Eureka Server**
```bash
cd eureka-server
./mvnw spring-boot:run
# Wait for: "Eureka Server started"
# Dashboard: http://localhost:8761
```

**Terminal 2: API Gateway**
```bash
cd api-gateway
./mvnw spring-boot:run
# Wait for: "Registered with Eureka"
```

**Terminal 3: Auth Service**
```bash
cd auth-service
./mvnw spring-boot:run
```

**Terminal 4: User Service**
```bash
cd user-service
./mvnw spring-boot:run
```

**Terminal 5: Media Service**
```bash
cd media-service
export DATABASE_URL=jdbc:postgresql://localhost:5432/socialdb
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
export S3_ENDPOINT=http://localhost:9000
./mvnw spring-boot:run
```

**Terminal 6: Feed Service**
```bash
cd feed-service
./mvnw spring-boot:run
```

**Terminal 7: ML Model Service**
```bash
cd ml-model
python -m venv .venv
source .venv/bin/activate  # Windows: .venv\Scripts\activate
pip install -r requirements.txt
python main.py
```

**Terminal 8: Messaging Service**
```bash
cd messaging-service
./mvnw spring-boot:run
```

### 4. Verify All Services

Check Eureka Dashboard: http://localhost:8761

You should see all services registered.

---

## Configuration

### application.properties

Each service has configuration in `src/main/resources/application.properties`.

**Common settings:**
```properties
# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/socialdb
spring.datasource.username=postgres
spring.datasource.password=postgres

# JWT
jwt.secret=change-this-in-production
jwt.expiration=86400000
```

### Environment Variables

Set these for production:
```bash
export DATABASE_URL=jdbc:postgresql://prod-db:5432/socialdb
export DATABASE_USERNAME=your_username
export DATABASE_PASSWORD=your_password
export S3_ENDPOINT=https://s3.amazonaws.com
export S3_ACCESS_KEY=your_access_key
export S3_SECRET_KEY=your_secret_key
export JWT_SECRET=your-production-secret
```

---

## Testing

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePass123!"
  }'
```

Save the JWT token from the response.

### 3. Upload a Video
```bash
curl -X POST http://localhost:8080/api/media/reels \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@/path/to/video.mp4" \
  -F "title=My First Reel" \
  -F "description=Testing video upload"
```

### 4. Get Feed
```bash
curl http://localhost:8080/api/feed \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Troubleshooting

### Service won't start
```bash
# Check if port is in use
netstat -ano | findstr :8080   # Windows
lsof -i :8080                  # macOS/Linux

# Kill process if needed
taskkill /PID <PID> /F         # Windows
kill -9 <PID>                  # macOS/Linux
```

### Database connection failed
```bash
# Check PostgreSQL is running
pg_isready

# Check credentials
psql -U postgres -d socialdb
```

### FFmpeg not found
```bash
# Windows: Add to PATH or install via chocolatey
choco install ffmpeg

# macOS
brew install ffmpeg

# Linux
sudo apt-get install ffmpeg
```

### Eureka shows service as DOWN
- Wait 30 seconds for heartbeat
- Check service logs for errors
- Verify eureka.client.service-url in application.properties

---

## Default Credentials

See **[docs/CREDENTIALS.md](docs/CREDENTIALS.md)** for all default credentials.

**Development:**
- PostgreSQL: `postgres / postgres`
- MinIO: `minioadmin / minioadmin`
- MongoDB: `admin / admin`

⚠️ **Change these in production!**

---

## Next Steps

1. ✅ Verify all services are running
2. ✅ Test API endpoints with Postman
3. ✅ Review service-specific READMEs
4. ✅ Check **[TODO_ROADMAP.md](TODO_ROADMAP.md)** for features to build

---

## Need Help?

- 📖 Check service READMEs in each service directory
- 🔮 Review [TODO_ROADMAP.md](TODO_ROADMAP.md) for feature plans
- 📧 Open an issue on GitHub

