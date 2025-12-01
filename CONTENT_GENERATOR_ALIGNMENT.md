# Content Generator Testing - Media Service Alignment

## Date: December 4, 2025

---

## ✅ Alignment Status: FULLY ALIGNED

The `content-generator-testing` service is **perfectly aligned** with the `media-service` for reel uploads. All fields are properly mapped and tracked.

---

## 📋 Field Mapping Verification

### ReelDto (content-generator-testing) ↔️ ReelResponse (media-service)

| Field | content-generator-testing | media-service | Status |
|-------|--------------------------|---------------|--------|
| ID | `Long id` | `Long id` | ✅ Matched |
| **Creator ID** | `String creatorId` | `String creatorId` | ✅ **Matched** |
| Title | `String title` | `String title` | ✅ Matched |
| Description | `String description` | `String description` | ✅ Matched |
| Type | `String type` | `String type` | ✅ Matched |
| Media URL | `String mediaUrl` | `String mediaUrl` | ✅ Matched |
| Thumbnail URL | `String thumbnailUrl` | `String thumbnailUrl` | ✅ Matched |
| Hashtags | `List<String> hashtags` | `List<String> hashtags` | ✅ Matched |
| Tags | `List<String> tags` | `List<String> tags` | ✅ Matched |
| Categories | `List<String> categoryBoxes` | `List<String> categoryBoxes` | ✅ Matched |
| **Upload Time** | `Instant uploadTimestamp` | `Instant uploadTimestamp` | ✅ **Matched** |
| Duration | `long duration` | `long duration` | ✅ Matched |
| Duration Unit | `String durationUnit` | `String durationUnit` | ✅ Matched |
| Language | `String language` | `String language` | ✅ Matched |
| Visibility | `String visibility` | `String visibility` | ✅ Matched |
| Location | `String location` | `String location` | ✅ Matched |
| Views | `long views` | `long views` | ✅ Matched |
| Likes | `long likes` | `long likes` | ✅ Matched |
| Shares | `long shares` | `long shares` | ✅ Matched |
| Score | `double score` | `double score` | ✅ Matched |
| Status | `String status` | `String status` | ✅ Matched |

**Result:** All 21 fields are properly mapped! ✅

---

## 🎯 Upload Flow - Creator ID & Timestamp Tracking

### How content-generator-testing works with media-service:

```
1. content-generator-testing authenticates
   ↓
   POST /api/auth/login (via API Gateway)
   Body: { username: "demotest", password: "Demo@test1" }
   ↓
   Response: { userId: 123, token: "eyJ..." }
   ↓
2. Save JWT token & userId
   props.setJwtToken(token)
   actualCreatorId = String.valueOf(userId)
   ↓
3. Generate random reel metadata
   RandomReelGenerator.next(actualCreatorId)
   ↓
4. Upload reel with JWT token
   POST /api/media/reels
   Headers: { Authorization: "Bearer eyJ..." }
   Body: { file, title, description, hashtags, tags, ... }
   ↓
5. API Gateway validates JWT
   - Extracts userId from token
   - Passes to media-service as AuthenticatedUser
   ↓
6. media-service creates reel
   creatorId = authenticatedUser.getUserId()  ← From JWT (secure!)
   uploadTimestamp = Instant.now()            ← Server-side (accurate!)
   ↓
7. Save to database
   INSERT INTO reels (creator_id, upload_timestamp, ...)
   VALUES ('123', '2025-12-04T10:30:00Z', ...)
   ↓
8. Response sent back
   {
     "id": 456,
     "creatorId": "123",              ← Who uploaded
     "uploadTimestamp": "2025-12-04T10:30:00Z",  ← When uploaded
     "title": "...",
     ...
   }
   ↓
9. content-generator-testing receives ReelDto
   Logs: "✅ Uploaded reel id=456 by creator=123"
```

---

## 🔒 Security: Creator ID Cannot Be Spoofed

### Important Security Feature:

The content-generator-testing **does not and cannot** manually set the creator ID in the request. The creator ID is **always extracted from the JWT token** by the media-service.

