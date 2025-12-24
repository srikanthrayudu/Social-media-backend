# Feed Implementation Analysis - Posts vs Reels

## Current State Analysis

### 📊 Summary
**You are CORRECT!** ✅

The Feed Service currently handles **ONLY REELS**, not posts. For the next phase of implementation:
- **Home Page Feed**: Should combine both POSTS and REELS
- **Reels Page**: Should show ONLY REELS (current implementation)

---

## 🔍 Current Implementation Details

### Feed Service Architecture

#### What It Currently Does:
1. **Fetches ONLY Reels** from Media Service
2. Organizes reels by categories (Tech, Music, Comedy, Sports, News)
3. Ranks reels using ML model
4. Returns personalized feed based on user category preferences

#### Key Evidence:

**Domain Model:**
```java
// feed-service/src/main/java/com/pm/feedservice/domain/content/Reel.java
public class Reel {
    private String id;
    private String title;
    private String description;
    private String creatorId;
    private long views;
    private long likes;
    private long watchTime;
    private long shares;
    private String category;
    private double score;
    private String mediaUrl;
    private String thumbnailUrl;
}
```

**MediaType Enum (Defined but Not Used):**
```java
// feed-service/src/main/java/com/pm/feedservice/domain/content/MediaType.java
public enum MediaType {
    REEL,    // ✅ Currently used
    POST,    // ❌ Not implemented
    VIDEO,   // ❌ Not implemented
    IMAGE    // ❌ Not implemented
}
```

**Feed Controller:**
```java
// Only returns ReelDto objects
@GetMapping
public ResponseEntity<List<ReelDto>> getFeed(
    @RequestParam("userId") String userId,
    @RequestParam(value = "count", defaultValue = "100") int count
) {
    List<Reel> feed = feedService.getFeed(userId, count);
    List<ReelDto> body = feed.stream().map(ReelMapper::toDto).collect(Collectors.toList());
    return ResponseEntity.ok(body);
}
```

**Feed Service Implementation:**
```java
// Fetches from media-service's /internal/reels/category/{category} endpoint
private Map<String, List<Reel>> fetchReelsByCategory() {
    for (String category : FeedAssembler.CATEGORIES) {
        List<Reel> categoryReels = mediaServiceClient.fetchByCategory(category, 0, REELS_PER_CATEGORY);
        // ... process reels only
    }
}
```

---

## 🏗️ Media Service Architecture

### Post Support (Already Exists!)

The Media Service **already has full Post support** with:

**Post Aggregate:**
```java
// media-service/src/main/java/com/pm/mediaservice/domain/model/PostAggregate.java
@Entity
@Table(name = "posts")
public class PostAggregate {
    private Long id;
    private CreatorInfo creatorInfo;
    private String title;
    private String content;
    private PostType postType; // TEXT_ONLY, IMAGE, IMAGES, MIXED
    private List<String> imageUrls;
    private List<String> hashtags;
    private List<String> tags;
    private List<String> categories;
    private InteractionStats stats;
    private String visibility; // PUBLIC, PRIVATE, FOLLOWERS_ONLY
}
```

**Post Endpoints (via API Gateway):**
```
POST   /api/v1/media/posts/text        - Create text post
POST   /api/v1/media/posts              - Create image post (multipart)
GET    /api/v1/media/posts/{postId}     - Get post by ID
GET    /api/v1/media/posts/creator/{id} - Get posts by creator
GET    /api/v1/media/posts/feed         - Get posts feed (paginated)
PUT    /api/v1/media/posts/{postId}     - Update post
DELETE /api/v1/media/posts/{postId}     - Delete post
```

**Reel Endpoints (via API Gateway):**
```
POST   /api/v1/media/reels              - Upload reel
GET    /api/v1/media/reels/{reelId}     - Get reel by ID
GET    /api/v1/media/reels              - List reels (by category/creator)
POST   /api/v1/media/reels/{id}/interaction - Record interaction
```

**Internal API (Service-to-Service):**
```
GET /internal/reels/category/{category} - Used by Feed Service
GET /internal/reels                     - All reels paginated
GET /internal/reels/{id}                - Specific reel
```

