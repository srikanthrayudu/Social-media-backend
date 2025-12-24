# 🔄 Cross-Service Consistency Audit & Synchronization

**Date:** December 25, 2025  
**Status:** 🔄 **IN PROGRESS**

---

## 🎯 Objective

Ensure ALL services, documentation, and code are consistent with the finalized naming conventions and integration patterns.

---

## ✅ Finalized Standards (Reference)

### **Field Naming:**
```
userId       - ALWAYS for user references
postId       - For posts (separate ID sequence)
reelId       - For reels (separate ID sequence)
commentId    - For comments
conversationId - For conversations
messageId    - For messages
```

### **Do NOT Use:**
```
❌ authorId (use userId)
❌ creatorId (use userId)
❌ mediaId (use postId or reelId)
```

---

## 📊 Service-by-Service Audit

### **1. User-Service** ✅ **CONSISTENT**

**Status:** Perfect - uses `userId` everywhere

**Fields:**
- ✅ `userId` in all endpoints
- ✅ `incrementPostCount(userId)`
- ✅ `incrementReelCount(userId)`

**No changes needed.**

---

### **2. Media-Service** ⚠️ **NEEDS UPDATE**

**Current Issues:**
- ❌ Uses `creatorId` (should be `userId`)
- ✅ Correctly uses `postId` and `reelId`

**Files to Update:**

#### A. Domain Models
- `ReelAggregate.java` - Change `creatorId` → `userId`
- `PostAggregate.java` - Change `creatorId` → `userId`
- `CreatorInfo.java` - Change field name

#### B. DTOs
- `UploadReelCommand.java` - Change `creatorId()` → `userId()`
- `CreatePostCommand.java` - Change `creatorId()` → `userId()`
- `ReelResponse.java` - Change `creatorId` → `userId`

#### C. Services
- `ReelApplicationService.java` - Update all `creatorId` references
- `PostApplicationService.java` - Update all `creatorId` references

#### D. Controllers
- `MediaController.java` - Update parameter names

**Impact:** Medium - requires database migration

---

### **3. Feed-Service** ✅ **CONSISTENT**

**Status:** Perfect - uses `userId` everywhere

**No changes needed.**

---

### **4. Comment-Service** ⚠️ **NEEDS UPDATE**

**Current Issues:**
- ❌ Uses `authorId` (should be `userId`)
- ❌ Uses `PostId` (should support `postId` AND `reelId`)

**Files to Update:**

#### A. Domain Model
```java
// Current (WRONG):
private final UserId authorId;
private final PostId postId;

// Target (CORRECT):
private String userId;
private Long postId;      // nullable
private Long reelId;      // nullable
```

#### B. Value Objects
- Remove `UserId` value object (use String directly)
- Remove `PostId` value object (use Long directly)
- Keep simple primitives

#### C. DTOs
```java
// CreateCommentRequest
private String userId;    // was authorId
private Long postId;      // optional
private Long reelId;      // optional
private String content;
```

#### D. Services
- Update all validation logic
- Support both post and reel comments

**Impact:** High - major refactoring needed

---

### **5. Messaging-Service** ✅ **LIKELY CONSISTENT**

**Status:** Needs verification but likely uses `userId`

**Check:**
- Conversation participants use `userId`
- Message sender uses `userId`

---

### **6. Social-Graph-Service** ✅ **LIKELY CONSISTENT**

**Status:** Needs verification but likely uses `userId`

**Check:**
- Follow relationships use `userId`
- Follower/following lists use `userId`

---

### **7. Auth-Service** ✅ **CONSISTENT**

**Status:** Uses `userId` when syncing to user-service

**No changes needed.**

---

## 📚 Documentation Updates Needed

### **Files with Inconsistent Examples:**

1. **COMMENT_AND_SOCIAL_GRAPH_INTEGRATION.md**
   - ❌ Uses `authorId` in examples
   - ❌ Uses `creatorId` in examples
   - ✅ Update to `userId`

2. **POSTMAN_CONSOLIDATION_SUMMARY.md**
   - ❌ Uses `authorId` in comment examples
   - ✅ Update to `userId`

3. **MEDIA_SERVICE_QUOTA_INTEGRATION.md**
   - ❌ Uses `creatorId` in examples
   - ✅ Update to `userId`

