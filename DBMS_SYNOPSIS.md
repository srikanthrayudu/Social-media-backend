# Database Management System (DBMS) Project Synopsis
# Social Media Platform with Hybrid Database Architecture

**Subject:** Database Management Systems (DBMS)  
**Project Name:** Microservices-Based Social Media Platform with RDBMS and NoSQL Integration  
**Academic Year:** 2024-25  
**Date:** October 30, 2025  
**Database Technologies:** PostgreSQL 16 (RDBMS), Redis 7 (NoSQL), MinIO (Object Storage)

---

## 1. Introduction

### 1.1 Project Overview
This project demonstrates the comprehensive application of **Database Management System principles** in building a distributed social media backend platform for short-form video content. The system showcases advanced DBMS concepts including **relational database design**, **normalization**, **indexing**, **transaction management**, **query optimization**, and **polyglot persistence** (RDBMS + NoSQL integration).

### 1.2 DBMS Concepts Demonstrated

#### Core Database Concepts:
1. **Relational Database Design** - Entity-Relationship modeling, schema design
2. **Normalization** - Third Normal Form (3NF) compliance across all tables
3. **SQL Operations** - Complex queries, joins, aggregations, subqueries
4. **Indexing Strategies** - B-tree indexes, unique indexes, composite indexes
5. **Transaction Management** - ACID properties, isolation levels, concurrency control
6. **Referential Integrity** - Foreign key constraints, cascade operations
7. **Query Optimization** - Execution plans, index usage, query performance tuning
8. **NoSQL Integration** - Key-value store (Redis) for caching and session management
9. **Stored Procedures & Triggers** - Automated timestamp updates, data validation
10. **Database Security** - User authentication, access control, encrypted connections

#### Advanced Topics:
- **Polyglot Persistence** - Using different databases for different data requirements
- **JSONB Data Type** - Semi-structured data storage in PostgreSQL
- **Full-Text Search** - Text search capabilities for content discovery
- **Connection Pooling** - Efficient database connection management
- **Database Migrations** - Version-controlled schema changes
- **Replication & Backup** - Data durability and high availability strategies

### 1.3 Database Architecture Overview
```
┌──────────────────────────────────────────────────────┐
│           DATABASE LAYER ARCHITECTURE                │
└──────────────────────┬───────────────────────────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        ▼              ▼              ▼
┌──────────────┐ ┌──────────┐ ┌──────────────┐
│  PostgreSQL  │ │  Redis   │ │    MinIO     │
│   (RDBMS)    │ │ (NoSQL)  │ │   (Object)   │
│              │ │          │ │              │
│ • User Data  │ │ • Cache  │ │ • Videos     │
│ • Metadata   │ │ • Session│ │ • Thumbnails │
│ • Auth       │ │ • Rate   │ │ • Binary     │
│ • Analytics  │ │   Limit  │ │   Objects    │
└──────────────┘ └──────────┘ └──────────────┘
```

### 1.4 Key Database Features
- 📊 **Structured Data Management** - Relational tables with proper constraints
- 🔗 **Complex Relationships** - One-to-One, One-to-Many relationships
- ⚡ **High-Performance Queries** - Optimized with indexes and query plans
- 🔒 **Data Integrity** - Foreign keys, unique constraints, check constraints
- 💾 **Efficient Storage** - Normalized schema, appropriate data types
- 🚀 **Scalability** - Connection pooling, read replicas, caching layer
- 🔐 **Security** - Encrypted passwords, SQL injection prevention, role-based access

---

## 2. Existing System

### 2.1 Database Limitations in Traditional Social Media Platforms

#### 2.1.1 Single Database Architecture
Traditional social media platforms typically use a **monolithic database design** where all data resides in one database:

```
┌──────────────────────────────────────────────┐
│         Single Database System              │
│                                              │
│  ┌────────────────────────────────┐         │
│  │      MySQL/MongoDB Database    │         │
│  │                                │         │
│  │  • User Accounts               │         │
│  │  • Posts & Media               │         │
│  │  • Comments                    │         │
│  │  • Likes & Interactions        │         │
│  │  • Messages                    │         │
│  │  • Notifications               │         │
│  │  • Analytics Data              │         │
│  └────────────────────────────────┘         │
│                                              │
│     All Data in One Database                 │
└──────────────────────────────────────────────┘
```

#### 2.1.2 Database Design Problems

**1. Poor Schema Design**
- **Denormalization for Performance**: Tables often denormalized, leading to data redundancy
- **Data Anomalies**: Update, insertion, and deletion anomalies due to poor normalization
- **No Clear Domain Boundaries**: All entities mixed in one schema
- **Massive Tables**: Single tables with billions of rows (hard to query efficiently)

**2. Query Performance Issues**
- **Complex Joins**: Queries across unrelated data require expensive joins
- **Missing Indexes**: Poor indexing strategy leads to full table scans
- **Lock Contention**: High concurrency causes database locks and deadlocks
- **No Query Optimization**: Inefficient queries without proper execution plans
- **N+1 Query Problem**: Multiple queries for related data instead of joins

**3. Scalability Limitations**
- **Vertical Scaling Only**: Can only scale by adding more powerful hardware
- **No Horizontal Partitioning**: Cannot distribute data across multiple servers
- **Single Point of Failure**: If database goes down, entire system fails
- **Resource Contention**: All features compete for same database resources
- **Connection Pool Exhaustion**: Limited database connections shared by all services

**4. Data Integrity Issues**
- **Weak Constraints**: Missing foreign key constraints lead to orphaned records
- **No Referential Integrity**: Related data can become inconsistent
- **Manual Validation**: Application-level validation instead of database constraints
- **Duplicate Data**: No unique constraints allow duplicate entries
- **Data Corruption**: Lack of ACID guarantees in NoSQL-only systems

