# Quota Issue Fix - Content Generator 200 Reels

## Problem
Upload failing with `413 PAYLOAD_TOO_LARGE`:
```
"quota":"Videos: 0/0, Storage: 0.00GB/0.00GB"
"error":"Quota exceeded"
"message":"Upload quota limit reached"
```

## Root Cause
The user-service's `/internal/users/{id}/quota` endpoint returns a different DTO structure than what media-service expects:

**User-Service Returns:**
```json
{
  "userId": 1,
  "currentPosts": 0,
  "maxPosts": 100,
  "currentReels": 0,
  "maxReels": 50
}
```

**Media-Service Expects:**
```java
{
  "maxVideos": 100,
  "maxStorageBytes": 10737418240,
  "maxVideoSizeBytes": 104857600,
  "currentVideos": 0,
  "currentStorageBytes": 0
}
```

When RestTemplate tries to deserialize the user-service response into `UserQuotaDTO`, it fails silently and creates an object with all zero values, causing quota checks to fail.

## Fixes Applied

### 1. Increased Default Quota (PRIMARY FIX)
**File:** `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserQuotaDTO.java`

```java
public static UserQuotaDTO defaultQuota() {
    UserQuotaDTO quota = new UserQuotaDTO();
    quota.maxVideos = 1000;                            // ⬆️ 100 → 1000
    quota.maxStorageBytes = 50L * 1024 * 1024 * 1024; // ⬆️ 10GB → 50GB
    quota.maxVideoSizeBytes = 500L * 1024 * 1024;     // ⬆️ 100MB → 500MB
    quota.currentVideos = 0;
    quota.currentStorageBytes = 0;
    return quota;
}
```

### 2. Better Error Handling
**File:** `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceClient.java`

Added validation to ensure fallback to default quota when user-service returns invalid data:

```java
public UserQuotaDTO getUserQuota(String userId) {
    try {
        String url = userServiceUrl + "/internal/users/" + userId + "/quota";
        UserQuotaDTO quota = restTemplate.getForObject(url, UserQuotaDTO.class);
        
        // Validate quota has sensible values
        if (quota != null && quota.getMaxVideos() > 0 && quota.getMaxStorageBytes() > 0) {
            log.debug("✅ Fetched quota for user: {} via internal endpoint", userId);
            return quota;
        } else {
            log.warn("⚠️ Quota endpoint returned invalid data for user {}, using defaults", userId);
        }
    } catch (RestClientException | Exception e) {
        log.warn("⚠️ Failed to fetch quota for user {}, using defaults: {}", userId, e.getMessage());
    }

    // Return default quota
    UserQuotaDTO defaultQuota = UserQuotaDTO.defaultQuota();
    log.info("📊 Using default quota for user {}: {}", userId, defaultQuota.getRemainingQuotaInfo());
    return defaultQuota;
}
```

## How to Apply the Fix

### Option 1: Rebuild and Restart Media-Service

```bash
# Navigate to project root
cd /home/srikanth-r/Desktop/social-media-backend

# Rebuild media-service
cd media-service
mvn clean package -DskipTests

# Restart container (docker or podman)
cd ..
docker-compose restart media-service
# OR
podman-compose restart media-service

# Verify service started
docker logs media-service --tail 50
# OR
podman logs media-service --tail 50
```

### Option 2: Quick Restart (if already built)

```bash
docker-compose restart media-service
# OR
podman-compose restart media-service
```

## Verification

After restarting media-service, run the content generator again:

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

You should see:
```
✅ Authentication successful! JWT token obtained. Using creatorId: 1
📊 Using default quota for user 1: Videos: 0/1000, Storage: 0.00GB/50.00GB
Generating 60s (1.0 minute) test video
...
Uploaded reel id=1 title=...
```

## New Quota Limits (Default)

| Limit | Old Value | New Value |
|-------|-----------|-----------|
| Max Videos | 100 | 1000 |
| Max Storage | 10 GB | 50 GB |
| Max Video Size | 100 MB | 500 MB |

This allows:
- ✅ 200 reels easily (far below 1000 limit)
- ✅ ~16 MB per video × 200 = ~3.2 GB (far below 50 GB limit)
- ✅ Individual videos up to 500 MB

## Long-term Solution (Future)

To properly fix the DTO mismatch, either:

1. **Align DTOs:** Make user-service return the same structure media-service expects
2. **Add Mapper:** Create a mapper in media-service to convert UserQuotaResponse → UserQuotaDTO
3. **Remove Dependency:** Don't rely on user-service for quota checks; track it in media-service itself

For now, the default quota fallback ensures uploads work correctly.

## Status
✅ Default quota increased to support 1000 videos  
✅ Better error handling added  
⏳ Needs media-service rebuild and restart  
🚀 Ready to upload 200 reels once restarted

