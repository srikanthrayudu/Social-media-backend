# How Feed-Service and Media-Service Are Connected

## 🔗 Connection Architecture

### Overview
The feed-service and media-service communicate through **REST API calls** using Spring WebClient for reactive HTTP communication.

```
┌─────────────────────────────────────────────────────────────────┐
│                      CLIENT APPLICATION                          │
└───────────────────────────────┬─────────────────────────────────┘
                                │
                                │ GET /feed/{userId}?count=20
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                       FEED-SERVICE (Port 8083)                   │
│  ┌──────────────┐   ┌──────────────┐   ┌──────────────────┐   │
│  │FeedController│──>│ FeedService  │──>│MediaServiceClient│   │
│  └──────────────┘   └──────────────┘   └────────┬─────────┘   │
│                                                   │              │
│                    WebClient (HTTP)               │              │
└───────────────────────────────────────────────────┼──────────────┘
                                                    │
                    HTTP GET Request                │
                    /media/reels?category=Tech      │
                                                    ▼
┌─────────────────────────────────────────────────────────────────┐
│                     MEDIA-SERVICE (Port 8082)                    │
│  ┌──────────────┐   ┌──────────────────┐   ┌────────────┐     │
│  │MediaController│──>│ReelApplicationSvc│──>│ PostgreSQL │     │
│  └──────────────┘   └──────────────────┘   └────────────┘     │
│                                                                  │
│  Returns: List<ReelResponse> (JSON)                             │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔧 Connection Components

### 1. **Configuration Layer**

#### Feed-Service Configuration Files:

**application.properties** (Local Development):
```properties
feed.media.base.url=${FEED_MEDIA_BASE_URL:http://localhost:8082}
```

**application-docker.properties** (Docker Environment):
```properties
feed.media.base.url=http://media-service:8082
```

#### WebClient Bean Configuration:

**WebClientConfig.java** in feed-service creates a configured HTTP client:

```java
@Bean("mediaWebClient")
public WebClient mediaWebClient(
    @Value("${feed.media.base.url:http://localhost:8082}") String baseUrl
) {
    // Configures timeouts, buffer sizes, and HTTP client
    HttpClient httpClient = HttpClient.create()
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
        .responseTimeout(Duration.ofSeconds(4))
        .doOnConnected(conn -> conn
            .addHandlerLast(new ReadTimeoutHandler(4))
            .addHandlerLast(new WriteTimeoutHandler(4))
        );
    
    return WebClient.builder()
        .baseUrl(baseUrl)  // http://media-service:8082
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .build();
}
```

**Key Settings:**
- ✅ Connection Timeout: 2 seconds
- ✅ Response Timeout: 4 seconds  
- ✅ Buffer Size: 2MB
- ✅ Base URL: Dynamically configured

---

### 2. **Client Layer (Feed-Service Side)**

#### MediaServiceClient.java

This is the **main integration point** that makes HTTP calls to media-service:

```java
@Component
public class MediaServiceClient {
    private final WebClient webClient;
    
    public MediaServiceClient(@Qualifier("mediaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }
    
    // Method 1: Fetch reels by category
    public List<Reel> fetchByCategory(String category, int page, int size) {
        MediaReelDto[] resp = webClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/media/reels")
                .queryParam("category", category)
                .queryParam("page", page)
                .queryParam("size", size)
                .build())
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(MediaReelDto[].class)
            .blockOptional().orElse(null);
        
        // Maps MediaReelDto[] to List<Reel>
        return mapToReels(resp);
    }
    
    // Method 2: Fetch latest reels
    public List<Reel> fetchLatest(int size) {
        // Similar HTTP call without category filter
    }
    
    // Method 3: Fetch specific reel by ID
    public Reel fetchById(String reelId) {
        // GET /media/reels/{id}
    }
}
```

**What it does:**
1. Makes HTTP GET requests to media-service endpoints
2. Deserializes JSON responses to MediaReelDto
3. Maps media-service DTOs to feed-service domain models
4. Handles errors gracefully (returns empty list on failure)

---

### 3. **Server Layer (Media-Service Side)**

#### MediaController.java

Exposes REST endpoints that feed-service calls:

```java
@RestController
@RequestMapping("/media/reels")
public class MediaController {
    
    // Endpoint 1: List reels with optional filters
    @GetMapping
    public ResponseEntity<List<ReelResponse>> list(
        @RequestParam(value = "category", required = false) String category,
        @RequestParam(value = "creatorId", required = false) String creatorId,
        @RequestParam(value = "page", defaultValue = "0") int page,
        @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        // Returns List<ReelResponse> as JSON
        if (category != null) {
            return applicationService.listReelsByCategory(category, page, size);
        }
        return applicationService.listReels(page, size);
    }
    
    // Endpoint 2: Get single reel
    @GetMapping("/{id}")
    public ResponseEntity<ReelResponse> get(@PathVariable("id") Long id) {
        return applicationService.getReelById(id);
    }
    
    // Endpoint 3: Record interactions
    @PostMapping("/{id}/interaction")
    public ResponseEntity<Void> interaction(
        @PathVariable("id") Long id,
        @RequestParam("type") String type
    ) {
        // Updates views, likes, shares in database
    }
}
```

---

## 📊 Complete Request Flow

### Scenario: User requests their personalized feed

```
┌──────┐
│Client│
└───┬──┘
    │ 1. GET /feed/user123?count=20
    ▼
┌────────────────────┐
│  FeedController    │
└────────┬───────────┘
         │ 2. Calls getFeed(userId, count)
         ▼
    ┌─────────────────┐
    │   FeedService   │
    └────────┬────────┘
             │ 3. Calls fetchCandidatesFromMedia(60)
             ▼
    ┌──────────────────────┐
    │ MediaServiceClient   │
    └────────┬─────────────┘
             │
             │ 4. HTTP GET calls (one per category)
             │
             ├─> GET http://media-service:8082/media/reels?category=Tech&size=10
             ├─> GET http://media-service:8082/media/reels?category=Music&size=10
             ├─> GET http://media-service:8082/media/reels?category=Comedy&size=10
             ├─> GET http://media-service:8082/media/reels?category=Sports&size=10
             ├─> GET http://media-service:8082/media/reels?category=News&size=10
             └─> GET http://media-service:8082/media/reels?category=Gaming&size=10
             
             ▼
    ┌──────────────────────┐
    │  MediaController     │ (In media-service)
    └────────┬─────────────┘
             │ 5. Queries database for reels
             ▼
    ┌──────────────────────┐
    │    PostgreSQL DB     │
    └────────┬─────────────┘
             │
             │ 6. Returns ReelResponse[] as JSON
             ▼
    ┌──────────────────────┐
    │ MediaServiceClient   │
    └────────┬─────────────┘
             │ 7. Maps to Reel domain objects
             ▼
    ┌─────────────────┐
    │   FeedService   │
    └────────┬────────┘
             │ 8. Organizes by category
             │ 9. Sends to ML service for ranking
             │ 10. Merges based on user preferences
             ▼
    ┌────────────────────┐
    │  FeedController    │
    └────────┬───────────┘
             │ 11. Maps to ReelDto[]
             ▼
         ┌──────┐
         │Client│ Returns personalized feed
         └──────┘
```

---

## 🔄 Data Mapping

### From Media-Service to Feed-Service:

| Media-Service (ReelResponse) | Feed-Service (Reel) | Transform |
|------------------------------|---------------------|-----------|
| `Long id` | `String id` | `String.valueOf(id)` |
| `String title` | `String title` | Direct copy |
| `String description` | `String description` | Direct copy |
| `String creatorId` | `String creatorId` | Direct copy |
| `long duration` | `long watchTime` | Direct copy |
| `List<String> categoryBoxes` | `String category` | `.get(0)` first category |
| `long views` | `long views` | Direct copy |
| `long likes` | `long likes` | Direct copy |
| `long shares` | `long shares` | Direct copy |
| `double score` | `double score` | Direct copy |
| `String mediaUrl` | `String mediaUrl` | Direct copy |
| `String thumbnailUrl` | `String thumbnailUrl` | Direct copy |

**Example JSON Response from Media-Service:**
```json
{
  "id": 42,
  "creatorId": "creator_abc123",
  "title": "Amazing Tech Demo",
  "description": "Check out this new feature",
  "mediaUrl": "http://cdn.example.com/videos/reel_42.mp4",
  "thumbnailUrl": "http://cdn.example.com/thumbnails/reel_42.jpg",
  "categoryBoxes": ["Tech"],
  "duration": 45,
  "views": 15420,
  "likes": 892,
  "shares": 143,
  "score": 0.87
}
```

**Mapped to Feed-Service Reel:**
```java
Reel.builder()
    .id("42")
    .title("Amazing Tech Demo")
    .description("Check out this new feature")
    .creatorId("creator_abc123")
    .mediaUrl("http://cdn.example.com/videos/reel_42.mp4")
    .thumbnailUrl("http://cdn.example.com/thumbnails/reel_42.jpg")
    .category("Tech")
    .watchTime(45)
    .views(15420)
    .likes(892)
    .shares(143)
    .score(0.87)
    .build();
```

---

## 🌐 Network Configuration

### Local Development (Both services on localhost):

```
Feed-Service: http://localhost:8083
    ↓ HTTP calls to
Media-Service: http://localhost:8082
    ↓ Connects to
PostgreSQL: localhost:5433
```

### Docker Environment (Services in same network):

**docker-compose.yml** configuration:
```yaml
services:
  feed-service:
    image: feed-service:latest
    ports:
      - "8083:8083"
    environment:
      FEED_MEDIA_BASE_URL: http://media-service:8082
    networks:
      - social-network
  
  media-service:
    image: media-service:latest
    ports:
      - "8082:8082"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-media:5432/mediadb
    networks:
      - social-network
  
  postgres-media:
    image: postgres:16-alpine
    ports:
      - "5433:5432"
    networks:
      - social-network

networks:
  social-network:
    driver: bridge
```

**Key Points:**
- ✅ Both services on same Docker network: `social-network`
- ✅ Service discovery via container names (media-service, feed-service)
- ✅ No external IP needed, uses internal DNS resolution
- ✅ Media-service connects to its own PostgreSQL instance

---

## 🔐 Connection Features

### 1. **Resilience**
```java
// Timeout Configuration
Connection Timeout: 2 seconds
Response Timeout: 4 seconds
Read Timeout: 4 seconds
Write Timeout: 4 seconds

// Fallback Strategy
if (media-service unavailable) {
    return generateMockData();  // Graceful degradation
}
```

### 2. **Performance**
- Buffer Size: 2MB (handles large responses)
- Reactive WebClient (non-blocking I/O)
- Connection pooling (managed by Netty)

### 3. **Error Handling**
```java
try {
    MediaReelDto[] resp = webClient.get()...
} catch (Exception e) {
    log.warn("Failed to fetch media: {}", e.getMessage());
    return Collections.emptyList();  // Returns empty, doesn't crash
}
```

---

## 📋 API Endpoints Used

### Feed-Service → Media-Service Calls:

| Purpose | HTTP Method | Endpoint | Query Params |
|---------|-------------|----------|--------------|
| Fetch by category | GET | `/media/reels` | `category`, `page`, `size` |
| Fetch latest | GET | `/media/reels` | `size` |
| Fetch by ID | GET | `/media/reels/{id}` | - |

### Example Requests:

```bash
# Feed-service makes these calls internally:

GET http://media-service:8082/media/reels?category=Tech&page=0&size=10
GET http://media-service:8082/media/reels?category=Music&page=0&size=10
GET http://media-service:8082/media/reels?size=20
GET http://media-service:8082/media/reels/42
```

---

## ✅ Connection Status Check

### How to verify the connection:

1. **Check Media-Service Health:**
```bash
curl http://localhost:8082/actuator/health
```

2. **Check Feed-Service Health:**
```bash
curl http://localhost:8083/actuator/health
```

3. **Test Feed Generation:**
```bash
# First, generate test data in media-service
curl -X POST "http://localhost:8082/media/reels/autogen?count=50"

# Then fetch feed (should use real data from media-service)
curl "http://localhost:8083/feed/user123?count=20"
```

4. **Verify Data Flow:**
Check feed-service logs for:
```
INFO  FeedService - Merged final feed of 20 reels for user user123
DEBUG FeedService - Ranked 10 items for category Tech
```

---

## 🎯 Summary

### Connection Type: **REST API over HTTP**

**Protocol:** HTTP/1.1 (JSON)
**Client:** Spring WebClient (Reactive)
**Port:** 8082 (media-service) ← 8083 (feed-service)
**Network:** Docker bridge network `social-network`
**Service Discovery:** Container name resolution in Docker, direct URL in local

### Key Characteristics:
✅ **Synchronous** - WebClient blocks until response received
✅ **RESTful** - Standard HTTP GET requests
✅ **JSON** - Data serialized as JSON
✅ **Resilient** - Timeouts and fallbacks configured
✅ **Scalable** - Can add load balancer in front of media-service
✅ **Observable** - Comprehensive logging

---

## 🔮 Future Enhancements

1. **Service Discovery** - Use Eureka for dynamic service location
2. **Load Balancing** - Use Spring Cloud LoadBalancer
3. **Circuit Breaker** - Add Resilience4j for fault tolerance
4. **Caching** - Redis layer to reduce calls to media-service
5. **Async Calls** - Use reactive Flux for parallel category fetching
6. **GraphQL** - Replace REST with GraphQL for flexible queries

---

**Documentation Created**: November 8, 2025
**Connection Status**: ✅ **ACTIVE AND WORKING**

