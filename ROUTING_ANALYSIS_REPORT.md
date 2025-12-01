# Complete Routing Analysis Report

**Date**: December 18, 2025

## Summary

I've analyzed all microservices and found **6 routing problems** across your backend:

### ❌ Critical Issues Found:
1. **User Service - Settings Controller** (MISMATCH)
2. **User Service - Preferences Controller** (MISMATCH)
3. **User Service - Account Controller** (MISMATCH)
4. **Feed Service** (INCORRECT StripPrefix)
5. **Messaging Service - MessageController** (POTENTIAL ISSUE)
6. **Media Service - No route for `/media/posts`**

---

## Detailed Analysis

### 1. ❌ **User Service - Settings Controller**

**Problem**: The controller has `/api/users/{userId}/settings` but the gateway strips `/api` only.

**Controller Mapping**:
```java
@RequestMapping("/api/users/{userId}/settings")
```

**API Gateway Route**:
```yaml
- id: user-settings
  uri: lb://user-service
  predicates:
    - Path=/api/settings/**
  filters:
    - StripPrefix=1  # Strips /api → sends /settings/**
```

**What Happens**:
- Request: `/api/settings/1`
- After StripPrefix=1: `/settings/1`
- Controller expects: `/api/users/1/settings`
- **Result**: 404 Not Found ❌

**Solution**: Controller should use `@RequestMapping("/settings")` instead.

---

### 2. ❌ **User Service - Preferences Controller**

**Problem**: Similar mismatch - controller doesn't include `/api` in its path.

**Controller Mapping**:
```java
@RequestMapping("/users/{userId}/preferences")
```

**API Gateway Route**:
```yaml
- id: user-preferences
  uri: lb://user-service
  predicates:
    - Path=/api/preferences/**
  filters:
    - StripPrefix=1  # Strips /api → sends /preferences/**
```

**What Happens**:
- Request: `/api/preferences/1`
- After StripPrefix=1: `/preferences/1`
- Controller expects: `/users/1/preferences`
- **Result**: 404 Not Found ❌

**Solution**: Either:
- Change gateway route to `/api/users/{userId}/preferences/**` with StripPrefix=2
- OR change controller to `@RequestMapping("/preferences")`

---

### 3. ❌ **User Service - Account Controller**

**Problem**: Controller uses `/accounts` but gateway expects `/api/account`.

**Controller Mapping**:
```java
@RequestMapping("/accounts")
```

**API Gateway Route**:
```yaml
- id: user-account
  uri: lb://user-service
  predicates:
    - Path=/api/account/**
  filters:
    - StripPrefix=1  # Strips /api → sends /account/**
```

**What Happens**:
- Request: `/api/account/1`
- After StripPrefix=1: `/account/1`
- Controller expects: `/accounts/1` (with 's')
- **Result**: 404 Not Found ❌

**Solution**: Either:
- Change gateway route to `/api/accounts/**`
- OR change controller to `@RequestMapping("/account")`

---

### 4. ❌ **Feed Service - Incorrect StripPrefix**

**Problem**: Feed service uses StripPrefix=2 but controller has NO base path.

**Controller Mapping**:
```java
@RequestMapping  // Empty base path!
public class FeedController {
    @GetMapping("/feed")
    @GetMapping("/recommend")
    @PostMapping("/interaction")
}
```

**API Gateway Route**:
```yaml
- id: feed-service
  uri: lb://feed-service
  predicates:
    - Path=/api/feed/**
  filters:
    - StripPrefix=2  # Strips /api/feed → sends /**
```

**What Happens**:
- Request: `/api/feed/feed?userId=1`
- After StripPrefix=2: `/feed?userId=1`
- Controller endpoint: `/feed`
- **Result**: Actually WORKS but path is redundant ✅

**Recommendation**: Change to StripPrefix=1 and controller should use `@RequestMapping("/feed")`:
- Request: `/api/feed?userId=1`
- After StripPrefix=1: `/feed?userId=1`
- Controller with `/feed` base: matches properly

---

### 5. ⚠️ **Messaging Service - MessageController**

**Potential Issue**: The message controller path is complex.

**Controller Mapping**:
```java
@RequestMapping("/api/conversations/{conversationId}/messages")
```

**API Gateway Route**:
```yaml
- id: messaging-service-api
  uri: lb://messaging-service
  predicates:
    - Path=/api/conversations/**,/api/messages/**
  filters:
    - StripPrefix=1  # Strips /api
```

**What Happens**:
- Request: `/api/conversations/123/messages`
- After StripPrefix=1: `/conversations/123/messages`
- Controller expects: `/api/conversations/123/messages`
- **Result**: 404 Not Found ❌

