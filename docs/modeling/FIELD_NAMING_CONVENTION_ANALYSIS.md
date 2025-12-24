# 🔍 Microservices Field Naming Convention Analysis

**Date:** December 25, 2025  
**Issue:** Inconsistent field naming across services

---

## 🎯 Problem Identified

**Your Question:** "Why am I having authorId and mediaId and reelId? Should be just userId?"

**You're absolutely right!** There's inconsistency in field naming across services.

---

## 📊 Current Naming Patterns Across Services

### **User-Service** ✅ Consistent
```java
// Uses: userId
@PathVariable Long userId
incrementPostCount(userId)
incrementReelCount(userId)
```

### **Media-Service** ⚠️ Mixed
```java
// Uses: creatorId (for user who created content)
String creatorId
command.creatorId()

// Uses: reelId (for reel identifier)
Long reelId
command.reelId()

// Uses: postId (for post identifier)
Long postId
```

### **Feed-Service** ✅ Consistent
```java
// Uses: userId
String userId
event.getUserId()
get("/feed").param("userId", "u1")
```

### **Comment-Service** ❌ **INCONSISTENT** - Needs Fix!
```java
// Currently uses:
- authorId  ← Should be userId
- postId    ← Could be mediaId or postId
- mediaId   ← Inconsistent with domain model
```

---

## ✅ Recommended Naming Convention

### **1. For User References**

| Context | Field Name | Type | Example |
|---------|-----------|------|---------|
| **Generic user reference** | `userId` | String/Long | User who owns/creates/acts |
| **Creator of content** | `userId` | String/Long | NOT `creatorId` or `authorId` |
| **Comment author** | `userId` | String/Long | NOT `authorId` |

**Rationale:**
- Consistent across all services
- Simpler to understand
- Easier to maintain
- Clear ownership

---

### **2. For Content References**

| Content Type | Field Name | Type | Notes |
|--------------|-----------|------|-------|
| **Specific post** | `postId` | Long | Post from posts table |
| **Specific reel** | `reelId` | Long | Reel from reels table |
| **Comment** | `commentId` | String | Comment identifier |

**Rationale:**
- Posts and Reels are SEPARATE entities with SEPARATE ID sequences
- ID collision: Post #1 and Reel #1 both exist!
- Must be specific to avoid ambiguity
- No generic `mediaId` - would be ambiguous!

---

## 🔧 Proposed Changes

### **Comment-Service Domain Model**

#### ❌ Current (INCONSISTENT):
```java
class Comment {
    private UserId authorId;      // ❌ Should be userId
    private PostId postId;        // ✅ Correct! (but needs reelId too)
}

class CreateCommentRequest {
    private String authorId;      // ❌ Should be userId
    private String postId;        // ⚠️ Only supports posts, not reels
}
```

#### ✅ Recommended (CONSISTENT):
```java
class Comment {
    private String userId;        // ✅ Who is commenting
    private Long postId;          // ✅ If commenting on post (nullable)
    private Long reelId;          // ✅ If commenting on reel (nullable)
    // Only ONE of postId/reelId should be set
}

class CreateCommentRequest {
    private String userId;        // ✅ Who is commenting
    private Long postId;          // ✅ Post being commented on (optional)
    private Long reelId;          // ✅ Reel being commented on (optional)
    private String content;       // ✅ The comment text
}
```

---

## 📋 Naming Convention Standard

### **Universal Rules:**

1. **User References:**
   - Always use `userId` (NOT `authorId`, `creatorId`, `ownerId`)
   - Exception: When absolutely necessary for clarity (rare)

2. **Content References:**
   - Use `mediaId` for generic media (posts/reels/stories)
   - Use `postId` only when specifically a post
   - Use `reelId` only when specifically a reel

3. **Consistency:**
   - Same entity = same field name across services
   - User ID is ALWAYS `userId`

---

## 🔍 Service-by-Service Analysis

### **User-Service** ✅
```java
// Perfect - uses userId everywhere
userId, getUserById(userId), incrementPostCount(userId)
```

### **Media-Service** ⚠️ Needs Minor Cleanup
```java
// Current:
creatorId  // ❌ Should be userId

// Recommended:
userId     // ✅ Who created the media
reelId     // ✅ Specific reel ID (okay)
postId     // ✅ Specific post ID (okay)
```

### **Feed-Service** ✅
```java
// Perfect - uses userId
userId, getUserId(), param("userId")
```

