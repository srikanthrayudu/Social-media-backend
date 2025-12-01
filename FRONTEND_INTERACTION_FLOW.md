# Frontend to Media-Service: Like, Share, and Comment Flow

## 🎯 Complete Implementation Guide

**Date:** December 5, 2025

---

## 📊 Overview

This document explains how user interactions (likes, shares, and views) flow from the frontend to the media-service backend and update the database.

**Note:** Comments are not fully implemented yet (only privacy settings exist in user-service).

---

## 🔄 Complete Flow Diagram

```
┌──────────────┐
│   Frontend   │
│   (React/    │
│    Vaadin)   │
└──────┬───────┘
       │
       │ HTTP POST
       │ /api/media/reels/{id}/interaction?type=LIKE
       │ Authorization: Bearer {jwt-token}
       │
       ▼
┌──────────────────────────────────────┐
│        API Gateway (Port 8080)       │
│                                      │
│  Route: /api/media/** → media-service│
│  Strip prefix: /api                  │
│  Add JWT validation                  │
└──────────┬───────────────────────────┘
           │
           │ HTTP POST
           │ /media/reels/{id}/interaction?type=LIKE
           │ Authorization: Bearer {jwt-token}
           │
           ▼
┌─────────────────────────────────────────────┐
│   Media Service (Port 8082)                 │
│                                             │
│   Controller: MediaController               │
│   ├─ @PostMapping("/{id}/interaction")     │
│   └─ Calls: applicationService              │
│       .recordInteraction(command)           │
└──────────┬──────────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────┐
│   Application Service Layer                 │
│   ReelApplicationService                    │
│                                             │
│   1. Find reel by ID                        │
│   2. Call domain method:                    │
│      - reel.recordLike()                    │
│      - reel.recordView()                    │
│      - reel.recordShare()                   │
│   3. Calculate engagement score             │
│   4. Save to database                       │
│   5. Invalidate cache                       │
└──────────┬──────────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────┐
│   Domain Model                              │
│   ReelAggregate                             │
│                                             │
│   Business Logic:                           │
│   - recordLike()  → stats.incrementLikes()  │
│   - recordView()  → stats.incrementViews()  │
│   - recordShare() → stats.incrementShares() │
└──────────┬──────────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────┐
│   Database (PostgreSQL - mediadb)           │
│                                             │
│   UPDATE reels                              │
│   SET likes = likes + 1,                    │
│       score = {calculated_score}            │
│   WHERE id = {reel_id}                      │
└─────────────────────────────────────────────┘
```

---

## 💻 Frontend Implementation

### Example: Like Button Click

```typescript
// Frontend Component (React/TypeScript example)
import { useState } from 'react';

interface Reel {
  id: number;
  title: string;
  likes: number;
  views: number;
  shares: number;
}

function ReelCard({ reel }: { reel: Reel }) {
  const [likes, setLikes] = useState(reel.likes);
  const [isLiked, setIsLiked] = useState(false);

  const handleLike = async () => {
    try {
      // Get JWT token from auth context/storage
      const token = localStorage.getItem('jwt_token');
      
      // Call API Gateway
      const response = await fetch(
        `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=LIKE`,
        {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );

      if (response.ok) {
        // Optimistic UI update
        setLikes(likes + 1);
        setIsLiked(true);
        console.log('Like recorded successfully!');
      } else {
        console.error('Failed to record like');
      }
    } catch (error) {
      console.error('Error recording like:', error);
    }
  };

  const handleShare = async () => {
    try {
      const token = localStorage.getItem('jwt_token');
      
      const response = await fetch(
        `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=SHARE`,
        {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );

      if (response.ok) {
        console.log('Share recorded successfully!');
        // Show share dialog
      }
    } catch (error) {
      console.error('Error recording share:', error);
    }
  };

  const handleView = async () => {
    // Automatically called when video starts playing
    try {
      const token = localStorage.getItem('jwt_token');
      
      const response = await fetch(
        `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=VIEW`,
        {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );

      if (response.ok) {
        console.log('View recorded successfully!');
      }
    } catch (error) {
      console.error('Error recording view:', error);
    }
  };

  return (
    <div className="reel-card">
      <video 
        src={reel.mediaUrl} 
        onPlay={handleView}  // Record view when video plays
      />
      
      <div className="interactions">
        <button onClick={handleLike} className={isLiked ? 'liked' : ''}>
          ❤️ {likes}
        </button>
        
        <button onClick={handleShare}>
          🔗 Share
        </button>
        
        <div>
          👁️ {reel.views}
        </div>
      </div>
    </div>
  );
}
```

