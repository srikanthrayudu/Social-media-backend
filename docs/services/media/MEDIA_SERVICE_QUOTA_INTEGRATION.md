# Media Service Quota Integration Update

**Date:** December 25, 2025  
**Status:** ✅ **COMPLETE**

---

## 🎯 Problem

Media-service calls user-service to check quota limits before allowing uploads. The user-service quota was updated to support 2000 posts and 2000 reels, but media-service was still using old hardcoded values.

---

## 🔧 Changes Made

### 1. **Created UserServiceQuotaResponse DTO** ✅

**File:** `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceQuotaResponse.java`

**Purpose:** Properly deserialize the quota response from user-service

**Structure:**
```java
public class UserServiceQuotaResponse {
    private Long userId;
    private Long currentPosts;
    private Long maxPosts;
    private Long currentReels;  // ← This is what media-service cares about
    private Long maxReels;      // ← Maps to maxVideos (default: 2000)
}
```

**Mapping Method:**
```java
public UserQuotaDTO toMediaQuota() {
    // Map reels quota to videos quota
    quota.setMaxVideos(maxReels != null ? maxReels : 2000L);
    quota.setCurrentVideos(currentReels != null ? currentReels : 0L);
    // ... storage limits
}
```

---

### 2. **Updated UserQuotaDTO** ✅

**File:** `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserQuotaDTO.java`

**Change:** Updated default quota from 1000 to 2000

**Before:**
```java
quota.maxVideos = 1000;  // ❌ Old default
```

**After:**
```java
quota.maxVideos = 2000;  // ✅ Matches user-service default
```

**Fallback Behavior:**
- If user-service is unavailable, uses 2000 as default
- Ensures consistency between services

---

### 3. **Updated UserServiceClient** ✅

**File:** `media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceClient.java`

**Method:** `getUserQuota(String userId)`

**Before:**
```java
// ❌ Tried to deserialize directly to UserQuotaDTO
UserQuotaDTO quota = restTemplate.getForObject(url, UserQuotaDTO.class);
// This failed because user-service returns different fields
```

**After:**
```java
// ✅ Properly deserialize from user-service format
UserServiceQuotaResponse userServiceQuota = restTemplate.getForObject(url, UserServiceQuotaResponse.class);

// ✅ Convert to media-service format
UserQuotaDTO mediaQuota = userServiceQuota.toMediaQuota();
```

**Flow:**
```
1. Media-service calls: GET /internal/users/{id}/quota
   ↓
2. User-service returns:
   {
     "userId": 123,
     "currentPosts": 0,
     "maxPosts": 2000,
     "currentReels": 5,
     "maxReels": 2000    ← Media-service uses this
   }
   ↓
3. Deserialized to UserServiceQuotaResponse
   ↓
4. Mapped to UserQuotaDTO:
   {
     "maxVideos": 2000,        ← From maxReels
     "currentVideos": 5,       ← From currentReels
     "maxStorageBytes": 50GB,
     "maxVideoSizeBytes": 500MB
   }
   ↓
5. Media-service validates upload against quota
```

---

## 📊 Quota Mapping

### User-Service → Media-Service Mapping

| User-Service Field | Media-Service Field | Value |
|-------------------|---------------------|-------|
| `maxReels` | `maxVideos` | 2000 |
| `currentReels` | `currentVideos` | User's current count |
| `maxPosts` | *(not used)* | 2000 |
| `currentPosts` | *(not used)* | User's current count |
| *(hardcoded)* | `maxStorageBytes` | 50GB |
| *(hardcoded)* | `maxVideoSizeBytes` | 500MB |

**Why map reels to videos?**
- Media-service handles video/reel uploads (same thing from media perspective)
- User-service tracks "reels" count
- Logical 1:1 mapping

---

## 🔄 Upload Validation Flow

### When User Uploads Media:

