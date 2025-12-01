# Media-Service to Feed-Service Metadata Flow

## 📊 Complete Metadata Transfer Documentation

---

## 🎯 Summary

Feed-service fetches reel metadata from media-service via **HTTP REST API** calls, not through RabbitMQ messaging. The feed-service acts as a **client** that queries media-service for reel data.

---

## 📡 Communication Method

### Primary Method: **HTTP REST API** (WebClient)

```
Feed-Service → HTTP GET → Media-Service
                         ← JSON Response ←
```

### Secondary Method: **RabbitMQ** (for notifications)

```
Media-Service → RabbitMQ → (ML Model for ranking)
```
*Note: RabbitMQ is used for async processing notifications, but feed-service primarily uses REST API for data fetching.*

---

## 📋 Complete Metadata Fields Sent

### From Media-Service API Response: `ReelResponse`

```java
public record ReelResponse(
    // Identification
    Long id,                      // ✅ Reel unique ID
    String creatorId,             // ✅ Creator/uploader user ID
    
    // Content Details
    String title,                 // ✅ Reel title
    String description,           // ✅ Reel description
    String type,                  // ✅ Content type (always "reel")
    
    // Media URLs (MinIO)
    String mediaUrl,              // ✅ Full URL to video file in MinIO
    String thumbnailUrl,          // ✅ Full URL to thumbnail in MinIO
    
    // Classification
    List<String> hashtags,        // ✅ List of hashtags (#fitness, #travel)
    List<String> tags,            // ✅ List of tags (@username)
    List<String> categoryBoxes,   // ✅ Categories (Gaming, Music, Sports, etc.)
    
    // Metadata
    Instant uploadTimestamp,      // ✅ When uploaded (ISO-8601 format)
    long duration,                // ✅ Video duration value
    String durationUnit,          // ✅ Duration unit (seconds, minutes)
    String language,              // ✅ Content language (en, es, hi, etc.)
    String visibility,            // ✅ PUBLIC, PRIVATE, UNLISTED
    String location,              // ✅ Geographic location (optional)
    
    // Engagement/Interaction Stats
    long views,                   // ✅ Total view count
    long likes,                   // ✅ Total like count
    long shares,                  // ✅ Total share count
    double score,                 // ✅ Calculated engagement score
    
    // Processing Status
    String status                 // ✅ UPLOADING, READY, FAILED
)
```

---

## 🔄 API Endpoints Used by Feed-Service

### 1. **Fetch by Category** (Primary for feeds)

**Endpoint:**
```
GET /media/reels?category={category}&page={page}&size={size}
```

**Example:**
```
GET /media/reels?category=Gaming&page=0&size=20
```

**Returns:** Array of `ReelResponse` objects filtered by category

**Code Reference:** `MediaServiceClient.fetchByCategory()`

```java
public List<Reel> fetchByCategory(String category, int page, int size) {
    // Calls: GET /media/reels?category={category}&page={page}&size={size}
    // Returns all metadata fields for reels in that category
}
```

---

### 2. **Fetch by ID**

**Endpoint:**
```
GET /media/reels/{id}
```

**Example:**
```
GET /media/reels/10
```

**Returns:** Single `ReelResponse` object

**Code Reference:** `MediaServiceClient.fetchById()`

---

### 3. **Fetch Latest**

**Endpoint:**
```
GET /media/reels?size={size}
```

**Example:**
```
GET /media/reels?size=50
```

**Returns:** Array of latest `ReelResponse` objects (no category filter)

**Code Reference:** `MediaServiceClient.fetchLatest()`

---

## 📦 How Feed-Service Maps the Data

### Received DTO: `MediaReelDto` (Internal)

```java
private static class MediaReelDto {
    public Long id;                    // Reel ID
    public String title;               // Title
    public String description;         // Description
    public String creatorId;           // Creator ID
    public Long duration;              // Duration in seconds
    public List<String> categoryBoxes; // Categories ← KEY for category filtering
    public List<String> hashtags;      // Hashtags
    public List<String> tags;          // Tags
    public String mediaUrl;            // MinIO video URL
    public String thumbnailUrl;        // MinIO thumbnail URL
    public Long views;                 // View count
    public Long likes;                 // Like count
    public Long shares;                // Share count
    public Double score;               // Engagement score
    public String status;              // Processing status
}
```