**5. Transaction Management Problems**
- **Lost Updates**: Concurrent updates overwrite each other
- **Dirty Reads**: Reading uncommitted data from other transactions
- **Phantom Reads**: Query results change between reads in same transaction
- **No Isolation**: Lack of proper transaction isolation levels
- **Long-Running Transactions**: Blocking other transactions, reducing throughput

#### 2.1.3 Caching and Performance Issues

**Limited Caching Strategy:**
- **Application-Level Caching**: Inconsistent caching across instances
- **No Distributed Cache**: Each server maintains its own cache
- **Cache Invalidation Problems**: Stale data due to poor cache invalidation
- **No Cache-Aside Pattern**: Direct database queries without cache layer
- **High Database Load**: Repeated queries for same data

**Query Performance:**
```sql
-- Typical inefficient query in existing systems
SELECT * FROM posts 
WHERE user_id IN (
    SELECT following_id FROM followers WHERE follower_id = 1001
)
ORDER BY created_at DESC;
-- Problem: No pagination, SELECT *, inefficient subquery
```

#### 2.1.4 Data Storage Inefficiencies

**1. Binary Data in Database**
- **BLOB Storage**: Storing videos/images as BLOBs in database
- **Database Bloat**: Database size grows exponentially with media
- **Slow Backups**: Backing up large databases takes hours
- **Memory Pressure**: Large objects consume database memory

**2. No Separation of Concerns**
- **Transactional + Analytical**: OLTP and OLAP in same database
- **Hot and Cold Data**: Archive data mixed with active data
- **No Data Lifecycle**: Old data never archived or deleted

#### 2.1.5 Typical Database Schema Problems

**Example: Denormalized User Table**
```sql
-- Poor design in existing systems
CREATE TABLE users (
    id INT PRIMARY KEY,
    username VARCHAR(50),
    email VARCHAR(255),
    password_hash VARCHAR(255),
    profile_pic_url VARCHAR(500),
    bio TEXT,
    followers_count INT,      -- Denormalized
    following_count INT,      -- Denormalized
    posts_count INT,          -- Denormalized
    likes_received INT,       -- Denormalized
    last_post_title VARCHAR(255), -- Redundant
    last_post_date TIMESTAMP,     -- Redundant
    category_preferences TEXT     -- Unstructured
);
-- Problems:
-- 1. Redundant data (counts can be calculated)
-- 2. Update anomalies (counts can become inconsistent)
-- 3. No normalization
-- 4. Poor data types (TEXT for structured data)
```

**Example: Missing Indexes**
```sql
-- Slow query due to missing index
SELECT * FROM posts 
WHERE category = 'tech' 
  AND created_at > '2024-01-01'
ORDER BY likes DESC;
-- Problem: No index on (category, created_at, likes)
-- Results in full table scan
```

#### 2.1.6 Security and Compliance Issues

- **Plaintext Passwords**: Some systems store passwords in plaintext
- **SQL Injection Vulnerabilities**: Dynamic SQL without parameterization
- **No Encryption at Rest**: Sensitive data stored unencrypted
- **Poor Access Control**: All services have full database access
- **No Audit Logs**: Cannot track who accessed/modified data
- **GDPR Non-Compliance**: Difficult to delete user data completely

---

## 3. Proposed System

### 3.1 Microservices Architecture
Our proposed system uses a **distributed microservices architecture** where each service is:
- **Independent**: Can be developed, deployed, and scaled separately
- **Specialized**: Focused on single business capability
- **Resilient**: Failure in one service doesn't bring down the entire system
- **Technology-Agnostic**: Each service can use the best technology for its needs

### 3.2 System Architecture

```
                          ┌─────────────────────┐
                          │   React Frontend    │
                          │  (Feature-Sliced)   │
                          └──────────┬──────────┘
                                     │
                          ┌──────────▼──────────┐
                          │    API Gateway      │
                          │ (Spring Cloud GW)   │
                          │    Port: 8080       │
                          └──────────┬──────────┘
                                     │
        ┌────────────────┬───────────┼────────────┬────────────┐
        │                │           │            │            │
        ▼                ▼           ▼            ▼            ▼
┌───────────────┐ ┌───────────┐ ┌─────────┐ ┌─────────┐ ┌──────────┐
│ User Service  │ │   Media   │ │  Feed   │ │  Auth   │ │ ML Model │
│  Port: 8081   │ │  Service  │ │ Service │ │ Service │ │ (Python) │
│               │ │Port: 8082 │ │Port:8083│ │Port:8084│ │Port: 5000│
└───────┬───────┘ └─────┬─────┘ └────┬────┘ └────┬────┘ └────┬─────┘
        │               │            │           │           │
        └───────────────┴────────────┴───────────┴───────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
                    ▼                ▼                ▼
            ┌──────────────┐  ┌──────────┐    ┌──────────┐
            │  PostgreSQL  │  │  Redis   │    │  MinIO   │
            │   (RDBMS)    │  │ (NoSQL)  │    │   (S3)   │
            └──────────────┘  └──────────┘    └──────────┘
```

### 3.3 Service Descriptions

#### 3.3.1 API Gateway (Port 8080)
- **Purpose**: Single entry point for all client requests
- **Technology**: Spring Cloud Gateway
- **Features**:
  - Request routing to appropriate microservices
  - Load balancing across service instances
  - Health check aggregation
  - CORS configuration
  - Request/response logging

#### 3.3.2 User Service (Port 8081)
- **Purpose**: User management and profile operations
- **Technology**: Spring Boot 3.4, Java 25
- **Features**:
  - User registration and profile management
  - User preferences and category weights
  - Demo user support for testing
  - User avatar and bio management
  - Integration with feed service for preference updates

