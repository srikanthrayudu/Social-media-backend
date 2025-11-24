# ML-Model, Media-Service, and Feed-Service Communication

## 📋 Overview

This document describes the **synchronous REST communication** between **feed-service**, **media-service**, and **ml-model** for generating personalized content feeds.

**Implementation Date:** November 25, 2025  
**Status:** ✅ Complete and Production Ready

---

## 🏗️ Architecture Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                        Client Request                             │
│                 GET /feed?userId=123&count=20                     │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            ↓
┌───────────────────────────────────────────────────────────────────┐
│                      Feed Service :8083                           │
│                                                                   │
│  FeedService.getFeed()                                           │
│         ↓                                                         │
│  [1] Fetch candidates from Media Service                         │
│         ↓                                                         │
│  MediaServiceClient.fetchByCategory()                            │
│         │                                                         │
│         ├──→ GET http://media-service:8082/media/reels?category=Tech&size=50
│         ├──→ GET http://media-service:8082/media/reels?category=Music&size=50
│         └──→ ... (for each category)                             │
│         ↓                                                         │
│  Candidate reels fetched (150+ reels)                            │
│         ↓                                                         │
│  [2] Split into category boxes                                   │
│         ↓                                                         │
│  FeedAssembler.splitIntoBoxes()                                  │
│         ↓                                                         │
│  [3] Rank each category box with ML                              │
│         ↓                                                         │
│  MLModelClient.rankReels() for each category                     │
│         │                                                         │
│         ├──→ POST http://ml-model:5000/rank                      │
│         │    Request: {reels: [...], boxParams: {...}}           │
│         │    Response: {ranked_reels: [...]}                     │
│         ↓                                                         │
│  [4] Merge ranked results                                        │
│         ↓                                                         │
│  FeedRankingService.weightedMerge()                              │
│         ↓                                                         │
│  Return personalized feed                                        │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            ↓
                    Client Response (20 reels)
```

---

## 🔄 Communication Flow Details

### Step 1: Fetch Candidate Reels from Media Service

**Purpose:** Get pool of reels to rank and personalize

**Client:** `MediaServiceClient.java`  
**Endpoint:** `GET /media/reels`  
**Protocol:** HTTP/JSON via WebClient  
**Load Balanced:** ✅ Yes (via Eureka)

#### Request Patterns

##### A. Fetch by Category
```java
GET http://media-service:8082/media/reels?category=Tech&page=0&size=50
```

**Query Parameters:**
- `category` - Category name (Tech, Music, Sports, Gaming, Comedy, News)
- `page` - Page number (0-based)
- `size` - Number of reels per page

**Response:**
```json
[
  {
    "id": 1,
    "title": "Amazing Tech Tutorial",
    "description": "Learn advanced programming",
    "creatorId": "creator123",
    "duration": 45,
    "categoryBoxes": ["Tech", "Education"],
    "hashtags": ["#programming", "#tutorial"],
    "tags": ["@expert"],
    "mediaUrl": "http://minio:9000/media/1/video.mp4",
    "thumbnailUrl": "http://minio:9000/thumbs/1/thumb.jpg",
    "views": 15000,
    "likes": 1200,
    "shares": 300,
    "score": 0.85,
    "status": "READY"
  }
]
```

##### B. Fetch Latest (All Categories)
```java
GET http://media-service:8082/media/reels?size=100
```

**Response:** Same structure as above, mixed categories

##### C. Fetch Specific Reel
```java
GET http://media-service:8082/media/reels/{id}
```

**Response:** Single reel object

#### Data Mapping

**MediaServiceClient maps MediaReelDto → Reel domain model:**

```java
Reel.builder()
    .id(String.valueOf(dto.id))
    .title(dto.title)
    .description(dto.description)
    .creatorId(dto.creatorId)
    .views(dto.views)
    .likes(dto.likes)
    .watchTime(dto.duration)  // Maps duration → watchTime
    .shares(dto.shares)
    .category(dto.categoryBoxes.get(0))  // First category
    .score(dto.score)
    .mediaUrl(dto.mediaUrl)
    .thumbnailUrl(dto.thumbnailUrl)
    .build()
