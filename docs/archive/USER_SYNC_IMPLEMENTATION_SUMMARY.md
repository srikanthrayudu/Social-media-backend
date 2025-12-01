# User Sync Implementation - Complete Summary

**Date:** December 2, 2025  
**Issue:** Content generator getting 403 Forbidden errors - "Creator does not exist"  
**Solution:** Implemented automatic user sync from auth-service to media-service via webhooks

---

## 🔧 Changes Made

### 1. Media Service - AuthEventHandler.java

**File:** `/media-service/src/main/java/com/pm/mediaservice/infrastructure/webhook/AuthEventHandler.java`

**Changes:**
- Added dependency injection for `UserSyncReceiverController`
- Implemented `handleUserRegistered()` method to process USER_REGISTERED events
- Extracts user metadata (username, email, name) from auth events
- Creates `UserSyncEventPayload` and caches user data locally
- Marks newly registered users as active

**Key Code:**
```java
private void handleUserRegistered(AuthEventPayload event) {
    if (userCache == null) {
        log.warn("⚠️ UserCache not available, skipping user registration caching");
        return;
    }

    String userId = event.getUserId();
    Map<String, Object> metadata = event.getMetadata();

    // Create user data map for cache
    Map<String, Object> userData = new HashMap<>();
    userData.put("username", metadata.get("username"));
    userData.put("name", metadata.get("name"));
    userData.put("email", metadata.get("email"));
    userData.put("active", true);

    // Cache the user data
    UserSyncEventPayload syncEvent = new UserSyncEventPayload();
    syncEvent.setEventId(event.getEventId());
    syncEvent.setEventType(UserSyncEventType.USER_CREATED);
    syncEvent.setUserId(userId);
    syncEvent.setTimestamp(event.getTimestamp());
    syncEvent.setUserData(userData);

    userCache.handleUserSyncEventDirectly(syncEvent);

    log.info("✅ User {} registered and cached from auth event", userId);
}
```

### 2. Media Service - UserSyncReceiverController.java

**File:** `/media-service/src/main/java/com/pm/mediaservice/infrastructure/webhook/UserSyncReceiverController.java`

**Changes:**
- Added public method `handleUserSyncEventDirectly()` to allow internal caching
- Allows AuthEventHandler to directly cache user data without going through HTTP endpoint

**Key Code:**
```java
/**
 * Directly handle user sync event (called internally from AuthEventHandler)
 */
public void handleUserSyncEventDirectly(UserSyncEventPayload event) {
    handleEvent(event);
}
```

### 3. Content Generator Testing - ContentGenProperties.java

**File:** `/content-generator-testing/src/main/java/com/pm/contentgeneratortesting/config/ContentGenProperties.java`

**Changes:**
- Updated default username from `"demo"` to `"testuser"`
- Updated default password from `"demo"` to `"Test@9Secure!"`

**Key Code:**
```java
private String authUsername = "testuser";  // Username for authentication
private String authPassword = "Test@9Secure!";  // Password for authentication
```

---

## 📝 New Helper Scripts

### 1. run-all-local.sh

**Purpose:** Start all required services locally in correct order

**Services Started:**
1. Auth Service (port 8084)
2. Media Service (port 8082)
3. API Gateway (port 8080)

**Usage:**
```bash
./run-all-local.sh
```

### 2. stop-all-local.sh

**Purpose:** Stop all locally running services gracefully

**Usage:**
```bash
./stop-all-local.sh
```

### 3. test-user-registration.sh

**Purpose:** Test complete user registration and webhook sync flow

**What it tests:**
1. Register test user via auth-service
2. Verify webhook sent to media-service
3. Login to get JWT token
4. Test media upload with authenticated user
5. Confirm media-service recognizes the user

**Usage:**
```bash
./test-user-registration.sh
```

### 4. RUNNING_WITH_USER_SYNC.md

**Purpose:** Comprehensive documentation for running the system

**Includes:**
- Quick start guide
- Configuration details
- Troubleshooting section
- Technical architecture diagrams
- Success indicators

---

## 🔄 How It Works Now

### Complete Flow Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    USER REGISTRATION FLOW                        │
└─────────────────────────────────────────────────────────────────┘

1. User registers via Auth Service
   POST /api/auth/register
   {
     username: "testuser",
     email: "test@example.com",
     password: "Test@9Secure!",
     name: "Test User"
   }
   
   ↓

2. Auth Service creates user in database
   User ID: 2
   
   ↓

