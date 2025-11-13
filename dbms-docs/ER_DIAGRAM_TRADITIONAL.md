# Traditional ER Diagram - Crow's Foot Notation
## Social Media Backend Platform DBMS

**Date:** November 13, 2025  
**Notation:** Crow's Foot (Information Engineering)

---

## Complete System - Traditional ER Diagram

```
                    AUTHENTICATION SERVICE (authdb)
╔════════════════════════════════════════════════════════════════════╗
║                                                                    ║
║    ┌─────────────┐                                                ║
║    │  auth_user  │                                                ║
║    ├─────────────┤                                                ║
║    │ • id (PK)   │                                                ║
║    │   roles     │──────┐                                         ║
║    │   status    │      │                                         ║
║    │   created_at│      │ has (1:N)                               ║
║    │   updated_at│      │                                         ║
║    └─────────────┘      │                                         ║
║         │               │                                         ║
║         │               │         ┌──────────────────┐            ║
║         │ has (1:N)     └────────>│    userapp       │            ║
║         │                         ├──────────────────┤            ║
║         │                         │ • id (PK)        │            ║
║         │                         │ • auth_user_id(FK│────┐       ║
║         │                         │ ○ username (UK)  │    │       ║
║         │                         │   password_hash  │    │       ║
║         │                         │ ○ email (UK)     │    │has    ║
║         │                         │   enabled        │    │(1:N)  ║
║         │                         │   email_verified │    │       ║
║         │                         │   created_at     │    │       ║
║         │                         │   updated_at     │    │       ║
║         │                         └──────────────────┘    │       ║
║         │                                                 │       ║
║         │ has (1:N)                                       │       ║
║         │                                                 ▼       ║
║         │         ┌──────────────────┐       ┌────────────────────┐║
║         └────────>│    passkey       │       │password_reset_token│║
║                   ├──────────────────┤       ├────────────────────┤║
║                   │ • id (PK)        │       │ • id (PK)          │║
║                   │ • auth_user_id(FK│       │ • user_id (FK)     │║
║                   │ ○ credential_id  │       │ ○ token (UK)       │║
║                   │   public_key     │       │   expires_at       │║
║                   │   sign_count     │       │   used_at          │║
║                   │   status         │       │   created_at       │║
║                   │   created_at     │       └────────────────────┘║
║                   │   last_used_at   │                             ║
║                   └──────────────────┘                             ║
║                                                                    ║
║         ┌──────────────────┐                                      ║
║         │email_verification│                                      ║
║         ├──────────────────┤                                      ║
║    ┌───>│ • id (PK)        │                                      ║
║    │    │ • auth_user_id(FK│                                      ║
║has │    │ ○ token (UK)     │                                      ║
║(1:N)    │   expires_at     │                                      ║
║    │    │   used_at        │                                      ║
║    └────│   created_at     │                                      ║
║         └──────────────────┘                                      ║
╚════════════════════════════════════════════════════════════════════╝


                      USER SERVICE (userdb)
╔════════════════════════════════════════════════════════════════════╗
║                                                                    ║
║    ┌─────────────────┐                                            ║
║    │     users       │                                            ║
║    ├─────────────────┤                                            ║
║    │ • id (PK)       │──────┐                                     ║
║    │   name          │      │                                     ║
║    │ ○ email (UK)    │      │ has (1:1)                           ║
║    │ ○ username (UK) │      │                                     ║
║    │   avatar_url    │      │                                     ║
║    │   bio           │      │         ┌──────────────────┐        ║
║    │   demo_user     │      └────────>│ user_preferences │        ║
║    │   category_wgts │                ├──────────────────┤        ║
║    │   created_at    │                │ • id (PK)        │        ║
║    │   updated_at    │                │ • user_id (FK,UK)│        ║
║    └─────────────────┘                │   language       │        ║
║         │                              │   notifications  │        ║
║         │                              │   theme          │        ║
║         │ has (1:N)                    │   settings_json  │        ║
║         │                              │   weights        │        ║
║         │                              │   created_at     │        ║
║         │                              │   updated_at     │        ║
║         │                              └──────────────────┘        ║
║         │                                                          ║
║         │         ┌──────────────────┐                            ║
║         └────────>│  user_priority   │                            ║
║                   ├──────────────────┤                            ║
║                   │ • id (PK)        │                            ║
║                   │ • user_id (FK)   │                            ║
║                   │   category       │                            ║
║                   │   weight         │                            ║
║                   │   created_at     │                            ║
║                   │   last_updated   │                            ║
║                   └──────────────────┘                            ║
║                                                                    ║
╚════════════════════════════════════════════════════════════════════╝


                      MEDIA SERVICE (mediadb)
╔════════════════════════════════════════════════════════════════════╗
║                                                                    ║
║    ┌─────────────────┐                                            ║
║    │     reels       │                                            ║
║    ├─────────────────┤                                            ║
║    │ • id (PK)       │──────┐                                     ║
║    │   creator_id    │      │                                     ║
║    │   title         │      │ has (1:N)                           ║
║    │   description   │      │                                     ║
║    │   type          │      │                                     ║
║    │   duration      │      │         ┌──────────────────┐        ║
║    │   duration_unit │      ├────────>│  reel_hashtags   │        ║
║    │   language      │      │         ├──────────────────┤        ║
║    │   visibility    │      │         │ • reel_id (FK)   │        ║
║    │   location      │      │         │   hashtag        │        ║
║    │   media_url     │      │         └──────────────────┘        ║
║    │   thumbnail_url │      │                                     ║
║    │   views         │      │                                     ║
║    │   likes         │      │ has (1:N)                           ║
║    │   shares        │      │                                     ║
║    │   score         │      │         ┌──────────────────┐        ║
║    │   status        │      ├────────>│    reel_tags     │        ║
║    │   upload_time   │      │         ├──────────────────┤        ║
║    └─────────────────┘      │         │ • reel_id (FK)   │        ║
║                             │         │   tag            │        ║
║                             │         └──────────────────┘        ║
║                             │                                     ║
║                             │ has (1:N)                           ║
║                             │                                     ║
║                             │         ┌──────────────────┐        ║
║                             └────────>│reel_category_box │        ║
║                                       ├──────────────────┤        ║
║                                       │ • reel_id (FK)   │        ║
║                                       │   category       │        ║
║                                       └──────────────────┘        ║
║                                                                    ║
╚════════════════════════════════════════════════════════════════════╝


                    MESSAGING SERVICE (messaging) - MongoDB
╔════════════════════════════════════════════════════════════════════╗
║                                                                    ║
║    ┌─────────────────┐                                            ║
║    │ conversations   │                                            ║
║    ├─────────────────┤                                            ║
║    │ • _id (PK)      │──────┐                                     ║
║    │   type          │      │                                     ║
║    │   participants[]│      │ contains (1:N)                      ║
║    │   name          │      │                                     ║
║    │   avatarUrl     │      │                                     ║
║    │   creator       │      │         ┌──────────────────┐        ║
║    │   lastMessage   │      └────────>│    messages      │        ║
║    │   createdAt     │                ├──────────────────┤        ║
║    │   updatedAt     │                │ • _id (PK)       │        ║
║    └─────────────────┘                │ • conversationId │        ║
║                                        │   sender         │        ║
║                                        │   content        │        ║
║                                        │   type           │        ║
║                                        │   mediaUrl       │        ║
║                                        │   timestamp      │        ║
║                                        │   readReceipts[] │        ║
║                                        │   reactions[]    │        ║
║                                        │   encrypted      │        ║
║                                        │   replyToMsgId   │        ║
║                                        │   deleted        │        ║
║                                        └──────────────────┘        ║
║                                                                    ║
╚════════════════════════════════════════════════════════════════════╝


                    CROSS-SERVICE RELATIONSHIPS
╔════════════════════════════════════════════════════════════════════╗
║                                                                    ║
║  userapp.username ················> users.username (Auth → User)  ║
║  userapp.email ····················> users.email    (Auth → User)  ║
║                                                                    ║
║  reels.creator_id ·················> users.id       (Media → User) ║
║                                                                    ║
║  conversations.participants[] ······> users.id      (Msg → User)   ║
║  messages.sender.id ················> users.id      (Msg → User)   ║
║                                                                    ║
║  users.avatar_url ·················> MinIO:/avatars               ║
║  reels.media_url ··················> MinIO:/media                 ║
║  reels.thumbnail_url ··············> MinIO:/thumbnails            ║
║  messages.mediaUrl ················> MinIO:/chat-media            ║
║                                                                    ║
║  Note: ······ represents logical relationships (not FK enforced)  ║
║        due to microservices architecture with separate databases  ║
║                                                                    ║
╚════════════════════════════════════════════════════════════════════╝
```

