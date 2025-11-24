# 🚀 QUICK START - Local Build with Docker Hub Only for Databases

## Overview

This setup uses:
- ✅ **Docker Hub** - ONLY for databases (PostgreSQL, MongoDB, Redis, MinIO)
- ✅ **Local JDK** - For all Java services (/opt/jdk-25)
- ✅ **Local Python** - For ML model (Python 3.12)

**No base image downloads** for application services! 🎉

---

## Step 1: Build All Services Locally

```bash
cd /home/srikanth/startup/social-backend

# This will:
# - Install Maven if needed
# - Build all Java services with local JDK
# - Install Python dependencies
./build-local.sh
```

**Expected output:**
```
✅ Successful: 8
JAR files created in: */target/*.jar
```

---

## Step 2: Start Everything

```bash
# Start all services (databases + applications)
docker compose -f docker-compose.local.yml up -d
```

**What happens:**
- Pulls from Docker Hub: `postgres:16-alpine`, `redis:7-alpine`, `mongo:7-jammy`, `minio/minio:latest`
- Uses local builds: All 8 application services (no Docker Hub downloads!)

---

## Step 3: Verify

```bash
# Check all services are running
docker compose -f docker-compose.local.yml ps

# Check service health
curl http://localhost:8761/actuator/health  # Eureka
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth
curl http://localhost:8081/actuator/health  # User
curl http://localhost:8082/actuator/health  # Media
curl http://localhost:8083/actuator/health  # Feed
curl http://localhost:8087/actuator/health  # Messaging
curl http://localhost:5000/health           # ML Model
```

---

## Alternative: Start Only Databases

If you want to run application services outside Docker:

```bash
# Start only databases
docker compose -f docker-compose.local.yml up -d \
  postgres-auth postgres-user postgres-media \
  mongodb redis minio

# Run services locally (in separate terminals)
cd eureka-server && java -jar target/*.jar &
cd api-gateway && java -jar target/*.jar &
cd auth-service && java -jar target/*.jar &
cd user-service && java -jar target/*.jar &
cd media-service && java -jar target/*.jar &
cd feed-service && java -jar target/*.jar &
cd messaging-service && java -jar target/*.jar &
cd ml-model && python3 main.py &
```

---

## Services Overview

| Service | Port | Docker Hub | Local Build |
|---------|------|------------|-------------|
| **Databases** | | | |
| postgres-auth | 5432 | ✅ postgres:16-alpine | - |
| postgres-user | 5434 | ✅ postgres:16-alpine | - |
| postgres-media | 5433 | ✅ postgres:16-alpine | - |
| mongodb | 27017 | ✅ mongo:7-jammy | - |
| redis | 6379 | ✅ redis:7-alpine | - |
| minio | 9000, 9001 | ✅ minio/minio:latest | - |
| **Applications** | | | |
| eureka-server | 8761 | ❌ | ✅ Ubuntu + local JDK |
| api-gateway | 8080 | ❌ | ✅ Ubuntu + local JDK |
| auth-service | 8084 | ❌ | ✅ Ubuntu + local JDK |
| user-service | 8081 | ❌ | ✅ Ubuntu + local JDK |
| media-service | 8082 | ❌ | ✅ Ubuntu + local JDK |
| feed-service | 8083 | ❌ | ✅ Ubuntu + local JDK |
| messaging-service | 8087 | ❌ | ✅ Ubuntu + local JDK |
| ml-model | 5000 | ❌ | ✅ Ubuntu + local Python |

---

## How It Works

### For Java Services:
1. **Build:** `mvn clean package` creates JAR in `target/` directory
2. **Docker:** Mounts `/opt/jdk-25` and `target/` directory
3. **Run:** Uses `ubuntu:22.04` + your local JDK to run the JAR

### For Python Service:
1. **Build:** `pip install` installs deps to `~/.local/lib/python3.12`
2. **Docker:** Mounts `ml-model/` and `~/.local/lib/python3.12`
3. **Run:** Uses `ubuntu:22.04` + your local Python

### For Databases:
1. **Docker:** Pulls standard images from Docker Hub
2. **Run:** Standard database containers

---

## Troubleshooting

### Build fails?
```bash
# Check Maven
mvn --version

# If not found, run build-local.sh - it will install Maven
./build-local.sh
```

### Service won't start?
```bash
# Check logs
docker compose -f docker-compose.local.yml logs service-name

# Check if JAR exists
ls -lh service-name/target/*.jar
```

### Database connection issues?
```bash
# Check databases are running
docker compose -f docker-compose.local.yml ps postgres-auth postgres-user postgres-media

# Check database health
docker compose -f docker-compose.local.yml exec postgres-auth pg_isready
```

### Python dependencies missing?
```bash
# Reinstall
cd ml-model
pip3 install --user -r requirements.txt
```

---

## Common Commands

```bash
# Build all services
./build-local.sh

# Start everything
docker compose -f docker-compose.local.yml up -d

# Stop everything
docker compose -f docker-compose.local.yml down

# View logs
docker compose -f docker-compose.local.yml logs -f

# Restart a service
docker compose -f docker-compose.local.yml restart service-name

# Rebuild a service
cd service-name && mvn clean package -DskipTests
docker compose -f docker-compose.local.yml restart service-name

# Start only databases
docker compose -f docker-compose.local.yml up -d postgres-auth postgres-user postgres-media mongodb redis minio
```

---

## What Gets Downloaded from Docker Hub

**ONLY these images:**
- `postgres:16-alpine` (~80MB) - 3 times for 3 databases
- `redis:7-alpine` (~40MB) - for caching
- `mongo:7-jammy` (~700MB) - for messaging
- `minio/minio:latest` (~250MB) - for object storage
- `ubuntu:22.04` (~80MB) - for application containers

**Total:** ~1.2GB (one-time download)

**NOT downloaded:**
- ❌ `python:3.11-slim` (300MB saved!)
- ❌ `eclipse-temurin:25-jdk` (450MB saved!)

**Total saved:** ~750MB + no timeout issues! 🎉

---

## Benefits

✅ **Fast builds** - Uses local JDK/Python  
✅ **Reliable** - No Docker Hub timeouts  
✅ **Minimal downloads** - Only databases from Docker Hub  
✅ **Easy debugging** - JARs available locally  
✅ **Flexible** - Can run services with or without Docker  

---

## Next Steps

1. **Run the build:**
   ```bash
   ./build-local.sh
   ```

2. **Start everything:**
   ```bash
   docker compose -f docker-compose.local.yml up -d
   ```

3. **Verify services:**
   ```bash
   docker compose -f docker-compose.local.yml ps
   ```

4. **Access services:**
   - Eureka: http://localhost:8761
   - API Gateway: http://localhost:8080
   - MinIO Console: http://localhost:9001

**You're ready to develop! 🚀**