#### 3.3.3 Media Service (Port 8082)
- **Purpose**: Video upload, processing, and storage
- **Technology**: Spring Boot 3.4, Java 25, ffmpeg
- **Features**:
  - Multipart file upload handling
  - Automatic thumbnail generation using ffmpeg
  - Video metadata extraction (duration, resolution, codec)
  - S3/MinIO cloud storage integration
  - Reel metadata management (views, likes, shares, watch time)
  - Category-based content organization

#### 3.3.4 Feed Service (Port 8083)
- **Purpose**: Personalized feed generation and content discovery
- **Technology**: Spring Boot 3.4, Java 25
- **Features**:
  - ML-powered content ranking
  - User preference-based feed generation
  - Category-based content filtering
  - Fallback scoring mechanism (when ML service unavailable)
  - Real-time feed updates
  - Integration with user preferences and media data

#### 3.3.5 Auth Service (Port 8084)
- **Purpose**: Authentication and authorization
- **Technology**: Spring Boot 3.4, Java 25
- **Features**:
  - Password-based authentication
  - JWT token generation and validation
  - WebAuthn/Passkey support
  - Email verification
  - Password reset functionality
  - Role-based access control

#### 3.3.6 ML Model Service (Port 5000)
- **Purpose**: Machine learning-based content ranking
- **Technology**: Python 3.12, FastAPI, PyTorch
- **Architecture**: Domain-Driven Design (DDD)
- **Features**:
  - Neural network-based reel ranking (3-layer feed-forward network)
  - Configurable ranking parameters (views, likes, watch time, shares)
  - Real-time inference API
  - Health monitoring endpoint
  - Feature engineering for engagement metrics

### 3.4 Key Improvements Over Existing System

| Aspect | Existing System | Proposed System |
|--------|----------------|-----------------|
| **Architecture** | Monolithic | Microservices |
| **Scalability** | Vertical only | Independent horizontal scaling |
| **Database** | Single database | Polyglot persistence (PostgreSQL + Redis) |
| **Failure Resilience** | Single point of failure | Service isolation with fallbacks |
| **Technology** | Single stack | Best tool for each job (Java + Python) |
| **Personalization** | Basic/None | ML-powered intelligent ranking |
| **Media Processing** | Manual | Automated (ffmpeg pipeline) |
| **Storage** | Database BLOBs | Cloud storage (S3/MinIO) |
| **Caching** | Limited | Redis-based multi-layer caching |
| **Deployment** | All-or-nothing | Independent service deployment |
| **Testing** | Complex | Isolated service testing |

### 3.5 Testing Infrastructure
- **Content Generator Testing Service**: Automated content creation and upload
- **Content Viewer Testing Service**: Simulates user content consumption
- **Integration Test Suites**: End-to-end testing through API Gateway
- **Health Monitoring**: Comprehensive health checks across all services

---

## 4. Relational Database Structure

### 4.1 Database Technology
- **RDBMS**: PostgreSQL 16
- **Justification**: ACID compliance, complex queries, referential integrity, JSON support

### 4.2 Database Architecture

```
┌─────────────────────────────────────────────────┐
│         PostgreSQL Database: mediadb            │
│              Port: 5432                         │
└────────┬────────────┬────────────┬──────────────┘
         │            │            │
         ▼            ▼            ▼
┌─────────────┐ ┌──────────┐ ┌──────────┐
│ User Tables │ │  Media   │ │   Auth   │
│             │ │  Tables  │ │  Tables  │
└─────────────┘ └──────────┘ └──────────┘
```

### 4.3 Entity Relationship Model

#### 4.3.1 User Service Tables

**Table: users**
```
┌─────────────────────────────────────────────────────┐
│                       users                         │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ name          │ VARCHAR(100)    │ NOT NULL          │
│ email         │ VARCHAR(255)    │ UNIQUE, NOT NULL  │
│ username      │ VARCHAR(50)     │ UNIQUE, NOT NULL  │
│ avatar_url    │ VARCHAR(1024)   │                   │
│ bio           │ VARCHAR(500)    │                   │
│ demo_user     │ BOOLEAN         │ DEFAULT false     │
│ category_pref │ JSONB           │                   │
│ created_at    │ TIMESTAMP       │                   │
│ updated_at    │ TIMESTAMP       │                   │
└───────────────┴─────────────────┴───────────────────┘
Indexes:
  - idx_users_email (email) UNIQUE
  - idx_users_username (username) UNIQUE
```

**Table: user_preferences**
```
┌─────────────────────────────────────────────────────┐
│                 user_preferences                    │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ user_id       │ BIGINT          │ FOREIGN KEY(users)│
│ tech_weight   │ FLOAT           │ DEFAULT 0.5       │
│ music_weight  │ FLOAT           │ DEFAULT 0.5       │
│ comedy_weight │ FLOAT           │ DEFAULT 0.5       │
│ sports_weight │ FLOAT           │ DEFAULT 0.5       │
│ news_weight   │ FLOAT           │ DEFAULT 0.5       │
│ created_at    │ TIMESTAMP       │                   │
│ updated_at    │ TIMESTAMP       │                   │
└───────────────┴─────────────────┴───────────────────┘
```

**Table: user_priority**
```
┌─────────────────────────────────────────────────────┐
│                  user_priority                      │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ user_id       │ BIGINT          │ FOREIGN KEY(users)│
│ priority_list │ TEXT            │                   │
└───────────────┴─────────────────┴───────────────────┘
```

#### 4.3.2 Media Service Tables

