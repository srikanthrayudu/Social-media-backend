```mermaid
graph TB
    subgraph "Frontend"
        HomePage[Home Page Component]
        ReelsPage[Reels Page Component]
    end

    subgraph "API Gateway :8080"
        Gateway[API Gateway<br/>Routes: /api/v1/feed/*]
    end

    subgraph "Feed Service :8083"
        FeedController[Feed Controller]
        
        subgraph "Services"
            CombinedFS[CombinedFeedService<br/>60% Reels / 40% Posts]
            FeedService[FeedService<br/>Reels Only]
        end
        
        subgraph "Clients"
            MediaClient[MediaServiceClient]
            UserClient[UserServiceClient]
        end
    end

    subgraph "Media Service :8082"
        InternalReels[Internal Reels Controller<br/>/internal/reels/category/{cat}]
        InternalPosts[Internal Posts Controller<br/>/internal/posts/category/{cat}]
        PostCatService[PostCategoryService]
    end

    subgraph "User Service :8081"
        UserMetadata[User Metadata<br/>Category Weights]
    end

    subgraph "Database"
        PostsDB[(Posts DB)]
        ReelsDB[(Reels DB)]
        UserDB[(User DB)]
    end

    HomePage -->|GET /api/v1/feed/home| Gateway
    ReelsPage -->|GET /api/v1/feed/reels| Gateway
    
    Gateway -->|/home endpoint| FeedController
    Gateway -->|/reels endpoint| FeedController
    
    FeedController -->|Combined Feed| CombinedFS
    FeedController -->|Reels Only| FeedService
    
    CombinedFS -->|Fetch Reels| MediaClient
    CombinedFS -->|Fetch Posts| MediaClient
    CombinedFS -->|User Preferences| UserClient
    
    FeedService -->|Fetch Reels| MediaClient
    FeedService -->|User Preferences| UserClient
    
    MediaClient -->|GET reels| InternalReels
    MediaClient -->|GET posts| InternalPosts
    
    InternalPosts --> PostCatService
    PostCatService --> PostsDB
    InternalReels --> ReelsDB
    
    UserClient --> UserMetadata
    UserMetadata --> UserDB

    classDef frontend fill:#e1f5ff,stroke:#01579b,stroke-width:2px
    classDef gateway fill:#fff3e0,stroke:#e65100,stroke-width:2px
    classDef service fill:#f3e5f5,stroke:#4a148c,stroke-width:2px
    classDef database fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px
    classDef new fill:#ffebee,stroke:#c62828,stroke-width:3px

    class HomePage,ReelsPage frontend
    class Gateway gateway
    class FeedController,CombinedFS,FeedService,MediaClient,UserClient,InternalReels,InternalPosts,PostCatService,UserMetadata service
    class PostsDB,ReelsDB,UserDB database
    class CombinedFS,InternalPosts,PostCatService new
```

# Combined Feed Architecture Flow

## Flow 1: Home Page (Combined Feed)

```
1. User opens Home Page
   └─> Frontend calls: GET /api/v1/feed/home?userId=1&count=20

2. API Gateway receives request
   └─> Routes to: http://feed-service:8083/v1/feed/home

3. FeedController.getHomeFeed()
   └─> Calls: CombinedFeedService.getCombinedFeed()

4. CombinedFeedService fetches data
   ├─> MediaServiceClient.fetchByCategory("Tech", 0, 100)
   │   └─> GET /internal/reels/category/Tech
   │       └─> Returns: List<Reel>
   │
   ├─> MediaServiceClient.fetchPostsByCategory("Tech", 0, 100)
   │   └─> GET /internal/posts/category/Tech
   │       └─> PostCategoryService.getPostsByCategory()
   │           └─> Returns: List<Post>
   │
   └─> UserServiceClient.fetchUserMetadata(userId)
       └─> Returns: Category weights {Tech: 0.5, Music: 0.3, ...}

5. CombinedFeedService processes
   ├─> Combines reels and posts into FeedItems
   ├─> Organizes by category
   ├─> Selects based on weights (60% reels, 40% posts)
   └─> Returns: List<FeedItem>

6. FeedController responds
   └─> Maps to List<FeedItemDto>
   └─> Returns JSON with mixed content

7. Frontend renders
   ├─> ReelCard for type='REEL' items
   └─> PostCard for type='POST' items
```

## Flow 2: Reels Page (Reels Only)

```
1. User opens Reels Page
   └─> Frontend calls: GET /api/v1/feed/reels?userId=1&count=100

2. API Gateway receives request
   └─> Routes to: http://feed-service:8083/v1/feed/reels

3. FeedController.getReelsFeed()
   └─> Calls: FeedService.getFeed()

4. FeedService fetches data
   ├─> MediaServiceClient.fetchByCategory("Tech", 0, 100)
   │   └─> GET /internal/reels/category/Tech
   │       └─> Returns: List<Reel>
   │
   └─> UserServiceClient.fetchUserMetadata(userId)
       └─> Returns: Category weights

5. FeedService processes
   ├─> Organizes reels by category
   ├─> Ranks using ML model (optional)
   ├─> Selects based on weights
   └─> Returns: List<Reel>

6. FeedController responds
   └─> Maps to List<ReelDto>
   └─> Returns JSON with reels only

7. Frontend renders
   └─> ReelCard for all items
```

## Data Structures

### FeedItem (Domain)
```java
{
  id: "123",
  type: REEL | POST,
  title: "...",
  creatorId: "...",
  category: "Tech",
  score: 0.95,
  views: 1500,
  likes: 234,
  shares: 45,
  reel: Reel | null,
  post: Post | null
}
```

### FeedItemDto (API Response)
```json
{
  "id": "123",
  "type": "POST",
  "title": "...",
  "creatorId": "...",
  "category": "Tech",
  "score": 0.95,
  "views": 1500,
  "likes": 234,
  "shares": 45,
  "reel": null,
  "post": {
    "id": "123",
    "title": "...",
    "content": "...",
    "postType": "IMAGE",
    "imageUrls": ["url1", "url2"],
    "hashtags": ["#tech"],
    "categories": ["Tech"]
  }
}
```

## Content Distribution Example

**User Request:** 20 items, Category Weights: {Tech: 0.5, Music: 0.3, Comedy: 0.2}

### Distribution Calculation:
```
Tech:    20 × 0.5 = 10 items  →  6 reels (60%) + 4 posts (40%)
Music:   20 × 0.3 = 6 items   →  4 reels (60%) + 2 posts (40%)
Comedy:  20 × 0.2 = 4 items   →  2 reels (60%) + 2 posts (40%)
                              ────────────────────────────────
Total:   20 items             → 12 reels (60%) + 8 posts (40%)
```

### Final Response (shuffled):
```json
[
  {"type": "POST", "category": "Tech", ...},
  {"type": "REEL", "category": "Music", ...},
  {"type": "REEL", "category": "Tech", ...},
  {"type": "POST", "category": "Comedy", ...},
  {"type": "REEL", "category": "Tech", ...},
  ...
]
```

