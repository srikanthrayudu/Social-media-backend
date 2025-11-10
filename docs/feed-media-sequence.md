```mermaid
sequenceDiagram
    participant Client
    participant FeedController
    participant FeedService
    participant MediaClient as MediaServiceClient
    participant MediaController as MediaController<br/>(Media-Service)
    participant MediaDB as PostgreSQL<br/>(Media DB)
    participant ML as ML Service
    
    Note over Client,MediaDB: User Requests Personalized Feed
    
    Client->>FeedController: GET /feed/user123?count=20
    activate FeedController
    
    FeedController->>FeedService: getFeed("user123", 20)
    activate FeedService
    
    Note over FeedService: Fetch 60 candidate reels (3x requested)
    
    FeedService->>MediaClient: fetchCandidatesFromMedia(60)
    activate MediaClient
    
    Note over MediaClient: Fetch 10 reels per category
    
    loop For each category (Tech, Music, Comedy, Sports, News, Gaming)
        MediaClient->>MediaController: GET /media/reels?category=Tech&page=0&size=10
        activate MediaController
        
        MediaController->>MediaDB: SELECT * FROM reels WHERE category='Tech' LIMIT 10
        activate MediaDB
        MediaDB-->>MediaController: Reel Records
        deactivate MediaDB
        
        MediaController-->>MediaClient: List<ReelResponse> (JSON)
        deactivate MediaController
        
        Note over MediaClient: Map ReelResponse to Reel domain
    end
    
    MediaClient->>MediaController: GET /media/reels?size=remaining
    activate MediaController
    MediaController->>MediaDB: SELECT * FROM reels ORDER BY upload_timestamp DESC LIMIT N
    activate MediaDB
    MediaDB-->>MediaController: Latest Reels
    deactivate MediaDB
    MediaController-->>MediaClient: List<ReelResponse>
    deactivate MediaController
    
    MediaClient-->>FeedService: List<Reel> (60 candidates)
    deactivate MediaClient
    
    alt Media Service Available
        Note over FeedService: Using real data from media-service
    else Media Service Down
        Note over FeedService: Fallback: Generate mock data
    end
    
    Note over FeedService: Organize reels by category
    
    FeedService->>FeedService: splitIntoBoxes(candidates)
    Note over FeedService: Creates category boxes:<br/>Tech: [10 reels]<br/>Music: [10 reels]<br/>etc.
    
    loop For each category box
        FeedService->>ML: POST /rank<br/>{reels, boxParams}
        activate ML
        Note over ML: Apply ML ranking algorithm
        ML-->>FeedService: Ranked reels with scores
        deactivate ML
    end
    
    Note over FeedService: Merge ranked categories<br/>based on user preferences
    
    FeedService->>FeedService: weightedMerge(rankedByCategory, userWeights, 20)
    
    FeedService-->>FeedController: List<Reel> (20 personalized reels)
    deactivate FeedService
    
    Note over FeedController: Map to DTOs
    
    FeedController-->>Client: List<ReelDto> (JSON)
    deactivate FeedController
    
    Note over Client: Display personalized feed<br/>with videos, thumbnails,<br/>and interaction stats
```

# Feed-Service ↔️ Media-Service Sequence Diagram

## Connection Flow Explanation

### Phase 1: Request Initiation
1. **Client** sends GET request to feed-service
2. **FeedController** receives and validates request
3. Calls **FeedService.getFeed()** with userId and count

### Phase 2: Fetching Candidates (THE CORE CONNECTION)
4. **FeedService** needs candidate reels → calls **MediaServiceClient**
5. **MediaServiceClient** makes multiple HTTP calls to media-service:
   - One call per category (6 categories)
   - One call for additional latest reels if needed
6. **MediaController** (in media-service) receives each request
7. Queries **PostgreSQL** for matching reels
8. Returns **List<ReelResponse>** as JSON

### Phase 3: Data Transformation
9. **MediaServiceClient** maps JSON responses to domain objects
   - `ReelResponse → Reel`
10. Returns aggregated **List<Reel>** to FeedService

### Phase 4: Ranking & Personalization
11. **FeedService** organizes reels by category
12. Sends each category to **ML Service** for ranking
13. Receives ranked reels with updated scores
14. Merges categories based on user preferences

### Phase 5: Response
15. **FeedController** maps domain objects to DTOs
16. Returns **List<ReelDto>** as JSON to client