**Table: reels**
```
┌─────────────────────────────────────────────────────┐
│                       reels                         │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ creator_id    │ BIGINT          │ NOT NULL          │
│ creator_name  │ VARCHAR(255)    │ NOT NULL          │
│ title         │ VARCHAR(255)    │                   │
│ description   │ TEXT            │                   │
│ category      │ VARCHAR(50)     │ NOT NULL          │
│ video_url     │ VARCHAR(1024)   │ NOT NULL          │
│ thumbnail_url │ VARCHAR(1024)   │                   │
│ duration      │ INTEGER         │                   │
│ resolution    │ VARCHAR(20)     │                   │
│ codec         │ VARCHAR(50)     │                   │
│ file_size     │ BIGINT          │                   │
│ views         │ INTEGER         │ DEFAULT 0         │
│ likes         │ INTEGER         │ DEFAULT 0         │
│ shares        │ INTEGER         │ DEFAULT 0         │
│ watch_time    │ FLOAT           │ DEFAULT 0         │
│ status        │ VARCHAR(20)     │ NOT NULL          │
│ upload_timestamp│TIMESTAMP      │ NOT NULL          │
└───────────────┴─────────────────┴───────────────────┘
Indexes:
  - idx_reels_creator_id (creator_id)
  - idx_reels_category (category)
  - idx_reels_upload_timestamp (upload_timestamp DESC)
```

#### 4.3.3 Auth Service Tables

**Table: auth_user**
```
┌─────────────────────────────────────────────────────┐
│                    auth_user                        │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ roles         │ VARCHAR(255)    │ DEFAULT 'USER'    │
│ status        │ VARCHAR(20)     │ DEFAULT 'ACTIVE'  │
│ created_at    │ TIMESTAMP       │                   │
│ updated_at    │ TIMESTAMP       │                   │
└───────────────┴─────────────────┴───────────────────┘
```

**Table: app_user**
```
┌─────────────────────────────────────────────────────┐
│                    app_user                         │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ username      │ VARCHAR(50)     │ UNIQUE, NOT NULL  │
│ email         │ VARCHAR(255)    │ UNIQUE, NOT NULL  │
│ password_hash │ VARCHAR(255)    │ NOT NULL          │
│ email_verified│ BOOLEAN         │ DEFAULT false     │
│ created_at    │ TIMESTAMP       │                   │
│ updated_at    │ TIMESTAMP       │                   │
└───────────────┴─────────────────┴───────────────────┘
```

**Table: passkey_credential**
```
┌─────────────────────────────────────────────────────┐
│               passkey_credential                    │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ user_id       │ BIGINT          │ FK(app_user)      │
│ credential_id │ TEXT            │ UNIQUE, NOT NULL  │
│ public_key    │ TEXT            │ NOT NULL          │
│ counter       │ BIGINT          │                   │
│ created_at    │ TIMESTAMP       │                   │
└───────────────┴─────────────────┴───────────────────┘
```

**Table: email_verification_token**
```
┌─────────────────────────────────────────────────────┐
│            email_verification_token                 │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ user_id       │ BIGINT          │ FK(app_user)      │
│ token         │ VARCHAR(255)    │ UNIQUE, NOT NULL  │
│ expiry_date   │ TIMESTAMP       │ NOT NULL          │
└───────────────┴─────────────────┴───────────────────┘
```

**Table: password_reset_token**
```
┌─────────────────────────────────────────────────────┐
│              password_reset_token                   │
├───────────────┬─────────────────┬───────────────────┤
│ Column        │ Type            │ Constraints       │
├───────────────┼─────────────────┼───────────────────┤
│ id            │ BIGSERIAL       │ PRIMARY KEY       │
│ user_id       │ BIGINT          │ FK(app_user)      │
│ token         │ VARCHAR(255)    │ UNIQUE, NOT NULL  │
│ expiry_date   │ TIMESTAMP       │ NOT NULL          │
└───────────────┴─────────────────┴───────────────────┘
```

### 4.4 Relational Data Model Features

#### 4.4.1 Normalization
- **3NF Compliance**: All tables follow Third Normal Form
- **No Redundancy**: Each fact stored once
- **Atomic Values**: No multi-valued attributes (except JSONB for flexibility)

#### 4.4.2 Referential Integrity
- **Foreign Key Constraints**: Maintain data consistency across tables
- **Cascade Rules**: Defined for deletions and updates
- **Orphan Prevention**: No orphaned records in child tables

#### 4.4.3 ACID Properties
- **Atomicity**: All transactions are all-or-nothing
- **Consistency**: Database moves from one valid state to another
- **Isolation**: Concurrent transactions don't interfere
- **Durability**: Committed transactions are permanent

#### 4.4.4 Indexing Strategy
- **Primary Key Indexes**: Auto-created on all id columns
- **Unique Indexes**: Email and username for fast lookups
- **Composite Indexes**: For common query patterns
- **Partial Indexes**: For status-based queries

#### 4.4.5 Advanced PostgreSQL Features
- **JSONB Data Type**: Flexible storage for category preferences
- **Full-Text Search**: Efficient text search capabilities
- **Timestamp with Timezone**: Accurate time tracking
- **Triggers**: Automatic timestamp updates
- **Views**: Simplified complex queries

---

## 5. RDBMS and NoSQL Integration

### 5.1 Polyglot Persistence Strategy

Our system implements a **hybrid persistence model** combining:
- **PostgreSQL (RDBMS)**: For transactional, structured data requiring ACID guarantees
- **Redis (NoSQL)**: For caching, session management, and high-velocity data
- **MinIO (Object Storage)**: For binary large objects (videos, thumbnails)

### 5.2 Redis (NoSQL) Implementation

#### 5.2.1 Redis Architecture
```
┌─────────────────────────────────────────────┐
│           User Service (Port 8081)          │
│                                             │
│  ┌──────────────────────────────────────┐  │
│  │  Service Layer                       │  │
│  └────────┬───────────────────┬─────────┘  │
│           │                   │            │
│           ▼                   ▼            │
│  ┌────────────────┐  ┌──────────────────┐ │
│  │  PostgreSQL    │  │  Redis Cache     │ │
│  │  (Primary)     │  │  (Performance)   │ │
│  │                │  │                  │ │
│  │ - User Data    │  │ - User Cache     │ │
│  │ - Preferences  │  │ - Session Data   │ │
│  │ - Priorities   │  │ - Rate Limiting  │ │
│  └────────────────┘  └──────────────────┘ │
└─────────────────────────────────────────────┘
```

