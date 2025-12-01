# Should Engagement Stats Be Stored in Media-Service?

## 📊 Analysis: Current Architecture vs Best Practices

---

## 🎯 Quick Answer

**Current State:** ✅ Engagement stats (views, likes, shares, score) ARE stored in media-service  
**Best Practice:** ⚠️ **DEPENDS** on your scale and requirements

**Recommendation:** 
- 🟢 **Keep in media-service** for MVP/small-medium scale (< 1M users)
- 🟡 **Move to separate service** for large scale (> 1M users, high write traffic)

---

## 📋 Current Implementation

### Where Stats Are Stored Now

**Database:** `mediadb` (PostgreSQL)  
**Table:** `reels`  
**Columns:** 
- `views` (BIGINT)
- `likes` (BIGINT)
- `shares` (BIGINT)
- `score` (DOUBLE)

**Code:**
```java
@Embeddable
public class InteractionStats {
    private long views = 0L;
    private long likes = 0L;
    private long shares = 0L;
    private double score = 0.0;
    
    public void incrementViews() { this.views++; }
    public void incrementLikes() { this.likes++; }
    public void incrementShares() { this.shares++; }
}
```

**API Endpoint:**
```
POST /media/reels/{id}/interaction?type=VIEW|LIKE|SHARE
```

**Domain Logic:**
```java
public class ReelAggregate {
    @Embedded
    private InteractionStats stats;
    
    public void recordView() {
        this.stats.incrementViews();
    }
    
    public void recordLike() {
        this.stats.incrementLikes();
    }
    
    public void recordShare() {
        this.stats.incrementShares();
    }
}
```

---

## ✅ Pros of Current Approach (Keeping in Media-Service)

### 1. **Simplicity** 🎯
- Single source of truth
- No distributed transactions
- Easy to query: `SELECT * FROM reels WHERE id = 10` gives you everything
- Atomic updates

### 2. **Performance for Reads** 🚀
```sql
-- Single query gets all data
SELECT id, title, media_url, views, likes, shares 
FROM reels WHERE id = 10;

-- No joins or external service calls needed
```

### 3. **Data Locality** 📍
- Stats stored with the content they describe
- No network calls to fetch engagement metrics
- Faster feed generation (all data in one place)

### 4. **Consistency** 🔒
- ACID guarantees from PostgreSQL
- No eventual consistency issues
- Transactional updates

### 5. **Less Infrastructure** 💰
- No additional service to maintain
- No extra database
- Simpler deployment

### 6. **Good for MVP** 🚀
- Get to market faster
- Validate product-market fit
- Optimize later when needed

---

## ❌ Cons of Current Approach

### 1. **High Write Load** ⚠️
```
Problem: Every view/like/share updates the reels table
- Video goes viral → 1M views → 1M database writes
- Hot reels cause database contention
- Locks on popular rows
```

**Impact:**
- Slows down media-service operations
- Can affect video upload/retrieval performance
- Database becomes bottleneck

### 2. **Different Access Patterns** 🔄
```
Media Service:
- Writes: Rare (only uploads)
- Reads: Moderate (video retrieval)

Engagement Stats:
- Writes: VERY HIGH (every interaction)
- Reads: VERY HIGH (every feed request)
```

Mixing these in one table is suboptimal.

### 3. **Scaling Challenges** 📈
```
As you grow:
- 10K users → OK
- 100K users → Starting to struggle
- 1M+ users → Needs optimization
- 10M+ users → MUST separate
```

### 4. **Separate Concerns** 🎨
```
Media Service should handle:
✅ Video upload
✅ Video storage
✅ Video metadata
❌ User interactions (separate domain)
```

### 5. **Analytics Complexity** 📊
```
Future needs:
- Trending algorithms (need time-series data)
- User engagement history
- A/B testing metrics
- Real-time analytics dashboards

All harder to build on media-service DB
```

### 6. **Caching Complexity** 💾
```
Current: Cache entire reel (including volatile stats)
Problem: Stats change frequently → cache invalidation issues

Better: Cache static metadata separately from dynamic stats
```

---

## 🎯 Alternative Architectures

### Option 1: Keep Current (Good for MVP)

```
┌─────────────────┐
│  Media Service  │
│                 │
│  ┌───────────┐  │
│  │   Reels   │  │
│  │  Table    │  │
│  ├───────────┤  │
│  │ id        │  │
│  │ title     │  │
│  │ media_url │  │
│  │ views     │  │◄─── Simple, all in one place
│  │ likes     │  │
│  │ shares    │  │
│  └───────────┘  │
└─────────────────┘
```

**When to Use:**
- ✅ MVP/Early stage
- ✅ < 100K active users
- ✅ < 10K daily interactions
- ✅ Small team
- ✅ Quick time to market

---

### Option 2: Separate Engagement Service (Scalable)