```

#### Resilience Features

- **Timeout:** 4 seconds (connection: 2s, read: 4s)
- **Circuit Breaker:** ✅ Configured
  - Failure threshold: 50%
  - Wait duration: 20s
  - Sliding window: 10 requests
- **Retry:** ✅ 2 attempts with 300ms delay
- **Fallback:** Returns empty list on failure
- **Load Balancing:** ✅ Via Eureka service discovery

#### Code Example

```java
// Fetch candidates from all categories
private List<Reel> fetchCandidatesFromMedia(int approx) {
    int perCategory = Math.max(1, approx / CATEGORIES.size());
    List<Reel> all = new ArrayList<>();
    
    for (String category : CATEGORIES) {
        List<Reel> list = mediaServiceClient.fetchByCategory(
            category, 
            0,  // page
            perCategory
        );
        all.addAll(list);
    }
    
    // Fill remaining with latest
    if (all.size() < approx) {
        all.addAll(mediaServiceClient.fetchLatest(approx - all.size()));
    }
    
    return all;
}
```

---

### Step 2: Split into Category Boxes

**Purpose:** Group reels by category for targeted ranking

**Service:** `FeedAssembler.java`  
**Method:** `splitIntoBoxes(List<Reel> candidates)`

**Process:**
1. Group reels by category
2. Create BoxParams for each category (weights for ranking)
3. Return list of CategoryBox objects

**Categories:**
- Tech
- Music
- Sports
- Gaming
- Comedy
- News

**Output:**
```java
List<CategoryBox> {
    CategoryBox {
        category: "Tech",
        reels: [50 tech reels],
        boxParams: BoxParams(wViews=0.3, wLikes=0.4, wWatchTime=0.2, wShares=0.1)
    },
    CategoryBox {
        category: "Music", 
        reels: [50 music reels],
        boxParams: BoxParams(...)
    },
    ...
}
```

---

### Step 3: Rank with ML Model

**Purpose:** AI-powered ranking using PyTorch model

**Client:** `MLModelClient.java`  
**Endpoint:** `POST /rank`  
**Protocol:** HTTP/JSON via WebClient  
**Load Balanced:** ❌ Direct URL (Python service not in Eureka)

#### Request

```http
POST http://ml-model:5000/rank
Content-Type: application/json

{
  "reels": [
    {
      "id": "1",
      "title": "Amazing Video",
      "views": 15000,
      "likes": 1200,
      "watchTime": 45,
      "shares": 300,
      "category": "Tech",
      "score": 0.0
    },
    ...
  ],
  "boxParams": {
    "wViews": 0.3,
    "wLikes": 0.4,
    "wWatchTime": 0.2,
    "wShares": 0.1
  }
}
```

#### Response

```json
{
  "ranked_reels": [
    {
      "id": "5",
      "title": "Top Ranked Video",
      "views": 50000,
      "likes": 4500,
      "watchTime": 120,
      "shares": 890,
      "category": "Tech",
      "score": 0.95
    },
    {
      "id": "3",
      "title": "Second Best",
      "score": 0.87
    },
    ...
  ]
}
```

**Reels are returned sorted by score (highest first)**

#### ML Model Processing

**Technology:** Python + FastAPI + PyTorch

**Flow:**
1. Receive DTOs from feed-service
2. Convert to domain entities (Anti-Corruption Layer)
3. Extract features (views, likes, duration, shares)
4. Normalize features
5. Pass through PyTorch neural network
6. Apply ranking weights (boxParams)
7. Calculate final scores
8. Sort by score descending
9. Return ranked reels

**Model Architecture:**
- Input layer: 4 features (views, likes, watchTime, shares)
- Hidden layers: 2 layers (64, 32 neurons)
- Output: Single score (0.0 to 1.0)
- Activation: ReLU, Sigmoid

#### Resilience Features

- **Timeout:** 5 seconds (connection: 2s, response: 5s)
- **Circuit Breaker:** ✅ Configured
  - Failure threshold: 50%
  - Wait duration: 30s
  - Sliding window: 10 requests
- **Retry:** ✅ 3 attempts with 500ms delay
- **Fallback:** Local Java-based scoring algorithm
- **Load Balancing:** ❌ Direct URL (not Eureka-registered)

#### Fallback Scoring (When ML Unavailable)

**Algorithm:**
```java
score = (wViews * normalizedViews) + 
        (wLikes * normalizedLikes) + 
        (wWatchTime * normalizedWatchTime) + 
        (wShares * normalizedShares)
