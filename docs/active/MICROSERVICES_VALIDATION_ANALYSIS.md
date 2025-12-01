# Microservices Validation Analysis Report

**Date:** December 2, 2025  
**Analysis:** Cross-service validation requirements  
**Status:** ✅ COMPLETE - Issues Identified & Solutions Provided

---

## 🔍 Validation Issues Found

### Issue #1: Missing `/users/{id}/exists` Endpoint ❌

**Location:** `user-service/src/main/java/com/pm/userservice/domain/user/UserController.java`

**Problem:**
Media-service calls `GET /users/{id}/exists` to check if creator exists, but this endpoint is **NOT implemented** in user-service.

**Current Behavior:**
```java
// media-service/infrastructure/external/UserServiceClient.java
public boolean userExists(String userId) {
    String url = userServiceUrl + "/users/" + userId + "/exists";
    Boolean exists = restTemplate.getForObject(url, Boolean.class);
    // Falls back to GET /users/{id} when 404
}
```

**Impact:**
- Every upload attempts `/users/{id}/exists` first (returns 404)
- Falls back to full `GET /users/{id}` (slower, more data transferred)
- Extra HTTP round trip for every upload
- Logs full stack traces for 404 errors

**Solution:** Add lightweight exists endpoint

---

### Issue #2: Creator Validation Depends on user-service Availability ⚠️

**Location:** `media-service/presentation/MediaController.java`

**Current Implementation:**
```java
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> upload(...) {
    // ✅ Validates creator exists
    if (!userServiceClient.userExists(creatorId)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of("error", "Invalid creator", 
                        "message", "Creator does not exist or is inactive"));
    }
    // ...
}
```

**Problem:**
- If user-service is down → all uploads fail
- No fallback or cache check
- Tight coupling between services

**Current Mitigation:**
- UserSyncReceiverController maintains local cache
- Cache populated via webhooks from user-service
- But userExists() doesn't check cache first!

**Impact:**
- Service degradation during user-service outages
- Unnecessary network calls when cache has data

**Solution:** Check cache before HTTP call

---

### Issue #3: Webhook Signature Validation Required ✅

**Location:** All webhook receiver controllers

**Current Implementation:**
```java
@PostMapping
public ResponseEntity<?> handleUserSyncEvent(
    @RequestHeader("X-Webhook-Signature") String signature,
    @RequestHeader(value = "X-Event-Type", required = false) String eventType,
    @RequestBody UserSyncEventPayload payload) {
    
    if (!verifySignature(payload, signature)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("error", "Invalid signature"));
    }
    // ...
}
```

**Status:** ✅ Properly implemented with HMAC-SHA256

**Validation Chain:**
1. Check signature header present
2. Compute HMAC-SHA256(payload, secret)
3. Compare signatures
4. Reject if mismatch

**Good Practice!** This prevents:
- Unauthorized webhook calls
- Replay attacks
- Data tampering

---

### Issue #4: User Profile Creation Flow ⚠️

**Problem:** When user registers via auth-service:

**Expected Flow:**
```
User registers → auth-service
    ↓
Auth-service sends webhooks
    ├─> user-service (USER_REGISTERED)
    ├─> media-service (USER_REGISTERED)
    └─> messaging-service (USER_REGISTERED)
    ↓
User-service creates profile
    ↓
User-service sends webhooks
    ├─> media-service (USER_CREATED) 
    └─> messaging-service (USER_CREATED)
```

**Actual Behavior (Current):**
- Webhooks sometimes fail due to:
  - Service not ready
  - Network issues
  - Signature validation failures

**Result:**
- User exists in auth-service ✅
- User MISSING in other services ❌
- Uploads fail with 403 FORBIDDEN

**Solution:** Manual sync via scripts (already created)

---

### Issue #5: No Quota Validation Endpoint ⚠️

**Location:** `media-service/presentation/MediaController.java`

**Current Code:**
```java
UserQuotaDTO quota = userServiceClient.getUserQuota(creatorId);
if (!quota.canUpload(file.getSize())) {
    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
        .body(Map.of("error", "Quota exceeded"));
}
```

**Problem:**
The endpoint `GET /users/{id}/quota` is called but may not exist in user-service.

**Impact:**
- If endpoint missing → exception thrown
- Upload process interrupted
- No graceful fallback

**Solution:** Add quota endpoint or use default quota

---

### Issue #6: Messaging Service User Validation ✅

**Location:** `messaging-service/infrastructure/webhook/AuthEventHandler.java`

**Current Implementation:**
```java
private void handleUserRegistered(AuthEventPayload event) {
    String userIdStr = event.getUserId();
    Long userId = Long.parseLong(userIdStr);
    
    // Check if user already exists
    if (userRepository.existsByUserId(userId)) {
        log.info("User already exists, skipping");
        return;
    }
    
    // Create user
    User user = User.create(userId, username, email, name);
    userRepository.save(user);
}
```

**Status:** ✅ Properly validates duplicates

**Good Practice!** Prevents:
- Duplicate user entries
- Constraint violations
- Data corruption

---

## ✅ Required Validation Endpoints

### 1. user-service - Add `/users/{id}/exists` ⭐ CRITICAL

```java
@GetMapping("/{id}/exists")
@Operation(summary = "Check if user exists (lightweight)")
public ResponseEntity<Boolean> exists(@PathVariable Long id) {
    boolean exists = userService.exists(id);
    return ResponseEntity.ok(exists);
}
```

### 2. user-service - Add `/users/{id}/quota` ⭐ RECOMMENDED

```java
@GetMapping("/{id}/quota")
@Operation(summary = "Get user upload quota")
public ResponseEntity<UserQuotaDTO> getQuota(@PathVariable Long id) {
    UserQuotaDTO quota = userService.getQuota(id);
    return ResponseEntity.ok(quota);
}
```