---

## 🌐 API Gateway Layer

### Route Configuration

**File:** `api-gateway/src/main/resources/application.yml`

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: media-service
          uri: lb://media-service      # Load balanced via Eureka
          predicates:
            - Path=/api/media/**        # Match requests to /api/media/*
          filters:
            - StripPrefix=1             # Remove /api, forward /media/reels/...
```

### Request Transformation

**Incoming Request:**
```http
POST /api/media/reels/10/interaction?type=LIKE HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

**Forwarded to Media-Service:**
```http
POST /media/reels/10/interaction?type=LIKE HTTP/1.1
Host: media-service:8082
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

---

## 🎮 Media-Service Controller

### File: `MediaController.java`

```java
@RestController
@RequestMapping("/media/reels")
public class MediaController {

    private final ReelApplicationService applicationService;

    @Operation(summary = "Record an interaction", 
               description = "Increment counters: VIEW, LIKE, or SHARE")
    @PostMapping("/{id}/interaction")
    public ResponseEntity<Void> interaction(
            @PathVariable("id") Long id,
            @RequestParam("type") @NotBlank String type
    ) {
        // Parse interaction type from query parameter
        RecordInteractionCommand.InteractionType interactionType =
                RecordInteractionCommand.InteractionType.valueOf(type.toUpperCase());
        
        // Create command object
        RecordInteractionCommand command = new RecordInteractionCommand(id, interactionType);
        
        // Delegate to application service
        applicationService.recordInteraction(command);
        
        // Return 202 Accepted (async processing)
        return ResponseEntity.accepted().build();
    }
}
```

### Supported Interaction Types

```java
public enum InteractionType {
    VIEW,    // When user watches the video
    LIKE,    // When user clicks like button
    SHARE    // When user shares the reel
}
```

**Note:** COMMENT is not implemented yet (only privacy settings exist).

---

## 📦 Application Service Layer

### File: `ReelApplicationService.java`

```java
@Service
public class ReelApplicationService {

    private final IReelRepository reelRepository;
    private final ReelDomainService domainService;

    /**
     * Use Case: Record an interaction
     */
    @Transactional
    @CacheEvict(value = "reels", key = "#command.reelId()")
    public void recordInteraction(RecordInteractionCommand command) {
        // 1. Find reel by ID
        ReelAggregate reel = reelRepository.findById(command.reelId())
                .orElseThrow(() -> new NotFoundException("Reel not found: " + command.reelId()));

        // 2. Call domain method based on interaction type
        switch (command.type()) {
            case VIEW -> reel.recordView();      // Increment views
            case LIKE -> reel.recordLike();      // Increment likes
            case SHARE -> reel.recordShare();    // Increment shares
        }

        // 3. Update engagement score using domain service
        double score = domainService.calculateEngagementScore(reel);
        reel.updateScore(score);

        // 4. Save to database
        reelRepository.save(reel);
        
        // 5. Cache is automatically evicted (@CacheEvict annotation)
    }
}
```

### Key Points:

1. **@Transactional** - Ensures atomic database update
2. **@CacheEvict** - Invalidates cache for this reel
3. **Domain Service** - Calculates engagement score using business logic
4. **Repository Save** - Persists changes to database

---

## 🏛️ Domain Model Layer

### File: `ReelAggregate.java`

```java
@Entity
@Table(name = "reels")
public class ReelAggregate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private InteractionStats stats;  // Contains views, likes, shares, score

    /**
     * Record a view interaction
     */
    public void recordView() {
        this.stats.incrementViews();
    }

    /**
     * Record a like interaction
     */
    public void recordLike() {
        this.stats.incrementLikes();
    }

    /**
     * Record a share interaction
     */
    public void recordShare() {
        this.stats.incrementShares();
    }

    /**
     * Update the score (used by ranking algorithms)
     */
    public void updateScore(double newScore) {
        this.stats.setScore(newScore);
    }
}
```

### File: `InteractionStats.java` (Value Object)

```java
@Embeddable
public class InteractionStats {

    private long views = 0L;
    private long likes = 0L;
    private long shares = 0L;
    private double score = 0.0;

    // Increment methods
    public void incrementViews() {
        this.views++;
    }

    public void incrementLikes() {
        this.likes++;
    }

    public void incrementShares() {
        this.shares++;
    }

    // Getters and setters...
}
```

---

## 🗄️ Database Layer

### SQL Generated by JPA

**For LIKE interaction:**
```sql
UPDATE reels 
SET likes = likes + 1,
    score = 87.5  -- Calculated engagement score