### Mapped to Feed Domain Model: `Reel`

```java
Reel.builder()
    .id(String.valueOf(r.id))
    .title(r.title)
    .description(r.description)
    .creatorId(r.creatorId)
    .views(r.views)
    .likes(r.likes)
    .watchTime(r.duration)           // duration → watchTime
    .shares(r.shares)
    .category(r.categoryBoxes[0])    // First category used
    .score(r.score)
    .mediaUrl(r.mediaUrl)            // MinIO URL
    .thumbnailUrl(r.thumbnailUrl)    // MinIO URL
    .build()
```

---

## 🎯 Category-Based Filtering

### How Categories Work

**In Media-Service Database:**
```sql
reels table:
- id: 10
- title: "Gaming Highlights"
- categoryBoxes: ["Gaming", "Entertainment"]  -- Stored as array
```

**Feed-Service Query:**
```
GET /media/reels?category=Gaming
```

**Media-Service Logic:**
```java
@GetMapping
public ResponseEntity<List<ReelResponse>> list(
    @RequestParam(value = "category", required = false) String category,
    @RequestParam(value = "page", defaultValue = "0") int page,
    @RequestParam(value = "size", defaultValue = "20") int size
) {
    if (category != null && !category.isBlank()) {
        // Query database for reels with this category
        data = applicationService.listReelsByCategory(category, page, size);
    }
    return ResponseEntity.ok(data);
}
```

**Repository Query:**
```java
// Finds reels where categoryBoxes array contains the specified category
@Query("SELECT r FROM ReelAggregate r JOIN r.metadata.categoryBoxes cb WHERE cb = :category")
Page<ReelAggregate> findByCategory(@Param("category") String category, Pageable pageable);
```

---

## 🔍 Example: Complete Data Flow

### Step-by-Step Example

**1. User Requests Gaming Feed:**
```http
GET /api/feed/category/Gaming
Authorization: Bearer {jwt-token}
```

**2. Feed-Service Fetches from Media-Service:**
```java
// Feed-Service internal call
List<Reel> reels = mediaServiceClient.fetchByCategory("Gaming", 0, 20);
```

**3. Media-Service REST Call:**
```http
GET http://media-service:8082/media/reels?category=Gaming&page=0&size=20
```

**4. Media-Service Response:**
```json
[
  {
    "id": 10,
    "creatorId": "user123",
    "title": "Epic Gaming Moments",
    "description": "Check out these amazing plays!",
    "type": "reel",
    "mediaUrl": "http://minio:9000/media-files/media/10/abc123-video.mp4",
    "thumbnailUrl": "http://minio:9000/media-files/thumbs/10/def456-thumb.jpg",
    "hashtags": ["#gaming", "#esports", "#highlights"],
    "tags": ["@progamer"],
    "categoryBoxes": ["Gaming", "Entertainment"],
    "uploadTimestamp": "2025-12-05T05:30:00Z",
    "duration": 60,
    "durationUnit": "seconds",
    "language": "en",
    "visibility": "PUBLIC",
    "location": "Los Angeles, USA",
    "views": 1523,
    "likes": 234,
    "shares": 45,
    "score": 87.5,
    "status": "READY"
  },
  {
    "id": 15,
    "creatorId": "user456",
    "title": "Gaming Tutorial",
    // ... more metadata
  }
]
```

**5. Feed-Service Maps to Domain Model:**
```java
Reel reel = Reel.builder()
    .id("10")
    .title("Epic Gaming Moments")
    .creatorId("user123")
    .category("Gaming")  // First from categoryBoxes
    .views(1523L)
    .likes(234L)
    .shares(45L)
    .watchTime(60L)
    .score(87.5)
    .mediaUrl("http://minio:9000/media-files/media/10/abc123-video.mp4")
    .thumbnailUrl("http://minio:9000/media-files/thumbs/10/def456-thumb.jpg")
    .build();
```

**6. Feed-Service Sends ML Model for Ranking:**
```java
// Sends to ML model for personalized ranking
mlService.rankReels(reels, userPreferences);
```

