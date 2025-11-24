# System Architecture

Current architecture overview of the social media microservices platform.

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                         Clients                              │
│              (Web, Mobile, Desktop Apps)                     │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway :8080                         │
│              (Spring Cloud Gateway)                          │
│        • Routing  • Load Balancing  • Auth                   │
└────────────┬────────────────────────────────────────────────┘
             │
             ├──────────────────┬──────────────────┬───────────┐
             ↓                  ↓                  ↓           ↓
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│  Auth Service    │  │  User Service    │  │  Media Service   │
│     :8084        │  │     :8081        │  │     :8082        │
│                  │  │                  │  │                  │
│ • JWT Auth       │  │ • Profiles       │  │ • Video Upload   │
│ • WebAuthn       │  │ • Preferences    │  │ • S3 Storage     │
│ • Registration   │  │ • User Data      │  │ • FFmpeg Process │
└──────────────────┘  └──────────────────┘  └──────────────────┘
             ↓                  ↓                  ↓
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│  Feed Service    │  │ Messaging Service│  │  ML Model        │
│     :8083        │  │     :8085        │  │     :5000        │
│                  │  │                  │  │                  │
│ • Feed Gen       │  │ • DM System      │  │ • PyTorch        │
│ • Interactions   │  │ • WebSocket      │  │ • AI Ranking     │
│ • ML Integration │  │ • Conversations  │  │ • FastAPI        │
└──────────────────┘  └──────────────────┘  └──────────────────┘
             ↑                                      │
             └──────────────────────────────────────┘
                    (ML Ranking Calls)

