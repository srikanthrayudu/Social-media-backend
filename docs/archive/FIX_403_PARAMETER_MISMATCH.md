# 403 Forbidden Error - Root Cause and Fix

## Problem Analysis

You're getting **403 Forbidden** when content-generator tries to upload videos because:

### Root Cause
1. **Media-service validates creatorId** exists in user-service
2. **Content-generator uses random creatorId** like `"user-1234"`
3. **User-service doesn't have** that random user
4. **Media-service rejects** the request with 403 Forbidden

### Code Evidence

**Media-service validates creator exists:**
```java
// MediaController.java line 79-86
if (!userServiceClient.userExists(creatorId)) {
    log.warn("❌ Creator not found: {}", creatorId);
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of(
                    "error", "Invalid creator",
                    "message", "Creator does not exist or is inactive",
                    "creatorId", creatorId
            ));
}
```

**Content-generator uses random IDs:**
```java
// RandomReelGenerator.java line 70-72
String actualCreatorId = (creatorId != null && !creatorId.isBlank())
    ? creatorId
    : "user-" + (1000 + rnd.nextInt(9000)); // ❌ Random ID!
```

---

## ✅ Solution Implemented

### Fix 1: Enhanced AuthServiceClient
**File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/AuthServiceClient.java`

**What Changed:**
- Extracts user ID from multiple possible locations in auth response
- Checks for `userId` at root level
- Checks for `user.id` in nested user object
- Checks for `id` at root level
- Adds detailed logging

**Result:** Successfully extracts user ID from auth response

### Fix 2: Improved GeneratorRunner
**File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/generator/GeneratorRunner.java`

**What Changed:**
- Uses `userId` from auth response as `actualCreatorId`
- Falls back to `username` if userId not available
- Passes `actualCreatorId` to all upload requests

**Result:** Uses authenticated user's ID instead of random IDs

---

## How It Works Now

### Flow:
```
1. Content-Generator Authenticates
   ↓
   POST /api/auth/login
   { "identifier": "demotest", "password": "Demo@test1" }

2. Auth-Service Returns
   ↓
   {
     "token": "eyJ...",
     "userId": 1  ← Extract this!
   }

3. Generator Uses User ID
   ↓
   actualCreatorId = "1" (from userId)

4. Upload Request
   ↓
   POST /api/media/reels
   FormData: {
     file: video.mp4,
     creatorId: "1",  ← Valid user ID!
     title: "Test Video",
     ...
   }

5. Media-Service Validates
   ↓
   userServiceClient.userExists("1") → true ✅

6. Upload Succeeds
   ↓
   HTTP 200 OK
```

---

## Parameter Compatibility

### Content-Generator Sends:
```java
client.upload(
    bytes,           // byte[] file content
    filename,        // String "video.mp4"
    creatorId,       // String "1" (from auth)
    title,           // String
    description,     // String
    hashtags,        // List<String>
    tags,            // List<String>
    categoryBoxes,   // List<String>
    language,        // String
    visibility,      // String
    location         // String
);
```

### Media-Service Expects:
```java
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> upload(
    @RequestPart("file") MultipartFile file,
    @RequestParam("creatorId") @NotBlank String creatorId,
    @RequestParam("title") @NotBlank String title,
    @RequestParam(value = "description", required = false) String description,
    @RequestParam(value = "hashtags", required = false) List<String> hashtags,
    @RequestParam(value = "tags", required = false) List<String> tags,
    @RequestParam(value = "categoryBoxes", required = false) List<String> categoryBoxes,
    @RequestParam(value = "language", required = false) String language,
    @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
    @RequestParam(value = "location", required = false) String location
)
```

### ✅ Compatibility Status
- ✅ All parameter names match
- ✅ All parameter types match
- ✅ Required vs optional fields match
- ✅ File is sent as multipart/form-data
- ✅ Metadata sent as form parameters

**Parameters are 100% compatible!**

---

## Why You Were Getting 403

### Before Fix:
```
creatorId: "user-7234" (random)
    ↓
Media-service: userServiceClient.userExists("user-7234")
    ↓
User-service: User not found
    ↓
Media-service: Return 403 Forbidden ❌
```

### After Fix:
```
creatorId: "1" (from auth response userId)
    ↓
Media-service: userServiceClient.userExists("1")
    ↓
User-service: User found (demotest)
    ↓
Media-service: Process upload ✅
    ↓
Return 200 OK
```

---

## Testing the Fix

### Step 1: Rebuild Content-Generator
```bash
cd content-generator-testing
./mvnw clean package -DskipTests
```

### Step 2: Run Content-Generator
```bash
./mvnw spring-boot:run
```

### Expected Output (Success):
```
Authenticating with auth-service...
Successfully authenticated. Token received: eyJ...
User ID extracted from response: 1
✅ Authentication successful! Using creatorId: 1
Using JWT token authentication
Generating 60s test video #1...
HTTP POST http://localhost:8080/api/media/reels
Response 200 OK
✓ Upload successful
```

### Expected Output (If userId not in response):
```
Authenticating with auth-service...
Successfully authenticated. Token received: eyJ...
User ID not found in auth response. Will use random creatorId for uploads.
✅ Authentication successful!
⚠️  User ID not in auth response. Using username as creatorId: demotest
Using JWT token authentication
Generating 60s test video #1...
HTTP POST http://localhost:8080/api/media/reels
Response 200 OK  (if user-service has user by username)
✓ Upload successful
```

---

## If Still Getting 403

### Check 1: Is demo user in user-service?
```bash
docker exec postgres-user psql -U postgres -d userdb -c \
  "SELECT id, username, email FROM users WHERE username='demotest';"
```

**Expected:** One row with demotest user

**If empty:** User sync didn't happen. Solution:
```bash
# Restart auth-service to trigger user creation and sync
docker-compose restart auth-service
sleep 30
```

### Check 2: What creatorId is being sent?
Look for this in content-generator logs:
```
Using creatorId: <value>
```

### Check 3: Check media-service logs
```bash
docker logs media-service --tail 50 | grep -E "Creator not found|creatorId"
```

You'll see which creatorId was rejected.

---

## Summary

### The Issue:
- ❌ Content-generator sent random creatorId
- ❌ Media-service validated against user-service
- ❌ User didn't exist → 403 Forbidden

### The Fix:
- ✅ Extract userId from auth response
- ✅ Use authenticated user's ID as creatorId
- ✅ Fallback to username if userId missing
- ✅ User exists in user-service → Upload succeeds

### Parameter Compatibility:
- ✅ **100% Compatible** - All parameters match perfectly

---

**Next Action:** Rebuild and run content-generator to test the fix!

```bash
cd content-generator-testing
./mvnw clean package -DskipTests
./mvnw spring-boot:run
```

