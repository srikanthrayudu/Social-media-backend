# Combined Feed - Quick Start Guide

## ✅ Implementation Complete!

Your understanding was **100% correct**. The feed service now supports:
- **Home Page**: Combined feed (reels + posts) at 60/40 ratio
- **Reels Page**: Reels-only feed

---

## 🚀 Quick Start

### 1. Build the Feed Service

```bash
cd feed-service
mvn clean package -DskipTests
```

### 2. Start the Service

```bash
# Option A: Run directly
java -jar target/feed-service-0.0.1-SNAPSHOT.jar

# Option B: Use your existing startup scripts
# Make sure feed-service is included in your docker-compose or start scripts
```

### 3. Test the Endpoints

```bash
# First, get a JWT token by logging in
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"your_username","password":"your_password"}'

# Export the token
export JWT_TOKEN='your_token_here'

# Test combined home feed (NEW)
curl -X GET "http://localhost:8080/api/v1/feed/home?userId=1&count=20" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq

# Test reels-only feed (NEW)
curl -X GET "http://localhost:8080/api/v1/feed/reels?userId=1&count=50" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq

# Test legacy endpoint (still works)
curl -X GET "http://localhost:8080/api/v1/feed?userId=1&count=20" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq
```

Or use the test script:

```bash
export JWT_TOKEN='your_token'
./test-combined-feed.sh
```

---

## 📡 New API Endpoints

### Home Feed (Combined)
```
GET /api/v1/feed/home?userId={id}&count={n}
```
Returns: Mixed reels and posts (60/40 ratio)

### Reels Feed
```
GET /api/v1/feed/reels?userId={id}&count={n}
```
Returns: Reels only

### Legacy Feed
```
GET /api/v1/feed?userId={id}&count={n}
```
Returns: Reels only (backward compatible)

---

## 📁 What Was Added

### New Files (9 total):

**Domain Models:**
- `Post.java` - Post domain model
- `FeedItem.java` - Unified wrapper for reels/posts
- `PostType.java` - Post type enum

**DTOs:**
- `PostDto.java` - Post DTO
- `PostMapper.java` - Post mapper
- `FeedItemDto.java` - FeedItem DTO
- `FeedItemMapper.java` - FeedItem mapper

**Services:**
- `CombinedFeedService.java` - Combined feed logic

**Modified:**
- `MediaServiceClient.java` - Added post fetching
- `FeedController.java` - Added new endpoints

---

## 🎨 Frontend Integration

### Example Usage

```javascript
// Home Page Component
const HomePage = () => {
  const [feed, setFeed] = useState([]);
  
  useEffect(() => {
    fetch('/api/v1/feed/home?userId=1&count=20', {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    .then(res => res.json())
    .then(data => setFeed(data));
  }, []);
  
  return (
    <div>
      {feed.map(item => (
        item.type === 'REEL' 
          ? <ReelCard key={item.id} reel={item.reel} />
          : <PostCard key={item.id} post={item.post} />
      ))}
    </div>
  );
};

// Reels Page Component
const ReelsPage = () => {
  const [reels, setReels] = useState([]);
  
  useEffect(() => {
    fetch('/api/v1/feed/reels?userId=1&count=100', {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    .then(res => res.json())
    .then(data => setReels(data));
  }, []);
  
  return (
    <div>
      {reels.map(reel => (
        <ReelCard key={reel.id} reel={reel} />
      ))}
    </div>
  );
};
```

---

## 📊 Response Format

### Combined Feed Response

```json
[
  {
    "id": "123",
    "type": "POST",
    "title": "Amazing Tech News",
    "creatorId": "user456",
    "category": "Tech",
    "score": 0.95,
    "views": 1500,
    "likes": 234,
    "shares": 45,
    "reel": null,
    "post": {
      "id": "123",
      "title": "Amazing Tech News",
      "content": "Full content here...",
      "postType": "IMAGE",
      "imageUrls": ["https://..."],
      "hashtags": ["#tech"],
      "categories": ["Tech"],
      "visibility": "PUBLIC"
    }
  },
  {
    "id": "456",
    "type": "REEL",
    "title": "Funny Cat Video",
    "creatorId": "user789",
    "category": "Comedy",
    "score": 0.88,
    "views": 5000,
    "likes": 890,
    "shares": 120,
    "reel": {
      "id": "456",
      "mediaUrl": "https://...",
      "thumbnailUrl": "https://...",
      "watchTime": 30000
    },
    "post": null
  }
]
```

---

## ⚙️ Configuration

### Content Ratio (Customizable)

In `CombinedFeedService.java`:

```java
private static final double REEL_RATIO = 0.6;  // 60% reels
private static final double POST_RATIO = 0.4;  // 40% posts
```

Change these values to adjust the mix.

### Items Per Category

```java
private static final int ITEMS_PER_CATEGORY = 100;
```

Controls how many items to fetch from media service per category.

---

## 🔍 Troubleshooting

### No Posts Returned?

Check if:
1. Posts exist in media-service database
2. Posts have categories assigned
3. Media-service is running on port 8082
4. Internal API `/internal/posts/category/{category}` is accessible

### Only Reels Returned?

This is normal if:
- No posts exist in the database yet
- Posts don't have matching categories
- The service falls back to reels-only

### Test Connectivity

```bash
# Test media-service internal posts API
curl http://localhost:8082/internal/posts?page=0&size=10

# Test media-service internal reels API
curl http://localhost:8082/internal/reels?page=0&size=10
```

---

## 📚 Documentation

- `COMBINED_FEED_IMPLEMENTATION.md` - Full implementation details
- `COMBINED_FEED_SUMMARY.md` - Complete summary
- `feed-service/COMBINED_FEED_ARCHITECTURE.md` - Architecture diagrams
- `FEED_IMPLEMENTATION_ANALYSIS.md` - Original analysis

---

## ✅ Verification

Compilation: ✅ Success  
Domain Models: ✅ Complete  
Services: ✅ Implemented  
Controllers: ✅ Updated  
DTOs/Mappers: ✅ Created  
Backward Compatible: ✅ Yes  

**Status: READY TO USE** 🎉

---

## 🎯 Next Steps

1. **Test locally**: Use the test script or manual curl commands
2. **Update frontend**: Integrate new endpoints
3. **Monitor performance**: Check response times and ratios
4. **Iterate**: Adjust ratios based on user engagement

**Your implementation is complete and ready for the next phase!**