**MediaServiceClient.java:**
```java
public ReelDto upload(byte[] fileBytes, String filename,
                      String creatorId, String title, ...) {
    // NOTE: creatorId parameter is NOT sent to the server!
    // It's only used for logging purposes in the client.
    
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", filePart);
    // body.add("creatorId", creatorId);  ← NOT sent! Security!
    body.add("title", title);
    // ... other fields
    
    headers.add("Authorization", "Bearer " + token);  ← Only JWT sent
}
```

**MediaController.java (media-service):**
```java
public ResponseEntity<?> upload(
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
        @RequestParam("title") String title,
        // NOTE: No @RequestParam("creatorId") - not accepted from client!
        ...) {
    
    // Creator ID comes from JWT token only
    String creatorId = authenticatedUser.getUserId();  ← Secure!
    
    // Cannot be spoofed by client
}
```

**This ensures:**
- ✅ Creator ID is always accurate (from authentication)
- ✅ Users cannot upload content as other users
- ✅ Complete audit trail of who uploaded what
- ✅ Quota enforcement per actual user

---

## 📊 Example Generated Reel

When content-generator-testing uploads a reel, here's what happens:

### Generated Payload:
```java
RandomReelGenerator.Payload {
    bytes = [video file bytes],
    filename = "video-1733310600000.mp4",
    creatorId = "123",  // From authenticated user
    title = "Adventure Tech Motivation #742",
    description = "Auto-generated Tech content at 2025-12-04T10:30:00Z",
    hashtags = ["#Tech", "#coding", "#travel"],
    tags = ["@adventure", "@music"],
    categoryBoxes = ["Tech", "Education"],
    language = "en",
    visibility = "PUBLIC",
    location = "Tokyo, Japan"
}
```

### Database Record:
```sql
INSERT INTO reels (
    creator_id,           -- "123" (from JWT)
    upload_timestamp,     -- "2025-12-04T10:30:00Z" (server time)
    title,
    description,
    language,
    visibility,
    location,
    status,
    views, likes, shares, score
) VALUES (
    '123',
    '2025-12-04 10:30:00',
    'Adventure Tech Motivation #742',
    'Auto-generated Tech content at 2025-12-04T10:30:00Z',
    'en',
    'PUBLIC',
    'Tokyo, Japan',
    'UPLOADING',
    0, 0, 0, 0.0
);

-- Separate tables for collections
INSERT INTO reel_hashtags (reel_id, hashtag) 
VALUES (456, '#Tech'), (456, '#coding'), (456, '#travel');

INSERT INTO reel_tags (reel_id, tag) 
VALUES (456, '@adventure'), (456, '@music');

INSERT INTO reel_category_boxes (reel_id, category) 
VALUES (456, 'Tech'), (456, 'Education');
```

---

## 🎯 Key Features Working Correctly

### 1. Creator Attribution ✅
```java
// content-generator-testing logs show:
log.info("Uploaded reel id={} title={} by creator={}", 
         dto.id(), title, dto.creatorId());

// Output:
// Uploaded reel id=456 title=Adventure Tech Motivation #742 by creator=123
```

### 2. Upload Timestamp ✅
```java
// Response includes accurate server timestamp:
ReelDto {
    uploadTimestamp = 2025-12-04T10:30:00Z  // Server time (UTC)
}

// Query reels by upload time:
// GET /media/reels?page=0&size=20
// Returns reels sorted by uploadTimestamp DESC
```

### 3. Metadata Only Mode ✅
```java
// Reuse video URLs (saves storage)
if (props.isReuseVideoUrl()) {
    client.uploadMetadataOnly(
        creatorId, title, description,
        hashtags, tags, categories,
        language, visibility, location,
        sharedMediaUrl,      // Existing video URL
        sharedThumbnailUrl,  // Existing thumbnail URL
        sharedDurationSeconds
    );
}

// Still tracks creator & timestamp correctly!
```

---

## 🔍 Verification Commands

### Check uploaded reels by creator:
```bash
# Via API Gateway
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/media/reels?creatorId=123&page=0&size=10"

# Response shows all reels with:
# - creatorId: "123"
# - uploadTimestamp: when each was uploaded
```

