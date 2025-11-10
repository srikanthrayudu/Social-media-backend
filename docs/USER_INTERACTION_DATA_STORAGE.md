# User Interaction Data Storage Strategy

## 📊 Current State Analysis

### What Exists Now:

#### **Feed-Service** (Currently logs only, no persistence):
```java
// InteractionService.java - Just logs, doesn't store
public void recordInteraction(InteractionRequest request) {
    log.info("Processing interaction: userId={}, reelId={}, type={}",
            request.getUserId(), request.getReelId(), request.getType());
    // ❌ NO DATABASE STORAGE
}
```

**Interaction Types Supported:**
- VIEW
- LIKE
- SHARE
- COMMENT
- WATCH_TIME

#### **Media-Service** (Stores aggregate stats):
```java
// InteractionStats.java - Embedded in ReelAggregate
@Embeddable
public class InteractionStats {
    private long views = 0L;      // Aggregated count
    private long likes = 0L;      // Aggregated count
    private long shares = 0L;     // Aggregated count
    private double score = 0.0;   // Calculated score
}
```

**Endpoint:**
```
POST /media/reels/{id}/interaction?type=VIEW|LIKE|SHARE
```

#### **User-Service** (Stores preferences, not interactions):
- Stores: User profiles, preferences, category weights
- Does NOT store: Individual interaction events

---

## 🎯 Recommended Architecture

### **Two-Tier Storage Strategy:**

```
┌─────────────────────────────────────────────────────────────────┐
│                    INTERACTION EVENT FLOW                        │
└─────────────────────────────────────────────────────────────────┘

1. User interacts with content (view, like, share, etc.)
                        ↓
2. Client sends interaction event to feed-service
                        ↓
┌───────────────────────────────────────────────────────────────┐
│  FEED-SERVICE: Event Processing & Routing                     │
│  • Receives interaction events                                │
│  • Stores detailed event data (who, what, when, context)      │
│  • Routes aggregated stats to media-service                   │
│  • Updates user behavior profile                              │
└───────┬───────────────────────────────┬───────────────────────┘
        │                               │
        │ Individual Events             │ Aggregate Stats
        │ (Full details)                │ (Counters only)
        ▼                               ▼
┌─────────────────────┐     ┌─────────────────────────────────┐
│  FEED-SERVICE DB    │     │    MEDIA-SERVICE DB             │
│  (PostgreSQL)       │     │    (PostgreSQL)                 │
│                     │     │                                 │
│  user_interactions  │     │  reels.views  (counter)         │
│  ├─ user_id         │     │  reels.likes  (counter)         │
│  ├─ reel_id         │     │  reels.shares (counter)         │
│  ├─ type            │     │  reels.score  (calculated)      │
│  ├─ timestamp       │     │                                 │
│  ├─ context         │     │  ✅ Fast queries                │
│  ├─ watch_duration  │     │  ✅ Content-centric stats       │
│  └─ metadata        │     └─────────────────────────────────┘
│                     │
│  ✅ Full history    │
│  ✅ Analytics       │
│  ✅ ML training     │
│  ✅ User behavior   │
└─────────────────────┘
                │
                │ Aggregation
                ▼
┌─────────────────────────────────────────────────────────────┐
│  USER-SERVICE: Derived Metrics                              │
│  • Category preferences (computed from interactions)        │
│  • Engagement patterns                                      │
│  • Content affinity scores                                  │
└─────────────────────────────────────────────────────────────┘
```

---

## 💡 Where to Store What

### 1. **FEED-SERVICE** ← **PRIMARY STORAGE for Interaction Events**

**Why Feed-Service?**
- ✅ **Context-aware**: Knows user's feed context (position, session, A/B test)
- ✅ **Real-time processing**: Can immediately affect next feed item
- ✅ **ML integration**: Feeds data directly to ML ranking service
- ✅ **Analytics hub**: Central point for user behavior analysis
- ✅ **Privacy control**: User-centric data ownership

**What to Store:**
```sql
CREATE TABLE user_interactions (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    reel_id VARCHAR(255) NOT NULL,
    interaction_type VARCHAR(50) NOT NULL,  -- VIEW, LIKE, SHARE, COMMENT, WATCH_TIME
    
    -- Temporal data
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    session_id VARCHAR(255),
    
    -- Context data
    feed_position INT,                      -- Position in feed when shown
    source VARCHAR(50),                     -- 'feed', 'search', 'profile', etc.
    device_type VARCHAR(50),                -- 'mobile', 'desktop', 'tablet'
    
    -- Interaction-specific data
    watch_duration_seconds INT,             -- For VIEW and WATCH_TIME
    comment_length INT,                     -- For COMMENT
    
    -- Metadata
    metadata JSONB,                         -- Flexible additional data
    
    -- Indexing
    INDEX idx_user_id (user_id),
    INDEX idx_reel_id (reel_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_type (interaction_type),
    INDEX idx_user_time (user_id, timestamp DESC)
);
```

