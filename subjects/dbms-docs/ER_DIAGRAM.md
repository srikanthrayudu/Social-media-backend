# Entity-Relationship (ER) Diagram
## Social Media Backend Platform - Complete DBMS

**Date:** November 13, 2025  
**Version:** 1.0

---

## Table of Contents
1. [Complete System ER Diagram](#complete-system-er-diagram)
2. [Individual Service ER Diagrams](#individual-service-er-diagrams)
3. [Cardinality Notation Guide](#cardinality-notation-guide)
4. [Cross-Service Relationships](#cross-service-relationships)

---

## Complete System ER Diagram

### All Services - Comprehensive View

```mermaid
erDiagram
    %% ========================================
    %% AUTH SERVICE (authdb)
    %% ========================================
    auth_user ||--o{ userapp : "has"
    auth_user ||--o{ passkey : "has"
    auth_user ||--o{ email_verification : "has"
    userapp ||--o{ password_reset_token : "has"
    
    auth_user {
        bigint id PK "Primary Key"
        varchar roles "User roles"
        varchar status "ACTIVE, SUSPENDED"
        timestamp created_at "Creation timestamp"
        timestamp updated_at "Last update"
    }
    
    userapp {
        bigint id PK "Primary Key"
        bigint auth_user_id FK "FK to auth_user"
        varchar username UK "Unique username"
        varchar password_hash "Bcrypt hash"
        varchar email UK "Unique email"
        boolean enabled "Account enabled"
        timestamp created_at "Creation timestamp"
        timestamp updated_at "Last update"
        boolean email_verified "Email verified flag"
    }
    
    passkey {
        bigint id PK "Primary Key"
        bigint auth_user_id FK "FK to auth_user"
        varchar credential_id UK "Unique credential ID"
        text public_key "WebAuthn public key"
        bigint sign_count "Sign counter"
        varchar status "ACTIVE, REVOKED"
        timestamp created_at "Creation timestamp"
        timestamp last_used_at "Last usage"
    }
    
    email_verification {
        bigint id PK "Primary Key"
        bigint auth_user_id FK "FK to auth_user"
        varchar token UK "Verification token"
        timestamp expires_at "Token expiry"
        timestamp used_at "Token usage time"
        timestamp created_at "Creation timestamp"
    }
    
    password_reset_token {
        bigint id PK "Primary Key"
        bigint user_id FK "FK to userapp"
        varchar token UK "Reset token"
        timestamp expires_at "Token expiry"
        timestamp used_at "Token usage time"
        timestamp created_at "Creation timestamp"
    }
    
    %% ========================================
    %% USER SERVICE (userdb)
    %% ========================================
    users ||--|| user_preferences : "has"
    users ||--o{ user_priority : "has"
    
    users {
        bigint id PK "Primary Key"
        varchar name "Full name"
        varchar email UK "Unique email"
        varchar username UK "Unique username"
        varchar avatar_url "Avatar URL"
        varchar bio "User biography"
        boolean demo_user "Demo account flag"
        json category_weights "Category preferences JSON"
        timestamp created_at "Creation timestamp"
        timestamp updated_at "Last update"
    }
    
    user_preferences {
        bigint id PK "Primary Key"
        bigint user_id FK_UK "FK to users (unique)"
        varchar language "Preferred language"
        boolean notifications_enabled "Notification flag"
        varchar theme "UI theme"
        text other_settings_json "Additional settings"
        json weights "Preference weights"
        timestamp created_at "Creation timestamp"
        timestamp updated_at "Last update"
    }
    
    user_priority {
        bigint id PK "Primary Key"
        bigint user_id FK "FK to users"
        varchar category "Content category"
        double weight "Priority weight"
        timestamp created_at "Creation timestamp"
        timestamp last_updated "Last update"
    }
    
    %% ========================================
    %% MEDIA SERVICE (mediadb)
    %% ========================================
    reels ||--o{ reel_hashtags : "has"
    reels ||--o{ reel_tags : "has"
    reels ||--o{ reel_category_boxes : "has"
    
    reels {
        bigint id PK "Primary Key"
        varchar creator_id "References users.id"
        varchar title "Reel title"
        varchar description "Reel description"
        varchar type "VIDEO, IMAGE"
        bigint duration "Duration value"
        varchar duration_unit "SECONDS, MINUTES"
        varchar language "Content language"
        varchar visibility "PUBLIC, PRIVATE"
        varchar location "Location tag"
        varchar media_url "MinIO media URL"
        varchar thumbnail_url "MinIO thumbnail URL"
        bigint views "View count"
        bigint likes "Like count"
        bigint shares "Share count"
        double score "Ranking score"
        varchar status "UPLOADING, READY, FAILED"
        timestamp upload_timestamp "Upload time"
    }
    
    reel_hashtags {
        bigint reel_id FK "FK to reels"
        varchar hashtag "Hashtag text"
    }
    
    reel_tags {
        bigint reel_id FK "FK to reels"
        varchar tag "Tag text"
    }
    
    reel_category_boxes {
        bigint reel_id FK "FK to reels"
        varchar category "Category name"
    }
    
    %% ========================================
    %% MESSAGING SERVICE (MongoDB - messaging)
    %% ========================================
    conversations ||--o{ messages : "contains"
    
    conversations {
        ObjectId _id PK "Primary Key"
        string type "DIRECT, GROUP"
        array participants "Array of user IDs"
        object name "Conversation name"
        string avatarUrl "Group avatar URL"
        object creator "Creator user object"
        object lastMessage "Last message object"
        date createdAt "Creation timestamp"
        date updatedAt "Last update"
    }
    
    messages {
        ObjectId _id PK "Primary Key"
        string conversationId FK_IDX "FK to conversations"
        object sender "Sender user object"
        object content "Message content object"
        string type "TEXT, IMAGE, VIDEO"
        string mediaUrl "Media URL if applicable"
        date timestamp "Message timestamp"
        array readReceipts "Read receipt objects"
        array reactions "Reaction objects"
        boolean encrypted "Encryption flag"
        string replyToMessageId "Reply reference"
        boolean deleted "Deletion flag"
    }
    
    %% ========================================
    %% CROSS-SERVICE LOGICAL RELATIONSHIPS
    %% ========================================
    userapp }o--|| users : "logical-link-by-username"
    users }o--o{ reels : "creator_id-references-users.id"
    users }o--o{ conversations : "participants-array"
    users }o--o{ messages : "sender-object"
```

---

## Individual Service ER Diagrams

### 1. Authentication Service (authdb) - PostgreSQL

**Purpose:** Handles user authentication, credentials, and authorization.

```mermaid
erDiagram
    auth_user ||--o{ userapp : "1:N - one auth user can have multiple app users"
    auth_user ||--o{ passkey : "1:N - one auth user can have multiple passkeys"
    auth_user ||--o{ email_verification : "1:N - one auth user can have multiple verification tokens"
    userapp ||--o{ password_reset_token : "1:N - one app user can have multiple reset tokens"
    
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

**Relationships:**
- `auth_user` ➔ `userapp`: One-to-Many (One auth entity can have multiple app users)
- `auth_user` ➔ `passkey`: One-to-Many (One auth entity can have multiple passkeys)
- `auth_user` ➔ `email_verification`: One-to-Many (Multiple verification attempts)
- `userapp` ➔ `password_reset_token`: One-to-Many (Multiple reset tokens over time)

---

### 2. User Service (userdb) - PostgreSQL

**Purpose:** Manages user profiles, preferences, and content priorities.

```mermaid
erDiagram
    users ||--|| user_preferences : "1:1 - each user has one preference set"
    users ||--o{ user_priority : "1:N - each user has multiple category priorities"
    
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

**Relationships:**
- `users` ➔ `user_preferences`: One-to-One (Each user has exactly one preference record)
- `users` ➔ `user_priority`: One-to-Many (Each user can have multiple category priorities)

---

### 3. Media Service (mediadb) - PostgreSQL

**Purpose:** Stores media content metadata and categorization.

```mermaid
erDiagram
    reels ||--o{ reel_hashtags : "1:N - each reel has multiple hashtags"
    reels ||--o{ reel_tags : "1:N - each reel has multiple tags"
    reels ||--o{ reel_category_boxes : "1:N - each reel has multiple categories"
    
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

**Relationships:**
- `reels` ➔ `reel_hashtags`: One-to-Many (Each reel can have multiple hashtags)
- `reels` ➔ `reel_tags`: One-to-Many (Each reel can have multiple tags)
- `reels` ➔ `reel_category_boxes`: One-to-Many (Each reel can belong to multiple categories)

**Note:** `creator_id` is a logical foreign key to `users.id` in userdb (cross-service reference).

---

### 4. Messaging Service (messaging) - MongoDB

**Purpose:** Real-time messaging and conversation management.

```mermaid
erDiagram
    conversations ||--o{ messages : "1:N - each conversation contains multiple messages"
    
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

**Relationships:**
- `conversations` ➔ `messages`: One-to-Many (Each conversation contains multiple messages)

**Cross-Service References:**
- `participants` array contains user IDs from `users.id` in userdb
- `sender` object contains user reference from `users` in userdb

---

## Cardinality Notation Guide

### Relationship Types

| Notation | Name | Description |
|----------|------|-------------|
| `||--||` | One-to-One | Each entity on both sides relates to exactly one entity on the other side |
| `||--o{` | One-to-Many | One entity relates to zero or more entities on the other side |
| `}o--||` | Many-to-One | Many entities relate to one entity on the other side |
| `}o--o{` | Many-to-Many | Many entities on both sides can relate to each other |

### Examples in Our System

1. **One-to-One:** `users ||--|| user_preferences`
   - Each user has exactly one preference record
   - Each preference record belongs to exactly one user

2. **One-to-Many:** `auth_user ||--o{ userapp`
   - One auth user can have multiple app users
   - Each app user belongs to one auth user

3. **One-to-Many:** `reels ||--o{ reel_hashtags`
   - One reel can have multiple hashtags
   - Each hashtag belongs to one reel

4. **Logical Many-to-Many:** `users }o--o{ conversations`
   - One user can participate in many conversations
   - One conversation can have many participants

---

## Cross-Service Relationships

### Logical Relationships (Not Enforced by Foreign Keys)

Due to the microservices architecture with database-per-service pattern, foreign key constraints cannot be enforced across databases. However, logical relationships exist:

```mermaid
graph TB
    subgraph "Auth Service (authdb)"
        UA[userapp]
    end
    
    subgraph "User Service (userdb)"
        U[users]
    end
    
    subgraph "Media Service (mediadb)"
        R[reels]
    end
    
    subgraph "Messaging Service (messaging)"
        C[conversations]
        M[messages]
    end
    
    UA -.->|username matches| U
    U -.->|creator_id references id| R
    U -.->|participants array| C
    U -.->|sender object| M
    
    style UA fill:#e1f5ff
    style U fill:#e1f5ff
    style R fill:#ffe1e1
    style C fill:#f0e1ff
    style M fill:#f0e1ff
```

### Cross-Service Reference Details

| From Service | From Field | To Service | To Field | Relationship Type |
|--------------|------------|------------|----------|-------------------|
| auth-service | userapp.username | user-service | users.username | Logical 1:1 |
| media-service | reels.creator_id | user-service | users.id | Logical N:1 |
| messaging-service | conversations.participants[] | user-service | users.id | Logical M:N |
| messaging-service | messages.sender.id | user-service | users.id | Logical N:1 |

**Implementation Notes:**
- These relationships are maintained at the application level
- Services communicate via REST APIs or message queues
- Data consistency is achieved through eventual consistency patterns
- Services must handle scenarios where referenced data might not exist

---

## Storage Integration

### MinIO Object Storage Relationships

```mermaid
graph LR
    U[users table] -.->|avatar_url| MINIO[(MinIO<br/>Object Storage)]
    R[reels table] -.->|media_url| MINIO
    R -.->|thumbnail_url| MINIO
    M[messages collection] -.->|mediaUrl| MINIO
    
    style MINIO fill:#ffeb99
```

**Media Storage References:**
- `users.avatar_url` → MinIO bucket: `avatars`
- `reels.media_url` → MinIO bucket: `media`
- `reels.thumbnail_url` → MinIO bucket: `thumbnails`
- `messages.mediaUrl` → MinIO bucket: `chat-media`

### Redis Cache Relationships

```mermaid
graph LR
    UA[userapp] -.->|session data| REDIS[(Redis<br/>Cache)]
    U[users] -.->|profile cache| REDIS
    F[Feed Service] -.->|feed cache| REDIS
    MS[Messaging] -.->|presence data| REDIS
    
    style REDIS fill:#ff9999
```

**Cache Key Patterns:**
- User sessions: `session:{userId}`
- User profiles: `user:profile:{userId}`
- Feed cache: `feed:{userId}:{page}`
- User presence: `presence:{userId}`

---

## Database Indexes

### Auth Service Indexes
```sql
-- userapp
CREATE UNIQUE INDEX idx_userapp_username ON userapp(username);
CREATE UNIQUE INDEX idx_userapp_email ON userapp(email);
CREATE INDEX idx_userapp_auth_user_id ON userapp(auth_user_id);

-- passkey
CREATE UNIQUE INDEX idx_passkey_credential_id ON passkey(credential_id);
CREATE INDEX idx_passkey_auth_user_id ON passkey(auth_user_id);

-- email_verification
CREATE UNIQUE INDEX idx_email_verification_token ON email_verification(token);
CREATE INDEX idx_email_verification_auth_user_id ON email_verification(auth_user_id);

-- password_reset_token
CREATE UNIQUE INDEX idx_password_reset_token ON password_reset_token(token);
CREATE INDEX idx_password_reset_user_id ON password_reset_token(user_id);
```

### User Service Indexes
```sql
-- users
CREATE UNIQUE INDEX idx_users_email ON users(email);
CREATE UNIQUE INDEX idx_users_username ON users(username);

-- user_preferences
CREATE UNIQUE INDEX idx_user_preferences_user_id ON user_preferences(user_id);

-- user_priority
CREATE INDEX idx_user_priority_user_id ON user_priority(user_id);
CREATE INDEX idx_user_priority_category ON user_priority(category);
```

### Media Service Indexes
```sql
-- reels
CREATE INDEX idx_reels_creator_id ON reels(creator_id);
CREATE INDEX idx_reels_status ON reels(status);
CREATE INDEX idx_reels_upload_timestamp ON reels(upload_timestamp);
CREATE INDEX idx_reels_score ON reels(score DESC);

-- reel_hashtags
CREATE INDEX idx_reel_hashtags_reel_id ON reel_hashtags(reel_id);
CREATE INDEX idx_reel_hashtags_hashtag ON reel_hashtags(hashtag);

-- reel_tags
CREATE INDEX idx_reel_tags_reel_id ON reel_tags(reel_id);

-- reel_category_boxes
CREATE INDEX idx_reel_category_boxes_reel_id ON reel_category_boxes(reel_id);
CREATE INDEX idx_reel_category_boxes_category ON reel_category_boxes(category);
```

### Messaging Service Indexes (MongoDB)
```javascript
// conversations
db.conversations.createIndex({ "participants": 1 });
db.conversations.createIndex({ "updatedAt": -1 });
db.conversations.createIndex({ "type": 1 });

// messages
db.messages.createIndex({ "conversationId": 1, "timestamp": -1 });
db.messages.createIndex({ "sender.id": 1 });
db.messages.createIndex({ "timestamp": -1 });
```

---

## Entity Details

### Entity Count Summary

| Service | Database | Tables/Collections | Total Fields | Foreign Keys | Unique Constraints |
|---------|----------|-------------------|--------------|--------------|-------------------|
| Auth Service | authdb (PostgreSQL) | 5 tables | 45 | 4 | 5 |
| User Service | userdb (PostgreSQL) | 3 tables | 22 | 2 | 3 |
| Media Service | mediadb (PostgreSQL) | 4 tables | 26 | 3 | 0 |
| Messaging Service | messaging (MongoDB) | 2 collections | 24 | 1 (logical) | 0 |
| **Total** | **4 databases** | **14 entities** | **117 fields** | **10** | **8** |

---

## Data Flow Diagram

### Complete CRUD Operations Flow

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Auth as Auth Service<br/>(authdb)
    participant User as User Service<br/>(userdb)
    participant Media as Media Service<br/>(mediadb)
    participant Msg as Messaging Service<br/>(messaging)
    participant Redis
    participant MinIO
    
    Note over Client,MinIO: User Registration & Profile Creation
    Client->>Gateway: POST /auth/register
    Gateway->>Auth: Register User
    Auth->>Auth: INSERT INTO auth_user
    Auth->>Auth: INSERT INTO userapp
    Auth-->>Gateway: User Created
    Gateway->>User: Webhook: Create Profile
    User->>User: INSERT INTO users
    User->>User: INSERT INTO user_preferences
    User-->>Gateway: Profile Created
    Gateway-->>Client: 201 Created
    
    Note over Client,MinIO: Content Upload Flow
    Client->>Gateway: POST /media/reels
    Gateway->>Media: Create Reel
    Media->>Media: INSERT INTO reels (status=UPLOADING)
    Client->>Gateway: PUT /media/upload
    Gateway->>MinIO: Store Media File
    MinIO-->>Gateway: Media URL
    Gateway->>Media: Update Reel
    Media->>Media: UPDATE reels SET media_url, status=READY
    Media-->>Gateway: Reel Ready
    Gateway-->>Client: 200 OK
    
    Note over Client,MinIO: Feed Generation Flow
    Client->>Gateway: GET /feed
    Gateway->>Redis: Check Cache
    Redis-->>Gateway: Cache Miss
    Gateway->>User: Get Preferences
    User->>User: SELECT FROM user_priority
    User-->>Gateway: User Priorities
    Gateway->>Media: Get Reels
    Media->>Media: SELECT FROM reels WHERE status=READY
    Media-->>Gateway: Reel List
    Gateway->>Gateway: Rank & Filter
    Gateway->>Redis: Cache Feed
    Gateway-->>Client: Personalized Feed
    
    Note over Client,MinIO: Messaging Flow
    Client->>Msg: WebSocket Connect
    Client->>Msg: Send Message
    Msg->>Msg: INSERT INTO messages
    Msg->>Msg: UPDATE conversations
    Msg->>Redis: Update Presence
    Msg-->>Client: Message Delivered (WebSocket)
```

---

## ER Diagram Conventions Used

### Symbols & Notation

```
PK   = Primary Key
FK   = Foreign Key
UK   = Unique Key
IDX  = Indexed Field
FK_UK = Foreign Key with Unique Constraint
```

### Data Types

```
bigint    = 64-bit integer
varchar   = Variable character string
text      = Long text field
boolean   = True/False flag
timestamp = Date and time
json      = JSON data type
double    = Double precision floating point
ObjectId  = MongoDB ObjectId (12-byte)
array     = MongoDB array type
object    = MongoDB embedded document
```

---

## Summary

This ER diagram represents a modern microservices architecture with:

- **14 entities** across 4 database systems
- **10 foreign key relationships** within services
- **4 logical cross-service relationships**
- **8 unique constraints** ensuring data integrity
- **Multiple indexes** for query performance
- **2 storage systems** (Redis, MinIO) for non-relational data

The design prioritizes:
- **Service autonomy** with database-per-service
- **Scalability** through independent databases
- **Flexibility** with SQL and NoSQL options
- **Performance** with caching and object storage
- **Data integrity** within service boundaries

---

**For more details, refer to:**
- [Database Schema Diagram](DATABASE_SCHEMA_DIAGRAM.md)
- [Database Quick Reference](DATABASE_QUICK_REFERENCE.md)
- [Database Management System Report](DATABASE_MANAGEMENT_SYSTEM_REPORT.md)
- [Architecture Documentation](../../ARCHITECTURE.md)