---

## Legend

### Symbols

```
• = Primary Key (PK)
○ = Unique Key (UK)
• = Foreign Key (FK)
────> = One-to-Many relationship (1:N)
═══> = One-to-One relationship (1:1)
····> = Logical relationship (cross-service, not enforced)
```

### Relationship Notation

```
Parent ────> Child    (One-to-Many)
   │
   │ has (1:N)
   │
   └────────> Child Entity

Entity A ═══> Entity B    (One-to-One)
Entity C ····> Entity D   (Logical, no FK constraint)
```

---

## Entity Summary

| Database | Service | Tables | Primary Keys | Foreign Keys | Unique Keys |
|----------|---------|--------|--------------|--------------|-------------|
| authdb | Auth | 5 | 5 | 4 | 5 |
| userdb | User | 3 | 3 | 2 | 3 |
| mediadb | Media | 4 | 4 | 3 | 0 |
| messaging | Messaging | 2 | 2 | 1 | 0 |
| **TOTAL** | **4 Services** | **14** | **14** | **10** | **8** |

---

## Detailed Relationships

### Auth Service Internal Relationships

1. **auth_user → userapp** (1:N)
   - One auth user can have multiple application user accounts
   - FK: userapp.auth_user_id → auth_user.id

2. **auth_user → passkey** (1:N)
   - One auth user can have multiple FIDO2 passkeys
   - FK: passkey.auth_user_id → auth_user.id