WHERE id = 10;
```

**For VIEW interaction:**
```sql
UPDATE reels 
SET views = views + 1,
    score = 85.2
WHERE id = 10;
```

**For SHARE interaction:**
```sql
UPDATE reels 
SET shares = shares + 1,
    score = 92.3
WHERE id = 10;
```

### Database Table Structure

```sql
CREATE TABLE reels (
    id BIGSERIAL PRIMARY KEY,
    
    -- Content metadata
    creator_id VARCHAR(255),
    title VARCHAR(255),
    media_url TEXT,
    thumbnail_url TEXT,
    
    -- Interaction stats (embedded from InteractionStats)
    views BIGINT DEFAULT 0,
    likes BIGINT DEFAULT 0,
    shares BIGINT DEFAULT 0,
    score DOUBLE PRECISION DEFAULT 0.0,
    
    -- Other fields...
    status VARCHAR(50),
    upload_timestamp TIMESTAMP
);
```

---

## 📊 Engagement Score Calculation

### File: `ReelDomainService.java`

```java
@Service
public class ReelDomainService {

    public double calculateEngagementScore(ReelAggregate reel) {
        // Weighted formula for engagement
        long views = reel.getViews();
        long likes = reel.getLikes();
        long shares = reel.getShares();
        
        if (views == 0) return 0.0;
        
        // Calculate engagement rate
        double likeRate = (double) likes / views;
        double shareRate = (double) shares / views;
        
        // Weighted score (shares worth more than likes)
        double score = (likeRate * 0.3) + (shareRate * 0.7);
        
        // Normalize to 0-100 scale
        return Math.min(100.0, score * 100);
    }
}
```

### Example Calculations:

| Views | Likes | Shares | Like Rate | Share Rate | Score |
|-------|-------|--------|-----------|------------|-------|
| 1000 | 100 | 50 | 10% | 5% | 6.5 |
| 1000 | 200 | 100 | 20% | 10% | 13.0 |
| 1000 | 300 | 200 | 30% | 20% | 23.0 |

---

## 🎯 Complete Request/Response Examples

### Example 1: Like a Reel

**Frontend Request:**
```javascript
fetch('http://localhost:8080/api/media/reels/10/interaction?type=LIKE', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9...',
    'Content-Type': 'application/json'
  }
})
```

**API Gateway Processing:**
```
Receives: POST /api/media/reels/10/interaction?type=LIKE
Validates: JWT token
Routes to: media-service
Forwards: POST /media/reels/10/interaction?type=LIKE
```

**Media-Service Processing:**
```java
1. Controller receives request
2. Parses type="LIKE" → InteractionType.LIKE
3. Creates RecordInteractionCommand(10, LIKE)
4. Calls applicationService.recordInteraction(command)
5. Application service:
   - Loads reel #10 from database
   - Calls reel.recordLike() → increments likes
   - Calculates new engagement score
   - Saves to database
   - Evicts cache
6. Returns 202 Accepted
```

**Database Update:**
```sql
-- Before
SELECT id, likes, score FROM reels WHERE id = 10;
-- id: 10, likes: 234, score: 87.5

-- After
SELECT id, likes, score FROM reels WHERE id = 10;
-- id: 10, likes: 235, score: 87.8
```

**Response:**
```http
HTTP/1.1 202 Accepted
Date: Thu, 05 Dec 2025 12:00:00 GMT
Content-Length: 0
```

---

### Example 2: Record a View

**Frontend (Automatic on video play):**
```javascript
video.addEventListener('play', () => {
  fetch('http://localhost:8080/api/media/reels/10/interaction?type=VIEW', {
    method: 'POST',
    headers: {
      'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9...'
    }
  });
});
```

**Database Update:**
```sql
UPDATE reels 
SET views = views + 1,
    score = /* recalculated */
WHERE id = 10;
```

---

### Example 3: Share a Reel

**Frontend:**
```javascript
shareButton.addEventListener('click', async () => {
  // Record share interaction
  await fetch('http://localhost:8080/api/media/reels/10/interaction?type=SHARE', {
    method: 'POST',
    headers: {
      'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9...'
    }
  });
  
  // Show share dialog
  navigator.share({
    title: reel.title,
    url: `https://myapp.com/reels/${reel.id}`
  });
});
```

**Database Update:**
```sql
UPDATE reels 
SET shares = shares + 1,
    score = /* recalculated with higher weight for shares */