#### 5.2.2 Redis Use Cases

**1. User Data Caching**
```
Key Pattern: user:{userId}
Value Type: Hash
TTL: 30 minutes
Example:
  HSET user:1001 name "John Doe" email "john@example.com"
  EXPIRE user:1001 1800
```

**2. User Preferences Caching**
```
Key Pattern: user:preferences:{userId}
Value Type: JSON String
TTL: 1 hour
Example:
  SET user:preferences:1001 '{"tech":0.8,"music":0.6,...}'
  EXPIRE user:preferences:1001 3600
```

**3. Session Management**
```
Key Pattern: session:{sessionId}
Value Type: Hash
TTL: 24 hours
Example:
  HSET session:abc123 userId "1001" expiresAt "..."
  EXPIRE session:abc123 86400
```

**4. Rate Limiting**
```
Key Pattern: rate:limit:{userId}:{endpoint}
Value Type: Counter
TTL: 1 minute
Example:
  INCR rate:limit:1001:/api/feed
  EXPIRE rate:limit:1001:/api/feed 60
```

**5. Feed Cache**
```
Key Pattern: feed:{userId}:{category}
Value Type: List
TTL: 5 minutes
Example:
  LPUSH feed:1001:tech reel_id_1 reel_id_2 reel_id_3
  EXPIRE feed:1001:tech 300
```

### 5.3 Integration Architecture

#### 5.3.1 Cache-Aside Pattern (Lazy Loading)
```
┌───────────────────────────────────────────────┐
│  1. Client Request → GET /users/1001          │
└─────────────────┬─────────────────────────────┘
                  ▼
        ┌───────────────────┐
        │  Check Redis      │
        │  user:1001        │
        └────┬──────────┬───┘
             │          │
        Cache Hit   Cache Miss
             │          │
             ▼          ▼
     ┌──────────┐  ┌──────────────┐
     │  Return  │  │ Query        │
     │  Cached  │  │ PostgreSQL   │
     │  Data    │  │              │
     └──────────┘  └───┬──────────┘
                       │
                       ▼
                  ┌─────────────┐
                  │ Store in    │
                  │ Redis Cache │
                  └──────┬──────┘
                         │
                         ▼
                  ┌─────────────┐
                  │ Return Data │
                  └─────────────┘
```

#### 5.3.2 Write-Through Pattern
```
┌───────────────────────────────────────────────┐
│  1. Client Request → PUT /users/1001          │
└─────────────────┬─────────────────────────────┘
                  ▼
        ┌───────────────────┐
        │  Write to         │
        │  PostgreSQL       │
        │  (Primary)        │
        └────────┬──────────┘
                 │
                 ▼
        ┌───────────────────┐
        │  Update Redis     │
        │  Cache            │
        └────────┬──────────┘
                 │
                 ▼
        ┌───────────────────┐
        │  Return Success   │
        └───────────────────┘
```

#### 5.3.3 Cache Invalidation Pattern
```
┌────────────────────────────────────────┐
│  Preference Update Event               │
└──────────────┬─────────────────────────┘
               ▼
     ┌──────────────────────┐
     │  Update PostgreSQL   │
     │  user_preferences    │
     └──────────┬───────────┘
                │
                ▼
     ┌──────────────────────┐
     │  Invalidate Cache    │
     │  DEL user:pref:{id}  │
     │  DEL feed:{id}:*     │
     └──────────┬───────────┘
                │
                ▼
     ┌──────────────────────┐
     │  Notify Feed Service │
     │  (Webhook/Event)     │
     └──────────────────────┘
```

### 5.4 Data Flow Between RDBMS and NoSQL

#### 5.4.1 Read Operation Flow
```
User Request → API Gateway → User Service
                                    ↓
                          ┌─────────────────┐
                          │ 1. Check Redis  │
                          └────┬────────┬───┘
                               │ HIT    │ MISS
                               ↓        ↓
                          ┌────────┐  ┌──────────┐
                          │Return  │  │Query     │
                          │Cache   │  │PostgreSQL│
                          └────────┘  └────┬─────┘
                                           ↓
                                      ┌──────────┐
                                      │Cache in  │
                                      │Redis     │
                                      └────┬─────┘
                                           ↓
                                      ┌──────────┐
                                      │Return    │
                                      │Data      │
                                      └──────────┘
```

#### 5.4.2 Write Operation Flow
```
User Update → API Gateway → User Service
                                    ↓
                          ┌─────────────────┐
                          │ 1. Validate     │
                          └────────┬────────┘
                                   ↓
                          ┌─────────────────┐
                          │ 2. Write to PG  │
                          │ (ACID txn)      │
                          └────────┬────────┘
                                   ↓
                          ┌─────────────────┐
                          │ 3. Invalidate   │
                          │ Redis Cache     │
                          └────────┬────────┘
                                   ↓
                          ┌─────────────────┐
                          │ 4. Notify Other │
                          │ Services        │
                          └─────────────────┘
```

### 5.5 Benefits of Hybrid Approach

| Aspect | RDBMS (PostgreSQL) | NoSQL (Redis) |
|--------|-------------------|---------------|
| **Data Type** | Structured, relational | Key-value, high-velocity |
| **Consistency** | Strong (ACID) | Eventual |
| **Query Type** | Complex joins, aggregations | Simple lookups |
| **Performance** | Moderate (disk-based) | Extremely fast (in-memory) |
| **Use Case** | User profiles, media metadata | Caching, sessions |
| **Data Size** | Large (GBs to TBs) | Small (MBs to GBs) |
| **Persistence** | Durable | Optional (with AOF/RDB) |