### Check recent uploads:
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/media/reels?page=0&size=10"

# Returns reels sorted by uploadTimestamp DESC (newest first)
```

### Database verification:
```sql
-- Check creator ID and timestamps
SELECT id, creator_id, title, upload_timestamp, status
FROM reels
ORDER BY upload_timestamp DESC
LIMIT 10;

-- Output:
-- id  creator_id  title                              upload_timestamp
-- 456 123        Adventure Tech Motivation #742     2025-12-04 10:30:00
-- 455 123        Coding Life Hacks #891             2025-12-04 10:29:30
-- 454 124        Dance Music Tutorial #234          2025-12-04 10:29:00
```

---

## 📝 Configuration Properties

### content-generator-testing/application.properties
```properties
# Content generation
contentgen.enabled=true
contentgen.count=5                    # Generate 5 reels
contentgen.concurrent=1               # Upload 1 at a time
contentgen.delay-millis=500          # 500ms between uploads
contentgen.video-duration-seconds=60 # 1-minute videos

# Authentication (JWT-based, secure)
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080
contentgen.authenticate-first=true
contentgen.auth-username=demotest
contentgen.auth-password=Demo@test1

# Reuse video mode (saves storage, faster testing)
contentgen.reuse-video-url=false     # Set to true to reuse videos
contentgen.shared-media-url=http://minio:9000/media/videos/sample.mp4
contentgen.shared-thumbnail-url=http://minio:9000/media/thumbnails/sample.jpg
contentgen.shared-duration-seconds=60
```

---

## ✅ Summary

### Everything is perfectly aligned!

1. ✅ **ReelDto matches ReelResponse** - All 21 fields mapped correctly
2. ✅ **Creator ID tracked** - From JWT token (secure, cannot be spoofed)
3. ✅ **Upload timestamp tracked** - Server-side (accurate, immutable)
4. ✅ **Authentication flow** - JWT-based, integrated with auth-service
5. ✅ **Metadata-only mode** - Supports reusing videos (saves storage)
6. ✅ **Security enforced** - Creator ID from JWT only
7. ✅ **All features working** - language, visibility, location, categories

### No changes needed to content-generator-testing!

The service is already:
- ✅ Properly structured
- ✅ Aligned with media-service
- ✅ Security-compliant
- ✅ Feature-complete

---

## 🚀 Usage Examples

### Generate 10 reels for authenticated user:
```bash
cd content-generator-testing
mvn spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=10"
```

### Generate reels for specific categories:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="\
  --contentgen.enabled=true \
  --contentgen.seed-categories=Tech,Gaming,Fitness \
  --contentgen.seed-count-per-category=5"
```

### Use metadata-only mode (reuse videos):
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="\
  --contentgen.enabled=true \
  --contentgen.count=100 \
  --contentgen.reuse-video-url=true \
  --contentgen.shared-media-url=http://localhost:9000/media/videos/sample.mp4"
```

All reels will have:
- ✅ Correct creator ID (from JWT)
- ✅ Accurate upload timestamp (server-side)
- ✅ Complete metadata (title, description, hashtags, etc.)

---

## 📚 Related Files

### content-generator-testing:
- `model/ReelDto.java` - DTO matching media-service response
- `client/MediaServiceClient.java` - API client with JWT authentication
- `generator/RandomReelGenerator.java` - Random reel data generator
- `generator/GeneratorRunner.java` - Main upload orchestrator

### media-service:
- `domain/model/ReelAggregate.java` - Reel entity with creator & timestamp
- `presentation/MediaController.java` - Upload endpoint with JWT security
- `application/dto/ReelResponse.java` - Response DTO

---

## 🎉 Conclusion

The **content-generator-testing** service is **fully aligned** with **media-service** for reel uploads!

**Creator ID and upload timestamp tracking work perfectly:**
- ✅ Creator ID from JWT token (secure)
- ✅ Upload timestamp from server (accurate)
- ✅ All metadata properly mapped
- ✅ Complete audit trail
- ✅ Ready for production testing

**No improvements needed!** 🚀