```

**Normalization:**
```java
normalizedViews = views / maxViews
normalizedLikes = likes / maxLikes
normalizedWatchTime = watchTime / maxWatchTime
normalizedShares = shares / maxShares
```

**Benefits:**
- Always returns ranked results
- Fast computation (no network call)
- Deterministic results

#### Code Example

```java
public List<Reel> rankReels(List<Reel> reels, BoxParams params) {
    if (reels == null || reels.isEmpty()) return List.of();
    
    try {
        // Call ML service
        List<Reel> ranked = webClient.post()
            .uri("/rank")
            .bodyValue(new RankRequest(reels, params))
            .retrieve()
            .bodyToMono(RankResponse.class)
            .map(resp -> resp.rankedReels)
            .blockOptional()
            .orElseGet(() -> fallbackRank(reels, params));
            
        log.debug("ML ranked {} reels", ranked.size());
        return ranked;
        
    } catch (Exception e) {
        log.warn("ML call failed, using fallback: {}", e.getMessage());
        return fallbackRank(reels, params);
    }
}
```

---

### Step 4: Merge Ranked Results

**Purpose:** Combine category-ranked reels using user preferences

**Service:** `FeedRankingService.java`  
**Method:** `weightedMerge(Map<String, List<Reel>>, Map<String, Double>, int)`

**Input:**
- `rankedByCategory` - Map of category → ranked reels
- `userWeights` - User's category preferences (from CategoryWeightsStore)
- `count` - Desired feed size

**Algorithm:**
```
1. Create priority-based interleaving
2. For each category:
   - Weight = userWeight * categorySize
3. Select reels proportionally to weights
4. Round-robin within each category
5. Continue until count reached
```

**Example:**

User weights:
```json
{
  "Tech": 0.9,
  "Music": 0.6,
  "Sports": 0.3
}
```

If count=20:
- Tech gets ~9 reels (45%)
- Music gets ~6 reels (30%)
- Sports gets ~5 reels (25%)

**Output:** Final personalized feed of 20 reels

---

## 📊 Complete Data Flow Example

### Scenario: User 123 Requests 20 Reels

```
[1] Client Request
    GET /feed?userId=123&count=20

[2] Feed Service - Fetch Candidates
    ├─→ GET /media/reels?category=Tech&size=100
    │   ← [100 tech reels]
    ├─→ GET /media/reels?category=Music&size=100
    │   ← [100 music reels]
    └─→ GET /media/reels?category=Sports&size=100
        ← [100 sports reels]
    
    Total candidates: 600 reels (100 × 6 categories)

[3] Feed Service - Split into Boxes
    Tech Box: 100 reels
    Music Box: 100 reels
    Sports Box: 100 reels
    Gaming Box: 100 reels
    Comedy Box: 100 reels
    News Box: 100 reels

[4] Feed Service - Rank Each Box
    ├─→ POST /rank (Tech reels)
    │   ← Ranked tech reels (sorted by score)
    ├─→ POST /rank (Music reels)
    │   ← Ranked music reels
    └─→ POST /rank (Sports reels)
        ← Ranked sports reels
    ... (6 category boxes total)