### 5.6 Configuration

#### PostgreSQL Configuration
```properties
# All microservices (Docker)
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/mediadb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_HIBERNATE_DIALECT=org.hibernate.dialect.PostgreSQLDialect
```

#### Redis Configuration
```properties
# User Service
SPRING_REDIS_HOST=redis
SPRING_REDIS_PORT=6379
SPRING_REDIS_URL=redis://redis:6379
```

### 5.7 Data Consistency Strategy

**1. Eventual Consistency**
- Redis cache may be slightly behind PostgreSQL
- Acceptable for read-heavy operations (user profiles, feed)
- Cache TTL ensures data refreshes periodically

**2. Strong Consistency**
- Critical operations (authentication, payments) use PostgreSQL directly
- Two-phase commit not used (complexity vs benefit)
- Cache invalidation ensures consistency

**3. Conflict Resolution**
- PostgreSQL is the source of truth
- Cache misses always query PostgreSQL
- Cache invalidation on every write

---

## 6. Societal Concern

### 6.1 Problem Statement: Content Discovery and Digital Well-being

#### 6.1.1 Information Overload
- Users are overwhelmed with content on social media platforms
- Millions of videos uploaded daily, impossible to manually curate
- Generic chronological feeds lead to poor user experience
- Users miss relevant content and waste time on irrelevant posts

#### 6.1.2 Algorithmic Transparency
- Traditional platforms use "black box" recommendation algorithms
- Users don't understand why they see certain content
- Lack of control over content preferences
- Filter bubbles and echo chambers

#### 6.1.3 Content Creator Challenges
- New creators struggle to get discovered
- Unfair content distribution favors already-popular creators
- No transparency in how content is ranked
- Limited analytics for creators

### 6.2 Our Solution: Ethical AI-Powered Personalization

#### 6.2.1 Transparent ML Ranking
```
User Preferences → ML Model → Ranked Feed
      ↓                ↓            ↓
  Explicit       Explainable    Personalized
  Controls         Weights        Content
```

**Features:**
- **User-Controlled Preferences**: Users explicitly set category weights
- **Explainable AI**: Clear understanding of ranking factors
- **Adjustable Parameters**: Users can tune recommendation algorithm
- **Fallback Mechanism**: System works even without ML

#### 6.2.2 Fair Content Distribution
- **Equal Opportunity**: All content passes through the same ranking system
- **Engagement-Based**: Quality content rises regardless of creator popularity
- **Category Diversity**: Prevents filter bubbles by showing diverse content
- **Time-Decay**: Recent content gets fair chance alongside popular content

### 6.3 Technology Trends Integrated

#### 6.3.1 Artificial Intelligence (AI) & Machine Learning (ML)

**Neural Network Architecture:**
```
Input Layer (4 features)
    ↓
Hidden Layer 1 (16 neurons, ReLU)
    ↓
Hidden Layer 2 (8 neurons, ReLU)
    ↓
Output Layer (1 score, Sigmoid)
```

**Features Used:**
1. **Views**: Normalized engagement metric
2. **Likes**: User appreciation signal
3. **Watch Time**: Content quality indicator
4. **Shares**: Viral potential signal

**ML Service (PyTorch):**
```python
# Domain-Driven Design Architecture
domain/
  entities/reel.py          # Business entity
  value_objects/params.py   # Ranking parameters
  services/ranking.py       # Business logic
application/
  use_cases/rank_reels.py   # Orchestration
infrastructure/
  ml/model.py               # PyTorch implementation
```

**Benefits:**
- Learns patterns from historical engagement data
- Adapts to user behavior over time
- Scalable to millions of reels
- Real-time inference (<100ms)

#### 6.3.2 Cloud Computing & Microservices

**Docker Containerization:**
- Each service runs in isolated container
- Easy deployment and scaling
- Consistent environments (dev/staging/prod)
- Resource optimization

**Container Orchestration:**
```yaml
Services:
  - api-gateway (Spring Cloud Gateway)
  - user-service (Java 25, Spring Boot)
  - media-service (Java 25, ffmpeg)
  - feed-service (Java 25)
  - auth-service (Java 25, JWT)
  - ml-model (Python, FastAPI, PyTorch)
  - postgres (PostgreSQL 16)
  - redis (Redis 7)
  - minio (S3-compatible storage)
```

#### 6.3.3 Natural Language Processing (NLP) - Future Enhancement
- **Content Moderation**: Detect harmful content in titles/descriptions
- **Semantic Search**: Find videos by meaning, not just keywords
- **Auto-Tagging**: Automatic category classification
- **Sentiment Analysis**: Understand comment sentiment

#### 6.3.4 Computer Vision (CV) - Future Enhancement
- **Thumbnail Analysis**: Auto-generate attractive thumbnails
- **Content Classification**: Identify video category from frames
- **NSFW Detection**: Automatic inappropriate content filtering
- **Scene Detection**: Identify key moments in videos

#### 6.3.5 Real-Time Analytics
- **Live Metrics**: Track views, likes, shares in real-time
- **User Engagement**: Monitor watch time and interaction patterns
- **Content Performance**: Creator analytics dashboard
- **System Health**: Distributed tracing and monitoring

### 6.4 Societal Impact

#### 6.4.1 Positive Outcomes

**For Users:**
- ✅ Better content discovery
- ✅ Less time wasted on irrelevant content
- ✅ Control over personalization
- ✅ Diverse content exposure

**For Creators:**
- ✅ Fair content distribution
- ✅ Better discoverability for new creators
- ✅ Transparent performance metrics
- ✅ Level playing field