**NOTE:** There is **NO** `/internal/posts` endpoint yet!

---

## 📋 What Needs to Be Implemented

### Phase 1: Add Post Support to Feed Service

#### 1. Create Post Domain Model
```java
// feed-service/src/main/java/com/pm/feedservice/domain/content/Post.java
public class Post {
    private String id;
    private String title;
    private String content;
    private String creatorId;
    private PostType postType;  // TEXT_ONLY, IMAGE, IMAGES, MIXED
    private List<String> imageUrls;
    private List<String> hashtags;
    private List<String> categories;
    private long views;
    private long likes;
    private long shares;
    private String category;
    private double score;
}
```

#### 2. Create Unified Feed Item
```java
// feed-service/src/main/java/com/pm/feedservice/domain/content/FeedItem.java
public class FeedItem {
    private String id;
    private MediaType type;  // REEL or POST
    private String title;
    private String creatorId;
    private String category;
    private double score;
    private Object content;  // Can be Reel or Post
}
```

#### 3. Update Media Service Client
```java
// Add methods to fetch posts
public interface MediaServiceClient {
    // Existing
    List<Reel> fetchByCategory(String category, int page, int size);
    
    // NEW - Add these
    List<Post> fetchPostsByCategory(String category, int page, int size);
    List<Post> fetchPostsFeed(int page, int size);
}
```

#### 4. Add Internal Posts Endpoint in Media Service
```java
// media-service/src/main/java/com/pm/mediaservice/application/controller/InternalPostsController.java
@RestController
@RequestMapping("/internal/posts")
public class InternalPostsController {
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<PostResponse>> getPostsByCategory(
        @PathVariable String category,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "100") int size
    ) {
        // Implementation
    }
    
    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "100") int size
    ) {
        // Implementation
    }
}
```

#### 5. Update Feed Assembly Logic
```java
// feed-service/src/main/java/com/pm/feedservice/application/feed/FeedService.java
public List<FeedItem> getCombinedFeed(String userId, int count) {
    // Fetch reels AND posts
    Map<String, List<Reel>> reelsByCategory = fetchReelsByCategory();
    Map<String, List<Post>> postsByCategory = fetchPostsByCategory();
    
    // Combine into FeedItems
    List<FeedItem> combined = combineFeedItems(reelsByCategory, postsByCategory);
    
    // Rank using ML model
    List<FeedItem> ranked = rankFeedItems(combined, userMetadata);
    
    return ranked;
}

public List<Reel> getReelsFeed(String userId, int count) {
    // Current implementation - reels only
    // Keep this for dedicated Reels page
}
```

#### 6. Update Feed Controller
```java
// Add new endpoint for combined feed
@GetMapping("/home")
public ResponseEntity<List<FeedItemDto>> getHomeFeed(
    @RequestParam("userId") String userId,
    @RequestParam(value = "count", defaultValue = "100") int count
) {
    List<FeedItem> feed = feedService.getCombinedFeed(userId, count);
    return ResponseEntity.ok(feed.stream().map(FeedItemMapper::toDto).toList());
}

// Keep existing endpoint for reels-only
@GetMapping("/reels")
public ResponseEntity<List<ReelDto>> getReelsFeed(
    @RequestParam("userId") String userId,
    @RequestParam(value = "count", defaultValue = "100") int count
) {
    List<Reel> feed = feedService.getReelsFeed(userId, count);
    return ResponseEntity.ok(feed.stream().map(ReelMapper::toDto).toList());
}
```

---

## 🎯 Frontend Integration

### API Endpoints After Implementation

```javascript
// Home Page - Shows both posts and reels
GET /api/v1/feed/home?userId={id}&count=20
Response: [
  { "id": "1", "type": "POST", "title": "...", ... },
  { "id": "2", "type": "REEL", "title": "...", ... },
  { "id": "3", "type": "POST", "title": "...", ... }
]

// Reels Page - Shows only reels
GET /api/v1/feed/reels?userId={id}&count=20
Response: [
  { "id": "2", "type": "REEL", "title": "...", ... },
  { "id": "5", "type": "REEL", "title": "...", ... }
]

// Legacy endpoint (backward compatibility)
GET /api/v1/feed?userId={id}&count=20
// Could keep as reels-only or redirect to /home
```

