# Comment Service Integration Guide

**Date:** December 25, 2025  
**Status:** ✅ **IMPLEMENTATION GUIDE**

---

## 🎯 Overview

The comment-service needs to integrate with other microservices to:
1. **Validate users** - Check if comment author exists
2. **Validate posts/reels** - Check if commented content exists  
3. **Enrich data** - Get user profiles for comment responses
4. **Update counters** - Increment comment counts on posts/reels
5. **Send notifications** - Notify content owners of new comments

---

## 🔗 Service Connections Needed

```
┌─────────────────────────────────────────────────────────────┐
│                    COMMENT SERVICE                           │
│                     (Port 8085)                              │
└─────────────────────────────────────────────────────────────┘
         ↓                      ↓                      ↓
    OUTBOUND              OUTBOUND               OUTBOUND
         ↓                      ↓                      ↓
┌──────────────┐      ┌──────────────┐      ┌──────────────┐
│ User Service │      │Media Service │      │Messaging Svc │
│   :8081      │      │   :8082      │      │   :8087      │
└──────────────┘      └──────────────┘      └──────────────┘
│ Validate user│      │Validate post│      │Send notif.   │
│ Get profile  │      │Increment cnt│      │New comment   │
└──────────────┘      └──────────────┘      └──────────────┘

         ↑
    INBOUND (via API Gateway)
         ↑
┌──────────────┐
│ API Gateway  │
│   :8080      │
└──────────────┘
│ Routes:      │
│ /api/v1/     │
│ comments/**  │
└──────────────┘
```

---

## 📋 Integration Requirements

### 1. **User-Service Integration**

**Why:** Validate comment authors and get user profiles

**Endpoints to Call:**
- `GET /internal/users/{userId}/exists` - Check if user exists
- `GET /internal/users/{userId}` - Get user profile

**Use Cases:**
- Before creating comment: Validate author ID
- When returning comments: Enrich with author username/avatar
- When listing comments: Include author details

---

### 2. **Media-Service Integration**

**Why:** Validate posts/reels and increment comment counters

**Endpoints to Call:**
- `GET /internal/media/{mediaId}/exists` - Check if post/reel exists
- `POST /internal/media/{mediaId}/increment/comments` - Increment comment count

**Use Cases:**
- Before creating comment: Validate mediaId exists
- After creating comment: Increment comment count on post/reel
- When deleting comment: Decrement comment count

---

### 3. **Messaging-Service Integration (Optional)**

**Why:** Send notifications when someone comments

**Endpoints to Call:**
- `POST /api/v1/internal/notifications` - Send notification

**Use Cases:**
- After creating comment: Notify content owner
- After reply to comment: Notify parent comment author

---

## 🛠️ Implementation Steps

### Step 1: Add Service URLs to Configuration ✅

**File:** `comment-service/src/main/resources/application.yml`

```yaml
# External Services Configuration
services:
  user-service:
    url: ${USER_SERVICE_URL:http://user-service:8081}
  media-service:
    url: ${MEDIA_SERVICE_URL:http://media-service:8082}
  messaging-service:
    url: ${MESSAGING_SERVICE_URL:http://messaging-service:8087}
```

---

### Step 2: Create External Service Clients ✅

#### A. UserServiceClient

**File:** `comment-service/src/main/java/com/example/commentservice/infrastructure/external/UserServiceClient.java`

**Methods:**
```java
public boolean userExists(String userId)
public Optional<UserProfileDTO> getUserProfile(String userId)
```

#### B. MediaServiceClient

**File:** `comment-service/src/main/java/com/example/commentservice/infrastructure/external/MediaServiceClient.java`

**Methods:**
```java
public boolean mediaExists(String mediaId)
public void incrementCommentCount(String mediaId)
public void decrementCommentCount(String mediaId)
```

#### C. NotificationServiceClient (Optional)

**File:** `comment-service/src/main/java/com/example/commentservice/infrastructure/external/NotificationServiceClient.java`

**Methods:**
```java
public void sendCommentNotification(String userId, String mediaId, String commentId)
```

---

### Step 3: Create DTOs ✅

#### UserProfileDTO

```java
public class UserProfileDTO {
    private String id;
    private String username;
    private String name;
    private String avatarUrl;
    // getters/setters
}
```

---

### Step 4: Update Comment Service Logic ✅

#### CommentApplicationService Updates:

**Before creating comment:**
```java
// 1. Validate user exists
if (!userServiceClient.userExists(authorId)) {
    throw new NotFoundException("User not found: " + authorId);
}

// 2. Validate media exists
if (!mediaServiceClient.mediaExists(mediaId)) {
    throw new NotFoundException("Media not found: " + mediaId);
}

// 3. Create comment
Comment comment = commentRepository.save(comment);

// 4. Increment comment count on media
mediaServiceClient.incrementCommentCount(mediaId);

// 5. Send notification (optional)
notificationServiceClient.sendCommentNotification(ownerId, mediaId, comment.getId());
```

**When returning comments:**
```java
// Enrich with user profiles
List<CommentResponse> comments = commentRepository.findAll();
for (CommentResponse comment : comments) {
    Optional<UserProfileDTO> profile = userServiceClient.getUserProfile(comment.getAuthorId());
    profile.ifPresent(p -> {
        comment.setAuthorName(p.getName());
        comment.setAuthorAvatar(p.getAvatarUrl());
    });
}
```