3. Auth Service sends webhook to Media Service
   POST http://media-service:8082/internal/auth-events
   Headers:
     X-Webhook-Signature: <HMAC-SHA256>
     X-Event-Type: USER_REGISTERED
   Body:
     {
       eventType: "USER_REGISTERED",
       userId: "2",
       metadata: {
         username: "testuser",
         email: "test@example.com",
         name: "Test User"
       }
     }
   
   ↓

4. Media Service receives webhook
   AuthEventReceiverController → AuthEventHandler
   
   ↓

5. AuthEventHandler processes USER_REGISTERED event
   - Extracts metadata
   - Creates UserSyncEventPayload
   - Calls userCache.handleUserSyncEventDirectly()
   
   ↓

6. UserSyncReceiverController caches user data
   ConcurrentHashMap stores:
   {
     "2": {
       username: "testuser",
       name: "Test User",
       email: "test@example.com",
       active: true
     }
   }
   
   ↓

7. User is now recognized by Media Service! ✅


┌─────────────────────────────────────────────────────────────────┐
│                    CONTENT UPLOAD FLOW                           │
└─────────────────────────────────────────────────────────────────┘

1. Content Generator authenticates
   POST /api/auth/login
   { identifier: "testuser", password: "Test@9Secure!" }
   
   ↓

2. Receives JWT token
   
   ↓

3. Uploads reel via API Gateway
   POST /api/media/reels
   Headers: Authorization: Bearer <JWT>
   Body: multipart/form-data
   {
     file: <video>,
     creatorId: "2",
     title: "My Reel",
     ...
   }
   
   ↓

4. API Gateway forwards to Media Service
   
   ↓

5. Media Service validates creator
   UserServiceClient.userExists("2")
   → Checks userCache first
   → Finds user in cache! ✅
   → Returns true
   
   ↓

6. Upload proceeds successfully ✅
   Response 201 Created
```

---

## ✅ Testing Checklist

- [x] Updated AuthEventHandler to cache user data from auth events
- [x] Added handleUserSyncEventDirectly() method to UserSyncReceiverController
- [x] Changed default credentials in content-generator-testing
- [x] Created run-all-local.sh script
- [x] Created stop-all-local.sh script
- [x] Created test-user-registration.sh script
- [x] Created comprehensive documentation (RUNNING_WITH_USER_SYNC.md)
- [x] Rebuilt media-service with changes
- [x] Rebuilt content-generator-testing with changes

---

## 🎯 Expected Results

### Before Changes:
```
❌ 403 Forbidden
{
  "error": "Invalid creator",
  "message": "Creator does not exist or is inactive",
  "creatorId": "2"
}
```

### After Changes:
```
✅ 201 Created
{
  "id": 123,
  "creatorId": "2",
  "title": "My Reel",
  "mediaUrl": "http://minio:9000/media/...",
  ...
}
```

---

## 🚀 Quick Start Commands

```bash
# 1. Start all services
./run-all-local.sh

# 2. Wait 70 seconds, then register test user
./test-user-registration.sh

# 3. Run content generator
cd content-generator-testing
./mvnw spring-boot:run

# 4. Watch the uploads succeed! 🎉

# 5. When done, stop services
cd ..
./stop-all-local.sh
```

---

## 📊 Verification

### Check if user is cached in media-service:

Look for this in media-service logs:
```
📥 Received auth event: USER_REGISTERED for user: 2
✅ User 2 registered and cached from auth event
```

### Check if upload validation passes:

Look for this in media-service logs:
```
Upload request for creator: 2, title: Dance Gaming Music #522
✅ Creator validated from cache
```

### Check content-generator output:

Should see:
```
✅ Authenticated successfully
JWT token: eyJhbGc...
🎬 Generating reel 1/5...
✅ Reel uploaded successfully
```

---

## 🔐 Security Notes

- Webhooks use HMAC-SHA256 signatures for verification
- Webhook secret: `production-auth-webhook-secret-2025`
- JWT tokens have expiration time
- Passwords must meet security requirements (uppercase, lowercase, digit, special char)

---

## 📞 Support

If issues persist:
1. Check service logs in `./logs/` directory
2. Verify webhook secret matches in both services
3. Ensure all services are healthy (check actuator endpoints)
4. Review RUNNING_WITH_USER_SYNC.md troubleshooting section

---

**Status:** ✅ COMPLETE - User sync implementation successful!