---

## 🚀 Implementation Roadmap

### Step 1: Media Service Updates
- [ ] Create `InternalPostsController` with category filtering
- [ ] Add repository methods for fetching posts by category
- [ ] Test internal endpoints

### Step 2: Feed Service Domain Updates
- [ ] Create `Post` domain model
- [ ] Create `FeedItem` wrapper class
- [ ] Update `MediaType` enum usage

### Step 3: Feed Service Integration
- [ ] Update `MediaServiceClient` interface
- [ ] Implement post fetching in `FeedService`
- [ ] Create feed combination logic
- [ ] Update ML model integration to handle mixed content

### Step 4: API Updates
- [ ] Add `/feed/home` endpoint (combined)
- [ ] Add `/feed/reels` endpoint (reels-only)
- [ ] Update DTOs and mappers
- [ ] Update API Gateway routing if needed

### Step 5: ML Model Updates (Optional)
- [ ] Update ML model to handle post scoring
- [ ] Add post-specific features to ranking algorithm
- [ ] Train model with post interaction data

### Step 6: Testing
- [ ] Unit tests for post fetching
- [ ] Integration tests for combined feed
- [ ] Load tests for mixed content ranking
- [ ] Frontend integration testing

---

## 📊 Current vs Future Architecture

### Current (Reels Only):
```
User → API Gateway → Feed Service → Media Service (/internal/reels)
                          ↓
                      ML Model (ranks reels)
                          ↓
                    Returns: List<Reel>
```

### Future (Combined Feed):
```
User → API Gateway → Feed Service → Media Service (/internal/reels + /internal/posts)
                          ↓
                  Combine & Organize
                          ↓
                      ML Model (ranks mixed content)
                          ↓
                    Returns: List<FeedItem>
                             ├─ Reel objects
                             └─ Post objects
```

---

## 💡 Design Considerations

### 1. **Ranking Strategy**
**Option A: Unified Scoring**
- Rank posts and reels together
- ML model treats all content equally
- Better for engagement

**Option B: Separate Ranking**
- Rank posts and reels separately
- Interleave based on ratio (e.g., 70% reels, 30% posts)
- More control over content mix

**Recommendation:** Start with Option B, migrate to Option A as ML model matures

### 2. **Content Ratio**
- Reels typically have higher engagement (short-form video)
- Posts provide more context and discussion
- Suggested ratio: 60% reels, 40% posts (configurable)

### 3. **Category Mapping**
- Ensure posts use same category taxonomy as reels
- Tech, Music, Comedy, Sports, News, etc.
- Already implemented in `PostAggregate.categories`

### 4. **Performance**
- Parallel fetching of reels and posts
- Caching strategy for both content types
- Pagination consistency

---

## ✅ Validation

### Media Service Already Has:
- ✅ Post domain model (`PostAggregate`)
- ✅ Post repository (`IPostRepository`)
- ✅ Post controller (`PostController`)
- ✅ Post DTOs and mappers
- ✅ Category support in posts
- ✅ Interaction tracking for posts

### Feed Service Currently Has:
- ✅ Reel fetching and ranking
- ✅ Category-based organization
- ✅ ML model integration
- ✅ User preference handling

### What's Missing:
- ❌ Internal posts API endpoint
- ❌ Post domain model in Feed Service
- ❌ Combined feed logic
- ❌ FeedItem wrapper for mixed content
- ❌ ML model support for post ranking
- ❌ Frontend endpoints for different feed types

---

## 🎯 Conclusion

**Your understanding is 100% correct!**

1. **Current State**: Feed Service only fetches and ranks **REELS**
2. **Reels Page**: Continue using current implementation (reels-only)
3. **Home Page**: Need to implement combined feed (posts + reels)
4. **Next Phase**: Implement post fetching, combine with reels, and create unified ranking

The architecture is already well-prepared for this because:
- Media Service already has full post support
- Feed Service has `MediaType` enum with POST defined
- The domain model separation makes it easy to add posts alongside reels

**Next Steps**: Start with implementing `InternalPostsController` in Media Service, then add post fetching to Feed Service, and finally create the combined feed endpoint.