WHERE id = 10;
```

---

## ⚠️ Comments Status

### Currently NOT Implemented

Comments are **not fully implemented** in the current system. Only privacy settings exist:

**What Exists:**
```java
// user-service/SettingsDtos.java
public static class CommentSettings {
    private boolean allowFromEveryone;
    private boolean allowFromFollowing;
    private boolean allowFromFollowers;
}
```

**What's Missing:**
- ❌ Comment entity/table
- ❌ Comment API endpoints
- ❌ Comment storage in database
- ❌ Comment display in frontend

### To Implement Comments (Future):

1. **Create Comment Entity:**
```java
@Entity
public class Comment {
    @Id
    private Long id;
    private Long reelId;
    private String userId;
    private String text;
    private Instant createdAt;
}
```

2. **Add API Endpoint:**
```java
@PostMapping("/{id}/comments")
public ResponseEntity<Comment> addComment(
    @PathVariable Long id,
    @RequestBody CommentRequest request
) {
    // Save comment
}
```

3. **Frontend Integration:**
```javascript
fetch(`/api/media/reels/${reelId}/comments`, {
  method: 'POST',
  body: JSON.stringify({ text: commentText })
});
```

---

## 🔒 Security & Authentication

### JWT Token Validation

**Flow:**
1. User logs in → Auth-service issues JWT
2. Frontend stores JWT (localStorage/cookie)
3. Every request includes: `Authorization: Bearer {token}`
4. API Gateway validates JWT before forwarding
5. Media-service can optionally extract user info from token

**Security Considerations:**
- ✅ JWT validation at API Gateway
- ✅ Token expiry (24 hours default)
- ✅ HTTPS in production
- ⚠️ Rate limiting recommended
- ⚠️ Duplicate interaction prevention recommended

---

## 🚀 Performance Optimizations

### 1. Caching Strategy

```java
@Cacheable(value = "reels", key = "#id")
public Reel getReel(Long id) {
    // Cached for fast reads
}

@CacheEvict(value = "reels", key = "#command.reelId()")
public void recordInteraction(RecordInteractionCommand command) {
    // Invalidate cache on update
}
```

### 2. Async Processing (Future Enhancement)

```java
@Async
public CompletableFuture<Void> recordInteraction(RecordInteractionCommand command) {
    // Process asynchronously
    return CompletableFuture.completedFuture(null);
}
```

### 3. Batch Updates (Future Enhancement)

```java
// Collect interactions in Redis
// Flush to database every 5 seconds
@Scheduled(fixedDelay = 5000)
public void flushPendingInteractions() {
    // Batch update
}
```

### 4. Read Replicas

```yaml
spring:
  datasource:
    read:
      url: jdbc:postgresql://replica:5432/mediadb
    write:
      url: jdbc:postgresql://primary:5432/mediadb
```

---

## 📊 Monitoring & Analytics

### Metrics to Track

```java
// Using Micrometer
@Timed("reel.interaction")
public void recordInteraction(RecordInteractionCommand command) {
    // Metrics automatically recorded
}
```

**Track:**
- Total interactions per hour
- Interaction types breakdown (views/likes/shares)
- Average response time
- Error rate
- Database query performance

---

## ✅ Summary

### How It Works:

1. **Frontend** → User clicks like/share or plays video
2. **HTTP POST** → `POST /api/media/reels/{id}/interaction?type={TYPE}`
3. **API Gateway** → Validates JWT, routes to media-service
4. **Media Controller** → Receives request, creates command
5. **Application Service** → Orchestrates business logic
6. **Domain Model** → Updates interaction stats
7. **Database** → Persists changes (views++, likes++, shares++)
8. **Response** → Returns 202 Accepted

### Supported Interactions:

| Interaction | Endpoint Parameter | Database Field | Frontend Trigger |
|-------------|-------------------|----------------|------------------|
| **View** | `?type=VIEW` | `views` | Video plays |
| **Like** | `?type=LIKE` | `likes` | Like button click |
| **Share** | `?type=SHARE` | `shares` | Share button click |
| **Comment** | ❌ Not implemented | N/A | N/A |

### Key Files:

- **Frontend:** Custom React/Vaadin components (to be implemented)
- **API Gateway:** `application.yml` (routing configuration)
- **Controller:** `MediaController.java` (Line 206-217)
- **Service:** `ReelApplicationService.java` (Line 206-225)
- **Domain:** `ReelAggregate.java` (Line 114-137)
- **DTO:** `RecordInteractionCommand.java`

---

**Documentation Date:** December 5, 2025  
**Status:** Likes, Views, and Shares fully implemented ✅  
**Comments:** Not yet implemented ⚠️