3. **auth_user → email_verification** (1:N)
   - One auth user can have multiple verification tokens (for retry)
   - FK: email_verification.auth_user_id → auth_user.id

4. **userapp → password_reset_token** (1:N)
   - One user app can have multiple reset tokens (over time)
   - FK: password_reset_token.user_id → userapp.id

### User Service Internal Relationships

1. **users → user_preferences** (1:1)
   - Each user has exactly one preference record
   - FK: user_preferences.user_id → users.id (UNIQUE)

2. **users → user_priority** (1:N)
   - Each user can have multiple category priorities
   - FK: user_priority.user_id → users.id

### Media Service Internal Relationships

1. **reels → reel_hashtags** (1:N)
   - Each reel can have multiple hashtags
   - FK: reel_hashtags.reel_id → reels.id

2. **reels → reel_tags** (1:N)
   - Each reel can have multiple tags
   - FK: reel_tags.reel_id → reels.id

3. **reels → reel_category_boxes** (1:N)
   - Each reel can belong to multiple categories
   - FK: reel_category_boxes.reel_id → reels.id

### Messaging Service Internal Relationships

1. **conversations → messages** (1:N)
   - Each conversation contains multiple messages
   - FK: messages.conversationId → conversations._id

---

## Cross-Service Logical Relationships

### Auth Service → User Service

```
┌──────────┐              ┌─────────┐
│ userapp  │··············│  users  │
├──────────┤  (logical)   ├─────────┤
│ username │─────────────>│username │
│ email    │─────────────>│email    │
└──────────┘              └─────────┘

Synchronization: During user registration and profile updates
Method: REST API calls, event webhooks
```

### User Service → Media Service

```
┌─────────┐              ┌───────┐
│  users  │··············│ reels │
├─────────┤  (logical)   ├───────┤
│ id      │<─────────────│creator│
└─────────┘              └───────┘

Reference: reels.creator_id stores users.id as VARCHAR
Usage: Content attribution, user feeds
```

### User Service → Messaging Service