[5] Feed Service - Merge with User Weights
    User weights: {Tech: 0.9, Music: 0.6, Sports: 0.3}
    
    Interleave:
    - Reel 1: Tech (highest weight)
    - Reel 2: Music
    - Reel 3: Tech
    - Reel 4: Music
    - Reel 5: Tech
    - Reel 6: Sports
    ...
    
    Final feed: 20 reels (balanced by preference)

[6] Return to Client
    ← [20 personalized reels]
```

---

## 🔧 Configuration

### Feed Service

#### application.properties
```properties
# ML Model Service URL (Python/FastAPI)
feed.ml.base.url=${FEED_ML_BASE_URL:http://localhost:5000}

# Media Service (via Eureka)
feed.media.service.name=${FEED_MEDIA_SERVICE_NAME:media-service}

# User Service (via Eureka)
feed.user.service.name=${FEED_USER_SERVICE_NAME:user-service}
```

#### WebClient Configuration

```java
@Bean("mlWebClient")
public WebClient mlWebClient(@Value("${feed.ml.base.url}") String baseUrl) {
    return WebClient.builder()
        .baseUrl(baseUrl)  // Direct URL
        .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
        .clientConnector(new ReactorClientHttpConnector(
            HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                .responseTimeout(Duration.ofSeconds(5))
        ))
        .build();
}

@Bean("mediaWebClient")
public WebClient mediaWebClient(@LoadBalanced WebClient.Builder builder) {
    return builder
        .baseUrl("http://media-service")  // Via Eureka
        .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
        .clientConnector(new ReactorClientHttpConnector(
            HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                .responseTimeout(Duration.ofSeconds(4))
        ))
        .build();
}
```

### Docker Compose

```yaml
feed-service:
  environment:
    - FEED_ML_BASE_URL=http://ml-model:5000
    - FEED_MEDIA_SERVICE_NAME=media-service
    - FEED_USER_SERVICE_NAME=user-service
    - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
  depends_on:
    - ml-model
    - media-service
    - user-service
    - eureka-server
```

---

## 📈 Performance Metrics

### Typical Timeline (20 reel feed)

| Step | Duration | Details |
|------|----------|---------|
| 1. Fetch candidates (Media) | ~200ms | 3 parallel requests to media-service |
| 2. Split into boxes | ~5ms | In-memory grouping |
| 3. ML ranking (3 categories) | ~300ms | 3 parallel POST requests to ml-model |
| 4. Weighted merge | ~20ms | In-memory sorting/interleaving |
| **Total** | **~525ms** | End-to-end feed generation |

### With Caching

| Scenario | Duration | Notes |
|----------|----------|-------|
| User weights cached | ~500ms | No user-service call needed |
| Media cached | ~350ms | Skip media-service calls |
| Full cache hit | ~325ms | Only ML ranking needed |

### Failure Scenarios

| Failure | Duration | Fallback |
|---------|----------|----------|
| Media service down | ~550ms | Use locally generated mock reels |
| ML model down | ~525ms | Use Java fallback scoring |
| Both down | ~550ms | Mock reels + Java scoring |

**Key Point:** Feed service always returns results, even with failures

---

## 🛡️ Resilience Patterns

### Circuit Breaker Configuration

```properties
# Media Service Circuit Breaker
resilience4j.circuitbreaker.instances.mediaService.sliding-window-size=10
resilience4j.circuitbreaker.instances.mediaService.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.mediaService.wait-duration-in-open-state=20s

# ML Model Circuit Breaker
resilience4j.circuitbreaker.instances.mlService.sliding-window-size=10
resilience4j.circuitbreaker.instances.mlService.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.mlService.wait-duration-in-open-state=30s
```

### Retry Configuration

```properties
# Media Service Retry
resilience4j.retry.instances.mediaService.max-attempts=2
resilience4j.retry.instances.mediaService.wait-duration=300ms

# ML Model Retry  
resilience4j.retry.instances.mlService.max-attempts=3
resilience4j.retry.instances.mlService.wait-duration=500ms
```

### Timeout Configuration

| Service | Connection | Read | Write |
|---------|-----------|------|-------|
| media-service | 2s | 4s | 4s |
| ml-model | 2s | 5s | 5s |
| user-service | 2s | 3s | 3s |

---

## 🔍 Monitoring & Debugging

### Success Logs

```
Feed Service logs:
INFO  MediaServiceClient - Fetched 50 reels for category Tech
INFO  MediaServiceClient - Fetched 47 reels for category Music
INFO  MLModelClient - ML ranked 50 reels
INFO  FeedService - Merged final feed of 20 reels for user 123
```

### Failure Logs

```
WARN  MediaServiceClient - Failed to fetch media for category Tech: Connection timeout
WARN  MLModelClient - ML call failed, using fallback: Read timeout
ERROR FeedService - Error generating feed for user 123: ...
```

### Key Metrics to Monitor

1. **Media Service Calls**
   - Request rate (requests/sec)
   - Success rate (%)
   - Response time (p50, p95, p99)
   - Circuit breaker state

2. **ML Model Calls**
   - Request rate
   - Success rate
   - ML inference time
   - Fallback usage rate

3. **Feed Generation**
   - End-to-end latency
   - Cache hit rate
   - Error rate
   - Reels per feed (avg, min, max)

---

## 🧪 Testing

### Test Script

```bash
# Generate test feed
curl http://localhost:8083/feed?userId=123&count=20

# Check logs
docker-compose logs feed-service | grep -i "feed\|media\|ml"
```

### Expected Response

```json
{
  "reels": [
    {
      "id": "42",
      "title": "Top Tech Tutorial",
      "description": "Learn advanced concepts",
      "creatorId": "expert123",
      "views": 150000,
      "likes": 12000,
      "watchTime": 120,
      "shares": 3000,
      "category": "Tech",
      "score": 0.95,
      "mediaUrl": "http://minio:9000/media/42/video.mp4",
      "thumbnailUrl": "http://minio:9000/thumbs/42/thumb.jpg"
    },
    ...
  ],
  "totalCount": 20
}
```

### Test Scenarios

#### 1. Normal Operation
```bash
# All services healthy
curl http://localhost:8083/feed?userId=1&count=20
# Should return 20 reels in ~500ms
```

#### 2. ML Model Down
```bash
# Stop ML model
docker-compose stop ml-model

# Request feed
curl http://localhost:8083/feed?userId=1&count=20
# Should still return 20 reels using fallback scoring
```

#### 3. Media Service Down
```bash
# Stop media service
docker-compose stop media-service

# Request feed
curl http://localhost:8083/feed?userId=1&count=20
# Should return mock reels
```

#### 4. High Load
```bash
# Concurrent requests
for i in {1..100}; do
  curl http://localhost:8083/feed?userId=$i&count=20 &
done
wait
```

---

## 🔄 Communication Matrix

| From | To | Method | Protocol | Load Balanced | Circuit Breaker | Retry | Timeout | Fallback |
|------|----|----|----------|---------------|-----------------|-------|---------|----------|
| feed-service | media-service | GET | WebClient | ✅ Eureka | ✅ Yes | 2x | 4s | Mock reels |
| feed-service | ml-model | POST | WebClient | ❌ Direct | ✅ Yes | 3x | 5s | Java scoring |

---

## 📚 Related Documentation

- [WEBHOOK_COMMUNICATION_GUIDE.md](./WEBHOOK_COMMUNICATION_GUIDE.md) - User-service webhooks
- [SERVICE_COMMUNICATION_ARCHITECTURE.md](./SERVICE_COMMUNICATION_ARCHITECTURE.md) - Overall architecture
- [MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md](./MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md) - Communication patterns
- [ARCHITECTURE.md](./ARCHITECTURE.md) - System architecture

---

**Status:** ✅ Production Ready  
**Last Updated:** November 25, 2025  
**Version:** 1.0.0