**Solution**: Controller should use `@RequestMapping("/conversations/{conversationId}/messages")` (without `/api`).

---

### 6. ❌ **Media Service - Missing Route for Posts**

**Problem**: PostController exists but has no gateway route.

**Controller Mapping**:
```java
@RequestMapping("/media/posts")
```

**API Gateway Route**:
```yaml
- id: media-service
  uri: lb://media-service
  predicates:
    - Path=/api/media/**
  filters:
    - StripPrefix=1  # Only handles /api/media/reels
```

**What Happens**:
- Request: `/api/media/posts`
- After StripPrefix=1: `/media/posts`
- Controller expects: `/media/posts`
- **Result**: Should work ✅

**But**: The route pattern `/api/media/**` should catch this. No issue here.

---

## Working Routes (✅ No Issues)

### Auth Service ✅
```java
@RequestMapping("/api/auth")
@RequestMapping("/api/webauthn")
```
```yaml
- Path=/api/auth/**    (no strip)
- Path=/api/webauthn/** (no strip)
```
**Status**: Perfect match ✅

### User Service - Users & Profiles ✅
```java
@RequestMapping("/users")
@RequestMapping("/profiles")
```
```yaml
- Path=/api/users/** → StripPrefix=1 → /users/**
- Path=/api/profiles/** → StripPrefix=1 → /profiles/**
```
**Status**: Perfect match ✅

### Media Service - Reels ✅
```java
@RequestMapping("/media/reels")
```
```yaml
- Path=/api/media/** → StripPrefix=1 → /media/**
```
**Status**: Perfect match ✅

### Messaging Service - Conversations ✅
```java
@RequestMapping("/api/conversations")  // Has /api prefix
```
```yaml
- Path=/api/conversations/** (no strip needed)
```
**Status**: Needs verification - controller already has `/api`

---

## Action Items

### Priority 1: Fix User Service Controllers

1. **SettingsController**: Remove `/api/users/{userId}` prefix
   ```java
   @RequestMapping("/settings")  // Changed from "/api/users/{userId}/settings"
   ```

2. **PreferencesController**: Change routing strategy
   - Option A: Fix controller
     ```java
     @RequestMapping("/preferences")  // Changed from "/users/{userId}/preferences"
     ```
   - Option B: Fix gateway route to match current controller path

3. **AccountController**: Rename to match gateway
   ```java
   @RequestMapping("/account")  // Changed from "/accounts" (remove 's')
   ```

### Priority 2: Fix Messaging Service

4. **MessageController**: Remove `/api` prefix
   ```java
   @RequestMapping("/conversations/{conversationId}/messages")
   ```

5. **ConversationController**: Remove `/api` prefix OR adjust gateway
   ```java
   @RequestMapping("/conversations")  // Changed from "/api/conversations"
   ```

### Priority 3: Optimize Feed Service

6. **FeedController**: Add base path and fix gateway
   ```java
   @RequestMapping("/feed")
   ```
   ```yaml
   filters:
     - StripPrefix=1  # Changed from 2
   ```

---

## Testing Commands

After fixes, test each endpoint:

```bash
# User Service
curl http://localhost:8080/api/users
curl http://localhost:8080/api/profiles/1
curl http://localhost:8080/api/account/1
curl http://localhost:8080/api/settings  # Need user ID
curl http://localhost:8080/api/preferences  # Need user ID

# Media Service
curl http://localhost:8080/api/media/reels
curl http://localhost:8080/api/media/posts

# Messaging Service
curl http://localhost:8080/api/conversations
curl http://localhost:8080/api/conversations/123/messages

# Feed Service
curl http://localhost:8080/api/feed?userId=1
curl http://localhost:8080/api/recommend?userId=1
```

---

## Root Cause

The main issue is **inconsistent use of `/api` prefix**:
- Some controllers include `/api` in their `@RequestMapping`
- Others don't include it, expecting the gateway to handle it
- This creates confusion about when to use StripPrefix

**Best Practice**: Controllers should NOT include `/api` prefix. Let the gateway handle external routing.

---

## Recommendation

**Standardize on this pattern**:
1. Gateway route: `/api/{service}/**`
2. Gateway filter: `StripPrefix=1` (removes `/api`)
3. Controller: `@RequestMapping("/{service}/...")`
4. Result: Clean, consistent routing

Example:
```
Client → /api/media/reels/1
Gateway → StripPrefix=1 → /media/reels/1
Controller @RequestMapping("/media/reels") → Match ✅
```