---

## Key Integration Point

```
┌─────────────────────┐
│ MediaServiceClient  │ ← This is WHERE the connection happens
└──────────┬──────────┘
           │
           │ Uses WebClient bean configured with:
           │ • Base URL: http://media-service:8082
           │ • Timeout: 4 seconds
           │ • Buffer: 2MB
           │
           ▼
    HTTP GET Request
           │
           ▼
┌─────────────────────┐
│  MediaController    │ ← Receives and processes request
└─────────────────────┘
```

---

## Example HTTP Calls

### Call 1: Fetch Tech Reels
```http
GET http://media-service:8082/media/reels?category=Tech&page=0&size=10
Accept: application/json
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "Tech Demo",
    "views": 15420,
    "likes": 892,
    "shares": 143,
    "score": 0.87,
    "mediaUrl": "http://cdn.example.com/video1.mp4",
    "thumbnailUrl": "http://cdn.example.com/thumb1.jpg",
    "categoryBoxes": ["Tech"]
  },
  ...
]
```

### Call 2: Fetch Music Reels
```http
GET http://media-service:8082/media/reels?category=Music&page=0&size=10
Accept: application/json
```

### Call 3-6: Other categories...

### Call 7: Fetch Latest (if needed)
```http
GET http://media-service:8082/media/reels?size=10
Accept: application/json
```

---

## Timing Diagram

```
Time →

Client Request
    │
    ├─ 0ms: FeedController receives
    │
    ├─ 5ms: MediaServiceClient.fetchByCategory("Tech")
    │       → HTTP call (2-50ms latency)
    │
    ├─ 60ms: MediaServiceClient.fetchByCategory("Music")
    │       → HTTP call (2-50ms latency)
    │
    ├─ 120ms: MediaServiceClient.fetchByCategory("Comedy")
    │       → HTTP call (2-50ms latency)
    │
    ├─ 180ms: ... (continues for all categories)
    │
    ├─ 400ms: All reels fetched from media-service
    │
    ├─ 405ms: Split into category boxes
    │
    ├─ 410ms: Send to ML service for ranking
    │       → HTTP call (50-200ms)
    │
    ├─ 650ms: Merge ranked results
    │
    └─ 660ms: Return to client

Total: ~660ms (with sequential calls)
```

**Note:** Current implementation is sequential. Parallel fetching could reduce to ~100ms.

---

## Network Topology

### Docker Environment:

```
┌──────────────────────────────────────────────┐
│         Docker Network: social-network       │
│                                              │
│  ┌──────────────┐         ┌──────────────┐  │
│  │ feed-service │         │media-service │  │
│  │  Port: 8083  │────────>│  Port: 8082  │  │
│  └──────────────┘  HTTP   └───────┬──────┘  │
│                                    │         │
│                                    │ JDBC    │
│                            ┌───────▼──────┐  │
│                            │ postgres-media│  │
│                            │  Port: 5432  │  │
│                            └──────────────┘  │
└──────────────────────────────────────────────┘
```

### Local Development:

```
┌─────────────────────────────────────────────┐
│            localhost (127.0.0.1)            │
│                                             │
│  ┌──────────────┐        ┌──────────────┐  │
│  │ feed-service │        │media-service │  │
│  │  Port: 8083  │───────>│  Port: 8082  │  │
│  └──────────────┘  HTTP  └───────┬──────┘  │
│                                   │         │
│                                   │ JDBC    │
│                           ┌───────▼──────┐  │
│                           │  PostgreSQL  │  │
│                           │ Port: 5433   │  │
│                           └──────────────┘  │
└─────────────────────────────────────────────┘
```

---

## Connection Health Check

### Test Connection:

```bash
# 1. Check if media-service is reachable from feed-service
curl http://localhost:8082/actuator/health

# 2. Test media-service endpoint directly
curl "http://localhost:8082/media/reels?size=5"

# 3. Test feed-service (should call media-service internally)
curl "http://localhost:8083/feed/test123?count=10"

# 4. Check logs for connection
docker logs feed-service | grep "MediaServiceClient"
```

### Expected Logs:

```
DEBUG MediaServiceClient - Fetching media for category Tech
DEBUG FeedService - Ranked 10 items for category Tech
INFO  FeedService - Merged final feed of 20 reels for user user123
```

---

**Document Created**: November 8, 2025
**Connection Status**: ✅ Active and Functional