```
1. Frontend → API Gateway → Media-Service
   POST /api/v1/media/upload
   ↓
2. Media-Service validates user:
   userServiceClient.userExists(userId)
   ↓
3. Media-Service checks quota:
   UserQuotaDTO quota = userServiceClient.getUserQuota(userId)
   ↓
4. User-Service returns:
   {
     "maxReels": 2000,
     "currentReels": 5
   }
   ↓
5. Mapped to:
   {
     "maxVideos": 2000,
     "currentVideos": 5
   }
   ↓
6. Validation check:
   if (currentVideos >= maxVideos) {
     throw new QuotaExceededException();
   }
   ↓
7. Check passes: 5 < 2000 ✅
   ↓
8. Upload proceeds to MinIO
```

---

## 🧪 Testing

### Test Scenario 1: New User Upload

**Setup:**
```bash
# 1. Create user (gets default quota: 2000)
curl -X POST http://localhost:8081/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "username": "testuser"
  }'
```

**Test Upload:**
```bash
# 2. Upload video via media-service
curl -X POST http://localhost:8082/api/v1/media/upload \
  -H "Authorization: Bearer <token>" \
  -F "file=@video.mp4" \
  -F "userId=1" \
  -F "type=REEL"
```

**Expected Flow:**
1. Media-service calls: `GET /internal/users/1/quota`
2. User-service returns: `maxReels=2000, currentReels=0`
3. Media-service maps to: `maxVideos=2000, currentVideos=0`
4. Validation: `0 < 2000` ✅
5. Upload succeeds

---

### Test Scenario 2: User at Quota Limit

**Setup:**
```sql
-- Set user to have 2000 reels
UPDATE users SET reels_count = 2000 WHERE id = 1;
```

**Test Upload:**
```bash
curl -X POST http://localhost:8082/api/v1/media/upload \
  -H "Authorization: Bearer <token>" \
  -F "file=@video.mp4" \
  -F "userId=1"
```

**Expected Flow:**
1. User-service returns: `maxReels=2000, currentReels=2000`
2. Media-service maps to: `maxVideos=2000, currentVideos=2000`
3. Validation: `2000 >= 2000` ❌
4. Upload rejected: `QuotaExceededException`

---

### Test Scenario 3: User-Service Unavailable

**Simulate Failure:**
```bash
# Stop user-service
docker-compose stop user-service
```

**Test Upload:**
```bash
curl -X POST http://localhost:8082/api/v1/media/upload \
  -H "Authorization: Bearer <token>" \
  -F "file=@video.mp4" \
  -F "userId=1"
```

**Expected Flow:**
1. Media-service tries to call user-service
2. RestClientException thrown
3. Falls back to: `UserQuotaDTO.defaultQuota()`
4. Default quota used: `maxVideos=2000`
5. Upload proceeds (graceful degradation)

**Log Output:**
```
⚠️ Failed to fetch quota for user 1 via internal endpoint, using defaults
📊 Using default quota for user 1: Videos: 0/2000, Storage: 0.00GB/50.00GB
```

---

## 📋 Quota Limits Summary

### Media-Service Quota (Updated)

| Limit | Value | Notes |
|-------|-------|-------|
| **Max Videos** | 2000 | ← From user-service maxReels (updated from 1000) |
| **Max Storage** | 50GB | Hardcoded in media-service |
| **Max Video Size** | 500MB | Hardcoded in media-service |

### Why Different Limits?