### **Comment-Service** ❌ Needs Major Cleanup
```java
// Current:
authorId   // ❌ Should be userId
postId     // ❌ Should be mediaId (to support reels too)
mediaId    // ❌ Conflicts with postId

// Recommended:
userId     // ✅ Who is commenting
mediaId    // ✅ What they're commenting on (post OR reel)
commentId  // ✅ Comment identifier
```

---

## 🎯 Benefits of Consistent Naming

### **1. Developer Experience** ✅
- No confusion about field names
- Easy to remember
- Faster development

### **2. Code Maintainability** ✅
- Clear ownership
- Easy to grep/search
- Consistent patterns

### **3. API Clarity** ✅
- Predictable endpoints
- Easy to document
- Better UX for API consumers

### **4. Integration** ✅
- Services speak same language
- Easier service-to-service calls
- Less mapping/transformation

---

## 📝 Implementation Priority

### **High Priority** (Fix Now):
1. ✅ **Comment-Service:** Change `authorId` → `userId`
2. ✅ **Comment-Service:** Standardize on `mediaId` (not `postId`)
3. ✅ **Update external clients** in comment-service

### **Medium Priority** (Fix Soon):
1. ⚠️ **Media-Service:** Change `creatorId` → `userId`
2. ⚠️ **Update all DTOs** to use consistent naming

### **Low Priority** (Future):
1. 📚 **Documentation:** Update all API docs
2. 📚 **Postman:** Update collection variables

---

## 🔄 Migration Strategy

### **For Comment-Service:**

1. **Update Domain Model:**
```java
// Old
private UserId authorId;
private PostId postId;

// New
private String userId;
private String mediaId;
```

2. **Update DTOs:**
```java
// CreateCommentRequest
private String userId;    // was authorId
private String mediaId;   // was postId
private String content;
```

3. **Update Controllers:**
```java
@PostMapping
public ResponseEntity<CommentResponse> createComment(
    @RequestBody CreateCommentRequest request
) {
    // Use request.getUserId() instead of request.getAuthorId()
    // Use request.getMediaId() instead of request.getPostId()
}
```

4. **Update External Clients:**
```java
// UserServiceClient
userServiceClient.userExists(request.getUserId())  // was authorId

// MediaServiceClient  
mediaServiceClient.mediaExists(request.getMediaId())  // was postId
mediaServiceClient.incrementCommentCount(request.getMediaId())
```

---

## ✅ Final Naming Convention

### **Standard Field Names:**

| Concept | Field Name | Usage |
|---------|-----------|-------|
| **User** | `userId` | ALWAYS use this for user references |
| **Post** | `postId` | Reference to a specific post |
| **Reel** | `reelId` | Reference to a specific reel |
| **Comment** | `commentId` | Comment reference |
| **Message** | `messageId` | Message reference |
| **Conversation** | `conversationId` | Conversation reference |

### **Do NOT Use:**
- ❌ `authorId` (use `userId`)
- ❌ `creatorId` (use `userId`)
- ❌ `ownerId` (use `userId`)
- ❌ `writerId` (use `userId`)
- ❌ `mediaId` (use specific `postId` or `reelId` - they have separate ID sequences!)

---

## 📊 Impact Assessment

### **Services Affected:**

| Service | Changes Needed | Severity | Effort |
|---------|---------------|----------|--------|
| **comment-service** | High | Major | 2-3 hours |
| **media-service** | Medium | Minor | 1-2 hours |
| **user-service** | None | ✅ Already consistent | N/A |
| **feed-service** | None | ✅ Already consistent | N/A |

---

## 🚀 Next Steps

1. **Fix comment-service** (immediate)
   - Change `authorId` → `userId`
   - Change `postId` → `mediaId`
   - Update all DTOs, controllers, services

2. **Update integration clients**
   - UserServiceClient parameters
   - MediaServiceClient parameters

3. **Update documentation**
   - API docs
   - Integration guides
   - Postman collections

4. **Test thoroughly**
   - Unit tests
   - Integration tests
   - End-to-end flows

---

## 📚 Summary

### **Current State:**
- ❌ Inconsistent: `authorId`, `creatorId`, `userId` all used
- ❌ Confusing: `postId` vs `mediaId`
- ❌ Hard to maintain

### **Target State:**
- ✅ Consistent: Always `userId` for users
- ✅ Clear: `mediaId` for generic media
- ✅ Specific: `postId`/`reelId` when needed

### **Your Observation Was Correct!**
Using just `userId` is the right approach. The system should be consistent.

---

**Status:** ✅ **Analysis Complete - Ready to Fix Comment-Service**

**Recommendation:** Update comment-service to use `userId` and `mediaId` for consistency across the entire platform.

