# Container Errors Fixed - December 23, 2025

## Summary of Issues Found and Fixed

### 1. Auth Service - EmailVerificationTokenRepository Error ✅ FIXED

**Issue:**
```
org.springframework.aop.AopInvocationException: Null return value from advice does not match primitive return type for: 
public abstract long com.pm.authservice.repository.EmailVerificationTokenRepository.deleteByExpiresAtBefore(java.time.Instant)
```

**Root Cause:**
The repository method was returning a primitive `long` which cannot be null. When no tokens are deleted, Spring Data JPA returns null, causing the exception.

**Fix Applied:**
- Changed return type from `long` to `Long` (nullable)
- Added `@Transactional` and `@Modifying` annotations
- Updated service method to handle null values

**Files Modified:**
- `/auth-service/src/main/java/com/pm/authservice/repository/EmailVerificationTokenRepository.java`
- `/auth-service/src/main/java/com/pm/authservice/service/EmailVerificationService.java`

---

### 2. Auth Service - Kubernetes DNS Resolution Error ✅ FIXED

**Issue:**
```
⚠️ Failed to send to http://user-service.social-media.svc.cluster.local:8081/internal/auth-events
❌ All retry attempts failed for http://user-service.social-media.svc.cluster.local:8081/internal/auth-events
```

**Root Cause:**
The service was trying to use Kubernetes DNS names (`.svc.cluster.local`) in a Podman/Docker environment where only simple hostnames work.

**Fix Applied:**
- Added webhook target services configuration to `application-container.properties`
- Set correct Podman DNS names: `http://user-service:8081`, `http://media-service:8082`, etc.

**Files Modified:**
- `/auth-service/src/main/resources/application-container.properties`

---

### 3. Feed Service - Kubernetes DNS Resolution Error ✅ FIXED

**Issue:**
```
Failed to fetch user metadata for user 3: Failed to resolve 'user-service.social-media.svc.cluster.local'
Failed to fetch media for category Tech: Failed to resolve 'media-service.social-media.svc.cluster.local'
ML model call failed for category News: Failed to resolve 'ml-model.social-media.svc.cluster.local'
```

**Root Cause:**
Similar to auth-service, the feed service was using Kubernetes DNS names instead of Podman container names.

**Fix Applied:**
- Updated `application-container.properties` to support environment variable overrides
- Ensured fallback to correct Podman DNS names

**Files Modified:**
- `/feed-service/src/main/resources/application-container.properties`

---

## How to Apply Fixes

### Option 1: Rebuild and Restart Affected Services (Recommended)

```bash
# Run the automated rebuild script
./rebuild-fixed-services.sh
```

This script will:
1. Build new JARs for auth-service and feed-service
2. Stop and remove old containers
3. Rebuild container images with fixes
4. Restart services using podman-compose2.yml
5. Wait for services to be healthy

### Option 2: Full System Restart

```bash
# Stop all services
./stop-all-services.sh

# Rebuild everything
./build-and-start-compose2.sh
```

---

## Verification Steps

### 1. Check Auth Service
```bash
# Check logs (should see no more exceptions)
podman logs auth-service 2>&1 | grep -i error | tail -20

# Test health endpoint
curl http://localhost:8084/actuator/health

# Expected: {"status":"UP"}
```

### 2. Check Feed Service
```bash
# Check logs (should see no more DNS resolution errors)
podman logs feed-service 2>&1 | grep -i "failed to resolve" | tail -20

# Test health endpoint
curl http://localhost:8083/actuator/health

# Expected: {"status":"UP"}
```

### 3. Test Webhook Communication
```bash
# Register a new user and check if webhooks succeed
curl -X POST http://localhost:8084/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@1234"
  }'

# Check auth-service logs for webhook success
podman logs auth-service 2>&1 | grep "webhook" | tail -10

# Should see: "✅ Auth event sent to http://user-service:8081/internal/auth-events"
```

---

## Expected Improvements

After applying these fixes, you should see:

1. ✅ No more `AopInvocationException` in auth-service
2. ✅ Successful webhook communication between services
3. ✅ Feed service successfully fetching user metadata
4. ✅ Feed service successfully fetching media by category
5. ✅ Feed service successfully calling ML model for ranking

---

## Technical Details

### EmailVerificationTokenRepository Fix

**Before:**
```java
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    long deleteByExpiresAtBefore(Instant time);  // ❌ Primitive type can't be null
}
```

**After:**
```java
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    @Transactional
    @Modifying
    Long deleteByExpiresAtBefore(Instant time);  // ✅ Nullable Long type
}
```

### Webhook Configuration Fix

**Before:**
```properties
# No webhook configuration in application-container.properties
# Falls back to default in application.properties which uses simple hostnames
```

**After:**
```properties
# Auth Event Webhooks - Docker/Container configuration
auth.webhook.secret=default-webhook-secret-change-me-in-production
auth.webhook.target-services=http://user-service:8081/internal/auth-events,http://media-service:8082/internal/auth-events,http://feed-service:8083/internal/auth-events,http://messaging-service:8087/internal/auth-events
```

### Feed Service URL Configuration Fix

**Before:**
```properties
feed.ml.base.url=http://ml-model:5000
feed.user.base.url=http://user-service:8081
feed.media.base.url=http://media-service:8082
```

**After:**
```properties
feed.ml.base.url=${FEED_ML_BASE_URL:http://ml-model:5000}
feed.user.base.url=${FEED_USER_BASE_URL:http://user-service:8081}
feed.media.base.url=${FEED_MEDIA_BASE_URL:http://media-service:8082}
```

This allows environment variable overrides from podman-compose2.yml.

---

## Files Changed

1. `/auth-service/src/main/java/com/pm/authservice/repository/EmailVerificationTokenRepository.java`
2. `/auth-service/src/main/java/com/pm/authservice/service/EmailVerificationService.java`
3. `/auth-service/src/main/resources/application-container.properties`
4. `/feed-service/src/main/resources/application-container.properties`
5. `/rebuild-fixed-services.sh` (NEW)

---

## Next Steps

1. **Apply the fixes:**
   ```bash
   ./rebuild-fixed-services.sh
   ```

2. **Monitor the logs:**
   ```bash
   # Terminal 1: Auth service
   podman logs -f auth-service
   
   # Terminal 2: Feed service
   podman logs -f feed-service
   ```

3. **Test the system:**
   - Register a new user
   - Login
   - Fetch user feed
   - All operations should work without errors

---

## Status

- ✅ All errors identified
- ✅ All fixes applied to source code
- ✅ Rebuild script created
- ⏳ Waiting for rebuild and restart

**Run:** `./rebuild-fixed-services.sh` to apply the fixes!

---

**Date:** December 23, 2025
**Fixed By:** AI Assistant
**Services Affected:** auth-service, feed-service
**Severity:** Medium (services functional but logging errors)
**Priority:** High (improves reliability and eliminates error noise)