**Benefits:**
- 📊 **Rich analytics**: Full interaction history with context
- 🤖 **ML training**: Detailed data for personalization algorithms
- 🔍 **User insights**: Understand user behavior patterns
- 📈 **A/B testing**: Track experiment results
- 🕐 **Temporal analysis**: Time-series analysis of engagement

---

### 2. **MEDIA-SERVICE** ← **AGGREGATE STATISTICS**

**Why Media-Service?**
- ✅ **Content-centric**: Stats belong to the content
- ✅ **Fast queries**: Denormalized for quick access
- ✅ **Public metrics**: Displayed on reel cards
- ✅ **Simple updates**: Just increment counters

**What to Store (Already exists):**
```java
// Embedded in ReelAggregate
@Embeddable
public class InteractionStats {
    private long views = 0L;      // Total views
    private long likes = 0L;      // Total likes
    private long shares = 0L;     // Total shares
    private double score = 0.0;   // Engagement score
}
```

**Benefits:**
- ⚡ **Performance**: No joins needed to display stats
- 📱 **Simple API**: GET /media/reels/{id} returns everything
- 🎯 **Content ranking**: Score helps sort popular content
- 💾 **Efficient**: Just counters, not full event log

---

### 3. **USER-SERVICE** ← **DERIVED PREFERENCES** (Optional)

**Why User-Service?**
- ✅ **User profile**: Preferences derived from interactions
- ✅ **Privacy**: User has control over their data
- ✅ **Cross-service**: Can be used by multiple services

**What to Store:**
```java
// UserPreferences entity (already exists)
@Embeddable
public class CategoryWeights {
    private Map<String, Double> weights;  // Tech: 0.8, Music: 0.6, etc.
}

// Additional (future):
@Entity
public class UserEngagementProfile {
    private Long userId;
    private double avgWatchTime;           // Average watch duration
    private int totalInteractions;          // Total engagement count
    private List<String> favoriteCreators;  // Most engaged creators
    private Map<String, Long> categoryEngagement;  // Category interaction counts
    private Instant lastActive;
}
```

**Benefits:**
- 👤 **User-centric**: All user data in one service
- 🔐 **Privacy**: Easy to export/delete user data (GDPR)
- 🎨 **Personalization**: Pre-computed preferences
- 🚀 **Performance**: Cached aggregates, not real-time queries

---

## 🏗️ Recommended Implementation

### **Phase 1: Store Interactions in Feed-Service** (Immediate)

#### Step 1: Create Database Schema

```sql
-- feed-service database
CREATE TABLE user_interactions (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    reel_id VARCHAR(255) NOT NULL,
    interaction_type VARCHAR(50) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    watch_duration_seconds INT,
    session_id VARCHAR(255),
    metadata JSONB,
    
    INDEX idx_user_id (user_id),
    INDEX idx_reel_id (reel_id),
    INDEX idx_timestamp (timestamp DESC)
);
```

#### Step 2: Create Entity in Feed-Service

```java
@Entity
@Table(name = "user_interactions")
public class UserInteraction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private String reelId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InteractionType type;
    
    @Column(nullable = false)
    private Instant timestamp;
    
    private Integer watchDurationSeconds;
    private String sessionId;
    
    @Column(columnDefinition = "jsonb")
    private String metadata;
    
    // Getters, setters, builders...
}
```

#### Step 3: Update InteractionService

```java
@Service
public class InteractionService {
    
    private final UserInteractionRepository interactionRepository;
    private final WebClient mediaServiceClient;  // To update media-service
    
    @Transactional
    public void recordInteraction(InteractionRequest request) {
        // 1. Store in feed-service database
        UserInteraction interaction = UserInteraction.builder()
            .userId(request.getUserId())
            .reelId(request.getReelId())
            .type(request.getType())
            .timestamp(Instant.now())
            .watchDurationSeconds(request.getValue())
            .build();
        
        interactionRepository.save(interaction);
        
        // 2. Send aggregate to media-service (async)
        updateMediaServiceStats(request.getReelId(), request.getType());
        
        // 3. Update user preferences (async)
        updateUserPreferences(request.getUserId(), request);
        
        log.info("Recorded interaction: userId={}, reelId={}, type={}", 
                 request.getUserId(), request.getReelId(), request.getType());
    }
    
    @Async
    private void updateMediaServiceStats(String reelId, InteractionType type) {
        try {
            mediaServiceClient.post()
                .uri("/media/reels/{id}/interaction?type={type}", reelId, type)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
        } catch (Exception e) {
            log.warn("Failed to update media-service: {}", e.getMessage());
        }
    }
    
    @Async
    private void updateUserPreferences(String userId, InteractionRequest request) {
        // Update category weights based on interaction
        // This can be a background job
    }
}
```