**For Society:**
- ✅ Reduced filter bubbles
- ✅ Exposure to diverse perspectives
- ✅ Democratic content platform
- ✅ Educational content promotion

#### 6.4.2 Ethical Considerations

**Privacy:**
- User preferences stored securely
- No tracking across external sites
- GDPR-compliant data handling
- User data deletion on request

**Transparency:**
- Open-source recommendation algorithm
- Explainable ranking factors
- User audit logs
- Clear data usage policies

**Fairness:**
- No bias towards specific creators
- Equal opportunity for all content
- No paid promotion advantage
- Diverse representation in recommendations

**Safety:**
- Content moderation capabilities
- Report abuse mechanism
- Age-appropriate content filtering
- Harmful content detection

### 6.5 Future Enhancements for Social Good

#### 6.5.1 Blockchain Integration
- **Decentralized Storage**: IPFS for video storage
- **Creator Monetization**: Cryptocurrency micropayments
- **Content Ownership**: NFT-based content rights
- **Transparent Analytics**: Immutable view/like records

#### 6.5.2 Accessibility Features
- **Audio Descriptions**: For visually impaired users
- **Closed Captions**: Automatic subtitle generation (NLP)
- **Sign Language Detection**: ASL/ISL video identification
- **Screen Reader Support**: Full accessibility compliance

#### 6.5.3 Educational Content Promotion
- **Knowledge Graphs**: Connect educational content
- **Verified Experts**: Badge system for credible creators
- **Learning Paths**: Curated educational content sequences
- **Fact-Checking**: Integration with fact-checking services

#### 6.5.4 Mental Health & Well-being
- **Screen Time Limits**: Configurable daily limits
- **Break Reminders**: Periodic usage notifications
- **Content Warnings**: Trigger warnings for sensitive content
- **Positive Content**: Promote uplifting, positive content

---

## 7. Technical Architecture Deep Dive

### 7.1 Domain-Driven Design (DDD) Implementation

Our system follows **tactical DDD patterns** across all services:

#### 7.1.1 Media Service (Java)
```
domain/
  model/
    ReelAggregate.java          # Aggregate Root
    CreatorInfo.java            # Value Object
    MediaMetadata.java          # Value Object
    MediaUrls.java              # Value Object
    InteractionStats.java       # Value Object
    ProcessingStatus.java       # Enum
  repository/
    ReelRepository.java         # Repository Interface
  service/
    MediaProcessingService.java # Domain Service
```

**DDD Patterns:**
- ✅ Aggregate Root (ReelAggregate)
- ✅ Value Objects (immutable)
- ✅ Repository Pattern
- ✅ Domain Services
- ✅ Bounded Context

#### 7.1.2 ML Service (Python)
```
domain/
  entities/reel.py              # Entity with behavior
  value_objects/params.py       # Immutable value object
  services/ranking_service.py   # Domain logic
  repositories/ranker_repo.py   # Abstract interface
application/
  use_cases/rank_reels.py       # Use case orchestration
infrastructure/
  ml/reelranker_model.py        # PyTorch model
  repositories/torch_repo.py    # Concrete implementation
presentation/
  dtos/api_dtos.py              # DTOs for API
  mappers/dto_mappers.py        # Anti-Corruption Layer
```

**DDD Patterns:**
- ✅ Layered Architecture (4 layers)
- ✅ Entity Pattern
- ✅ Value Object Pattern
- ✅ Repository Pattern
- ✅ Use Case Pattern
- ✅ Anti-Corruption Layer
- ✅ Dependency Injection

### 7.2 Communication Patterns

#### 7.2.1 Synchronous Communication (REST)
```
Client → API Gateway → Service
         (HTTP/REST)
```

**Use Cases:**
- User profile queries
- Media uploads
- Feed retrieval
- Authentication

#### 7.2.2 Service-to-Service Communication
```
Feed Service → User Service (Get Preferences)
Feed Service → Media Service (Get Reels)
Feed Service → ML Model (Rank Reels)
User Service → Feed Service (Notify Preference Change)
```

### 7.3 Security Architecture

#### 7.3.1 Authentication Flow
```
1. User Login → Auth Service
2. Validate Credentials (PostgreSQL)
3. Generate JWT Token
4. Return Token to Client
5. Client sends token in header
6. API Gateway validates token
7. Forward to microservice
```

#### 7.3.2 JWT Token Structure
```json
{
  "sub": "user@example.com",
  "userId": 1001,
  "roles": ["USER"],
  "exp": 1730832000,
  "iat": 1730828400
}
```

---

## 8. Performance Metrics

### 8.1 Expected Performance

| Metric | Target | Notes |
|--------|--------|-------|
| **API Gateway Response** | <50ms | Routing overhead |
| **User Service Query** | <100ms | With Redis cache |
| **Media Upload** | <5s | For 50MB video |
| **Thumbnail Generation** | <2s | ffmpeg processing |
| **Feed Generation** | <200ms | ML inference + data fetch |
| **ML Model Inference** | <100ms | PyTorch CPU |
| **Cache Hit Rate** | >80% | Redis effectiveness |
| **Database Query** | <50ms | Indexed queries |

### 8.2 Scalability

**Horizontal Scaling:**
- Each microservice can scale independently
- Load balancer distributes traffic
- Stateless services (except Redis)
- Database connection pooling

**Expected Load:**
- 10,000 concurrent users
- 1,000 video uploads/hour
- 100,000 feed requests/hour
- 1 million ML ranking operations/day

---

## 9. Deployment Architecture

### 9.1 Docker Compose Stack
```yaml
services:
  - postgres       # Database
  - redis          # Cache
  - minio          # Object storage
  - api-gateway    # Entry point
  - user-service   # User management
  - media-service  # Video handling
  - feed-service   # Content delivery
  - auth-service   # Authentication
  - ml-model       # ML ranking
```