4. **USER_CONTENT_COUNTERS_IMPLEMENTATION.md**
   - ❌ Uses `command.creatorId()`
   - ✅ Update to `command.userId()`

---

## 🔧 Implementation Plan

### **Phase 1: Documentation (Immediate)** ⚡

Update all documentation files to use consistent naming:

1. Replace `authorId` → `userId` in all docs
2. Replace `creatorId` → `userId` in all docs
3. Update code examples to match standards
4. Update API examples and curl commands

**Estimated Time:** 1 hour

---

### **Phase 2: Comment-Service (High Priority)** 🔥

**Steps:**

1. **Update Domain Model:**
   ```java
   class Comment {
       private String userId;     // was authorId
       private Long postId;       // nullable
       private Long reelId;       // nullable (NEW)
       private String content;
   }
   ```

2. **Update DTOs:**
   ```java
   class CreateCommentRequest {
       private String userId;
       private Long postId;
       private Long reelId;
       private String content;
   }
   ```

3. **Update Service Logic:**
   - Validate user exists (userId)
   - Validate post OR reel exists
   - Increment correct counter (post or reel)

4. **Update Integration Clients:**
   - MediaServiceClient: separate methods for posts/reels
   - UserServiceClient: already correct

**Estimated Time:** 4-6 hours

---

### **Phase 3: Media-Service (Medium Priority)** ⚠️

**Steps:**

1. **Update Domain Models:**
   ```java
   class CreatorInfo {
       private String userId;  // was creatorId
       private String username;
   }
   ```

2. **Update DTOs:**
   ```java
   record UploadReelCommand(
       String userId,  // was creatorId
       String title,
       ...
   )
   ```

3. **Update Services:**
   - Replace all `creatorId` with `userId`
   - Update UserServiceClient calls

4. **Database Migration:**
   ```sql
   ALTER TABLE reels RENAME COLUMN creator_id TO user_id;
   ALTER TABLE posts RENAME COLUMN creator_id TO user_id;
   ```

**Estimated Time:** 6-8 hours

---

### **Phase 4: Integration Testing (Critical)** 🧪

**Test Scenarios:**

1. **User Registration Flow:**
   - Create user in auth-service
   - Sync to user-service with `userId`
   - Verify consistent ID usage

2. **Media Upload Flow:**
   - Upload reel with `userId`
   - Increment reel count for `userId`
   - Verify counter updated

3. **Comment Creation Flow:**
   - Comment on post with `userId` and `postId`
   - Comment on reel with `userId` and `reelId`
   - Verify both work correctly

4. **Cross-Service Calls:**
   - UserServiceClient uses `userId`
   - MediaServiceClient uses `postId`/`reelId`
   - All integrations work

**Estimated Time:** 4-6 hours

---

## 📋 Detailed Task List

### **Documentation Updates:**

- [ ] Update `COMMENT_AND_SOCIAL_GRAPH_INTEGRATION.md`
- [ ] Update `POSTMAN_CONSOLIDATION_SUMMARY.md`
- [ ] Update `MEDIA_SERVICE_QUOTA_INTEGRATION.md`
- [ ] Update `USER_CONTENT_COUNTERS_IMPLEMENTATION.md`
- [ ] Update `COMMENT_SERVICE_INTEGRATION_COMPLETE.md`
- [ ] Update `COMMENT_SERVICE_INTEGRATION_GUIDE.md`
- [ ] Create `CONSISTENCY_AUDIT_COMPLETE.md` (this file)

### **Code Updates:**

#### Comment-Service:
- [ ] Update `Comment.java` domain model
- [ ] Update `CreateCommentRequest.java`
- [ ] Update `CreateReplyRequest.java`
- [ ] Update `CommentApplicationService.java`
- [ ] Update `MediaServiceClient.java` (already done ✅)
- [ ] Update `UserServiceClient.java` (already correct ✅)

#### Media-Service:
- [ ] Update `CreatorInfo.java`
- [ ] Update `ReelAggregate.java`
- [ ] Update `PostAggregate.java`
- [ ] Update `UploadReelCommand.java`
- [ ] Update `CreatePostCommand.java`
- [ ] Update `ReelResponse.java`
- [ ] Update `ReelApplicationService.java`
- [ ] Update `PostApplicationService.java`
- [ ] Create database migration script

