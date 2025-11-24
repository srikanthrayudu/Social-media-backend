# QUICK FIX: Docker Hub Timeout Solution

## The Problem
```
ERROR: failed to fetch anonymous token: net/http: TLS handshake timeout
```

Docker cannot pull base images (`python:3.11-slim`, `eclipse-temurin:25-jdk`) from Docker Hub.

---

## ✅ SOLUTION 1: Install Maven and Build Locally (Fastest)

### Step 1: Install Maven
```bash
sudo apt update
sudo apt install maven -y
```

### Step 2: Build all services locally
```bash
cd /home/srikanth/startup/social-backend
./build-local.sh
```

This builds all services using your local JDK (/opt/jdk-25) and Python, completely avoiding Docker Hub!

---

## ✅ SOLUTION 2: Fix Docker Timeout (If you want to use Docker)

### Step 1: Increase Docker timeouts
```bash
export COMPOSE_HTTP_TIMEOUT=600
export DOCKER_CLIENT_TIMEOUT=600
```

### Step 2: Configure Docker daemon
Create/edit `/etc/docker/daemon.json`:
```json
{
  "max-concurrent-downloads": 1,
  "max-download-attempts": 10,
  "registry-mirrors": ["https://mirror.gcr.io"]
}
```

### Step 3: Restart Docker
```bash
sudo systemctl restart docker
```

### Step 4: Build with retries
```bash
cd /home/srikanth/startup/social-backend

# Build one service at a time to avoid timeout
docker compose build eureka-server
docker compose build api-gateway
docker compose build auth-service
docker compose build user-service
docker compose build media-service
docker compose build feed-service
docker compose build messaging-service
docker compose build ml-model
```

---

## ✅ SOLUTION 3: Use Ubuntu Base Images (Alternative)

If timeouts persist, I can modify all Dockerfiles to use `ubuntu:22.04` (which you likely have cached) instead of pulling from Docker Hub.

Would you like me to:
1. Create Dockerfiles that use Ubuntu base?
2. Or help install Maven so you can build locally?

---

## 🚀 RECOMMENDED: Solution 1 (Install Maven)

**Just run these 3 commands:**

```bash
# 1. Install Maven
sudo apt install maven -y

# 2. Build all services
cd /home/srikanth/startup/social-backend
./build-local.sh

# 3. Run services (no Docker Hub needed!)
# After build, you can run services directly or use simple Docker setup
```

This is the fastest and most reliable solution!

---

## What Each Solution Does

| Solution | Pros | Cons |
|----------|------|------|
| **1. Local Build** | ✅ No Docker Hub needed<br>✅ Fast builds<br>✅ Works offline | Requires Maven |
| **2. Fix Timeout** | ✅ Uses Docker as intended<br>✅ No local tools needed | ⚠️ May still timeout<br>⚠️ Slow downloads |
| **3. Ubuntu Base** | ✅ Uses cached images<br>✅ No timeout | Requires Dockerfile changes |

---

## Quick Decision Tree

**Do you have good internet?**
- YES → Use Solution 2 (Fix Docker timeout)
- NO → Use Solution 1 (Build locally)

**Does timeout persist?**
- YES → Use Solution 1 (Build locally)

**Want fastest build?**
- Use Solution 1 (Build locally with Maven)

---

## Try This Now

```bash
# Quick fix - install Maven and build
sudo apt install maven -y
cd /home/srikanth/startup/social-backend
./build-local.sh
```

This will build all services in ~2-3 minutes using your local JDK and Python!

Let me know which solution you prefer, or if you'd like me to implement Solution 3 (Ubuntu-based Dockerfiles).

