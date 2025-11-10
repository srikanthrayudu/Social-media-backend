# 🚀 Future Architecture - Implementation Roadmap

This document provides a detailed explanation of the future architecture diagram and implementation roadmap for evolving the social media platform.

## 📋 Table of Contents
- [Architecture Overview](#architecture-overview)
- [Current vs Future State](#current-vs-future-state)
- [New Services Breakdown](#new-services-breakdown)
- [Implementation Phases](#implementation-phases)
- [Technology Stack Decisions](#technology-stack-decisions)
- [Migration Strategy](#migration-strategy)

---

## 🏗️ Architecture Overview

The future architecture represents a comprehensive microservices-based social media platform with 14+ services organized into functional domains:

### Service Groups

| Group | Services | Status | Priority |
|-------|----------|--------|----------|
| **Core Services** | auth, user, media, feed | ✅ Existing | Maintain |
| **Social Services** | comment, social-graph, messaging, notification | 🔴 New | HIGH |
| **Engagement Services** | interaction, search, recommendation | 🟡 New | MEDIUM |
| **Content Services** | moderation, analytics, livestream | 🟢 New | LOW-MEDIUM |
| **ML/AI Services** | ml-rank (existing), ml-recommend, ml-moderate, ml-personalize | 🔵 Mixed | HIGH |

---

## 🔄 Current vs Future State

### Current Architecture (MVP)
```
Client → API Gateway → [auth, user, media, feed] → PostgreSQL/S3
                    → ml-model (Python)
```

**Capabilities:**
- ✅ User authentication & profiles
- ✅ Video upload & storage
- ✅ ML-powered feed ranking
- ✅ Category-based recommendations
- ✅ Basic API gateway routing

**Missing:**
- ❌ Comments & social interactions
- ❌ Following & social graph
- ❌ Direct messaging
- ❌ Notifications
- ❌ Content moderation
- ❌ Search functionality
- ❌ Real-time features

### Future Architecture (Production-Ready)
```
Client Layer (Web/Mobile)
    ↓
API Gateway (+ Service Discovery)
    ↓
14 Microservices across 4 domains
    ↓
Multi-Database Layer (PostgreSQL, MongoDB, Neo4j, Redis)
    ↓
Event Streaming (Kafka, RabbitMQ, WebSocket)
    ↓
Monitoring & Observability (Prometheus, Grafana, ELK, Jaeger)
```

---

## 🎯 New Services Breakdown

### 1. 💬 comment-service (Port 8085)

**Purpose:** Handle all comment-related functionality

**Key Features:**
- Threaded/nested comments (replies to replies)
- Comment reactions (likes, dislikes, emojis)
- Comment editing & deletion with history
- Mentions and tagging (@username)
- Real-time comment updates
- Pagination & sorting (newest, top, oldest)
- Spam detection & moderation

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (comments table)
Cache: Redis (hot comments)
Events: Kafka (comment.created, comment.deleted)
Real-time: WebSocket for live updates
```

**Database Schema (Simplified):**
```sql
CREATE TABLE comments (
    id UUID PRIMARY KEY,
    reel_id UUID NOT NULL,
    user_id UUID NOT NULL,
    parent_comment_id UUID NULL,  -- for threading
    content TEXT NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    likes_count INT DEFAULT 0,
    replies_count INT DEFAULT 0
);

CREATE INDEX idx_comments_reel ON comments(reel_id);
CREATE INDEX idx_comments_parent ON comments(parent_comment_id);
```

**API Endpoints:**
```
POST   /comments/reels/{reelId}         - Create comment
GET    /comments/reels/{reelId}         - Get comments for reel
POST   /comments/{commentId}/reply      - Reply to comment
PUT    /comments/{commentId}            - Edit comment
DELETE /comments/{commentId}            - Delete comment
POST   /comments/{commentId}/like       - Like/unlike comment
```

---

### 2. 🤝 social-graph-service (Port 8086)

**Purpose:** Manage user relationships and social connections

**Key Features:**
- Follow/unfollow users
- Follower & following lists
- Block & mute functionality
- Friend suggestions (mutual connections)
- Privacy settings (public/private profiles)
- Follow requests for private accounts
- Activity feed of followed users

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: Neo4j (graph database) OR PostgreSQL with adjacency lists
Cache: Redis (relationship checks)
Events: Kafka (user.followed, user.unfollowed)
```

**Graph Schema (Neo4j):**
```cypher
// Nodes
(User {id, username, isPrivate})

// Relationships
(User)-[:FOLLOWS {since}]->(User)
(User)-[:BLOCKS {reason}]->(User)
(User)-[:MUTES]->(User)
(User)-[:REQUESTED_FOLLOW {at}]->(User)
```

**API Endpoints:**
```
POST   /social/users/{userId}/follow           - Follow user
DELETE /social/users/{userId}/follow           - Unfollow user
GET    /social/users/{userId}/followers        - Get followers
GET    /social/users/{userId}/following        - Get following
POST   /social/users/{userId}/block            - Block user
GET    /social/users/{userId}/suggestions      - Friend suggestions
```

**Friend Suggestion Algorithm:**
```
1. Mutual connections (weight: 10)
2. Similar interests/categories (weight: 5)
3. Geographic proximity (weight: 3)
4. Popular in network (weight: 2)
```

---

### 3. 💌 messaging-service (Port 8087)

**Purpose:** Real-time direct messaging and group chat

**Key Features:**
- One-to-one direct messages
- Group chats (up to 100 users)
- Message read receipts
- Typing indicators
- Media sharing (photos, videos, voice notes)
- Message reactions
- Message search
- End-to-end encryption (optional)
- Online/offline status

**Technology Stack:**
```yaml
Framework: Spring Boot + WebSocket
Database: MongoDB (document-based for messages)
Cache: Redis (online status, typing indicators)
Real-time: WebSocket server
Events: Kafka (message.sent, message.read)
```

**Message Schema (MongoDB):**
```javascript
{
  _id: ObjectId,
  conversationId: UUID,
  senderId: UUID,
  content: String,
  type: "text" | "image" | "video" | "audio",
  mediaUrl: String?,
  timestamp: ISODate,
  readBy: [{ userId: UUID, readAt: ISODate }],
  reactions: [{ userId: UUID, emoji: String }],
  isEncrypted: Boolean,
  replyTo: ObjectId?
}
```

**API Endpoints:**
```
POST   /messages/conversations                    - Create conversation
GET    /messages/conversations                    - List conversations
POST   /messages/conversations/{id}/messages      - Send message
GET    /messages/conversations/{id}/messages      - Get messages
PUT    /messages/{messageId}/read                 - Mark as read
POST   /messages/{messageId}/react                - React to message
WS     /ws/messages                               - WebSocket connection
```

---

### 4. 🔔 notification-service (Port 8088)

**Purpose:** Multi-channel notification delivery

**Key Features:**
- Push notifications (FCM/APNs)
- In-app notifications
- Email notifications
- SMS notifications (Twilio)
- Notification preferences per user
- Notification categories (likes, comments, follows, mentions)
- Batching & grouping ("X people liked your post")
- Real-time delivery
- Notification history

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (notifications table)
Queue: RabbitMQ (async delivery)
Cache: Redis (unread counts)
Real-time: WebSocket for instant delivery
Integrations: FCM, APNs, SendGrid, Twilio
```

**Notification Types:**
```yaml
LIKE: "X liked your reel"
COMMENT: "X commented on your reel"
REPLY: "X replied to your comment"
FOLLOW: "X started following you"
MENTION: "X mentioned you in a comment"
MESSAGE: "X sent you a message"
SYSTEM: "System notification"
```

**API Endpoints:**
```
GET    /notifications                      - Get user notifications
GET    /notifications/unread/count         - Unread count
PUT    /notifications/{id}/read            - Mark as read
PUT    /notifications/read-all             - Mark all as read
POST   /notifications/preferences          - Update preferences
DELETE /notifications/{id}                 - Delete notification
```

---

### 5. ❤️ interaction-service (Port 8089)

**Purpose:** Track all user interactions with content

**Key Features:**
- Like/unlike reels
- Share reels (internal & external)
- Bookmark/save reels
- Watch history
- Watch time tracking
- Interaction analytics
- Rate limiting (prevent spam)

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (interactions table)
Cache: Redis (like counts, hot content)
Events: Kafka (interaction.created, trending detection)
```

**Database Schema:**
```sql
CREATE TABLE interactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    reel_id UUID NOT NULL,
    interaction_type VARCHAR(20) NOT NULL,  -- LIKE, SHARE, BOOKMARK, VIEW
    created_at TIMESTAMP DEFAULT NOW(),
    metadata JSONB,  -- extra data like share platform, watch_duration
    UNIQUE(user_id, reel_id, interaction_type)
);

CREATE INDEX idx_interactions_user ON interactions(user_id, created_at);
CREATE INDEX idx_interactions_reel ON interactions(reel_id, interaction_type);
```

**API Endpoints:**
```
POST   /interactions/reels/{reelId}/like       - Like reel
DELETE /interactions/reels/{reelId}/like       - Unlike reel
POST   /interactions/reels/{reelId}/share      - Share reel
POST   /interactions/reels/{reelId}/bookmark   - Bookmark reel
POST   /interactions/reels/{reelId}/view       - Record view
GET    /interactions/users/{userId}/history    - Watch history
GET    /interactions/users/{userId}/bookmarks  - Bookmarks
```

---

### 6. 🔍 search-service (Port 8090)

**Purpose:** Full-text search across users and content

**Key Features:**
- User search (username, name, bio)
- Content search (titles, descriptions, hashtags)
- Advanced filters (category, date range, popularity)
- Search autocomplete
- Search history
- Trending searches
- Search analytics

**Technology Stack:**
```yaml
Framework: Spring Boot
Search Engine: Elasticsearch OR PostgreSQL Full-Text Search
Cache: Redis (search results)
Events: Kafka (search query analytics)
```

**Elasticsearch Schema:**
```json
{
  "reels": {
    "properties": {
      "id": { "type": "keyword" },
      "title": { "type": "text", "analyzer": "standard" },
      "description": { "type": "text" },
      "category": { "type": "keyword" },
      "tags": { "type": "keyword" },
      "userId": { "type": "keyword" },
      "username": { "type": "text" },
      "likesCount": { "type": "integer" },
      "viewsCount": { "type": "integer" },
      "createdAt": { "type": "date" }
    }
  }
}
```

**API Endpoints:**
```
GET    /search/reels?q={query}&filters={...}    - Search reels
GET    /search/users?q={query}                  - Search users
GET    /search/autocomplete?q={query}           - Autocomplete suggestions
GET    /search/trending                         - Trending searches
GET    /search/history                          - User search history
```

---

### 7. 🎯 recommendation-service (Port 8091)

**Purpose:** Advanced content recommendations beyond feed

**Key Features:**
- Similar content recommendations
- "Users who liked this also liked..."
- Trending content detection
- Personalized recommendations
- Collaborative filtering
- Content-based filtering
- Cold start handling (new users)

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (recommendation cache)
ML Service: ml-personalize (Python)
Cache: Redis (recommendation results)
Events: Kafka (user interactions for training)
```

**Recommendation Strategies:**
```yaml
Content-Based:
  - Similar categories
  - Similar tags/hashtags
  - Same creator

Collaborative Filtering:
  - User-user similarity
  - Item-item similarity
  - Matrix factorization

Hybrid:
  - Weighted combination
  - Context-aware switching
```

**API Endpoints:**
```
GET    /recommendations/reels/{reelId}/similar        - Similar reels
GET    /recommendations/users/{userId}/for-you        - Personalized feed
GET    /recommendations/trending                      - Trending content
GET    /recommendations/users/{userId}/discover       - Discovery feed
```

---

### 8. 🛡️ moderation-service (Port 8092)

**Purpose:** Content moderation and safety

**Key Features:**
- Automated content filtering (ML-based)
- User-reported content review
- Manual moderation queue
- Content violation tracking
- User strikes & bans
- Appeal process
- NSFW detection
- Hate speech detection
- Violence detection

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (reports, violations)
ML Service: ml-moderate (Python)
Queue: RabbitMQ (moderation queue)
Events: Kafka (content.flagged, user.banned)
```

**Moderation Workflow:**
```
1. Content Posted
    ↓
2. ML Moderation Check (automatic)
    ↓
3. If flagged → Moderation Queue
    ↓
4. Human Review (for borderline cases)
    ↓
5. Action: Approve / Remove / Warn / Ban
    ↓
6. Notify User
```

**API Endpoints:**
```
POST   /moderation/reports                      - Submit report
GET    /moderation/queue                        - Moderator queue
PUT    /moderation/reports/{id}/review          - Review report
POST   /moderation/reels/{reelId}/flag          - Auto-flag content
GET    /moderation/users/{userId}/violations    - User violations
POST   /moderation/users/{userId}/ban           - Ban user
```

---

### 9. 📊 analytics-service (Port 8093)

**Purpose:** User and content analytics

**Key Features:**
- User engagement metrics
- Content performance analytics
- Real-time dashboard data
- Audience insights
- Growth metrics
- Revenue analytics (future)
- A/B testing support
- Export reports

**Technology Stack:**
```yaml
Framework: Spring Boot
Database: PostgreSQL (time-series tables) OR TimescaleDB
Cache: Redis (real-time metrics)
Events: Kafka (analytics events)
Export: Prometheus for metrics
Visualization: Grafana integration
```

**Metrics Tracked:**
```yaml
User Metrics:
  - Profile views
  - Follower growth
  - Engagement rate
  - Active time

Content Metrics:
  - Views over time
  - Like/view ratio
  - Share rate
  - Average watch time
  - Completion rate
  - Audience demographics

Platform Metrics:
  - DAU/MAU
  - User retention
  - Feature usage
  - Performance metrics
```

**API Endpoints:**
```
GET    /analytics/users/{userId}/overview           - User overview
GET    /analytics/reels/{reelId}/performance        - Reel analytics
GET    /analytics/users/{userId}/audience           - Audience insights
GET    /analytics/platform/dashboard                - Platform metrics
POST   /analytics/events                            - Track custom event
```

---

### 10. 📡 livestream-service (Port 8094)

**Purpose:** Live video streaming

**Key Features:**
- Start/stop live streams
- Real-time viewer count
- Live chat integration
- Stream quality adaptation
- Recording & VOD
- Stream moderation
- Viewer engagement (hearts, gifts)
- Go-live notifications

**Technology Stack:**
```yaml
Framework: Spring Boot
Streaming: WebRTC / RTMP / HLS
Database: PostgreSQL (stream metadata)
Real-time: WebSocket (chat, viewer updates)
Storage: S3 (VOD recordings)
CDN: CloudFront for stream delivery
```

**Architecture:**
```
Streamer → RTMP Ingest → Transcoding → CDN → Viewers (HLS/DASH)
                              ↓
                         S3 Recording
```

**API Endpoints:**
```
POST   /livestream/start                 - Start stream
POST   /livestream/{streamId}/stop       - Stop stream
GET    /livestream/{streamId}            - Stream details
GET    /livestream/active                - Active streams
GET    /livestream/{streamId}/viewers    - Viewer list
WS     /ws/livestream/{streamId}         - WebSocket for chat
```

---

## 🗓️ Implementation Phases

### Phase 1: Core Social Features (HIGH Priority) - 3 months
**Goal:** Enable basic social interactions

**Services to Implement:**
1. ✅ **comment-service** (3 weeks)
   - Basic comments
   - Threading (replies)
   - Reactions

2. ✅ **notification-service** (3 weeks)
   - Push notifications
   - In-app notifications
   - Email notifications

3. ✅ **interaction-service** (2 weeks)
   - Likes
   - Shares
   - Bookmarks

4. ✅ **social-graph-service** (4 weeks)
   - Follow/unfollow
   - Followers list
   - Following list

**Infrastructure:**
- Set up RabbitMQ for task queues
- Implement WebSocket server for real-time
- Configure FCM/APNs for push notifications

**Deliverables:**
- Users can comment on reels
- Users can follow each other
- Users receive notifications
- Users can like and share content

---

### Phase 2: Discovery & Engagement (MEDIUM Priority) - 2 months
**Goal:** Improve content discovery and user engagement

**Services to Implement:**
1. ✅ **search-service** (3 weeks)
   - User search
   - Content search
   - Autocomplete

2. ✅ **recommendation-service** (3 weeks)
   - Similar content
   - Trending detection
   - Personalized recommendations

3. ✅ **ml-recommend** ML service (2 weeks)
   - Collaborative filtering model
   - Training pipeline

**Infrastructure:**
- Set up Elasticsearch (or enhance PostgreSQL full-text search)
- Implement Kafka event streaming
- Deploy ML recommendation model

**Deliverables:**
- Users can search for content and users
- Smart content recommendations
- Trending content section

---

### Phase 3: Messaging & Real-time (HIGH Priority) - 6 weeks
**Goal:** Enable private communication

**Services to Implement:**
1. ✅ **messaging-service** (6 weeks)
   - Direct messages
   - Group chats
   - Read receipts
   - Media sharing
   - Typing indicators

**Infrastructure:**
- Set up MongoDB for message storage
- Enhance WebSocket infrastructure
- Implement presence tracking in Redis

**Deliverables:**
- Users can send direct messages
- Group chat functionality
- Real-time messaging experience

---

### Phase 4: Safety & Analytics (MEDIUM Priority) - 6 weeks
**Goal:** Content moderation and platform insights

**Services to Implement:**
1. ✅ **moderation-service** (3 weeks)
   - Report system
   - Moderation queue
   - User violations

2. ✅ **ml-moderate** ML service (2 weeks)
   - NSFW detection
   - Hate speech detection
   - Violence detection

3. ✅ **analytics-service** (3 weeks)
   - User analytics
   - Content analytics
   - Platform metrics

**Infrastructure:**
- Deploy ML moderation models
- Set up Prometheus + Grafana
- Configure ELK stack for logs

**Deliverables:**
- Automated content moderation
- User analytics dashboard
- Platform health monitoring

---

### Phase 5: Advanced Features (LOW Priority) - 2 months
**Goal:** Premium features and scaling

**Services to Implement:**
1. ✅ **livestream-service** (8 weeks)
   - Live streaming
   - Live chat
   - VOD recordings

2. ✅ **ml-personalize** ML service (2 weeks)
   - User embedding models
   - Context-aware recommendations

**Infrastructure:**
- Set up streaming infrastructure (RTMP/WebRTC)
- Configure CDN for live delivery
- Deploy Neo4j for social graph (optional optimization)

**Deliverables:**
- Live streaming capability
- Advanced personalization
- Optimized social graph queries

---

## 🛠️ Technology Stack Decisions

### Database Selection

| Use Case | Database | Reasoning |
|----------|----------|-----------|
| User profiles, reels, comments | PostgreSQL | ACID compliance, relational data |
| Messages, logs | MongoDB | Document flexibility, high write throughput |
| Social graph | Neo4j OR PostgreSQL | Graph queries vs simpler maintenance |
| Cache, sessions | Redis | In-memory speed, pub/sub support |
| Time-series analytics | TimescaleDB | PostgreSQL extension for time-series |
| Search | Elasticsearch | Full-text search capabilities |

### Message Queue Selection

| Use Case | Technology | Reasoning |
|----------|------------|-----------|
| Event streaming | Apache Kafka | High throughput, event sourcing, replay capability |
| Task queues | RabbitMQ | Reliable task distribution, dead letter queues |
| Real-time updates | WebSocket | Low latency, bidirectional communication |

### ML/AI Stack

```yaml
Languages: Python 3.12
Frameworks: PyTorch, TensorFlow
API: FastAPI (high performance)
Deployment: Docker containers
Inference: CPU for dev, GPU for production
Model Storage: S3 for model artifacts
```

---

## 🔄 Migration Strategy

### Database Migration

**Approach:** Strangler Fig Pattern

```
1. Deploy new service alongside old system
2. Route new traffic to new service
3. Gradually migrate existing data
4. Decommission old system when ready
```

**Example: Adding comment-service**

```
Week 1-2: Deploy comment-service (no traffic)
Week 3: Enable write through (dual write to old + new)
Week 4: Migrate historical data
Week 5: Switch reads to new service (with fallback)
Week 6: Verify data consistency
Week 7: Remove fallback, full cutover
Week 8: Decommission old comment tables
```

### Service Communication Migration

**Current:** Direct HTTP calls between services

**Future:** Event-driven architecture with Kafka

**Migration Steps:**
1. Add Kafka as event bus
2. Implement event publishers in existing services
3. Add event consumers in new services
4. Gradually replace synchronous calls with async events
5. Maintain backward compatibility during transition

---

## 📐 Architectural Principles

### 1. Service Independence
- Each service owns its data
- No shared databases between services
- API contracts versioned and stable

### 2. Fail Fast & Gracefully
- Circuit breakers for all external calls
- Fallback strategies for ML services
- Graceful degradation (features degrade, not crash)

### 3. Event-Driven Communication
- Services communicate via events when possible
- Eventual consistency acceptable for most features
- Synchronous only for critical paths

### 4. Caching Strategy
```
Layer 1: Browser/Client cache
Layer 2: CDN (for media)
Layer 3: API Gateway cache
Layer 4: Service-level Redis cache
Layer 5: Database query cache
```

### 5. Monitoring & Observability
```
Metrics: Prometheus (RED metrics: Rate, Errors, Duration)
Logs: ELK Stack (centralized logging)
Traces: Jaeger (distributed tracing)
Alerts: Grafana alerts → Slack/PagerDuty
```

---

## 🎯 Success Metrics

### Technical Metrics
- API response time: p95 < 200ms
- Service uptime: 99.9% (three nines)
- Event processing lag: < 1 second
- Cache hit ratio: > 80%
- ML inference time: < 100ms

### Business Metrics
- Daily Active Users (DAU)
- User retention (D1, D7, D30)
- Content upload rate
- Engagement rate (likes, comments, shares)
- Average session duration

---

## 🚀 Next Steps

### Immediate (Now)
1. Review and approve architecture
2. Set up infrastructure (Kafka, RabbitMQ, MongoDB)
3. Define API contracts for new services
4. Create service templates with boilerplate code

### Short-term (1-3 months)
1. Implement Phase 1 services (comments, notifications, interactions)
2. Set up CI/CD pipelines for new services
3. Implement comprehensive monitoring
4. Conduct load testing

### Long-term (3-6 months)
1. Complete all service implementations
2. Optimize performance and scaling
3. Implement advanced ML features
4. Plan for global expansion (multi-region)

---

## 📚 Additional Resources

### Documentation
- [Service Communication Guide](MICROSERVICES_COMMUNICATION.md)
- [Testing Strategy](TESTING_SERVICES_GATEWAY_GUIDE.md)
- [Frontend Integration](../frontend-docs/FRONTEND_INTEGRATION_GUIDE.md)

### Architecture Diagrams
- [Current System](system.mmd)
- [Feed E2E Flow](feed-e2e.mmd)
- [Future Architecture](future-architecture.mmd) ← You are here

### External References
- [Microservices Patterns](https://microservices.io/patterns/index.html)
- [Event-Driven Architecture](https://martinfowler.com/articles/201701-event-driven.html)
- [Domain-Driven Design](https://martinfowler.com/tags/domain%20driven%20design.html)

---

**Last Updated:** November 2025  
**Status:** Planning Phase  
**Version:** 1.0

