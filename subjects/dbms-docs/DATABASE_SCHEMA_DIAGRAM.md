# Database Schema Visual Diagrams
## Social Media Backend Platform
This document provides visual representations of all database schemas in the system.
---
## Complete System Database Architecture
```mermaid
graph TB
    subgraph "Auth Service - PostgreSQL (authdb)"
        AU[auth_user]
        UA[userapp]
        PK[passkey]
        EV[email_verification]
        PR[password_reset_token]
    end
    subgraph "User Service - PostgreSQL (userdb)"
        U[users]
        UP[user_preferences]
        UPR[user_priority]
    end
    subgraph "Media Service - PostgreSQL (mediadb)"
        R[reels]
        RH[reel_hashtags]
        RT[reel_tags]
        RC[reel_category_boxes]
    end
    subgraph "Messaging Service - MongoDB (messaging)"
        C[conversations]
        M[messages]
    end
    subgraph "Storage & Cache"
        REDIS[Redis Cache]
        MINIO[MinIO Object Storage]
    end
    AU -->|1:N| UA
    AU -->|1:N| PK
    AU -->|1:N| EV
    UA -->|1:N| PR
    U -->|1:1| UP
    U -->|1:N| UPR
    R -->|1:N| RH
    R -->|1:N| RT
    R -->|1:N| RC
    C -->|1:N| M
    UA -.->|Logical Link| U
    U -.->|creator_id| R
    U -.->|participants| C
    R -.->|media files| MINIO
    M -.->|media files| MINIO
    U -.->|cache| REDIS
    UA -.->|sessions| REDIS
```
---
## Detailed Entity Relationship Diagrams
### 1. Authentication Database (authdb)
```mermaid
erDiagram
    auth_user ||--o{ userapp : "has"
    auth_user ||--o{ passkey : "has"
    auth_user ||--o{ email_verification : "has"
    userapp ||--o{ password_reset_token : "has"
    auth_user {
        bigint id PK
        varchar roles
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    userapp {
        bigint id PK
        bigint auth_user_id FK
        varchar username UK
        varchar password_hash
        varchar email UK
        boolean enabled
        timestamp created_at
        timestamp updated_at
        boolean email_verified
    }
    passkey {
        bigint id PK
        bigint auth_user_id FK
        varchar credential_id UK
        text public_key
        bigint sign_count
        varchar status
        timestamp created_at
        timestamp last_used_at
    }
    email_verification {
        bigint id PK
        bigint auth_user_id FK
        varchar token UK
        timestamp expires_at
        timestamp used_at
        timestamp created_at
    }
    password_reset_token {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamp expires_at
        timestamp used_at
        timestamp created_at
    }
```
---
### 2. User Database (userdb)
```mermaid
erDiagram
    users ||--|| user_preferences : "has"
    users ||--o{ user_priority : "has"
    users {
        bigint id PK
        varchar name
        varchar email UK
        varchar username UK
        varchar avatar_url
        varchar bio
        boolean demo_user
        json category_weights
        timestamp created_at
        timestamp updated_at
    }
    user_preferences {
        bigint id PK
        bigint user_id FK_UK
        varchar language
        boolean notifications_enabled
        varchar theme
        text other_settings_json
        json weights
        timestamp created_at
        timestamp updated_at
    }
    user_priority {
        bigint id PK
        bigint user_id FK
        varchar category
        double weight
        timestamp created_at
        timestamp last_updated
    }
```
---
### 3. Media Database (mediadb)
```mermaid
erDiagram
    reels ||--o{ reel_hashtags : "has"
    reels ||--o{ reel_tags : "has"
    reels ||--o{ reel_category_boxes : "has"
    reels {
        bigint id PK
        varchar creator_id
        varchar title
        varchar description
        varchar type
        bigint duration
        varchar duration_unit
        varchar language
        varchar visibility
        varchar location
        varchar media_url
        varchar thumbnail_url
        bigint views
        bigint likes
        bigint shares
        double score
        varchar status
        timestamp upload_timestamp
    }
    reel_hashtags {
        bigint reel_id FK
        varchar hashtag
    }
    reel_tags {
        bigint reel_id FK
        varchar tag
    }
    reel_category_boxes {
        bigint reel_id FK
        varchar category
    }
```
---
### 4. Messaging Database (messaging) - MongoDB
```mermaid
erDiagram
    conversations ||--o{ messages : "contains"
    conversations {
        ObjectId _id PK
        string type
        array participants
        object name
        string avatarUrl
        object creator
        object lastMessage
        date createdAt
        date updatedAt
    }
    messages {
        ObjectId _id PK
        string conversationId FK_IDX
        object sender
        object content
        string type
        string mediaUrl
        date timestamp
        array readReceipts
        array reactions
        boolean encrypted
        string replyToMessageId
        boolean deleted
    }
```
---
## Cross-Service Data Flow
```mermaid
sequenceDiagram
    participant C as Client
    participant AG as API Gateway
    participant AS as Auth Service
    participant US as User Service
    participant MS as Media Service
    participant MsgS as Messaging Service
    participant FS as Feed Service
    participant ML as ML Model
    participant Redis as Redis
    participant MinIO as MinIO
    Note over AS,MS: User Registration Flow
    C->>AG: Register User
    AG->>AS: Create Auth
    AS->>AS: Insert into authdb<br/>(auth_user, userapp)
    AS->>US: Webhook - User Created
    US->>US: Insert into userdb<br/>(users, user_preferences)
    US-->>C: Registration Complete
    Note over US,MinIO: Content Upload Flow
    C->>AG: Upload Reel
    AG->>MS: Create Reel
    MS->>MS: Insert into mediadb<br/>(reels - UPLOADING)
    C->>MS: Upload File
    MS->>MinIO: Store Media
    MinIO-->>MS: Return URL
    MS->>MS: Update mediadb<br/>(media_url, status=READY)
    MS->>FS: Webhook - New Content
    Note over US,ML: Feed Generation Flow
    C->>AG: Get Feed
    AG->>FS: Request Feed
    FS->>US: Get User Preferences
    US->>US: Query userdb<br/>(users, user_priority)
    US-->>FS: User Data
    FS->>MS: Get Recent Reels
    MS->>MS: Query mediadb<br/>(reels)
    MS-->>FS: Reel List
    FS->>ML: Rank Reels
    ML-->>FS: Ranked Feed
    FS->>Redis: Cache Feed
    FS-->>C: Personalized Feed
    Note over MsgS,MinIO: Messaging Flow
    C->>MsgS: Send Message (WebSocket)
    MsgS->>MsgS: Insert into messaging<br/>(messages)
    MsgS->>MsgS: Update conversations
    MsgS->>Redis: Update Presence
    MsgS-->>C: Deliver Message (WebSocket)
```
---
## Database Connection Architecture
```mermaid
graph LR
    subgraph "Application Services"
        AS[Auth Service<br/>:8084]
        US[User Service<br/>:8081]
        MS[Media Service<br/>:8082]
        MsgS[Messaging Service<br/>:8087]
        FS[Feed Service<br/>:8083]
    end
    subgraph "PostgreSQL Databases"
        PGAUTH[(postgres-auth<br/>:5432<br/>authdb)]
        PGUSER[(postgres-user<br/>:5434<br/>userdb)]
        PGMEDIA[(postgres-media<br/>:5433<br/>mediadb)]
    end
    subgraph "NoSQL & Storage"
        MONGO[(MongoDB<br/>:27017<br/>messaging)]
        REDIS[(Redis<br/>:6379)]
        MINIO[(MinIO<br/>:9000)]
    end
    AS -->|HikariCP Pool| PGAUTH
    US -->|HikariCP Pool| PGUSER
    MS -->|HikariCP Pool| PGMEDIA
    MsgS -->|MongoDB Driver| MONGO
    AS -.->|Cache| REDIS
    US -.->|Cache| REDIS
    MsgS -.->|Presence| REDIS
    MS -.->|Media Files| MINIO
    MsgS -.->|Media Files| MINIO
    FS -.->|REST API| US
    FS -.->|REST API| MS
```
---
## Table Relationship Matrix
| Service | Main Tables | Related Tables | Foreign Keys | Indexes |
|---------|-------------|----------------|--------------|---------|
| **Auth Service** | auth_user, userapp | passkey, email_verification, password_reset_token | 4 | 8 |
| **User Service** | users | user_preferences, user_priority | 2 | 4 |
| **Media Service** | reels | reel_hashtags, reel_tags, reel_category_boxes | 3 | 4 |
| **Messaging Service** | conversations, messages | - | 1 (logical) | 2 |
---
## Data Volume Estimates
### Current Development Phase
- **auth_user:** ~10 records
- **userapp:** ~10 records
- **users:** ~10 records
- **reels:** ~50 records
- **conversations:** ~5 records
- **messages:** ~100 records
### Production Estimates (1 year)
- **Users:** 100,000 registered users
- **Reels:** 500,000 videos (average 50MB each = 25TB in MinIO)
- **Messages:** 10,000,000 messages
- **Conversations:** 200,000 conversations
### Storage Requirements (Production - 1 Year)
| Component | Estimated Size | Growth Rate |
|-----------|---------------|-------------|
| authdb | 500 MB | 50 MB/month |
| userdb | 1 GB | 100 MB/month |
| mediadb | 5 GB | 500 MB/month |
| messaging (MongoDB) | 10 GB | 1 GB/month |
| MinIO (media files) | 25 TB | 2 TB/month |
| Redis (cache) | 2 GB | Stable |
---
## Index Strategy Summary
### Critical Indexes (High Priority)
These indexes are essential for performance:
**Auth Service:**
```sql
CREATE UNIQUE INDEX idx_userapp_username ON userapp(username);
CREATE UNIQUE INDEX idx_userapp_email ON userapp(email);
CREATE UNIQUE INDEX idx_email_verification_token ON email_verification(token);
CREATE UNIQUE INDEX idx_password_reset_token ON password_reset_token(token);
```
**User Service:**
```sql
CREATE UNIQUE INDEX idx_users_email ON users(email);
CREATE UNIQUE INDEX idx_users_username ON users(username);
CREATE UNIQUE INDEX idx_user_preferences_user_id ON user_preferences(user_id);
CREATE INDEX idx_user_priority_user_id ON user_priority(user_id);
```
**Media Service:**
```sql
CREATE INDEX idx_reels_creator_id ON reels(creator_id);
CREATE INDEX idx_reels_status ON reels(status);
CREATE INDEX idx_reels_upload_timestamp ON reels(upload_timestamp);
CREATE INDEX idx_reel_hashtags_reel_id ON reel_hashtags(reel_id);
```
**Messaging Service (MongoDB):**
```javascript
db.messages.createIndex({ conversationId: 1 });
db.conversations.createIndex({ "participants": 1 });
```
---
## Query Performance Patterns
### Fast Queries (< 10ms)
- Primary key lookups
- Unique index lookups (username, email)
- Single user preference retrieval
### Medium Queries (10-100ms)
- User feed generation (with caching)
- Conversation message list (paginated)
- Creator's reel list
### Slow Queries (> 100ms)
- Global reel search without filters
- Complex analytics queries
- Full-text search (requires optimization)
---
## Future Enhancements
### Planned Database Improvements
1. **Search Optimization**
   - Add Elasticsearch for full-text search
   - Index reel titles, descriptions, hashtags
   - Enable autocomplete for user search
2. **Analytics Database**
   - Separate read-only analytics database
   - Aggregate views, likes, shares
   - Time-series data for trends
3. **Sharding Strategy**
   - MongoDB sharding by conversation_id
   - PostgreSQL partitioning by date for reels
   - User data sharding by user_id range
4. **Read Replicas**
   - PostgreSQL read replicas for feed queries
   - MongoDB replica set for high availability
   - Redis Sentinel for automatic failover
5. **Event Sourcing**
   - Event store for user actions
   - CQRS pattern for complex queries
   - Audit trail for compliance
---
## Database Security Model
```mermaid
graph TD
    subgraph "Application Layer"
        APP[Microservices]
    end
    subgraph "Security Layer"
        JWT[JWT Authentication]
        SSL[SSL/TLS Encryption]
        SECRETS[Secrets Management]
    end
    subgraph "Database Layer"
        USERS[DB Users/Roles]
        PERMS[Permissions]
        ENCRYPT[Encryption at Rest]
    end
    APP --> JWT
    JWT --> SSL
    SSL --> USERS
    USERS --> PERMS
    PERMS --> ENCRYPT
    SECRETS -.-> APP
    SECRETS -.-> SSL
```
---
**Document Version:** 1.0  
**Last Updated:** November 12, 2025
