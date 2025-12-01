# URGENT FIX: Media Service Not Using New Quota Code

## Problem
The media-service container is still showing old quota values (0/0) even though:
- ✅ Code was updated
- ✅ Maven build succeeded  
- ❌ Container didn't pick up the new JAR

## Root Cause
The podman container is using a **cached layer** with the old JAR file. Simply restarting doesn't rebuild the image from the new source code.

---

## ✅ SOLUTION: Force Complete Rebuild

Run these commands **one by one** in your terminal:

### Step 1: Stop and Remove Old Container
```bash
cd /home/srikanth-r/Desktop/social-media-backend
podman stop media-service
podman rm media-service
```

### Step 2: Remove Old Image
```bash
podman rmi localhost/social-media-backend_media-service:latest
```

### Step 3: Clean Build with Maven
```bash
cd media-service
./mvnw clean package -DskipTests
cd ..
```

**Wait for:** `BUILD SUCCESS`

### Step 4: Build Fresh Container Image (No Cache!)
```bash
podman-compose build --no-cache media-service
```

**This will take 2-3 minutes** - it needs to rebuild from scratch.

### Step 5: Start New Container
```bash
podman-compose up -d media-service
```

### Step 6: Verify New Quota in Logs
```bash
sleep 10
podman logs media-service 2>&1 | grep -i "quota\|default"
```

**You should see:** Logs mentioning quota with large values (1000, 50GB)

---

## 🎯 Test Upload

Once rebuilt, test with content generator:

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

**Expected output:**
```
✅ Authentication successful! JWT token obtained. Using creatorId: 1
📊 Using default quota for user 1: Videos: 0/1000, Storage: 0.00GB/50.00GB
Generating 60s (1.0 minute) test video
Response 201 CREATED ✅
```

---

## 🐛 Why This Happened

Docker/Podman uses **layer caching** for efficiency. When you run `podman-compose build`, it checks if source files changed. However:

1. The Dockerfile copies the entire `src/` directory in one COPY command
2. If podman thinks nothing changed, it reuses the cached layer
3. The cached layer has the OLD compiled JAR with quota=100

**Solution:** `--no-cache` flag forces a complete rebuild from scratch.

---

## 📋 Verification Checklist

After rebuild, verify these:

- [ ] Container restarted: `podman ps | grep media-service` shows "Up"
- [ ] Logs show startup: `podman logs media-service | tail -20` shows "Started MediaServiceApplication"
- [ ] Quota is new: Should see 1000 videos / 50GB in logs or responses
- [ ] Upload works: Content generator gets 201 CREATED, not 413

---

## 🚨 If Still Failing

### Option A: Manual JAR Copy
```bash
# Build JAR
cd /home/srikanth-r/Desktop/social-media-backend/media-service
./mvnw clean package -DskipTests

# Copy to running container
podman cp target/media-service-0.0.1-SNAPSHOT.jar media-service:/app/app.jar

# Restart container
podman restart media-service
```

### Option B: Check User Service Response
```bash
# See what user-service returns for quota
curl http://localhost:8081/internal/users/1/quota
```

If it returns incompatible format, that's OK - media-service should fall back to default quota.

---

## 📝 Summary

The code changes are correct, but podman used a **cached image layer** with the old JAR.

**Fix:** Force rebuild with `--no-cache` flag to ensure new code is included.

**Commands to run NOW:**
```bash
cd /home/srikanth-r/Desktop/social-media-backend
podman stop media-service && podman rm media-service
podman rmi localhost/social-media-backend_media-service:latest
podman-compose build --no-cache media-service
podman-compose up -d media-service
```

Then verify and run content generator!