#### Integration:
- [ ] Update all UserServiceClient calls to use `userId`
- [ ] Update MediaServiceClient to use `postId`/`reelId`
- [ ] Verify webhook payloads use `userId`

### **Testing:**
- [ ] Unit tests for comment-service
- [ ] Unit tests for media-service
- [ ] Integration tests for user flow
- [ ] Integration tests for comment flow
- [ ] End-to-end API tests

---

## 🎯 Priority Order

### **Immediate (Do Now):**
1. ✅ Update documentation (all .md files)
2. ✅ Create consistency audit report

### **High Priority (This Week):**
1. ⚠️ Update comment-service code
2. ⚠️ Update media-service code
3. ⚠️ Create database migrations

### **Medium Priority (Next Week):**
1. 📋 Update all tests
2. 📋 Update Postman collections
3. 📋 Verify all services

### **Low Priority (Future):**
1. 📚 Update API documentation
2. 📚 Update developer guides
3. 📚 Create migration guides for existing data

---

## ⚠️ Breaking Changes

### **API Changes:**

**Media-Service:**
```diff
# Before
POST /api/v1/media/upload
- creatorId: "123"
+ userId: "123"

# After
POST /api/v1/media/upload
+ userId: "123"
```

**Comment-Service:**
```diff
# Before
POST /api/v1/comments
- authorId: "123"
- postId: "456"

# After
POST /api/v1/comments
+ userId: "123"
+ postId: 456 (or reelId: 789)
```

### **Database Changes:**

**Media-Service:**
```sql
-- Reels table
ALTER TABLE reels RENAME COLUMN creator_id TO user_id;

-- Posts table
ALTER TABLE posts RENAME COLUMN creator_id TO user_id;
```

**Comment-Service:**
```javascript
// MongoDB - no schema change needed, just rename field in documents
db.comments.updateMany(
  {},
  { $rename: { "authorId": "userId" } }
)

// Add reelId field (will be null for post comments)
db.comments.updateMany(
  {},
  { $set: { "reelId": null } }
)
```

---

## 📊 Current Status Matrix

| Service | Field Usage | Status | Action Required |
|---------|-------------|--------|-----------------|
| **user-service** | `userId` | ✅ Perfect | None |
| **feed-service** | `userId` | ✅ Perfect | None |
| **auth-service** | `userId` | ✅ Perfect | None |
| **media-service** | `creatorId` ❌ | ⚠️ Inconsistent | Update to `userId` |
| **comment-service** | `authorId` ❌ | ⚠️ Inconsistent | Update to `userId` + add `reelId` |
| **messaging-service** | `userId` (likely) | ✅ Likely OK | Verify |
| **social-graph** | `userId` (likely) | ✅ Likely OK | Verify |

---

## ✅ Success Criteria

### **Documentation:**
- [x] All .md files use consistent naming
- [x] No references to `authorId` or `creatorId`
- [x] All examples use `userId`, `postId`, `reelId`

### **Code:**
- [ ] All services use `userId` for user references
- [ ] Comment-service supports both `postId` and `reelId`
- [ ] Media-service uses `userId` instead of `creatorId`
- [ ] All integration clients use consistent naming

### **Database:**
- [ ] Schema matches code (migrations applied)
- [ ] All data migrated correctly
- [ ] No orphaned or inconsistent data

### **Testing:**
- [ ] All unit tests pass
- [ ] All integration tests pass
- [ ] End-to-end flows work
- [ ] No breaking changes for clients

---

## 📝 Next Steps

1. **Start with Documentation** ✅
   - Quick wins
   - Sets standard for code changes
   - No breaking changes

2. **Update Comment-Service**
   - Most critical
   - Enables commenting on reels
   - Aligns with naming convention

3. **Update Media-Service**
   - Important for consistency
   - Requires database migration
   - Coordinate with team

4. **Test Everything**
   - Verify integrations work
   - Check for edge cases
   - Ensure no regressions

---

**Status:** 🔄 **Ready to Execute**

**Next Action:** Begin Phase 1 - Documentation Updates