```
┌─────────────────┐          ┌──────────────────┐
│  Media Service  │          │ Engagement       │
│                 │          │ Service          │
│  ┌───────────┐  │          │                  │
│  │   Reels   │  │          │ ┌──────────────┐ │
│  │  Table    │  │          │ │ Interactions │ │
│  ├───────────┤  │          │ │   Table      │ │
│  │ id        │  │          │ ├──────────────┤ │
│  │ title     │  │          │ │ reel_id      │ │
│  │ media_url │  │          │ │ views        │ │
│  │ thumbnail │  │          │ │ likes        │ │
│  │ duration  │  │          │ │ shares       │ │
│  └───────────┘  │          │ │ score        │ │
│                 │          │ │ updated_at   │ │
│  Static         │          │ └──────────────┘ │
│  Metadata       │          │                  │
└─────────────────┘          │  Dynamic Stats   │
                             └──────────────────┘
```

**When to Use:**
- ✅ > 100K active users
- ✅ > 10K daily interactions
- ✅ Need real-time analytics
- ✅ Want to scale independently
- ✅ Building recommendation engine

---

### Option 3: Hybrid Approach (Best of Both)

```
┌─────────────────┐          ┌──────────────────┐
│  Media Service  │          │ Engagement       │
│                 │          │ Service          │
│  ┌───────────┐  │          │                  │
│  │   Reels   │  │          │ ┌──────────────┐ │
│  ├───────────┤  │          │ │  Real-time   │ │
│  │ id        │  │          │ │   Counter    │ │
│  │ title     │  │          │ │  (Redis)     │ │
│  │ views_*   │◄─┼──────────┼─┤              │ │
│  │ likes_*   │◄─┼──────────┼─┤ reel:10:     │ │
│  │ shares_*  │◄─┼──────────┼─┤   views: 1523│ │
│  └───────────┘  │          │ │   likes: 234 │ │
│                 │          │ └──────────────┘ │
│  * Denormalized │          │                  │
│    for reads    │          │  Async sync      │
│    (eventual    │          │  every 5 min     │
│     consistent) │          │                  │
└─────────────────┘          └──────────────────┘
```

**Benefits:**
- ✅ Fast writes (Redis)
- ✅ Fast reads (denormalized in media DB)
- ✅ Eventually consistent
- ✅ Good for feeds (no extra service call)

---

## 🎨 Detailed Comparison

| Aspect | Current (Media-Service) | Separate Service | Hybrid |
|--------|------------------------|------------------|---------|
| **Complexity** | 🟢 Simple | 🔴 Complex | 🟡 Moderate |
| **Read Performance** | 🟢 Fast | 🔴 Slower (extra call) | 🟢 Fast |
| **Write Performance** | 🔴 Limited | 🟢 Scalable | 🟢 Very Fast |
| **Consistency** | 🟢 Strong | 🟡 Eventual | 🟡 Eventual |
| **Scalability** | 🔴 Limited | 🟢 Excellent | 🟢 Excellent |
| **Cost** | 🟢 Low | 🔴 High | 🟡 Moderate |
| **Development Time** | 🟢 Fast | 🔴 Slow | 🟡 Moderate |
| **Analytics** | 🔴 Hard | 🟢 Easy | 🟢 Easy |
| **Real-time** | 🔴 No | 🟢 Yes | 🟢 Yes |

---

## 🚀 Migration Path (If You Decide to Separate)

### Phase 1: Dual Write (No Downtime)
```java
@PostMapping("/{id}/interaction")
public void recordInteraction(Long id, String type) {
    // Write to media-service (existing)
    reel.recordView();
    reelRepository.save(reel);
    
    // ALSO write to engagement-service (new)
    engagementService.recordInteraction(id, type);
}
```

### Phase 2: Read from Both (Validation)
```java
public Reel getReel(Long id) {
    Reel reel = reelRepository.findById(id);
    
    // Compare stats from both sources
    Stats newStats = engagementService.getStats(id);
    
    // Log differences for validation
    validateStats(reel.getViews(), newStats.getViews());
    
    return reel;
}
```

### Phase 3: Switch Reads (Gradual)
```java
public Reel getReel(Long id) {
    Reel reel = reelRepository.findById(id);
    
    // Read from new service
    Stats stats = engagementService.getStats(id);
    reel.setViews(stats.getViews());
    reel.setLikes(stats.getLikes());
    
    return reel;
}
```

### Phase 4: Stop Dual Write
```java
@PostMapping("/{id}/interaction")
public void recordInteraction(Long id, String type) {
    // Only write to engagement-service
    engagementService.recordInteraction(id, type);
}
```

### Phase 5: Archive Old Data
```sql
-- Keep columns for backward compatibility
-- Or drop them in a future migration
ALTER TABLE reels DROP COLUMN views;
ALTER TABLE reels DROP COLUMN likes;
ALTER TABLE reels DROP COLUMN shares;
```

---

## 💡 Recommendations by Scale

