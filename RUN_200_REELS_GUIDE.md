# Content Generator 200 Reels - Complete Fix Guide

## Summary of Changes Made

I've updated the content-generator-testing to work with your v1 API endpoints and fixed the quota issue that was preventing uploads.

### ✅ Changes Applied

#### 1. **Authentication Endpoint Fixed**
- **File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/AuthServiceClient.java`
- **Change:** Updated from `/api/auth/login` → `/api/v1/auth/login`
- **Status:** ✅ Working (authentication successful in your logs)

#### 2. **Upload Endpoint Fixed**
- **File:** `content-generator-testing/src/main/resources/application.properties`
- **Change:** Updated from `/api/v1/media/reels/upload` → `/api/v1/media/reels`
- **Reason:** The upload endpoint is at the base path, not `/upload` (that's for chunked uploads)
- **Status:** ✅ Fixed

#### 3. **Metadata Endpoint Fixed**
- **File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/MediaServiceClient.java`
- **Change:** Updated to `/api/v1/media/reels/metadata`
- **Status:** ✅ Fixed

#### 4. **Reel Count Set to 200**
- **File:** `content-generator-testing/src/main/resources/application.properties`
- **Setting:** `contentgen.count=200`
- **Status:** ✅ Configured

#### 5. **Quota Limits Increased**
- **Files:**
  - `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserQuotaDTO.java`
  - `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceClient.java`
- **Changes:**
  - Max videos: 100 → **1000**
  - Max storage: 10 GB → **50 GB**
  - Max video size: 100 MB → **500 MB**
  - Added better error handling to ensure fallback to default quota
- **Status:** ✅ Code updated, needs rebuild

---

## 🔧 Manual Steps Required

### Step 1: Rebuild Media Service

```bash
cd /home/srikanth-r/Desktop/social-media-backend/media-service
./mvnw clean package -DskipTests
```

**Wait for:** `BUILD SUCCESS` message

### Step 2: Restart Media Service Container

**For Docker:**
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose restart media-service
```

**For Podman:**
```bash
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose restart media-service
```

### Step 3: Verify Media Service Started

**For Docker:**
```bash
docker logs media-service --tail 50
```

**For Podman:**
```bash
podman logs media-service --tail 50
```

**Look for:** `Started MediaServiceApplication` or similar startup confirmation

### Step 4: Run Content Generator (200 Reels)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

---

## 🎯 Expected Output

When it works correctly, you should see:

```
✅ Authentication successful! JWT token obtained. Using creatorId: 1
📊 Using default quota for user 1: Videos: 0/1000, Storage: 0.00GB/50.00GB
Generating 60s (1.0 minute) test video
Generated 60s test video at: /tmp/test-video-*.mp4
HTTP POST http://localhost:8080/api/v1/media/reels
Response 201 CREATED
Uploaded reel id=1 title=... language=... visibility=... location=...
Generating 60s (1.0 minute) test video
...
```

**Progress:** Each reel takes ~2-3 seconds (generation + upload), so 200 reels ≈ 10-15 minutes total.

---

## 🐛 Troubleshooting

### Issue: Still getting "413 Quota exceeded"

**Cause:** Media service not rebuilt or not restarted

**Solution:**
1. Make sure the build completed successfully (check for `BUILD SUCCESS`)
2. Restart the container
3. Check logs to confirm it picked up the new code

### Issue: "500 Internal Server Error"

**Cause:** Wrong endpoint path

**Solution:** Already fixed in `application.properties` - just rerun content generator

### Issue: "401 Unauthorized"

**Cause:** Authentication failed

**Check:**
```bash
# Test auth directly
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

Should return: `{"token":"...", "userId":1}`

---

## 📊 Final Configuration

### application.properties
```properties
contentgen.enabled=true
contentgen.path=/api/v1/media/reels
contentgen.count=200
contentgen.concurrent=1
contentgen.delay-millis=500
contentgen.video-duration-seconds=60
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080
contentgen.authenticate-first=true
contentgen.auth-service-url=http://localhost:8080
contentgen.auth-username=demotest
contentgen.auth-password=Demo@test1
```

### New Quota Limits
```
Max Videos:     1000 (was 100)
Max Storage:    50 GB (was 10 GB)
Max Video Size: 500 MB (was 100 MB)
```

---

## 🚀 Quick Commands

### One-liner to rebuild and restart:
```bash
cd /home/srikanth-r/Desktop/social-media-backend/media-service && \
./mvnw clean package -DskipTests && \
cd .. && \
docker-compose restart media-service && \
sleep 5 && \
docker logs media-service --tail 30
```

### Run 200 reels:
```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing && \
./mvnw spring-boot:run
```

---

## 📁 Files Modified

1. ✅ `content-generator-testing/src/main/resources/application.properties`
2. ✅ `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/AuthServiceClient.java`
3. ✅ `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/MediaServiceClient.java`
4. ✅ `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserQuotaDTO.java`
5. ✅ `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceClient.java`
6. ✅ `scripts/run-content-generator-via-gateway.sh`

---

## ✅ Status

- [x] Authentication endpoint updated to `/api/v1/auth/login`
- [x] Upload endpoint updated to `/api/v1/media/reels`
- [x] Metadata endpoint updated to `/api/v1/media/reels/metadata`
- [x] Reel count set to 200
- [x] Quota limits increased to support 1000 videos / 50 GB
- [x] Error handling improved for quota fallback
- [ ] **Media service needs rebuild** ⬅️ **DO THIS NOW**
- [ ] Media service needs restart
- [ ] Run content generator

---

## 🎬 After Rebuild & Restart

Once media-service is rebuilt and restarted, the content generator will:

1. Authenticate with `demotest` user → Get JWT token
2. Check quota → Get default quota (1000 videos, 50 GB)
3. Generate 200 test videos (60 seconds each)
4. Upload each video with random metadata (title, description, hashtags, categories, etc.)
5. Save to MinIO storage and PostgreSQL database

**Total time:** ~10-15 minutes for 200 reels
**Storage used:** ~16 MB × 200 = ~3.2 GB

---

Good luck! The content generator is ready to run once you rebuild and restart media-service. 🚀