### 9.2 Health Monitoring
```
GET /actuator/health

Services:
  ✅ API Gateway    (Port 8080)
  ✅ User Service   (Port 8081)
  ✅ Media Service  (Port 8082)
  ✅ Feed Service   (Port 8083)
  ✅ Auth Service   (Port 8084)
  ✅ ML Model       (Port 5000)
  ✅ PostgreSQL     (Port 5432)
  ✅ Redis          (Port 6379)
  ✅ MinIO          (Port 9000)
```

---

## 10. Conclusion

### 10.1 Key Achievements

✅ **Microservices Architecture**: Successfully implemented 6 independent services  
✅ **Hybrid Database**: Integrated PostgreSQL (RDBMS) and Redis (NoSQL)  
✅ **AI/ML Integration**: PyTorch-based content ranking with DDD architecture  
✅ **Cloud Storage**: S3-compatible MinIO for scalable media storage  
✅ **Automated Processing**: ffmpeg pipeline for thumbnail generation  
✅ **Modern Tech Stack**: Java 25, Spring Boot 3.4, Python 3.12, PostgreSQL 16  
✅ **Domain-Driven Design**: Tactical DDD patterns across all services  
✅ **Containerization**: Docker-based deployment for all components  
✅ **Security**: JWT authentication with WebAuthn support  
✅ **Testing Infrastructure**: Automated content generation and consumption testing  

### 10.2 Learning Outcomes

**Database Management:**
- Relational database design and normalization
- NoSQL caching strategies
- Polyglot persistence implementation
- ACID vs BASE tradeoffs
- Query optimization and indexing

**System Design:**
- Microservices architecture patterns
- Domain-Driven Design principles
- API Gateway pattern
- Service communication patterns
- Fault tolerance and resilience

**Modern Technologies:**
- Spring Boot 3.4 and Spring Cloud
- FastAPI and PyTorch
- Docker and containerization
- Redis caching
- S3-compatible storage

**Software Engineering:**
- Clean architecture
- SOLID principles
- Design patterns (Repository, Factory, Strategy)
- API design
- Testing strategies

### 10.3 Industry Relevance

This project demonstrates skills relevant to:
- **Backend Engineering**: Microservices development
- **Database Engineering**: Multi-model database design
- **ML Engineering**: Production ML service deployment
- **DevOps**: Containerization and orchestration
- **System Architecture**: Distributed systems design

### 10.4 Future Scope

**Short-term (3-6 months):**
- Comment system implementation
- Follow/follower relationships
- Real-time notifications
- Search functionality
- Admin dashboard

**Medium-term (6-12 months):**
- Kubernetes deployment
- CI/CD pipeline (Jenkins/GitHub Actions)
- Monitoring (Prometheus + Grafana)
- Load testing (JMeter/Gatling)
- Mobile app (React Native)

**Long-term (1-2 years):**
- Blockchain integration
- NLP-based content moderation
- Computer vision features
- Live streaming capability
- Global CDN integration
- Monetization system

---

## 11. References

### 11.1 Technologies Used

- **Java 25**: [https://openjdk.org/projects/jdk/25/](https://openjdk.org/projects/jdk/25/)
- **Spring Boot 3.4**: [https://spring.io/projects/spring-boot](https://spring.io/projects/spring-boot)
- **PostgreSQL 16**: [https://www.postgresql.org/](https://www.postgresql.org/)
- **Redis**: [https://redis.io/](https://redis.io/)
- **Python 3.12**: [https://www.python.org/](https://www.python.org/)
- **PyTorch**: [https://pytorch.org/](https://pytorch.org/)
- **FastAPI**: [https://fastapi.tiangolo.com/](https://fastapi.tiangolo.com/)
- **MinIO**: [https://min.io/](https://min.io/)
- **Docker**: [https://www.docker.com/](https://www.docker.com/)
- **ffmpeg**: [https://ffmpeg.org/](https://ffmpeg.org/)

### 11.2 Documentation

- Project README: `/README.md`
- MVP Guide: `/MVP_COLLEGE_PROJECT.md`
- PostgreSQL Setup: `/docs/POSTGRESQL_SETUP.md`
- Microservices Communication: `/docs/MICROSERVICES_COMMUNICATION.md`
- DDD Architecture (ML): `/ml-model/DDD_ARCHITECTURE.md`
- Testing Guide: `/docs/TESTING_SERVICES_GATEWAY_GUIDE.md`

### 11.3 Architectural Diagrams

- System Architecture: `/docs/system.mmd`
- Feed E2E Flow: `/docs/feed-e2e.mmd`
- API Gateway Flow: `/api-gateway/flow.mmd`
- Media Service Flow: `/media-service/flow.mmd`

---

## Appendix A: Quick Start Commands

### Start All Services
```cmd
docker-compose up -d
```

### Health Check
```cmd
verify-communication.bat
```

### Test Content Generation
```cmd
test-generator-gateway.bat
```

### Test Content Viewing
```cmd
test-viewer-gateway.bat
```

### Stop All Services
```cmd
docker-compose down
```

---

## Appendix B: Service Endpoints

| Service | Port | Health Endpoint |
|---------|------|----------------|
| API Gateway | 8080 | `http://localhost:8080/actuator/health` |
| User Service | 8081 | `http://localhost:8081/actuator/health` |
| Media Service | 8082 | `http://localhost:8082/actuator/health` |
| Feed Service | 8083 | `http://localhost:8083/actuator/health` |
| Auth Service | 8084 | `http://localhost:8084/actuator/health` |
| ML Model | 5000 | `http://localhost:5000/health` |

---

**End of Synopsis**

*This project demonstrates comprehensive understanding of:*
- *Database management systems (RDBMS and NoSQL)*
- *Microservices architecture*
- *Machine learning integration*
- *Modern software engineering practices*
- *Real-world system design*