┌─────────────────────────────────────────────────────────────┐
│                 Service Discovery (Eureka)                   │
│                      :8761                                   │
│   • Service Registration  • Health Checks  • Load Balance   │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                      Data Layer                              │
├──────────────────┬──────────────────┬──────────────────────┤
│   PostgreSQL     │     MongoDB      │      MinIO/S3        │
│     :5432        │     :27017       │       :9000          │
│                  │                  │                      │
│ • Users          │ • Messages       │ • Videos             │
│ • Reels          │ • Conversations  │ • Thumbnails         │
│ • Interactions   │                  │ • Media Files        │
└──────────────────┴──────────────────┴──────────────────────┘
```

---

## 🔧 Microservices

### 1. API Gateway (:8080)
**Technology:** Spring Cloud Gateway

**Responsibilities:**
- Route requests to appropriate services
- Load balancing across service instances
- Authentication verification
- Rate limiting and circuit breaking

**Routes:**
```
/api/auth/**      → auth-service
/api/users/**     → user-service
/api/media/**     → media-service
/api/feed/**      → feed-service
/api/messaging/** → messaging-service
```

---

### 2. Eureka Server (:8761)
**Technology:** Netflix Eureka

**Responsibilities:**
- Service registration and discovery
- Health monitoring
- Load balancing support
- Service instance tracking

**Dashboard:** http://localhost:8761

---

### 3. Auth Service (:8084)
**Technology:** Spring Boot + Spring Security

**Responsibilities:**
- User registration
- Login with JWT tokens
- WebAuthn support
- Token refresh and validation

**Database:** PostgreSQL

**Key Endpoints:**
```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
```

---

### 4. User Service (:8081)
**Technology:** Spring Boot + JPA

**Responsibilities:**
- User profile management
- User preferences
- User discovery
- Profile updates

**Database:** PostgreSQL

**Key Endpoints:**
```
GET  /api/users/me
PUT  /api/users/me
GET  /api/users/{id}
PUT  /api/users/{id}/preferences
```

---

### 5. Media Service (:8082)
**Technology:** Spring Boot + S3 + FFmpeg

**Responsibilities:**
- Video upload and storage
- Thumbnail generation
- Media metadata management
- S3/MinIO integration

**Database:** PostgreSQL  
**Storage:** MinIO/S3  
**Processing:** FFmpeg

**Key Endpoints:**
```
POST   /api/media/reels
GET    /api/media/reels
GET    /api/media/reels/{id}
DELETE /api/media/reels/{id}
PUT    /api/media/reels/{id}
```

---

### 6. Feed Service (:8083)
**Technology:** Spring Boot + ML Integration

**Responsibilities:**
- Personalized feed generation
- Content ranking (with ML)
- Interaction tracking (likes, views)
- Feed algorithm

**Database:** PostgreSQL  
**ML Integration:** Python ML Model Service

**Key Endpoints:**
```
GET  /api/feed
POST /api/feed/interactions
GET  /api/feed/trending
```

---

### 7. ML Model Service (:5000)
**Technology:** Python + FastAPI + PyTorch

**Responsibilities:**
- Content ranking algorithm
- User preference learning
- Recommendation engine
- Model training and inference

**Framework:** PyTorch  
**API:** FastAPI

**Key Endpoints:**
```
GET  /health
POST /rank
POST /train (future)
```

---

### 8. Messaging Service (:8085)
**Technology:** Spring Boot + MongoDB + WebSocket

**Responsibilities:**
- Direct messaging
- Conversation management
- Real-time chat with WebSocket
- Message persistence

**Database:** MongoDB  
**Real-time:** WebSocket

**Key Endpoints:**
```
GET  /api/messaging/conversations
POST /api/messaging/conversations
GET  /api/messaging/conversations/{id}/messages
POST /api/messaging/conversations/{id}/messages
WS   /ws/messaging
```

---

## 🗄️ Data Architecture

### PostgreSQL Databases

**auth-service:**
```
users
  - id (UUID)
  - username
  - email
  - password_hash
  - created_at
  - updated_at
```

**user-service:**
```
user_profiles
  - user_id (UUID)
  - display_name
  - bio
  - avatar_url
  - preferences (JSON)
  
user_preferences
  - user_id (UUID)
  - content_language
  - theme
  - notifications_enabled
```

**media-service:**
```
reels
  - id (UUID)
  - creator_id (UUID)
  - title
  - description
  - video_url (S3)
  - thumbnail_url (S3)
  - duration
  - hashtags (array)
  - category
  - upload_timestamp
  - view_count
  - like_count
```

**feed-service:**
```
interactions
  - id (UUID)
  - user_id (UUID)
  - reel_id (UUID)
  - interaction_type (VIEW, LIKE, SHARE)
  - timestamp
  - duration_watched
```

### MongoDB Collections

**messaging-service:**
```
conversations
  - _id
  - participants (array)
  - created_at
  - last_message_at
  - metadata

messages
  - _id
  - conversation_id
  - sender_id
  - content
  - timestamp
  - read_by (array)
  - reactions (array)
```

### MinIO/S3 Buckets

```
reels/
  ├── videos/
  │   └── {uuid}.mp4
  └── thumbnails/
      └── {uuid}.jpg
```

---

## 🔄 Communication Patterns

### Synchronous (REST)
- API Gateway → Services (HTTP/JSON)
- Feed Service → User Service (HTTP/JSON via WebClient)
- Feed Service → Media Service (HTTP/JSON via WebClient)
- Feed Service → ML Model (HTTP/JSON)
- Services → PostgreSQL (JDBC)
- Services → MongoDB (MongoDB Driver)

### Asynchronous (Webhooks)
- User Service → Feed Service (Event notifications)
  - Category weights updated
  - User preferences changed
  - User profile updated
  - User deleted
- Features:
  - HMAC-SHA256 signature verification
  - Automatic retry with exponential backoff
  - Async execution (non-blocking)

### Service Discovery
- All services register with Eureka
- Gateway uses Eureka for load balancing
- Dynamic service location
- Client-side load balancing (Spring Cloud LoadBalancer)

### Real-time (WebSocket)
- Messaging Service → Clients
- Notification delivery
- Chat messages

---

## 🔐 Security

### Authentication Flow
```
1. Client → API Gateway: POST /api/auth/login
2. Gateway → Auth Service: Forward request
3. Auth Service: Validate credentials
4. Auth Service → Client: Return JWT token
5. Client → Gateway: Requests with JWT in header
6. Gateway: Validate token
7. Gateway → Services: Forward with user context
```

### Authorization
- JWT tokens for stateless auth
- Role-based access control (RBAC)
- Service-to-service trust (within VPC)

---

## 📊 Data Flow Examples

### Upload Video Flow
```
1. Client uploads video → API Gateway
2. Gateway → Media Service
3. Media Service:
   a. Validate video
   b. Upload to S3/MinIO
   c. Extract thumbnail (FFmpeg)
   d. Upload thumbnail to S3
   e. Save metadata to PostgreSQL
4. Return video URL and metadata
```

### Get Personalized Feed Flow
```
1. Client requests feed → API Gateway
2. Gateway → Feed Service
3. Feed Service:
   a. Get user preferences from User Service
   b. Get candidate reels from Media Service
   c. Call ML Model for ranking
   d. Apply business rules
   e. Return ranked feed
4. Client receives personalized feed
```

### Send Message Flow
```
1. Client sends message → API Gateway (WebSocket)
2. Gateway → Messaging Service
3. Messaging Service:
   a. Validate conversation
   b. Save to MongoDB
   c. Emit to all participants (WebSocket)
4. Recipients receive real-time message
```

### Update User Preferences Flow (Webhook)
```
1. Client updates preferences → API Gateway
2. Gateway → User Service
3. User Service:
   a. Update PostgreSQL database
   b. Return success to client (fast response)
   c. Async: Trigger webhook to Feed Service
4. Webhook delivery (background):
   a. Create WebhookEvent with HMAC signature
   b. POST to Feed Service webhook endpoint
   c. Retry up to 3 times if needed
5. Feed Service:
   a. Validate HMAC signature
   b. Update category weights cache
   c. Return success to User Service
6. Next feed request uses updated weights
```

---

## 🎯 Design Principles

### Domain-Driven Design (DDD)
Each service follows DDD layers:
```
Presentation Layer  → Controllers, DTOs
Application Layer   → Use Cases, Commands
Domain Layer        → Entities, Value Objects, Domain Services
Infrastructure Layer → Repositories, External Services
```

### Microservices Principles
- **Single Responsibility** - Each service has one purpose
- **Autonomous** - Services can be deployed independently
- **Decentralized** - No central monolith
- **Resilient** - Graceful degradation
- **Observable** - Logging and monitoring

### API Design
- RESTful conventions
- Consistent error handling
- Versioned APIs (future)
- HATEOAS links (future)

---

## 🚀 Scalability

### Horizontal Scaling
- All services stateless
- Load balancing via Eureka
- Database connection pooling
- S3 for distributed storage

### Performance Optimization
- Database indexing
- Query optimization
- Caching (planned: Redis)
- CDN for media (future)

---

## 📈 Monitoring & Observability

### Current
- Spring Boot Actuator health endpoints
- Eureka dashboard for service health
- Application logs

### Planned (See TODO_ROADMAP.md)
- Prometheus metrics
- Grafana dashboards
- Distributed tracing (Zipkin)
- Centralized logging (ELK Stack)

---

## 🔮 Future Architecture

See **[docs/FUTURE_ARCHITECTURE_INDEX.md](docs/FUTURE_ARCHITECTURE_INDEX.md)** for planned enhancements:
- Comments Service
- Notifications Service
- Search Service
- Analytics Service
- Content Moderation Service
- And more...

---

## 📚 References

- **Service READMEs** - Each service directory has detailed docs
- **[TODO_ROADMAP.md](TODO_ROADMAP.md)** - Future feature roadmap
- **[docs/future-architecture.mmd](docs/future-architecture.mmd)** - Architecture diagrams