**7. Feed-Service Returns Ranked Feed:**
```json
{
  "category": "Gaming",
  "reels": [
    {
      "id": "10",
      "title": "Epic Gaming Moments",
      "mediaUrl": "http://minio:9000/media-files/media/10/abc123-video.mp4",
      "thumbnailUrl": "http://minio:9000/media-files/thumbs/10/def456-thumb.jpg",
      // ... full metadata
      "rank": 1,
      "relevanceScore": 0.95
    }
  ]
}
```

---

## 🎨 RabbitMQ Message (Alternative/Async)

### MediaProcessedMessage (Not Used by Feed-Service Currently)

Although media-service publishes to RabbitMQ, feed-service doesn't consume these messages. Instead, it pulls data on-demand via REST API.

**Message Structure:**
```java
public class MediaProcessedMessage {
    private String reelId;           // Reel ID
    private String videoUrl;         // MinIO video URL
    private String thumbnailUrl;     // MinIO thumbnail URL
    private String creatorId;        // Creator ID
    private Long duration;           // Duration
    private String category;         // Primary category
    private String status;           // SUCCESS, FAILED
    private String errorMessage;     // If failed
}
```

**Published to:** `media.exchange` with routing key `media.processed`

**Consumer:** ML Model service (for updating rankings)

---

## 📊 Key Metadata Fields Summary

### Critical for Feed Generation:

| Field | Purpose | Example |
|-------|---------|---------|
| **categoryBoxes** | Category filtering | `["Gaming", "Sports"]` |
| **views, likes, shares** | Engagement metrics | `1523, 234, 45` |
| **score** | Pre-calculated relevance | `87.5` |
| **creatorId** | Creator-based filtering | `"user123"` |
| **duration** | Watch time metric | `60` (seconds) |

### Media Delivery:

| Field | Purpose | Example |
|-------|---------|---------|
| **mediaUrl** | Video playback URL | `http://minio:9000/.../video.mp4` |
| **thumbnailUrl** | Thumbnail preview | `http://minio:9000/.../thumb.jpg` |

### Content Discovery:

| Field | Purpose | Example |
|-------|---------|---------|
| **hashtags** | Tag-based search | `["#gaming", "#fps"]` |
| **tags** | User mentions | `["@progamer"]` |
| **language** | Localization | `"en"` |
| **location** | Geo-filtering | `"Los Angeles, USA"` |

---

## 🔧 Configuration

### Feed-Service Configuration

**application.properties:**
```properties
# Media Service Base URL
feed.media.base.url=${FEED_MEDIA_BASE_URL:http://localhost:8082}

# Service name for Eureka discovery
feed.media.service.name=media-service
```

**WebClient Setup:**
```java
@Bean
@Qualifier("mediaWebClient")
public WebClient mediaWebClient(
    @LoadBalanced WebClient.Builder builder,
    @Value("${feed.media.service.name:media-service}") String serviceName
) {
    return builder
        .baseUrl("http://" + serviceName)  // Uses Eureka service discovery
        .build();
}
```

---

## 🎯 Complete Metadata Transfer Summary

### What Gets Sent:

✅ **21 metadata fields** in total  
✅ **Full reel details** (title, description, URLs)  
✅ **Classification data** (categories, hashtags, tags)  
✅ **Engagement metrics** (views, likes, shares, score)  
✅ **Media URLs** (video and thumbnail from MinIO)  
✅ **Processing status** (READY, UPLOADING, FAILED)  

### How It's Transferred:

📡 **HTTP REST API** - Primary method (WebClient)  
🔄 **Service Discovery** - Via Eureka (media-service)  
📊 **JSON Format** - Standard REST response  
📄 **Pagination** - Supports page/size parameters  
🎯 **Filtering** - By category, creator, or latest  

### Categories Supported:

- Gaming
- Music
- Sports
- Entertainment
- Food
- Travel
- Fitness
- Art
- News
- (Any custom category)

---

## 📝 Code References

**Feed-Service Client:**
- `MediaServiceClient.java` - Lines 30-160
- Methods: `fetchByCategory()`, `fetchById()`, `fetchLatest()`

**Media-Service API:**
- `MediaController.java` - Lines 186-207
- Endpoint: `GET /media/reels`

**Response DTO:**
- `ReelResponse.java` - Complete record with 21 fields

**Domain Model:**
- `Reel.java` (feed-service) - Mapped domain object

---

*This ensures feed-service gets all necessary metadata to generate personalized, category-based feeds with full media access!*

---

**Generated:** December 5, 2025