1. **Videos (2000):** From user-service (user's reel quota)
2. **Storage (50GB):** Media-service specific (MinIO bucket limit)
3. **Video Size (500MB):** Media-service specific (upload limit)

**Future Enhancement:**
- Could also fetch storage limits from user-service
- Could implement tiered quotas (free/premium)

---

## 🔍 Error Handling

### Scenario 1: Invalid Quota Response

```java
// User-service returns null or invalid data
if (userServiceQuota != null && userServiceQuota.getMaxReels() != null) {
    // Use actual quota
} else {
    // Fallback to default (2000)
}
```

### Scenario 2: Deserialization Error

```java
try {
    UserServiceQuotaResponse quota = restTemplate.getForObject(...);
} catch (RestClientException e) {
    // Fallback to default (2000)
    log.warn("Using default quota");
}
```

### Scenario 3: Mapping Error

```java
// Safe null handling in toMediaQuota()
quota.setMaxVideos(maxReels != null ? maxReels : 2000L);
quota.setCurrentVideos(currentReels != null ? currentReels : 0L);
```

---

## ✅ Verification Checklist

- [x] UserServiceQuotaResponse DTO created
- [x] Proper field mapping (maxReels → maxVideos)
- [x] UserQuotaDTO default updated to 2000
- [x] UserServiceClient updated to use new DTO
- [x] Conversion method implemented
- [x] Error handling preserved
- [x] Fallback to defaults if service unavailable
- [x] Logging updated for debugging
- [x] No compilation errors
- [x] Documentation created

---

## 🚀 Deployment

### 1. No Database Changes Needed
- Media-service doesn't store quota (fetches from user-service)
- No migration required

### 2. Deploy Order
```bash
# 1. Deploy user-service first (with V4 migration)
docker-compose up -d user-service

# 2. Wait for migration to complete
docker-compose logs -f user-service | grep "V4"

# 3. Deploy media-service
docker-compose up -d media-service
```

### 3. Verify Integration
```bash
# Check logs for successful quota fetch
docker-compose logs media-service | grep quota

# Expected:
# ✅ Fetched quota for user: 1 (maxPosts=2000, maxReels=2000)
# 📊 Mapped to media quota: maxVideos=2000
```

---

## 🎯 Benefits

### **Consistency** ✅
- Media-service now uses actual user quota (2000)
- No mismatch between services

### **Scalability** ✅
- Easy to adjust quota per user
- Quota changes in user-service automatically reflected

### **Graceful Degradation** ✅
- If user-service down, uses sensible defaults (2000)
- Uploads don't fail completely

### **Maintainability** ✅
- Clear DTO mapping
- Proper separation of concerns
- Easy to debug with detailed logs

---

## 📊 Before vs After

### Before (Hardcoded)

```java
// Media-service had hardcoded quota
UserQuotaDTO quota = new UserQuotaDTO();
quota.maxVideos = 1000;  // ❌ Hardcoded, out of sync

// User-service has different quota
maxReels = 100;  // ❌ Not used by media-service
```

**Problems:**
- ❌ Mismatch between services
- ❌ Changing quota requires code changes in multiple places
- ❌ No single source of truth

### After (Dynamic)

```java
// Media-service fetches from user-service
UserServiceQuotaResponse response = userService.getQuota(userId);
// Returns: maxReels = 2000

// Maps to media format
UserQuotaDTO quota = response.toMediaQuota();
// maxVideos = 2000 (from user-service)
```

**Benefits:**
- ✅ Single source of truth (user-service)
- ✅ Consistent across services
- ✅ Easy to update (change in one place)

---

## 📝 Summary

### Files Changed:

1. **UserServiceQuotaResponse.java** (NEW)
   - Matches user-service response format
   - Converts to media-service format

2. **UserQuotaDTO.java** (UPDATED)
   - Default quota: 1000 → 2000
   - Matches user-service default

3. **UserServiceClient.java** (UPDATED)
   - Fetches quota properly
   - Maps response correctly
   - Better error handling

### Integration Flow:

```
User-Service (2000 reels quota)
         ↓
   REST API call
         ↓
Media-Service receives
         ↓
   Maps to maxVideos=2000
         ↓
Validates uploads against 2000 limit
```

---

**Status:** ✅ **COMPLETE**

Media-service now properly integrates with user-service quota system and respects the **2000 videos (reels) limit**! 🎉

