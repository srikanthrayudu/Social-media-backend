# ML Ranking for Posts - Implementation Complete

## 🎯 Overview

**Question:** "For reels we are sending it to the ML model and rank it but where do you send the posts for ranking?"

**Answer:** Posts are NOW being sent to the ML model for ranking, just like reels!

## ✅ What Was Missing (Before)

**Previous Implementation:**
- ✅ Reels → Sent to ML model via `/rank/batch` → Ranked by score
- ❌ Posts → Just randomly shuffled → **NO ML ranking**

This was a significant gap in the combined feed quality.

## ✅ What's Implemented (Now)

**Current Implementation:**
- ✅ Reels → Sent to ML model via `/rank/batch` → Ranked by ML score
- ✅ Posts → Sent to ML model via `/rank/posts/batch` → **Ranked by ML score**

Both content types now go through ML ranking before being shown to users!

---

## 🏗️ Architecture

### Complete Ranking Flow

```
User Request → CombinedFeedService
                    │
                    ├─→ Fetch Reels by Category
                    │   ↓
                    │   BatchProcessingService.processInBatches()
                    │   ↓
                    │   BatchMLModelClient.rankBatch()
                    │   ↓
                    │   POST /rank/batch (ML Model)
                    │   ↓
                    │   Ranked Reels (by score)
                    │
                    ├─→ Fetch Posts by Category
                    │   ↓
                    │   BatchProcessingService.processPostsInBatches()
                    │   ↓
                    │   BatchMLModelClient.rankPostBatch()
                    │   ↓
                    │   POST /rank/posts/batch (ML Model) ← NEW!
                    │   ↓
                    │   Ranked Posts (by score)
                    │
                    └─→ Combine & Select
                        ↓
                        Final Feed (sorted by ML scores)
```

---

## 📦 What Was Added

### New DTOs (3 files)

1. **`PostBatchRequest.java`** - Request format for post ranking
2. **`PostBatchResponse.java`** - Response from ML model with ranked posts
3. **`PostMetadataDto.java`** - Post metadata for ML model

### Extended Services (2 files)

4. **`BatchProcessingService.java`** - Added `processPostsInBatches()` method
5. **`BatchMLModelClient.java`** - Added `rankPostBatch()` method

### Updated Services (1 file)

6. **`CombinedFeedService.java`** - Now ranks both reels and posts

---

## 🔄 Data Flow for Posts

### Step 1: Fetch Posts
```
CombinedFeedService
  ↓
fetchPostsByCategory()
  ↓
MediaServiceClient.fetchPostsByCategory("Tech", 0, 100)
  ↓
Returns: List<Post> [100 posts with interaction stats]
```

### Step 2: Organize by Category
```
postsByCategory = {
  "Tech": [post1, post2, ...],
  "Music": [post50, post51, ...],
  "Comedy": [post75, post76, ...]
}
```

### Step 3: Rank Each Category
```
For EACH category:
  ├─> Split into batches (50 posts per batch)
  │
  ├─> BatchMLModelClient.rankPostBatch()
  │   ├─> Create MLPostBatchRequest
  │   │   {
  │   │     "category": "Tech",
  │   │     "posts": [
  │   │       {
  │   │         "id": "123",
  │   │         "title": "...",
  │   │         "postType": "IMAGE",
  │   │         "imageCount": 3,
  │   │         "hashtagCount": 5,
  │   │         "views": 1500,
  │   │         "likes": 234,
  │   │         "shares": 45,
  │   │         "comments": 67
  │   │       }
  │   │     ],
  │   │     "boxParams": {
  │   │       "wViews": 1.0,
  │   │       "wLikes": 2.0,
  │   │       "wWatchTime": 0.0,
  │   │       "wShares": 1.5
  │   │     }
  │   │   }
  │   │
  │   ├─> POST to ML Model: /rank/posts/batch
  │   │
  │   └─> ML Model Response:
  │       {
  │         "category": "Tech",
  │         "rankedPosts": [
  │           {
  │             "id": "123",
  │             "score": 0.95,  ← ML-computed score
  │             ...
  │           }
  │         ]
  │       }
  │
  └─> Sort by score (descending)
```

### Step 4: Combine with Reels
```
rankedPostsByCategory = {
  "Tech": [post5 (0.95), post12 (0.88), post3 (0.82), ...],
  "Music": [...],
  "Comedy": [...]
}

rankedReelsByCategory = {
  "Tech": [reel7 (0.96), reel2 (0.91), reel15 (0.85), ...],
  "Music": [...],
  "Comedy": [...]
}

↓ Combine

feedItems = [
  FeedItem{type: REEL, score: 0.96},
  FeedItem{type: POST, score: 0.95},
  FeedItem{type: REEL, score: 0.91},
  FeedItem{type: POST, score: 0.88},
  ...
]
```

### Step 5: Final Selection
```
Apply category weights + content ratio (60% reels, 40% posts)
  ↓
Sort by score
  ↓
Return top N items
```

---

## 🧮 ML Model Features for Posts

### Input Features

Posts are sent to ML model with these features:

```java
{
  "id": "123",
  "title": "Amazing Tech News",           // Text content (first 200 chars)
  "content": "Full article...",           // 
  "postType": "IMAGE",                    // TEXT_ONLY, IMAGE, IMAGES, MIXED
  "imageCount": 3,                        // Number of images
  "hashtagCount": 5,                      // Number of hashtags
  "views": 1500,                          // View count
  "likes": 234,                           // Like count
  "shares": 45,                           // Share count
  "comments": 67                          // Comment count
}
```

### Output

ML model returns scored posts:

```json
{
  "rankedPosts": [
    {"id": "123", "score": 0.95},
    {"id": "456", "score": 0.88},
    {"id": "789", "score": 0.82}
  ]
}
```

### Scoring Factors (ML Model)

The ML model can consider:

1. **Engagement Metrics**
   - Likes (high weight)
   - Shares (very high weight - indicates value)
   - Comments (engagement depth)
   - Views (reach)

2. **Content Characteristics**
   - Post type (image posts may score differently than text)
   - Image count (more visuals = more engaging?)
   - Hashtag count (discoverability)

3. **Category-Specific Weights**
   - Tech: High share weight (informational)
   - Comedy: High like weight (entertainment)
   - News: High view + share weight (breaking news)

---

## 🔧 Fallback Mechanism

If ML model is unavailable, posts use **fallback ranking**:

```java
score = likes + (2.0 * shares) + (0.1 * views)
```

This simple heuristic ensures posts are still ranked even when ML is down.

---

## 📊 Comparison: Reels vs Posts

| Feature | Reels | Posts |
|---------|-------|-------|
| ML Endpoint | `/rank/batch` | `/rank/posts/batch` |
| Batch Size | 50 | 50 |
| Key Metric | Watch time | Shares |
| Fallback Formula | Complex (watch time weighted) | `likes + 2*shares + 0.1*views` |
| Processing | Category-wise batches | Category-wise batches |
| Sorting | By ML score | By ML score |

---

## 🎯 Updated CombinedFeedService Flow

```
Step 1: Fetch user metadata
Step 2: Fetch reels and posts by category
Step 3: Rank reels through ML model        ← Reels ML ranking
Step 4: Rank posts through ML model        ← NEW! Posts ML ranking  
Step 5: Combine ranked items into FeedItems
Step 6: Organize by category
Step 7: Select based on weights + ratio
```

**Key Change:** Posts now go through ML ranking (Step 4) just like reels!

---

## 🚀 ML Model Requirements

### New Endpoint Needed

The ML model service must implement:

```python
@app.post("/rank/posts/batch")
def rank_posts_batch(request: PostBatchRequest):
    """
    Rank a batch of posts using ML model.
    
    Input:
    {
      "category": "Tech",
      "posts": [
        {
          "id": "123",
          "title": "...",
          "postType": "IMAGE",
          "imageCount": 3,
          "hashtagCount": 5,
          "views": 1500,
          "likes": 234,
          "shares": 45,
          "comments": 67
        }
      ],
      "boxParams": {
        "wViews": 1.0,
        "wLikes": 2.0,
        "wWatchTime": 0.0,
        "wShares": 1.5
      }
    }
    
    Output:
    {
      "category": "Tech",
      "rankedPosts": [
        {"id": "123", "score": 0.95, ...}
      ]
    }
    """
    # ML model logic here
    return ranked_posts
```

### Fallback if ML Not Ready

If ML model doesn't have `/rank/posts/batch` yet:
- Feed service will use fallback ranking
- Posts still work, just with simpler scoring
- No errors or failures

---

## ✅ Benefits

### Before (Random Shuffling)
- ❌ Low-quality posts mixed with high-quality
- ❌ No personalization
- ❌ Poor user engagement
- ❌ Inconsistent feed quality

### After (ML Ranking)
- ✅ High-quality posts bubble to top
- ✅ Personalized by category preferences
- ✅ Better user engagement
- ✅ Consistent, predictable quality

---

## 📝 Code Example

### How Posts Are Ranked

```java
// In CombinedFeedService.java

// Step 4: Rank posts through ML model
Map<String, List<Post>> rankedPostsByCategory = 
    batchProcessingService.processPostsInBatches(
        postsByCategory,    // Raw posts from media service
        userMetadata,       // User preferences
        count               // Target feed size
    );

// processPostsInBatches() internally:
// 1. Splits posts into batches of 50
// 2. Sends each batch to ML model
// 3. Receives ranked posts with scores
// 4. Merges and sorts all batches by score
// 5. Returns ranked posts per category
```

---

## 🎯 Summary

**Question:** Where do posts get ranked?

**Answer:**
1. ✅ Posts are sent to ML model via `BatchMLModelClient.rankPostBatch()`
2. ✅ ML endpoint: `POST /rank/posts/batch`
3. ✅ Posts ranked by ML-computed scores (engagement metrics)
4. ✅ Fallback to heuristic ranking if ML unavailable
5. ✅ Final feed combines ML-ranked reels + ML-ranked posts

**Both content types now use ML ranking for optimal feed quality!** 🎉

---

## 📚 Related Files

- `BatchMLModelClient.java` - Sends posts to ML model
- `BatchProcessingService.java` - Orchestrates post ranking
- `CombinedFeedService.java` - Uses ranked posts in feed
- `PostBatchRequest.java` - ML request format
- `PostBatchResponse.java` - ML response format
- `PostMetadataDto.java` - Post features for ML

