# Database Management System Report
## Social Media Backend Platform

**Generated Date:** November 12, 2025  
**Project:** Social Media Microservices Backend  
**Version:** 1.0

---

## Table of Contents
1. [Executive Summary](#executive-summary)
2. [Database Architecture Overview](#database-architecture-overview)
3. [Database Instances](#database-instances)
4. [Detailed Database Schemas](#detailed-database-schemas)
5. [Database Relationships & Foreign Keys](#database-relationships--foreign-keys)
6. [Entity Relationship Diagrams](#entity-relationship-diagrams)
7. [Database Configuration](#database-configuration)
8. [Storage Systems](#storage-systems)
9. [Data Flow & Service Integration](#data-flow--service-integration)
10. [Performance Considerations](#performance-considerations)
11. [Security & Access Control](#security--access-control)
12. [Backup & Recovery](#backup--recovery)

---

## Executive Summary

This document provides a comprehensive overview of the database management system architecture for the Social Media Backend Platform. The system follows a **microservices architecture** with **database-per-service pattern**, utilizing:

- **3 PostgreSQL databases** (Auth, Media, User services)
- **1 MongoDB database** (Messaging service)
- **1 Redis cache** (Session management, caching)
- **1 MinIO object storage** (Media files, S3-compatible)

Each microservice maintains its own isolated database to ensure loose coupling, independent scalability, and fault isolation.

---

## Database Architecture Overview

### Architecture Pattern
- **Pattern:** Database-per-Service (Microservices)
- **Rationale:** 
  - Service autonomy and independence
  - Technology heterogeneity (SQL + NoSQL)
  - Independent scaling and deployment
  - Failure isolation

### Technology Stack
| Database Type | Technology | Version | Use Case |
|--------------|------------|---------|----------|
| Relational DB | PostgreSQL | 16 Alpine | Structured data (Auth, User, Media) |
| Document DB | MongoDB | Latest | Unstructured messaging data |
| Cache/Store | Redis | 7 Alpine | Session management, caching |
| Object Storage | MinIO | Latest | Media file storage (S3-compatible) |

---

## Database Instances

### 1. Authentication Database (postgres-auth)
- **Database Name:** `authdb`
- **Service:** Auth Service
- **Port:** 5432 (Docker), mapped to host 5432
- **Purpose:** User authentication, authorization, credential management
- **Credentials (Dev):**
  - Username: `postgres`
  - Password: `postgres`

### 2. Media Database (postgres-media)
- **Database Name:** `mediadb`
- **Service:** Media Service
- **Port:** 5432 (Docker), mapped to host 5433
- **Purpose:** Media content metadata, reels, video/image information
- **Credentials (Dev):**
  - Username: `postgres`
  - Password: `postgres`

### 3. User Database (postgres-user)
- **Database Name:** `userdb`
- **Service:** User Service
- **Port:** 5432 (Docker), mapped to host 5434
- **Purpose:** User profiles, preferences, priorities, personalization
- **Credentials (Dev):**
  - Username: `postgres`
  - Password: `postgres`

### 4. Messaging Database (MongoDB)
- **Database Name:** `messaging`
- **Service:** Messaging Service
- **Port:** 27017
- **Purpose:** Real-time messaging, conversations, chat history
- **Credentials (Dev):** No authentication (development only)

### 5. Redis Cache
- **Service:** Multiple services (User, Auth)
- **Port:** 6379
- **Purpose:** Session management, caching, temporary data
- **Credentials (Dev):** No password (development only)

### 6. MinIO Object Storage
- **Service:** Media Service
- **Ports:** 9000 (API), 9001 (Console)
- **Purpose:** Media file storage (videos, images, thumbnails)
- **Credentials (Dev):**
  - Username: `minioadmin`
  - Password: `minioadmin`

---

## Detailed Database Schemas

### Authentication Database (authdb) - PostgreSQL

#### Table: `auth_user`
Core authentication entity storing user authentication metadata.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| roles | VARCHAR | NOT NULL, DEFAULT 'USER' | Comma-separated roles |
| status | VARCHAR | NOT NULL, DEFAULT 'ACTIVE' | Account status (ACTIVE, SUSPENDED, etc.) |
| created_at | TIMESTAMP | NOT NULL | Account creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Last update timestamp |

**Indexes:**
- Primary key index on `id`

**Business Rules:**
- Auto-timestamps on create and update
- Roles stored as comma-separated strings for simplicity
- Status determines account accessibility

---

#### Table: `userapp`
Application user details with authentication linkage.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| auth_user_id | BIGINT | FOREIGN KEY, NOT NULL | References auth_user(id) |
| username | VARCHAR | UNIQUE, NOT NULL | Unique username |
| password_hash | VARCHAR | NULLABLE | BCrypt hashed password (nullable for passkey-only users) |
| email | VARCHAR | UNIQUE | User email address |
| enabled | BOOLEAN | NOT NULL, DEFAULT TRUE | Account enabled status |
| created_at | TIMESTAMP | NOT NULL | Account creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Last update timestamp |
| email_verified | BOOLEAN | NOT NULL, DEFAULT FALSE | Email verification status |

**Indexes:**
- Primary key index on `id`
- Unique index on `username`
- Unique index on `email`
- Foreign key index on `auth_user_id`

**Foreign Keys:**
- `auth_user_id` → `auth_user(id)` (MANY-TO-ONE)

**Business Rules:**
- Password can be null for passkey-only authentication
- Email verification required for certain operations
- Enabled flag controls account access

---

#### Table: `passkey`
Passkey/WebAuthn credential storage.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| auth_user_id | BIGINT | FOREIGN KEY, NOT NULL | References auth_user(id) |
| credential_id | VARCHAR | UNIQUE, NOT NULL | Base64URL encoded credential ID |
| public_key | TEXT | | Base64URL encoded COSE public key |
| sign_count | BIGINT | NOT NULL | Signature counter for replay protection |
| status | VARCHAR | DEFAULT 'ACTIVE' | Credential status |
| created_at | TIMESTAMP | NOT NULL | Credential creation timestamp |
| last_used_at | TIMESTAMP | | Last authentication timestamp |

**Indexes:**
- Primary key index on `id`
- Unique index on `credential_id`
- Foreign key index on `auth_user_id`

**Foreign Keys:**
- `auth_user_id` → `auth_user(id)` (MANY-TO-ONE)

**Business Rules:**
- Supports multiple passkeys per user
- Sign count prevents replay attacks
- Status allows credential revocation

---

#### Table: `email_verification`
Email verification token management.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| auth_user_id | BIGINT | FOREIGN KEY, NOT NULL | References auth_user(id) |
| token | VARCHAR(255) | UNIQUE, NOT NULL | Verification token |
| expires_at | TIMESTAMP | NOT NULL | Token expiration timestamp |
| used_at | TIMESTAMP | NULLABLE | Token usage timestamp |
| created_at | TIMESTAMP | NOT NULL | Token creation timestamp |

**Indexes:**
- Primary key index on `id`
- Unique index on `token` (idx_evt_token)
- Index on `auth_user_id` (idx_evt_auth_user)

**Foreign Keys:**
- `auth_user_id` → `auth_user(id)` (MANY-TO-ONE)

**Business Rules:**
- Tokens expire after 24 hours (configurable)
- Once used, token marked with used_at timestamp
- Expired/used tokens cannot be reused

---

#### Table: `password_reset_token`
Password reset token management.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| user_id | BIGINT | FOREIGN KEY, NOT NULL | References userapp(id) |
| token | VARCHAR(255) | UNIQUE, NOT NULL | Reset token |
| expires_at | TIMESTAMP | NOT NULL | Token expiration timestamp |
| used_at | TIMESTAMP | NULLABLE | Token usage timestamp |
| created_at | TIMESTAMP | NOT NULL | Token creation timestamp |

**Indexes:**
- Primary key index on `id`
- Unique index on `token` (idx_prt_token)
- Index on `user_id` (idx_prt_user)

**Foreign Keys:**
- `user_id` → `userapp(id)` (MANY-TO-ONE)

**Business Rules:**
- Single-use tokens with expiration
- Links to userapp, not auth_user
- Secure random token generation

---

### User Database (userdb) - PostgreSQL

#### Table: `users`
Core user profile information.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| name | VARCHAR(100) | NOT NULL | Full name |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Email address |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Unique username |
| avatar_url | VARCHAR(1024) | | Profile picture URL |
| bio | VARCHAR(500) | | User biography |
| demo_user | BOOLEAN | NOT NULL, DEFAULT FALSE | Demo/test user flag |
| category_weights | JSON | | User category preferences (JSON) |
| created_at | TIMESTAMP | NOT NULL | Account creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Last update timestamp |

**Indexes:**
- Primary key index on `id`
- Unique index on `email` (idx_users_email)
- Unique index on `username` (idx_users_username)

**Business Rules:**
- Email and username must be globally unique
- category_weights stored as JSON for flexibility
- Auto-timestamps managed by Hibernate

---

#### Table: `user_preferences`
User application preferences and settings.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| user_id | BIGINT | FOREIGN KEY, UNIQUE, NOT NULL | References users(id) |
| language | VARCHAR(10) | DEFAULT 'en' | Preferred language |
| notifications_enabled | BOOLEAN | NOT NULL, DEFAULT TRUE | Notification settings |
| theme | VARCHAR(20) | DEFAULT 'light' | UI theme preference |
| other_settings_json | TEXT | | Extensible JSON settings |
| weights | JSON | | Category weights (embedded) |
| created_at | TIMESTAMP | NOT NULL | Creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Last update timestamp |

**Indexes:**
- Primary key index on `id`
- Unique index on `user_id` (idx_user_preferences_user)

**Foreign Keys:**
- `user_id` → `users(id)` (ONE-TO-ONE)

**Business Rules:**
- One preference record per user
- Extensible via other_settings_json
- Category weights embedded as JSON

---

#### Table: `user_priority`
User content priority/preference tracking.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| user_id | BIGINT | FOREIGN KEY, NOT NULL | References users(id) |
| category | VARCHAR(100) | NOT NULL | Content category |
| weight | DOUBLE | NOT NULL | Priority weight |
| created_at | TIMESTAMP | NOT NULL | Creation timestamp |
| last_updated | TIMESTAMP | NOT NULL | Last update timestamp |

**Indexes:**
- Primary key index on `id`
- Index on `user_id` (idx_user_priority_user)

**Foreign Keys:**
- `user_id` → `users(id)` (MANY-TO-ONE)

**Business Rules:**
- Multiple priority entries per user
- Used by ML model for personalization
- Weights updated based on user interactions

---

### Media Database (mediadb) - PostgreSQL

#### Table: `reels`
Core media reel/video content metadata.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Unique identifier |
| creator_id | VARCHAR | NOT NULL | User ID of content creator |
| title | VARCHAR | NOT NULL | Reel title |
| description | VARCHAR(4000) | | Reel description |
| type | VARCHAR | | Content type (reel, video, etc.) |
| duration | BIGINT | | Duration in seconds |
| duration_unit | VARCHAR | DEFAULT 'seconds' | Duration unit |
| language | VARCHAR | | Content language |
| visibility | VARCHAR | DEFAULT 'PUBLIC' | Visibility setting |
| location | VARCHAR | | Geographic location |
| media_url | VARCHAR | | URL to media file |
| thumbnail_url | VARCHAR | | URL to thumbnail |
| views | BIGINT | DEFAULT 0 | View count |
| likes | BIGINT | DEFAULT 0 | Like count |
| shares | BIGINT | DEFAULT 0 | Share count |
| score | DOUBLE | DEFAULT 0.0 | Ranking score |
| status | VARCHAR | NOT NULL | Processing status (UPLOADING, READY, FAILED) |
| upload_timestamp | TIMESTAMP | NOT NULL | Upload timestamp |

**Indexes:**
- Primary key index on `id`

**Business Rules:**
- Embedded value objects (CreatorInfo, MediaMetadata, MediaUrls, InteractionStats)
- Status workflow: UPLOADING → READY/FAILED
- Score updated by ranking algorithms
- Creator ID references user-service (cross-service reference)

---

#### Table: `reel_hashtags`
Hashtags associated with reels (collection table).

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| reel_id | BIGINT | FOREIGN KEY, NOT NULL | References reels(id) |
| hashtag | VARCHAR | NOT NULL | Hashtag text |

**Indexes:**
- Index on `reel_id`

**Foreign Keys:**
- `reel_id` → `reels(id)` (MANY-TO-ONE)

**Business Rules:**
- Multiple hashtags per reel
- Used for content discovery and categorization

---

#### Table: `reel_tags`
Tags associated with reels (collection table).

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| reel_id | BIGINT | FOREIGN KEY, NOT NULL | References reels(id) |
| tag | VARCHAR | NOT NULL | Tag text |

**Indexes:**
- Index on `reel_id`

**Foreign Keys:**
- `reel_id` → `reels(id)` (MANY-TO-ONE)

**Business Rules:**
- Multiple tags per reel
- Used for content categorization

---

#### Table: `reel_category_boxes`
Category classifications for reels (collection table).

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| reel_id | BIGINT | FOREIGN KEY, NOT NULL | References reels(id) |
| category | VARCHAR | NOT NULL | Category name |

**Indexes:**
- Index on `reel_id`

**Foreign Keys:**
- `reel_id` → `reels(id)` (MANY-TO-ONE)

**Business Rules:**
- Multiple categories per reel
- Used for content filtering and recommendation

---

### Messaging Database (messaging) - MongoDB

#### Collection: `conversations`
Conversation/chat metadata.

| Field Name | Data Type | Description |
|-----------|-----------|-------------|
| _id | ObjectId | Unique identifier |
| type | String | Conversation type (ONE_TO_ONE, GROUP) |
| participants | Array[ParticipantId] | List of participant IDs |
| name | ConversationName | Group conversation name (embedded) |
| avatarUrl | String | Group avatar URL |
| creator | ParticipantId | Conversation creator (embedded) |
| lastMessage | Message | Last message summary (embedded) |
| createdAt | Date | Creation timestamp |
| updatedAt | Date | Last update timestamp |

**Indexes:**
- Primary index on `_id`

**Business Rules:**
- ONE_TO_ONE: exactly 2 participants
- GROUP: 2-100 participants
- Only creator can modify group settings

---

#### Collection: `messages`
Individual chat messages.

| Field Name | Data Type | Description |
|-----------|-----------|-------------|
| _id | ObjectId | Unique identifier |
| conversationId | String (Indexed) | References conversation |
| sender | ParticipantId | Message sender (embedded) |
| content | MessageContent | Message text/content (embedded) |
| type | String | Message type (TEXT, IMAGE, VIDEO, FILE) |
| mediaUrl | String | URL for media messages |
| timestamp | Date | Message timestamp |
| readReceipts | Array[ReadReceipt] | Read status by participants |
| reactions | Array[Reaction] | Emoji reactions |
| encrypted | Boolean | Encryption flag |
| replyToMessageId | String | Reference to replied message |
| deleted | Boolean | Deletion flag |

**Indexes:**
- Primary index on `_id`
- Index on `conversationId`

**Business Rules:**
- Messages belong to conversations
- Soft delete (marked as deleted, not removed)
- Read receipts track who read the message
- Supports threading via replyToMessageId

---

## Database Relationships & Foreign Keys

### Authentication Database Relationships

```
auth_user (1) ←--→ (N) userapp
auth_user (1) ←--→ (N) passkey
auth_user (1) ←--→ (N) email_verification
userapp (1) ←--→ (N) password_reset_token
```

**Relationship Details:**

1. **auth_user → userapp**
   - Type: ONE-TO-MANY
   - Foreign Key: `userapp.auth_user_id` → `auth_user.id`
   - Business Rule: One auth user can have multiple application users (future multi-tenancy)

2. **auth_user → passkey**
   - Type: ONE-TO-MANY
   - Foreign Key: `passkey.auth_user_id` → `auth_user.id`
   - Business Rule: One user can register multiple passkey credentials

3. **auth_user → email_verification**
   - Type: ONE-TO-MANY
   - Foreign Key: `email_verification.auth_user_id` → `auth_user.id`
   - Business Rule: Multiple tokens can be issued (expired tokens remain)

4. **userapp → password_reset_token**
   - Type: ONE-TO-MANY
   - Foreign Key: `password_reset_token.user_id` → `userapp.id`
   - Business Rule: Multiple reset requests can be tracked

---

### User Database Relationships

```
users (1) ←--→ (1) user_preferences
users (1) ←--→ (N) user_priority
```

**Relationship Details:**

1. **users → user_preferences**
   - Type: ONE-TO-ONE
   - Foreign Key: `user_preferences.user_id` → `users.id`
   - Business Rule: Each user has exactly one preference profile

2. **users → user_priority**
   - Type: ONE-TO-MANY
   - Foreign Key: `user_priority.user_id` → `users.id`
   - Business Rule: Each user can have multiple category priorities

---

### Media Database Relationships

```
reels (1) ←--→ (N) reel_hashtags
reels (1) ←--→ (N) reel_tags
reels (1) ←--→ (N) reel_category_boxes
```

**Relationship Details:**

1. **reels → reel_hashtags**
   - Type: ONE-TO-MANY
   - Foreign Key: `reel_hashtags.reel_id` → `reels.id`
   - Business Rule: Each reel can have multiple hashtags

2. **reels → reel_tags**
   - Type: ONE-TO-MANY
   - Foreign Key: `reel_tags.reel_id` → `reels.id`
   - Business Rule: Each reel can have multiple tags

3. **reels → reel_category_boxes**
   - Type: ONE-TO-MANY
   - Foreign Key: `reel_category_boxes.reel_id` → `reels.id`
   - Business Rule: Each reel can belong to multiple categories

---

### Cross-Service Relationships (Logical)

These relationships exist at the application level, not enforced by database foreign keys:

```
auth-service.userapp ←--→ user-service.users
  - Linked by: user ID synchronization
  - Communication: REST API calls

user-service.users ←--→ media-service.reels
  - Linked by: creator_id field in reels
  - Communication: REST API calls

user-service.users ←--→ messaging-service.conversations
  - Linked by: ParticipantId in conversations
  - Communication: REST API calls + WebSocket

user-service.users ←--→ feed-service (stateless)
  - Linked by: user ID in feed requests
  - Communication: REST API calls
```

**Note:** In microservices architecture, referential integrity across services is maintained at the application level, not database level.

---

## Entity Relationship Diagrams

### Auth Service Database (authdb)

```
┌─────────────┐
│  auth_user  │
├─────────────┤
│ id (PK)     │
│ roles       │
│ status      │
│ created_at  │
│ updated_at  │
└──────┬──────┘
       │
       │ 1:N
       │
   ┌───┴───────────────────────────────────┐
   │                   │                   │
   ▼                   ▼                   ▼
┌──────────────┐  ┌─────────────┐  ┌──────────────────────┐
│   userapp    │  │   passkey   │  │ email_verification   │
├──────────────┤  ├─────────────┤  ├──────────────────────┤
│ id (PK)      │  │ id (PK)     │  │ id (PK)              │
│ auth_user_id │  │ auth_user_id│  │ auth_user_id (FK)    │
│ (FK)         │  │ (FK)        │  │ token (UK)           │
│ username(UK) │  │ credential_ │  │ expires_at           │
│ password_hash│  │ id (UK)     │  │ used_at              │
│ email (UK)   │  │ public_key  │  │ created_at           │
│ enabled      │  │ sign_count  │  └──────────────────────┘
│ email_       │  │ status      │
│ verified     │  │ created_at  │
│ created_at   │  │ last_used_at│
│ updated_at   │  └─────────────┘
└──────┬───────┘
       │
       │ 1:N
       │
       ▼
┌──────────────────────┐
│ password_reset_token │
├──────────────────────┤
│ id (PK)              │
│ user_id (FK)         │
│ token (UK)           │
│ expires_at           │
│ used_at              │
│ created_at           │
└──────────────────────┘
```

---

### User Service Database (userdb)

```
┌──────────────┐
│    users     │
├──────────────┤
│ id (PK)      │
│ name         │
│ email (UK)   │
│ username(UK) │
│ avatar_url   │
│ bio          │
│ demo_user    │
│ category_    │
│ weights(JSON)│
│ created_at   │
│ updated_at   │
└──────┬───────┘
       │
   ┌───┴────────────┐
   │ 1:1        1:N │
   ▼                ▼
┌─────────────────┐  ┌──────────────┐
│ user_preferences│  │ user_priority│
├─────────────────┤  ├──────────────┤
│ id (PK)         │  │ id (PK)      │
│ user_id (FK,UK) │  │ user_id (FK) │
│ language        │  │ category     │
│ notifications_  │  │ weight       │
│ enabled         │  │ created_at   │
│ theme           │  │ last_updated │
│ other_settings_ │  └──────────────┘
│ json            │
│ weights (JSON)  │
│ created_at      │
│ updated_at      │
└─────────────────┘
```

---

### Media Service Database (mediadb)

```
┌──────────────────┐
│      reels       │
├──────────────────┤
│ id (PK)          │
│ creator_id       │────┐ (Logical link to
│ title            │    │  user-service)
│ description      │    │
│ type             │    │
│ duration         │    │
│ duration_unit    │    │
│ language         │    │
│ visibility       │    │
│ location         │    │
│ media_url        │────┤ (Links to MinIO)
│ thumbnail_url    │    │
│ views            │    │
│ likes            │    │
│ shares           │    │
│ score            │    │
│ status           │    │
│ upload_timestamp │    │
└────────┬─────────┘    │
         │              │
    ┌────┴────────┐     │
    │ 1:N    1:N  │ 1:N │
    ▼        ▼    ▼     │
┌──────────┐ ┌──────────┐ ┌─────────────────┐
│reel_     │ │reel_tags │ │reel_category_   │
│hashtags  │ │          │ │boxes            │
├──────────┤ ├──────────┤ ├─────────────────┤
│reel_id   │ │reel_id   │ │reel_id (FK)     │
│(FK)      │ │(FK)      │ │category         │
│hashtag   │ │tag       │ └─────────────────┘
└──────────┘ └──────────┘
```

---

### Messaging Service Database (messaging - MongoDB)

```
┌──────────────────┐
│  conversations   │
├──────────────────┤
│ _id (PK)         │
│ type             │
│ participants[]   │────┐ (Logical link to
│ name             │    │  user-service)
│ avatarUrl        │    │
│ creator          │    │
│ lastMessage {    │────┤ (Embedded message
│   ...embedded    │    │  summary)
│ }                │    │
│ createdAt        │    │
│ updatedAt        │    │
└────────┬─────────┘    │
         │              │
         │ 1:N          │
         │              │
         ▼              │
┌──────────────────┐    │
│    messages      │    │
├──────────────────┤    │
│ _id (PK)         │    │
│ conversationId   │────┘ (Indexed, references
│ (Indexed)        │      conversation._id)
│ sender {         │────┐ (Logical link to
│   ...embedded    │    │  user-service)
│ }                │    │
│ content {        │    │
│   ...embedded    │    │
│ }                │    │
│ type             │    │
│ mediaUrl         │────┤ (Links to MinIO)
│ timestamp        │    │
│ readReceipts[]   │    │
│ reactions[]      │    │
│ encrypted        │    │
│ replyToMessageId │────┘ (Self-reference)
│ deleted          │
└──────────────────┘
```

---

## Database Configuration

### Connection Configuration by Service

#### Auth Service (port 8084)
```properties
# PostgreSQL (Docker)
spring.datasource.url=jdbc:postgresql://postgres-auth:5432/authdb
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# H2 (Local Development Fallback)
spring.datasource.url=jdbc:h2:mem:authdb;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.dialect=org.hibernate.dialect.H2Dialect
```

#### User Service (port 8081)
```properties
# PostgreSQL (Docker)
spring.datasource.url=jdbc:postgresql://postgres-user:5432/userdb
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# H2 (Local Development Fallback)
spring.datasource.url=jdbc:h2:mem:userdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
```

#### Media Service (port 8082)
```properties
# PostgreSQL (Docker)
spring.datasource.url=jdbc:postgresql://postgres-media:5432/mediadb
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# H2 (Local Development Fallback)
spring.datasource.url=jdbc:h2:mem:mediadb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.username=sa
spring.datasource.password=
```

#### Messaging Service (port 8087)
```properties
# MongoDB
spring.data.mongodb.uri=mongodb://localhost:27017/messaging
spring.data.mongodb.database=messaging

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

---

### JPA/Hibernate Configuration

All PostgreSQL-based services use:
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true (dev), false (prod)
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
```

**DDL Auto Modes:**
- `update`: Automatically update schema based on entities (development)
- `validate`: Only validate schema, don't modify (production recommended)
- `create-drop`: Create schema on startup, drop on shutdown (testing only)

---

## Storage Systems

### MinIO Object Storage

**Purpose:** Store large binary files (videos, images, thumbnails)

**Configuration:**
- **API Port:** 9000
- **Console Port:** 9001
- **Root User:** minioadmin (dev)
- **Root Password:** minioadmin (dev)

**Bucket Structure:**
```
minio/
├── media/
│   ├── videos/
│   │   ├── {reel-id}.mp4
│   │   └── ...
│   ├── thumbnails/
│   │   ├── {reel-id}.jpg
│   │   └── ...
│   └── images/
│       └── ...
└── avatars/
    ├── {user-id}.jpg
    └── ...
```

**Integration:**
- Media Service uploads files to MinIO
- Returns CDN/MinIO URL stored in `reels.media_url` and `reels.thumbnail_url`
- Can be replaced with AWS S3, Google Cloud Storage, or Azure Blob Storage

---

### Redis Cache

**Purpose:** Session management, temporary data, caching

**Configuration:**
- **Port:** 6379
- **Persistence:** AOF (Append-Only File) enabled
- **Password:** None (dev), required (production)

**Use Cases:**
1. **User Service:** Cache user profiles, preferences
2. **Auth Service:** Session tokens, temporary authentication data
3. **Messaging Service:** Online user presence, typing indicators

**Key Patterns:**
```
session:{session-id}           → User session data
user:profile:{user-id}         → Cached user profile
user:preferences:{user-id}     → Cached preferences
typing:{conversation-id}       → Active typing users
presence:{user-id}             → Online status
```

---

## Data Flow & Service Integration

### User Registration Flow
```
1. Client → API Gateway → Auth Service
2. Auth Service creates:
   - auth_user record
   - userapp record
   - email_verification token
3. Auth Service → Email Service (send verification)
4. User clicks verification link
5. Auth Service marks email_verified = true
6. Auth Service → User Service (webhook)
7. User Service creates:
   - users record
   - user_preferences record (default)
```

### Content Upload Flow
```
1. Client → API Gateway → Media Service
2. Media Service creates:
   - reels record (status = UPLOADING)
3. Client uploads file → Media Service → MinIO
4. MinIO returns URL
5. Media Service updates:
   - reels.media_url
   - reels.thumbnail_url
   - reels.status = READY
6. Media Service → Feed Service (webhook)
7. Feed Service invalidates user feeds
```

### Messaging Flow
```
1. Client → WebSocket → Messaging Service
2. Messaging Service:
   - Stores in MongoDB conversations/messages
   - Broadcasts via WebSocket to recipients
   - Updates Redis presence/typing indicators
3. Reads use MongoDB queries with indexes
4. Online status cached in Redis
```

### Feed Generation Flow
```
1. Client → API Gateway → Feed Service
2. Feed Service → User Service (get preferences)
3. Feed Service → Media Service (get recent reels)
4. Feed Service → ML Model (rank reels)
5. ML Model uses:
   - User preferences from User DB
   - Reel metadata from Media DB
   - Interaction stats (views, likes)
6. Returns ranked feed to client
```

---

## Performance Considerations

### Indexes

#### High-Priority Indexes
All primary keys are automatically indexed. Additional indexes:

**Auth Service:**
- `userapp.username` (UNIQUE) - Login queries
- `userapp.email` (UNIQUE) - Login/lookup queries
- `email_verification.token` (UNIQUE) - Token validation
- `password_reset_token.token` (UNIQUE) - Token validation

**User Service:**
- `users.email` (UNIQUE) - Lookup queries
- `users.username` (UNIQUE) - Lookup queries
- `user_preferences.user_id` (UNIQUE) - One-to-one relationship
- `user_priority.user_id` - Priority lookup

**Media Service:**
- `reels.creator_id` - Creator content queries
- `reels.status` - Filter by processing status
- `reels.upload_timestamp` - Recent content queries
- `reel_hashtags.reel_id` - Hashtag lookup
- `reel_tags.reel_id` - Tag lookup
- `reel_category_boxes.reel_id` - Category lookup

**Messaging Service (MongoDB):**
- `messages.conversationId` - Message queries by conversation
- `conversations.participants` - Find conversations by user

---

### Query Optimization

#### Pagination
All list queries should use pagination:
```java
Pageable pageable = PageRequest.of(page, size, Sort.by("created_at").descending());
Page<Entity> results = repository.findAll(pageable);
```

#### Projection Queries
For large result sets, use projections:
```java
// Only fetch required fields
@Query("SELECT u.id, u.username, u.avatarUrl FROM User u WHERE u.id = :id")
UserSummary findUserSummary(@Param("id") Long id);
```

#### Caching Strategy
```java
@Cacheable(value = "users", key = "#id")
public User getUserById(Long id) { ... }

@CacheEvict(value = "users", key = "#user.id")
public User updateUser(User user) { ... }
```

---

### Connection Pooling

**HikariCP Configuration (PostgreSQL services):**
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

**MongoDB Connection Pool:**
```properties
spring.data.mongodb.options.max-pool-size=100
spring.data.mongodb.options.min-pool-size=10
```

---

## Security & Access Control

### Database-Level Security

#### PostgreSQL
```sql
-- Create service-specific users
CREATE USER auth_app WITH PASSWORD 'strong-password';
CREATE USER user_app WITH PASSWORD 'strong-password';
CREATE USER media_app WITH PASSWORD 'strong-password';

-- Grant minimal privileges
GRANT CONNECT ON DATABASE authdb TO auth_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO auth_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO auth_app;

-- Revoke unnecessary privileges
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
```

#### MongoDB
```javascript
// Create database-specific user
use messaging
db.createUser({
  user: "messaging_app",
  pwd: "strong-password",
  roles: [
    { role: "readWrite", db: "messaging" }
  ]
})
```

---

### Application-Level Security

#### Password Hashing
```java
// BCrypt with strength 12
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
String hashedPassword = encoder.encode(plainPassword);
```

#### SQL Injection Prevention
- Use JPA/Hibernate with parameterized queries
- Never concatenate user input into queries
- Use `@Query` with named parameters

#### Data Validation
```java
@Entity
@Table(name = "users")
public class User {
    @NotBlank
    @Size(max = 100)
    private String name;
    
    @Email
    @Column(unique = true)
    private String email;
}
```

---

### Access Control

#### Service-to-Service Communication
- JWT tokens for authentication
- API Gateway validates tokens
- Services trust Gateway authentication

#### Database Credentials
- **Development:** Simple credentials (postgres/postgres)
- **Production:** Use secrets management:
  - Kubernetes Secrets
  - AWS Secrets Manager
  - HashiCorp Vault
  - Docker Secrets

---

## Backup & Recovery

### PostgreSQL Backup Strategy

#### Automated Backups
```bash
# Daily full backup
pg_dump -h postgres-auth -U postgres authdb > authdb_backup_$(date +%Y%m%d).sql

# Continuous archiving (WAL)
# Configure postgresql.conf:
wal_level = replica
archive_mode = on
archive_command = 'cp %p /backup/archive/%f'
```

#### Backup Schedule
- **Full Backup:** Daily at 2 AM UTC
- **WAL Archiving:** Continuous
- **Retention:** 30 days
- **Off-site:** Copy to S3/Cloud Storage

#### Restore Procedure
```bash
# Stop application
docker-compose down

# Restore database
psql -h postgres-auth -U postgres authdb < authdb_backup_20251112.sql

# Start application
docker-compose up -d
```

---

### MongoDB Backup Strategy

```bash
# Create backup
mongodump --uri="mongodb://localhost:27017/messaging" --out=/backup/mongodb/

# Restore backup
mongorestore --uri="mongodb://localhost:27017/messaging" /backup/mongodb/messaging/
```

---

### Redis Persistence

**AOF (Append-Only File):**
```properties
# docker-compose.yml
command: redis-server --appendonly yes
```

**RDB Snapshots:**
```properties
# redis.conf
save 900 1      # Save if 1 key changed in 900 seconds
save 300 10     # Save if 10 keys changed in 300 seconds
save 60 10000   # Save if 10000 keys changed in 60 seconds
```

---

### MinIO Backup

```bash
# Sync to S3
mc mirror local/minio/data s3/backup-bucket/minio-backup/

# Schedule with cron
0 3 * * * /usr/local/bin/mc mirror local/minio/data s3/backup-bucket/minio-backup/
```

---

## Database Statistics (Current)

### Total Databases: 4
1. **authdb** (PostgreSQL) - 5 tables
2. **userdb** (PostgreSQL) - 3 tables
3. **mediadb** (PostgreSQL) - 4 tables (1 main + 3 collection tables)
4. **messaging** (MongoDB) - 2 collections

### Total Tables/Collections: 14
- PostgreSQL: 12 tables
- MongoDB: 2 collections

### Total Storage Systems: 3
1. PostgreSQL (3 instances)
2. MongoDB (1 instance)
3. Redis (1 instance)
4. MinIO (1 instance)

---

## Recommendations & Best Practices

### 1. Migration to Production
- [ ] Change all default passwords
- [ ] Enable SSL/TLS for database connections
- [ ] Use managed database services (RDS, DocumentDB, ElastiCache)
- [ ] Implement database connection encryption
- [ ] Enable audit logging

### 2. Monitoring & Alerting
- [ ] Set up Prometheus + Grafana for metrics
- [ ] Monitor connection pool utilization
- [ ] Track slow query logs
- [ ] Alert on disk space usage (>80%)
- [ ] Monitor replication lag (if using replicas)

### 3. Scalability
- [ ] Implement read replicas for PostgreSQL
- [ ] Use MongoDB sharding for messaging service
- [ ] Implement Redis Cluster for high availability
- [ ] Consider database partitioning for large tables
- [ ] Implement caching at application layer

### 4. Data Governance
- [ ] Implement GDPR compliance (right to be forgotten)
- [ ] Add data retention policies
- [ ] Implement audit trails for sensitive operations
- [ ] Encrypt PII (Personally Identifiable Information)
- [ ] Regular security audits

### 5. Performance Tuning
- [ ] Analyze and optimize slow queries
- [ ] Review and optimize indexes
- [ ] Implement database query caching
- [ ] Use connection pooling effectively
- [ ] Consider materialized views for complex queries

---

## Appendix

### A. Database Schema Versions
- **Auth DB:** v1.0 (Current)
- **User DB:** v1.0 (Current)
- **Media DB:** v1.0 (Current)
- **Messaging DB:** v1.0 (Current)

### B. Migration History
Schema migrations managed by:
- **PostgreSQL Services:** Hibernate auto-update (DDL)
- **MongoDB:** No formal migrations (schema-less)
- **Future:** Consider Flyway or Liquibase for production

### C. Contact & Support
- **Database Administrator:** [To be assigned]
- **Backend Team Lead:** [To be assigned]
- **Emergency Contact:** [To be assigned]

---

## Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2025-11-12 | System | Initial comprehensive database report |

---

**End of Database Management System Report**