### Small Scale (< 10K users)
**Keep in Media-Service** ✅

**Why:**
- Simple to build and maintain
- Performance is fine
- Team can focus on features
- Easy to change later

**Implementation:**
```java
// Current approach is perfect
@Embeddable
public class InteractionStats {
    private long views;
    private long likes;
    private long shares;
}
```

---

### Medium Scale (10K - 100K users)
**Add Caching Layer** 🟡

**Why:**
- Still manageable in one DB
- But add Redis for hot content
- Reduces DB load

**Implementation:**
```java
@Cacheable("reels")
public Reel getReel(Long id) {
    return reelRepository.findById(id);
}

@CacheEvict("reels")
public void recordView(Long id) {
    // Update DB
    // Cache auto-invalidated
}
```

---

### Large Scale (> 100K users)
**Separate Engagement Service** ✅

**Why:**
- Write load too high
- Need real-time analytics
- Want to scale independently

**Implementation:**
```
New Service: engagement-service
Database: Redis + TimescaleDB
API: POST /engagement/interactions
      GET /engagement/stats/{reelId}
```

---

## 🔧 Immediate Optimizations (Keep in Media-Service)

### 1. Add Database Indexes
```sql
CREATE INDEX idx_reels_views ON reels(views DESC);
CREATE INDEX idx_reels_score ON reels(score DESC);
```

### 2. Add Caching
```java
@Cacheable(value = "reel-stats", key = "#id")
public InteractionStats getStats(Long id) {
    return reelRepository.findById(id).getStats();
}
```

### 3. Batch Updates
```java
// Instead of: UPDATE reels SET views = views + 1 WHERE id = 10
// Use: Collect in memory, flush every 5 seconds

@Scheduled(fixedDelay = 5000)
public void flushStats() {
    // Batch update all pending stats
}
```

### 4. Read Replicas
```yaml
# Route read queries to replicas
spring:
  datasource:
    read:
      url: jdbc:postgresql://replica:5432/mediadb
    write:
      url: jdbc:postgresql://primary:5432/mediadb
```

---

## 🎯 Decision Matrix

### KEEP in Media-Service IF:
- ✅ Early stage / MVP
- ✅ < 100K active users
- ✅ < 1M daily interactions
- ✅ Small team (< 5 developers)
- ✅ Simple analytics needs
- ✅ Quick time to market important

### MOVE to Separate Service IF:
- ✅ > 100K active users
- ✅ > 1M daily interactions
- ✅ Database performance issues
- ✅ Need real-time trending
- ✅ Building recommendation engine
- ✅ Want independent scaling
- ✅ Have resources for complexity

---

## 📊 Industry Examples

### Keep Together (Like YouTube/Netflix Early Days)
```
Media + Stats in same service
- Simple
- Fast iteration
- Good enough for millions of users initially
```

### Separate (Like YouTube/Netflix Now)
```
Media Service (static content)
+ Analytics Service (interactions)
+ Recommendation Service (ML)
+ Trending Service (real-time)
```

---

## ✅ Final Recommendation

### For Your Current System:

**KEEP engagement stats in media-service** ✅

**Reasons:**
1. You're in early stages
2. No performance issues reported
3. Simpler architecture
4. Can optimize later if needed
5. Feed-service benefits from single API call

**But ADD these optimizations:**
1. ✅ Database indexes on views, likes, score
2. ✅ Redis caching for hot reels
3. ✅ Monitoring for write performance
4. ✅ Plan for future migration if needed

**Monitor these metrics:**
```
- Average response time for GET /reels
- Average response time for POST /interaction
- Database CPU usage
- Database connection pool saturation
- Cache hit ratio
```

**Migrate to separate service when:**
- Response times > 500ms
- Database CPU > 70%
- > 100K active users
- > 1M daily interactions

---

## 🔍 Update Documentation

Since stats ARE in media-service and should stay there for now, the MEDIA_TO_FEED_METADATA_FLOW.md is **CORRECT** ✅

The engagement stats (views, likes, shares, score) **should be** sent to feed-service because:
1. They're used for ranking
2. They're displayed in feeds
3. They're part of reel metadata
4. Single API call is more efficient

---

## 📝 Summary

| Question | Answer |
|----------|--------|
| **Should engagement stats be in media-service?** | ✅ YES (for your current scale) |
| **Is this best practice?** | ✅ YES (for MVP/small-medium scale) |
| **Will this scale?** | 🟡 Up to ~100K users, then optimize |
| **Should they be sent to feed-service?** | ✅ YES (they're part of reel metadata) |
| **Any immediate changes needed?** | ✅ Add caching & indexes (optimization) |
| **Future changes needed?** | 🟡 Separate service if you grow large |

---

**Current Architecture: APPROVED** ✅  
**No immediate changes required**  
**Monitor and optimize as you scale**

---

*Analysis Date: December 5, 2025*