---

## 📊 Data Flow Examples

### Example 1: Creating a Comment

```
1. Frontend → API Gateway → Comment-Service
   POST /api/v1/comments
   {
     "authorId": "123",
     "mediaId": "456",
     "content": "Great post!"
   }
   ↓

2. Comment-Service validates user:
   GET /internal/users/123/exists → User-Service
   Response: true ✅
   ↓

3. Comment-Service validates media:
   GET /internal/media/456/exists → Media-Service
   Response: true ✅
   ↓

4. Comment-Service saves comment to MongoDB
   ↓

5. Comment-Service increments count:
   POST /internal/media/456/increment/comments → Media-Service
   ↓

6. Comment-Service sends notification (optional):
   POST /api/v1/internal/notifications → Messaging-Service
   ↓

7. Comment-Service returns response with user details
```

---

### Example 2: Getting Comments for a Post

```
1. Frontend → API Gateway → Comment-Service
   GET /api/v1/comments?mediaId=456
   ↓

2. Comment-Service fetches from MongoDB:
   [
     {id: "c1", authorId: "123", content: "Great!"},
     {id: "c2", authorId: "124", content: "Nice!"}
   ]
   ↓

3. Comment-Service enriches with user profiles:
   GET /internal/users/123 → User-Service
   GET /internal/users/124 → User-Service
   ↓

4. Comment-Service returns enriched response:
   [
     {
       id: "c1",
       authorId: "123",
       authorName: "John Doe",
       authorAvatar: "...",
       content: "Great!"
     },
     {
       id: "c2",
       authorId: "124",
       authorName: "Jane Smith",
       authorAvatar: "...",
       content: "Nice!"
     }
   ]
```

---

## 🔒 Error Handling

### Graceful Degradation

```java
// If user-service is down
try {
    userProfile = userServiceClient.getUserProfile(userId);
} catch (Exception e) {
    log.warn("Failed to fetch user profile, using ID only");
    // Return comment with just authorId, no enrichment
}

// If media-service is down
try {
    mediaServiceClient.incrementCommentCount(mediaId);
} catch (Exception e) {
    log.error("Failed to increment comment count");
    // Don't fail comment creation, just log error
}
```

---

## 🧪 Testing Integration

### Test 1: Create Comment

```bash
# 1. Create a user first
curl -X POST http://localhost:8081/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@test.com","username":"test"}'

# 2. Upload a reel
curl -X POST http://localhost:8082/api/v1/media/upload \
  -F "file=@video.mp4" \
  -F "creatorId=1" \
  -F "title=Test"

# 3. Create a comment
curl -X POST http://localhost:8085/api/v1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "authorId": "1",
    "mediaId": "1",
    "content": "Great video!"
  }'

# 4. Verify comment count incremented
curl http://localhost:8082/api/v1/media/1
# Should show commentCount: 1
```

---

### Test 2: Validation

```bash
# Try to comment with invalid user
curl -X POST http://localhost:8085/api/v1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "authorId": "999999",
    "mediaId": "1",
    "content": "Test"
  }'
# Expected: 404 User not found

# Try to comment on invalid media
curl -X POST http://localhost:8085/api/v1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "authorId": "1",
    "mediaId": "999999",
    "content": "Test"
  }'
# Expected: 404 Media not found
```

---

## 📁 Files to Create

### 1. Configuration
- ✅ Update `application.yml` with service URLs

### 2. External Clients
- ✅ `UserServiceClient.java`
- ✅ `MediaServiceClient.java`
- ✅ `NotificationServiceClient.java` (optional)

### 3. DTOs
- ✅ `UserProfileDTO.java`

### 4. Service Updates
- ✅ Update `CommentApplicationService.java`

---

## 🚀 Implementation Priority

### Phase 1: Essential (Do First) ✅
1. User validation (prevent invalid authors)
2. Media validation (prevent comments on non-existent content)
3. Comment count increment (keep media stats accurate)

### Phase 2: Enhancement (Do Next)
1. User profile enrichment (better UX)
2. Notification service (engage users)

### Phase 3: Optimization (Future)
1. Caching user profiles
2. Batch operations
3. Event-driven architecture

---

## 📊 Benefits

### Data Integrity ✅
- No comments from non-existent users
- No comments on non-existent posts
- Accurate comment counts

### User Experience ✅
- Show author names/avatars in comments
- Real-time notifications
- Rich comment data

### System Reliability ✅
- Graceful degradation if services down
- Clear error messages
- Detailed logging

---

## 🎯 Next Steps

1. **Implement service clients** (UserServiceClient, MediaServiceClient)
2. **Add validation logic** to CommentApplicationService
3. **Add increment/decrement** comment count integration
4. **Test end-to-end** flow
5. **Add user enrichment** for better responses
6. **Monitor logs** and performance

---

## 📝 Summary

**Comment-Service Connections:**

| Service | Purpose | When | Critical |
|---------|---------|------|----------|
| **User-Service** | Validate authors, get profiles | Create/List comments | ✅ Yes |
| **Media-Service** | Validate posts, increment counts | Create/Delete comments | ✅ Yes |
| **Messaging-Service** | Send notifications | After comment created | ⚠️ Optional |
| **API Gateway** | Public access | All requests | ✅ Yes |

**Status:** Ready to implement! 🚀

---

See implementation files below for complete code examples.

