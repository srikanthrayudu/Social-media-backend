# Services Not Running - Quick Start Guide

## Issue
The application services (auth, user, media, feed, etc.) are not running after the rebuild.
Only infrastructure services (postgres, redis, minio, mongodb, rabbitmq, ml-model) are running.

## Solution - Start Services Manually

### Step 1: Navigate to project directory
```bash
cd /home/srikanth-r/Desktop/social-media-backend
```

### Step 2: Start all services
```bash
podman-compose -f podman-compose2.yml up -d
```

### Step 3: Wait for services to start (60 seconds)
```bash
sleep 60
```

### Step 4: Check service status
```bash
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

### Step 5: Verify health endpoints
```bash
# Auth Service
curl http://localhost:8084/actuator/health

# User Service  
curl http://localhost:8081/actuator/health

# Media Service
curl http://localhost:8082/actuator/health

# Feed Service
curl http://localhost:8083/actuator/health

# Comment Service
curl http://localhost:8085/actuator/health

# Social Graph Service
curl http://localhost:8086/actuator/health

# Messaging Service
curl http://localhost:8087/actuator/health

# API Gateway
curl http://localhost:8000/actuator/health

# ML Model
curl http://localhost:5000/health
```

## Alternative: Check logs if services fail to start

```bash
# Check specific service logs
podman logs auth-service
podman logs user-service
podman logs feed-service
podman logs api-gateway

# Check for errors
podman logs auth-service 2>&1 | grep -i error
podman logs feed-service 2>&1 | grep -i error
```

## Quick One-Liner to Start Everything

```bash
cd /home/srikanth-r/Desktop/social-media-backend && podman-compose -f podman-compose2.yml up -d && echo "Waiting 60 seconds..." && sleep 60 && podman ps
```

## Expected Result

You should see all these containers running:
- postgres-auth (port 5432)
- postgres-user (port 5433)
- postgres-media (port 5434)
- redis (port 6379)
- minio (ports 9000-9001)
- mongodb (port 27017)
- rabbitmq (ports 5672, 15672)
- ml-model (port 5000)
- **auth-service** (port 8084) ← Should be running
- **user-service** (port 8081) ← Should be running
- **media-service** (port 8082) ← Should be running
- **feed-service** (port 8083) ← Should be running
- **comment-service** (port 8085) ← Should be running
- **social-graph-service** (port 8086) ← Should be running
- **messaging-service** (port 8087) ← Should be running
- **api-gateway** (port 8000) ← Should be running

## If Services Still Don't Start

Check the compose file is correct:
```bash
cat podman-compose2.yml | grep -A 5 "auth-service:"
```

Check container images exist:
```bash
podman images | grep social-media-backend
```

## Status

Current situation:
- ✅ Infrastructure services are running
- ❌ Application services need to be started
- ✅ All fixes have been applied to code
- ✅ All JARs have been rebuilt
- ✅ All container images have been rebuilt

**Action needed:** Run the podman-compose command above to start application services.