```
┌─────────┐              ┌───────────────┐
│  users  │··············│conversations  │
├─────────┤  (logical)   ├───────────────┤
│ id      │<─────────────│participants[] │
└─────────┘              └───────────────┘
     │                   ┌──────────┐
     └···················│ messages │
         (logical)       ├──────────┤
                         │sender.id │
                         └──────────┘

Reference: Array/object fields contain user IDs
Usage: Chat participant tracking, message attribution
```

---

## Normalization Analysis

### Auth Service (authdb)
- **Normal Form:** 3NF (Third Normal Form)
- **No Anomalies:** Properly normalized with separate tables for different concerns
- **Transitive Dependencies:** None detected

### User Service (userdb)
- **Normal Form:** 3NF
- **Design Pattern:** User-Preference separation follows 1:1 pattern
- **Normalization:** user_priority uses composite relationship

### Media Service (mediadb)
- **Normal Form:** 3NF
- **Many-to-Many Resolution:** Hashtags, tags, and categories in separate junction tables
- **Scalability:** Optimized for read-heavy operations

### Messaging Service (messaging)
- **Document Model:** Embedded documents for nested data
- **Denormalization:** Intentional for performance (sender object embedded)
- **Flexibility:** NoSQL schema allows dynamic fields

---

## Data Integrity Constraints

### Primary Key Constraints
All tables have single-column primary keys (BIGINT or ObjectId)

### Foreign Key Constraints
Enforced within each service's database:
- ON DELETE CASCADE for dependent records
- ON UPDATE CASCADE for key updates

### Unique Constraints
| Table | Unique Columns |
|-------|---------------|
| userapp | username, email, credential_id |
| passkey | credential_id |
| email_verification | token |
| password_reset_token | token |
| users | username, email |
| user_preferences | user_id |

### Check Constraints
- Status fields: Limited to specific enum values
- Timestamps: created_at < updated_at
- Numeric fields: Non-negative values for counts

---

## Indexing Strategy

### B-Tree Indexes (PostgreSQL)
- Primary keys (automatic)
- Foreign keys
- Unique constraints
- Frequently queried fields (status, timestamps)

### Composite Indexes
```sql
-- Media Service
CREATE INDEX idx_reels_status_score ON reels(status, score DESC);
CREATE INDEX idx_reels_creator_upload ON reels(creator_id, upload_timestamp);

-- User Service
CREATE INDEX idx_user_priority_user_category ON user_priority(user_id, category);
```

### MongoDB Indexes
```javascript
// Compound indexes for common queries
db.messages.createIndex({ conversationId: 1, timestamp: -1 });
db.conversations.createIndex({ participants: 1, updatedAt: -1 });
```

---

## Storage Considerations

### Database Sizes (Estimated)

| Database | Tables | Avg Row Size | Est. Rows | Est. Size |
|----------|--------|--------------|-----------|-----------|
| authdb | 5 | 200 bytes | 1M users | 1 GB |
| userdb | 3 | 500 bytes | 1M users | 1.5 GB |
| mediadb | 4 | 1 KB | 10M reels | 40 GB |
| messaging | 2 | 2 KB | 100M msgs | 200 GB |

### Object Storage (MinIO)

| Bucket | Content Type | Avg Size | Est. Objects | Est. Size |
|--------|--------------|----------|--------------|-----------|
| avatars | Images | 50 KB | 1M | 50 GB |
| media | Videos | 10 MB | 10M | 100 TB |
| thumbnails | Images | 100 KB | 10M | 1 TB |
| chat-media | Mixed | 2 MB | 50M | 100 TB |

---

## Migration & Version Control

### Schema Versioning
- Flyway migrations for PostgreSQL databases
- MongoDB migrations via application scripts
- Version tags in migration files

### Backward Compatibility
- Additive changes preferred
- Column additions with defaults
- Deprecated fields marked but retained

---

**Document Version:** 1.0  
**Last Updated:** November 13, 2025  
**Maintained By:** Development Team  

**Related Documents:**
- ER_DIAGRAM.md (Mermaid diagrams)
- DATABASE_SCHEMA_DIAGRAM.md
- DATABASE_MANAGEMENT_SYSTEM_REPORT.md

