# Complete Rebuild & Deploy Guide

**Date:** December 2, 2025  
**Task:** Rebuild all services locally and deploy to Docker  

---

## 🚀 Quick Start (Automated)

Run the automated rebuild script:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
chmod +x rebuild-all-deploy.sh
./rebuild-all-deploy.sh
```

This script will:
1. ✅ Build all 7 services locally (with Maven)
2. ✅ Stop existing Docker containers
3. ✅ Build new Docker images
4. ✅ Start all services
5. ✅ Show status and health checks

**Estimated time:** 5-10 minutes

---

## 📋 Services to Rebuild

| # | Service | Port | Description |
|---|---------|------|-------------|
| 1 | eureka-server | 8761 | Service discovery |
| 2 | api-gateway | 8080 | API Gateway |
| 3 | auth-service | 8084 | Authentication |
| 4 | user-service | 8081 | User management |
| 5 | media-service | 8082 | Media uploads |
| 6 | feed-service | 8083 | Content feed |
| 7 | messaging-service | 8087 | Messaging |

---

## 🔧 Manual Rebuild (Step by Step)

If the automated script doesn't work, follow these steps:

### Phase 1: Build Services Locally

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# 1. Eureka Server
cd eureka-server
./mvnw clean package -DskipTests
cd ..

# 2. API Gateway
cd api-gateway
./mvnw clean package -DskipTests
cd ..

# 3. Auth Service
cd auth-service
./mvnw clean package -DskipTests
cd ..

# 4. User Service
cd user-service
./mvnw clean package -DskipTests
cd ..

# 5. Media Service
cd media-service
./mvnw clean package -DskipTests
cd ..

# 6. Feed Service
cd feed-service
./mvnw clean package -DskipTests
cd ..

# 7. Messaging Service
cd messaging-service
./mvnw clean package -DskipTests
cd ..
```

### Phase 2: Stop Existing Containers

```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose down
```

### Phase 3: Build Docker Images

```bash
# Build all images
docker-compose build

# Or build specific services
docker-compose build eureka-server api-gateway auth-service user-service media-service feed-service messaging-service
```

### Phase 4: Start All Services

```bash
docker-compose up -d
```

### Phase 5: Verify Deployment

```bash
# Check container status
docker-compose ps

# View logs
docker-compose logs -f

# Check individual service
docker-compose logs -f auth-service
```

---

## 🏗️ Build Process Details

### What Happens During Build

**Local Maven Build:**
- Cleans previous builds
- Downloads dependencies
- Compiles Java source files
- Runs tests (skipped with -DskipTests)
- Packages JAR file

**Docker Build:**
- Creates multi-stage Docker images
- Copies JAR files
- Configures entrypoint
- Tags images

**Deployment:**
- Stops old containers
- Creates network
- Starts database containers
- Starts application containers
- Runs health checks

---

## ⏱️ Expected Build Times

| Service | Maven Build | Docker Build | Total |
|---------|-------------|--------------|-------|
| eureka-server | ~30s | ~5s | ~35s |
| api-gateway | ~40s | ~5s | ~45s |
| auth-service | ~50s | ~5s | ~55s |
| user-service | ~45s | ~5s | ~50s |
| media-service | ~60s | ~5s | ~65s |
| feed-service | ~50s | ~5s | ~55s |
| messaging-service | ~50s | ~5s | ~55s |
| **Total** | **~5-6 min** | **~35s** | **~6 min** |

*Note: First build takes longer due to dependency downloads*

---

## ✅ Verification Checklist

After deployment, verify:

### 1. Container Status
```bash
docker-compose ps
```
All services should show "Up" status.

### 2. Service Health
```bash
# Eureka
curl http://localhost:8761/actuator/health

# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8084/actuator/health

# User Service
curl http://localhost:8081/actuator/health

# Media Service
curl http://localhost:8082/actuator/health

# Feed Service
curl http://localhost:8083/actuator/health

# Messaging Service
curl http://localhost:8087/actuator/health
```

All should return `{"status":"UP"}`

### 3. Authentication Test
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test"}'
```

Should return JWT token.

### 4. Service Registration
Check Eureka dashboard:
```
http://localhost:8761
```

All services should be registered.

---

## 🐛 Troubleshooting

### Build Failures

**Issue:** Maven build fails
```bash
# Check Java version
java -version

# Should be Java 17 or higher

# Clean Maven cache
rm -rf ~/.m2/repository
./mvnw clean package -DskipTests
```

**Issue:** Docker build fails
```bash
# Check Docker daemon
docker ps

# Clean Docker cache
docker system prune -a

# Rebuild
docker-compose build --no-cache
```

### Container Issues

**Issue:** Container won't start
```bash
# Check logs
docker-compose logs [service-name]

# Check dependencies
docker-compose ps

# Restart specific service
docker-compose restart [service-name]
```

**Issue:** Port conflicts
```bash
# Check what's using the port
lsof -i :8080
lsof -i :8081
lsof -i :8082

# Kill process
kill -9 [PID]
```

### Database Issues

**Issue:** PostgreSQL connection fails
```bash
# Check database containers
docker-compose ps postgres-auth postgres-media postgres-user

# Restart databases
docker-compose restart postgres-auth postgres-media postgres-user
```

---

## 📊 Deployment Architecture

```
Infrastructure Layer:
  ├── postgres-auth (5432)
  ├── postgres-media (5433)
  ├── postgres-user (5434)
  ├── redis (6379)
  ├── minio (9000)
  ├── mongodb (27017)
  └── rabbitmq (5672)

Service Discovery:
  └── eureka-server (8761)

API Layer:
  └── api-gateway (8080)
      └── Routes to all services

Business Services:
  ├── auth-service (8084)
  ├── user-service (8081)
  ├── media-service (8082)
  ├── feed-service (8083)
  └── messaging-service (8087)
```

---

## 🎯 Post-Deployment Tasks

### 1. Run Content Generator
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

Should successfully upload 5 test videos.

### 2. Check Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f auth-service

# Last 100 lines
docker-compose logs --tail=100 auth-service
```

### 3. Monitor Resources
```bash
# Container stats
docker stats

# Disk usage
docker system df
```

---

## 🔄 Common Commands

```bash
# View all containers
docker-compose ps

# Stop all services
docker-compose down

# Start all services
docker-compose up -d

# Restart specific service
docker-compose restart auth-service

# View logs
docker-compose logs -f auth-service

# Execute command in container
docker-compose exec auth-service bash

# Rebuild and restart
docker-compose up -d --build auth-service

# Remove everything (including volumes)
docker-compose down -v
```

---

## 📝 Summary

**What Gets Rebuilt:**
- ✅ All 7 microservices
- ✅ Docker images
- ✅ Container configuration

**What's Included:**
- ✅ New demo credentials (`demotest/Demo@test`)
- ✅ Updated configurations
- ✅ Latest code changes
- ✅ All dependencies

**Total Time:** ~6-10 minutes

**Result:** Fully deployed microservices architecture running in Docker

---

## ✅ Success Criteria

Deployment is successful when:
- [x] All 7 services built without errors
- [x] All Docker images created
- [x] All containers running (Up status)
- [x] All health checks passing
- [x] All services registered in Eureka
- [x] Authentication working with new credentials
- [x] Content generator can upload videos

---

**Documentation Created:** December 2, 2025  
**Script:** rebuild-all-deploy.sh  
**Quick Script:** quick-rebuild-all.sh  
**Status:** Ready to execute