### 3. media-service - Improve Creator Validation 🔧 OPTIMIZATION

```java
public boolean userExists(String userId) {
    // 1. Check local cache first (FAST!)
    if (userSyncCache != null && userSyncCache.isUserCached(userId)) {
        Map<String, Object> cached = userSyncCache.getCachedUser(userId);
        if (cached != null && Boolean.TRUE.equals(cached.get("active"))) {
            return true; // Found in cache
        }
    }
    
    // 2. Try lightweight exists endpoint
    try {
        String url = userServiceUrl + "/users/" + userId + "/exists";
        Boolean exists = restTemplate.getForObject(url, Boolean.class);
        if (exists != null) return exists;
    } catch (RestClientException e) {
        log.debug("Exists endpoint unavailable, using cache");
    }
    
    // 3. If cache has user but service is down, trust cache
    if (userSyncCache != null && userSyncCache.isUserCached(userId)) {
        log.warn("User-service unavailable, trusting cache for user {}", userId);
        return true;
    }
    
    return false; // User not found
}
```

---

## 📊 Validation Matrix

| Service | Validates | Method | Status | Priority |
|---------|-----------|--------|--------|----------|
| **Media Service** | Creator exists | HTTP + Cache | ⚠️ Needs optimization | HIGH |
| **Media Service** | Creator quota | HTTP call | ⚠️ Endpoint missing | MEDIUM |
| **Messaging Service** | User exists | MongoDB check | ✅ Working | - |
| **Feed Service** | User exists | Webhook cache | ✅ Working | - |
| **User Service** | Duplicate users | DB unique constraint | ✅ Working | - |
| **All Services** | Webhook signatures | HMAC-SHA256 | ✅ Working | - |

---

## 🚀 Recommendations

### Critical (Do Immediately)

1. **Add `/users/{id}/exists` endpoint to user-service**
   - Lightweight boolean response
   - No user data transfer
   - Fast database query (`SELECT EXISTS(...)`)

2. **Fix user profile sync issue**
   - Run manual sync script for existing users
   - Monitor webhook delivery
   - Add webhook retry logic

### Important (Do Soon)

3. **Optimize creator validation in media-service**
   - Check cache first
   - Fall back to HTTP
   - Trust cache if service unavailable

4. **Add `/users/{id}/quota` endpoint**
   - Return upload limits
   - Storage used/remaining
   - Max video size

5. **Add health check dependencies**
   - Services wait for dependencies before starting
   - Prevents webhook failures during startup

### Nice to Have

6. **Add circuit breaker pattern**
   - Prevent cascading failures
   - Fast fail when service down
   - Automatic recovery

7. **Add request validation**
   - Use @Valid annotations
   - Validate all request parameters
   - Return clear error messages

8. **Add rate limiting**
   - Prevent abuse
   - Per-user upload limits
   - API quotas

---

## 🔧 Implementation Guide

### Step 1: Add Exists Endpoint to User-Service

**File:** `user-service/src/main/java/com/pm/userservice/domain/user/UserController.java`

```java
@GetMapping("/{id}/exists")
@Operation(summary = "Check if user exists")
public ResponseEntity<Boolean> exists(@PathVariable Long id) {
    boolean exists = userRepository.existsById(id);
    return ResponseEntity.ok(exists);
}
```

**File:** `user-service/src/main/java/com/pm/userservice/infrastructure/repository/UserRepository.java`

```java
boolean existsById(Long id);
```

### Step 2: Add Quota Endpoint to User-Service

**File:** `user-service/src/main/java/com/pm/userservice/domain/user/UserController.java`

```java
@GetMapping("/{id}/quota")
@Operation(summary = "Get user upload quota")
public ResponseEntity<UserQuotaDTO> getQuota(@PathVariable Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("User not found"));
    
    UserQuotaDTO quota = new UserQuotaDTO();
    quota.setUserId(id);
    quota.setMaxStorageBytes(10L * 1024 * 1024 * 1024); // 10GB
    quota.setUsedStorageBytes(user.getStorageUsed());
    quota.setMaxVideoSizeBytes(500L * 1024 * 1024); // 500MB
    quota.setMaxVideos(1000);
    quota.setUploadedVideos(user.getVideoCount());
    
    return ResponseEntity.ok(quota);
}
```

### Step 3: Optimize Media-Service Validation

Update `UserServiceClient.userExists()` to check cache first (see code above)

---

## 📝 Testing Checklist

- [ ] Test `/users/{id}/exists` with existing user
- [ ] Test `/users/{id}/exists` with non-existent user
- [ ] Test `/users/{id}/quota` endpoint
- [ ] Test media upload with valid creator
- [ ] Test media upload with invalid creator (should return 403)
- [ ] Test media upload when user-service is down (should use cache)
- [ ] Test webhook signature validation
- [ ] Test quota exceeded scenario

---

## 🎯 Summary

### Identified Issues: 6

1. ❌ Missing `/users/{id}/exists` endpoint
2. ⚠️  Creator validation doesn't check cache first
3. ✅ Webhook signatures properly validated
4. ⚠️  User profile sync failures
5. ⚠️  Missing `/users/{id}/quota` endpoint
6. ✅ Messaging service validation working

### Critical Fixes Needed: 2

1. Add `/users/{id}/exists` endpoint
2. Optimize creator validation to use cache

### Scripts Already Created: 3

1. `simple-fix-403.sh` - Manual user sync
2. `fix-403-create-user.sh` - Webhook-based sync
3. `auto-register-demo-user.sh` - Full registration flow

---

**Status:** ✅ ANALYSIS COMPLETE  
**Next Action:** Implement missing endpoints  
**Priority:** HIGH - Affects production uploads