---

### **Phase 2: Sync with Media-Service** (Immediate)

Keep the existing endpoint in media-service for aggregated stats:

```java
// media-service: MediaController.java
@PostMapping("/{id}/interaction")
public ResponseEntity<Void> interaction(
    @PathVariable("id") Long id,
    @RequestParam("type") String type
) {
    // Just increment counters
    RecordInteractionCommand command = new RecordInteractionCommand(id, type);
    applicationService.recordInteraction(command);
    return ResponseEntity.accepted().build();
}
```

---

### **Phase 3: Analytics & Reporting** (Future)

```java
// feed-service: InteractionAnalyticsService.java
@Service
public class InteractionAnalyticsService {
    
    public List<PopularReel> getMostViewedReels(int limit) {
        // Query: GROUP BY reel_id, COUNT(*)
    }
    
    public UserEngagementReport getUserEngagement(String userId) {
        // Analyze user's interaction patterns
    }
    
    public Map<String, Long> getCategoryEngagement(String userId) {
        // Which categories does user engage with most?
    }
}
```

---

## 📊 Data Flow Diagram

```
┌─────────┐
│ Client  │
└────┬────┘
     │ POST /interaction
     │ {userId, reelId, type, value}
     ▼
┌─────────────────────────────────────────────────────┐
│  FEED-SERVICE: InteractionService                   │
│                                                      │
│  1. Save to user_interactions table                 │
│     ├─ Full event details                           │
│     ├─ Context (session, position, device)          │
│     └─ Timestamp                                     │
│                                                      │
│  2. Async: POST /media/reels/{id}/interaction       │
│     └─ Update aggregate stats in media-service      │
│                                                      │
│  3. Async: Update user preferences                  │
│     └─ POST /users/{id}/categories (webhook)        │
└─────────────────────────────────────────────────────┘
         │                    │                    │
         │                    │                    │
         ▼                    ▼                    ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│ Feed-Service │   │Media-Service │   │User-Service  │
│   Database   │   │   Database   │   │   Database   │
│              │   │              │   │              │
│ Interactions │   │ Reel Stats   │   │ Preferences  │
│ (detailed)   │   │ (aggregated) │   │ (derived)    │
└──────────────┘   └──────────────┘   └──────────────┘
```

---

## ✅ Summary & Recommendations

### **Storage Strategy:**

| Data Type | Storage Location | Reason |
|-----------|-----------------|--------|
| **Individual interaction events** | ✅ **Feed-Service DB** | Full history, context, analytics |
| **Aggregate stats (views, likes)** | ✅ **Media-Service DB** | Fast access, content-centric |
| **User preferences/weights** | ✅ **User-Service DB** | User-centric, privacy |

### **Why This Architecture?**

1. **Separation of Concerns**
   - Feed-service: User behavior & personalization
   - Media-service: Content & statistics
   - User-service: User profile & preferences

2. **Performance**
   - Detailed events don't slow down content queries
   - Aggregates pre-computed for fast display
   - Each service optimized for its use case

3. **Scalability**
   - Can scale interaction storage independently
   - Can archive old interactions
   - Can use time-series DB for interactions (TimescaleDB, InfluxDB)

4. **Privacy & Compliance**
   - Easy to delete user interaction history
   - Clear data ownership
   - GDPR-compliant architecture

---

## 🚀 Next Steps

### Immediate (This Sprint):
1. ✅ Create `user_interactions` table in feed-service
2. ✅ Create `UserInteraction` entity and repository
3. ✅ Update `InteractionService` to persist to DB
4. ✅ Keep async sync to media-service for stats

### Short-term (Next Sprint):
5. Add analytics queries (most viewed, trending)
6. Implement batch processing for user preference updates
7. Add monitoring/metrics for interaction events

### Medium-term (Next Month):
8. Implement ML feature extraction from interactions
9. Add real-time stream processing (Kafka/RabbitMQ)
10. Create admin analytics dashboard

### Long-term (Future):
11. Consider time-series database (TimescaleDB)
12. Implement event sourcing pattern
13. Add data warehouse for historical analysis

---

**Recommendation:** ✅ **Store interaction events in Feed-Service, sync aggregates to Media-Service**

This gives you the best of both worlds:
- Rich interaction data for ML and analytics in feed-service
- Fast aggregate stats for display in media-service
- Clean separation of concerns across services

**Created:** November 8, 2025
**Status:** Architecture design complete, ready for implementation

